package com.rahul.instagramapp.api;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {
    private static Retrofit retrofit;

    public static Retrofit getClient() {
        if (retrofit == null) {
            OkHttpClient okHttpClient = new OkHttpClient.Builder()
                    .connectTimeout(30, TimeUnit.SECONDS)  // 30s connect timeout
                    .readTimeout(30, TimeUnit.SECONDS)     // 30s read timeout
                    .writeTimeout(30, TimeUnit.SECONDS)    // 30s write timeout
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl("https://api.imgbb.com/1/")
                    .addConverterFactory(GsonConverterFactory.create())
                    .client(okHttpClient)
                    .build();
        }
        return retrofit;
    }
}