package com.example.client_app_20.utils;

public class Constants {

    public static final String IMAGE_BASE_URL =
            "http://10.0.2.2/frash2farm/";

    public static final String PHP_BASE_URL =
            "http://10.0.2.2/frash2farm/api/";

    // AUTH
    public static final String API_SEND_OTP =
            PHP_BASE_URL + "bauth/send-otp.php";

    public static final String API_VERIFY_OTP =
            PHP_BASE_URL + "auth/verify-otp.php";

    public static final String API_UPDATE_PROFILE =
            PHP_BASE_URL + "auth/update-profile.php";

    // CLIENT
    public static final String API_SAVE_SHOP =
            PHP_BASE_URL + "client/save_shop_profile.php";

    public static final String API_CHECK_STATUS =
            PHP_BASE_URL + "client/check_client_status.php";

    public static final String API_CREATE_ORDER =
            PHP_BASE_URL + "client/create_order.php";

    public static final String API_LIST_ORDERS =
            PHP_BASE_URL + "client/my_orders.php";

    public static final String API_CONFIRM_PAYMENT =
            PHP_BASE_URL + "client/confirm_payment.php";

    // PRODUCTS
    public static final String API_PRODUCTS_LIST =
            PHP_BASE_URL + "products/list.php";

    public static final String API_KEY =
            "2f4cbb557985e9704eb11644b257b341d117a2cfc896200f6e1a27307b912c56";
}