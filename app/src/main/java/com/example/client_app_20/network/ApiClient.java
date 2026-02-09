package com.example.client_app_20.network;

import android.content.Context;

import com.example.client_app_20.utils.Constants;
import com.example.client_app_20.utils.SessionManager;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import java.util.concurrent.TimeUnit;

public class ApiClient {

    private static Retrofit retrofit;

    public static Retrofit getClient(Context context) {

        SessionManager session = new SessionManager(context);

        HttpLoggingInterceptor logging =
                new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BODY);

        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(logging)
                .addInterceptor(chain -> {

                    Request original = chain.request();
                    Request.Builder builder = original.newBuilder()
                            .header("Content-Type", "application/json")
                            .header("Accept", "application/json")
                            .header("x-api-key", Constants.API_KEY);

                    // ✅ Add token ONLY if exists
                    String token = session.getToken();
                    if (token != null && !token.isEmpty()) {
                        builder.header("Authorization", "Bearer " + token);
                    }

                    return chain.proceed(
                            builder.method(original.method(), original.body())
                                    .build()
                    );
                })
                .connectTimeout(20, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .writeTimeout(20, TimeUnit.SECONDS)
                .build();

        // ✅ Recreate Retrofit each time (safe for token changes)
        retrofit = new Retrofit.Builder()
                .baseUrl(Constants.PHP_BASE_URL) // MUST end with /
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        return retrofit;
    }
}
