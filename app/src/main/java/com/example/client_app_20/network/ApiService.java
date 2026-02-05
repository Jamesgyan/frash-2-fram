package com.example.client_app_20.network;

import java.util.List;
import java.util.Map;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.*;

public interface ApiService {

    // ================= PROFILE =================
    @POST("auth/update-profile.php")
    Call<Map<String, Object>> updateProfile(@Body Map<String, Object> body);

    // ================= OTP =================
    @POST("bauth/send-otp.php")
    Call<Map<String, Object>> sendOtp(@Body Map<String, String> body);

    @POST("auth/verify-otp.php")
    Call<Map<String, Object>> verifyOtp(@Body Map<String, String> body);

    // ================= CLIENT STATUS =================
    // Headers (x-api-key + Authorization) come from ApiClient interceptor
    @GET("client/check_client_status.php")
    Call<Map<String, String>> checkClientStatus();

    // ================= SHOP PROFILE =================
    // VERY IMPORTANT: photos[]  (PHP multi file requirement)
    @Multipart
    @POST("client/save_shop_profile.php")
    Call<Map<String, Object>> saveShopProfile(

            @Part("shop_name") RequestBody shopName,
            @Part("street") RequestBody street,
            @Part("area") RequestBody area,
            @Part("city") RequestBody city,
            @Part("pincode") RequestBody pincode,
            @Part("landmark") RequestBody landmark,

            @Part List<MultipartBody.Part> photos   // must be photos[]
    );

    // ================= ORDER =================
    @POST("client/create_order.php")
    Call<Map<String, Object>> createOrder(@Body Map<String, Object> body);

    // ================= PRICING =================
    @GET("config/pricing.php")
    Call<Map<String, Object>> getPricingSettings();
}
