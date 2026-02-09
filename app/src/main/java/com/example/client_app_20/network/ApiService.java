package com.example.client_app_20.network;

import java.util.List;
import java.util.Map;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;

public interface ApiService {

    /* ================= AUTH ================= */

    @POST("bauth/send-otp.php")
    Call<Map<String, Object>> sendOtp(
            @Body Map<String, String> body
    );

    @POST("auth/verify-otp.php")
    Call<Map<String, Object>> verifyOtp(
            @Body Map<String, String> body
    );

    /* ================= PROFILE ================= */

    @POST("auth/update-profile.php")
    Call<Map<String, Object>> updateProfile(
            @Body Map<String, String> body
    );

    /* ================= CLIENT STATUS ================= */

    @GET("client/check_client_status.php")
    Call<Map<String, String>> checkClientStatus();

    /* ================= SHOP PROFILE ================= */

    @Multipart
    @POST("client/save_shop_profile.php")
    Call<Map<String, Object>> saveShopProfile(
            @Part("shop_name") RequestBody shopName,
            @Part("street") RequestBody street,
            @Part("area") RequestBody area,
            @Part("city") RequestBody city,
            @Part("pincode") RequestBody pincode,
            @Part("landmark") RequestBody landmark,
            @Part List<MultipartBody.Part> photos
    );

    /* ================= ORDERS ================= */

    @POST("client/create_order.php")
    Call<Map<String, Object>> createOrder(
            @Body Map<String, Object> body
    );

    /* ================= PRODUCTS ================= */

    // ✅ MAIN PRODUCT LIST (ADMIN CONTROLLED)
    @GET("products/list.php")
    Call<Map<String, Object>> getProductList();

    /* ================= PRICING ================= */

    @GET("config/pricing.php")
    Call<Map<String, Object>> getPricingSettings();

    @FormUrlEncoded
    @POST("client/confirm_payment.php")
    Call<Map<String, Object>> confirmPayment(
            @Field("order_id") String orderId,
            @Field("payment_id") String paymentId,
            @Field("payment_status") String status
    );

}
