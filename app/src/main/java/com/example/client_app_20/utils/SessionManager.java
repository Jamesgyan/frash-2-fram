package com.example.client_app_20.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREF_NAME = "BananaWholesalePref";

    // AUTH
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_TOKEN = "jwtToken";
    private static final String KEY_ROLE = "userRole";
    private static final String KEY_MOBILE = "mobileNumber";
    private static final String KEY_USER_ID = "userId";

    // FLOW FLAGS
    private static final String KEY_PROFILE_COMPLETED = "profile_completed";
    private static final String KEY_SHOP_COMPLETED = "shop_completed";
    private static final String KEY_APPROVED = "admin_approved";

    // PROFILE DATA
    private static final String KEY_NAME = "user_name";
    private static final String KEY_EMAIL = "user_email";
    private static final String KEY_PROFILE_IMAGE = "profile_image";

    private final SharedPreferences pref;
    private final SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        pref = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    // ================= AUTH =================

    // ✅ SAFER SIGNATURE
    public void createSession(int userId,
                              String role,
                              String mobile,
                              String token,
                              boolean profileCompleted,
                              boolean shopCompleted,
                              boolean approved) {

        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putInt(KEY_USER_ID, userId);   // ✅ DIRECT INT
        editor.putString(KEY_TOKEN, token);
        editor.putString(KEY_ROLE, role);
        editor.putString(KEY_MOBILE, mobile);

        editor.putBoolean(KEY_PROFILE_COMPLETED, profileCompleted);
        editor.putBoolean(KEY_SHOP_COMPLETED, shopCompleted);
        editor.putBoolean(KEY_APPROVED, approved);

        editor.apply();
    }

    public boolean isLoggedIn() {
        return pref.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public String getToken() {
        return pref.getString(KEY_TOKEN, null);
    }

    public int getUserId() {
        return pref.getInt(KEY_USER_ID, -1);
    }

    public String getMobileNumber() {
        return pref.getString(KEY_MOBILE, null);
    }

    // ================= PROFILE =================

    public void saveProfile(String name, String email, String imageUri) {
        editor.putString(KEY_NAME, name);
        editor.putString(KEY_EMAIL, email);
        editor.putString(KEY_PROFILE_IMAGE, imageUri);
        editor.putBoolean(KEY_PROFILE_COMPLETED, true);
        editor.apply();
    }

    public String getName() {
        return pref.getString(KEY_NAME, null);
    }

    public String getEmail() {
        return pref.getString(KEY_EMAIL, null);
    }

    public String getProfileImage() {
        return pref.getString(KEY_PROFILE_IMAGE, null);
    }

    public boolean isProfileCompleted() {
        return pref.getBoolean(KEY_PROFILE_COMPLETED, false);
    }

    public void setProfileCompleted(boolean done) {
        editor.putBoolean(KEY_PROFILE_COMPLETED, done).apply();
    }

    // ================= SHOP =================

    public boolean isShopCompleted() {
        return pref.getBoolean(KEY_SHOP_COMPLETED, false);
    }

    public void setShopCompleted(boolean done) {
        editor.putBoolean(KEY_SHOP_COMPLETED, done).apply();
    }

    // ================= APPROVAL =================

    public boolean isApproved() {
        return pref.getBoolean(KEY_APPROVED, false);
    }

    public void setApproved(boolean approved) {
        editor.putBoolean(KEY_APPROVED, approved).apply();
    }

    // ================= LOGOUT =================

    public void logout() {
        editor.clear().apply();
    }
}
