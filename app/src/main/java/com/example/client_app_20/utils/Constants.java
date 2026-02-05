package com.example.client_app_20.utils;

public class Constants {

    // ===================== BACKEND CONFIG =====================

    // Emulator localhost
    public static final String BASE_URL = "http://10.0.2.2/frash2farm/api/";

    // Auth APIs
    public static final String API_SEND_OTP   = BASE_URL + "bauth/send-otp.php";
    public static final String API_VERIFY_OTP = BASE_URL + "auth/verify-otp.php";
    public static final String API_UPDATE_PROFILE = BASE_URL + "auth/update-profile.php";

    // Shop API
    public static final String API_SAVE_SHOP = BASE_URL + "client/save_shop_profile.php";

    public static final String API_CREATE_ORDER =
            BASE_URL + "client/create_order.php";


    // Order APIs
    public static final String API_LIST_ORDERS  = BASE_URL + "client/my_orders.php";

    // Pricing
    public static final String API_PRICING = BASE_URL + "config/pricing.php";

    // ==========================================================

    // 🔐 API KEY – must match api_keys table
    public static final String API_KEY =
            "2f4cbb557985e9704eb11644b257b341d117a2cfc896200f6e1a27307b912c56";

    // 🏷️ USER ROLES
    public static final String ROLE_CLIENT = "client";

    // ==========================================================

    // Demo values
    public static final String DEMO_MOBILE_NUMBER = "9876543210";
    public static final String DEMO_OTP = "123456";

    // Order status
    public static final String ORDER_PENDING   = "pending";
    public static final String ORDER_DELIVERED = "delivered";
    public static final String ORDER_CANCELLED = "cancelled";

    // Payment methods
    public static final String PAYMENT_GPAY = "GPay";

    // Minimum quantity (1 box = 15kg)
    public static final int MIN_QUANTITY_KG = 15;
}
