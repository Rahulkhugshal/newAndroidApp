package com.rahul.instagramapp.api;


        import okhttp3.MultipartBody;
        import retrofit2.Call;
        import retrofit2.http.*;

public interface ImgBBService {
    @FormUrlEncoded
    @POST("upload")
    Call<ImgBBResponse> uploadImage(
            @Field("key") String apiKey,
            @Field("image") String base64Image
    );
}
