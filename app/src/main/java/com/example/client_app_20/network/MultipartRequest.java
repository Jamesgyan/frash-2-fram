package com.example.client_app_20.network;

import com.android.volley.AuthFailureError;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.toolbox.HttpHeaderParser;
import com.example.client_app_20.App;
import com.example.client_app_20.utils.Constants;
import com.example.client_app_20.utils.SessionManager;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public abstract class MultipartRequest extends Request<NetworkResponse> {

    private final Response.Listener<NetworkResponse> mListener;
    private final String boundary = "apiclient-" + System.currentTimeMillis();
    private final String mimeType = "multipart/form-data; boundary=" + boundary;

    public MultipartRequest(
            int method,
            String url,
            Response.Listener<NetworkResponse> listener,
            Response.ErrorListener errorListener
    ) {
        super(method, url, errorListener);
        this.mListener = listener;
    }

    // ✅ EXACT HEADERS PHP EXPECTS
    @Override
    public Map<String, String> getHeaders() throws AuthFailureError {

        SessionManager session = new SessionManager(App.get());

        Map<String, String> headers = new HashMap<>();
        headers.put("x-api-key", Constants.API_KEY);

        if (session.isLoggedIn()) {
            headers.put("Authorization",
                    "Bearer " + session.getToken());
        }

        return headers;
    }

    @Override
    public String getBodyContentType() {
        return mimeType;
    }

    @Override
    protected Response<NetworkResponse> parseNetworkResponse(NetworkResponse response) {
        return Response.success(response,
                HttpHeaderParser.parseCacheHeaders(response));
    }

    @Override
    protected void deliverResponse(NetworkResponse response) {
        mListener.onResponse(response);
    }

    @Override
    public byte[] getBody() throws AuthFailureError {

        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(bos);

        try {

            // ✅ Only normal text params
            Map<String, String> params = getParams();
            if (params != null) {
                for (Map.Entry<String, String> entry : params.entrySet()) {
                    buildTextPart(dos, entry.getKey(), entry.getValue());
                }
            }

            // ✅ Correct file field name PHP expects: "photos"
            Map<String, DataPart> data = getByteData();
            if (data != null) {
                for (Map.Entry<String, DataPart> entry : data.entrySet()) {
                    buildDataPart(dos, "photos", entry.getValue());
                }
            }

            dos.writeBytes("--" + boundary + "--\r\n");

        } catch (IOException e) {
            e.printStackTrace();
        }

        return bos.toByteArray();
    }

    private void buildTextPart(DataOutputStream dos, String name, String value) throws IOException {
        dos.writeBytes("--" + boundary + "\r\n");
        dos.writeBytes("Content-Disposition: form-data; name=\"" + name + "\"\r\n\r\n");
        dos.writeBytes(value + "\r\n");
    }

    private void buildDataPart(DataOutputStream dos, String name, DataPart data) throws IOException {
        dos.writeBytes("--" + boundary + "\r\n");
        dos.writeBytes(
                "Content-Disposition: form-data; name=\"" + name +
                        "\"; filename=\"" + data.fileName + "\"\r\n"
        );
        dos.writeBytes("Content-Type: " + data.type + "\r\n\r\n");
        dos.write(data.content);
        dos.writeBytes("\r\n");
    }

    protected abstract Map<String, DataPart> getByteData() throws AuthFailureError;

    public static class DataPart {
        public final String fileName;
        public final byte[] content;
        public final String type;

        public DataPart(String fileName, byte[] content) {
            this(fileName, content, "image/jpeg");
        }

        public DataPart(String fileName, byte[] content, String type) {
            this.fileName = fileName;
            this.content = content;
            this.type = type;
        }
    }
}
