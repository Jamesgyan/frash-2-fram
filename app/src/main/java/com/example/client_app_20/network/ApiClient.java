package com.example.client_app_20.network;

import com.example.client_app_20.App;
import com.example.client_app_20.utils.Constants;
import com.example.client_app_20.utils.SessionManager;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    private static Retrofit retrofit;

    public static Retrofit getClient() {

        if (retrofit == null) {

            HttpLoggingInterceptor logging =
                    new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient client = new OkHttpClient.Builder()

                    // 🔐 ADD HEADERS TO EVERY REQUEST
                    .addInterceptor(chain -> {

                        Request original = chain.request();
                        Request.Builder builder = original.newBuilder();

                        // Always send API key
                        builder.header("x-api-key", Constants.API_KEY);

                        // SAFE way to get session (no NPE ever)
                        SessionManager session =
                                new SessionManager(App.get());

                        if (session.isLoggedIn()) {
                            String token = session.getToken();

                            if (token != null && !token.isEmpty()) {
                                builder.header(
                                        "Authorization",
                                        "Bearer " + token
                                );
                            }
                        }

                        return chain.proceed(builder.build());
                    })

                    .addInterceptor(logging)
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(Constants.BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .client(client)
                    .build();
        }

        return retrofit;
    }
}
