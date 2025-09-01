package com.rahul.instagramapp.api;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ImgBBApiClient {
    private static final String BASE_URL = "https://api.imgbb.com/";
    private static Retrofit retrofit = null;

    public static Retrofit getClient() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }
    // Instance of API service
    public static ImgBBApiService getInstance() {
        return getClient().create(ImgBBApiService.class);
    }
}
