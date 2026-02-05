package com.example.client_app_20.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;

public class SessionManager {

    private static final String PREF_NAME = "BananaWholesalePref";

    // AUTH
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_TOKEN = "jwtToken";
    private static final String KEY_ROLE = "userRole";
    private static final String KEY_MOBILE = "mobileNumber";
    private static final String KEY_USER_ID = "userId";

    // PROFILE FLOW
    private static final String KEY_PROFILE_COMPLETED = "profile_completed";
    private static final String KEY_APPROVED = "admin_approved";

    // PROFILE DATA
    private static final String KEY_NAME = "user_name";
    private static final String KEY_EMAIL = "user_email";
    private static final String KEY_PROFILE_IMAGE = "profile_image";

    // SHOP
    private static final String KEY_SHOP_COMPLETED = "shop_completed";

    private final SharedPreferences pref;
    private final SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        Context appContext = context.getApplicationContext();
        pref = appContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    // ================= AUTH =================

    /**
     * Creates token EXACTLY how PHP expects:
     * base64(userId|mobile)
     */
    public void createSession(String userId, String role, String mobile, String s) {

        String raw = userId + "|" + mobile;
        String token = Base64.encodeToString(raw.getBytes(), Base64.NO_WRAP);

        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putString(KEY_USER_ID, userId);
        editor.putString(KEY_TOKEN, token);
        editor.putString(KEY_ROLE, role);
        editor.putString(KEY_MOBILE, mobile);

        // reset flow flags
        editor.putBoolean(KEY_PROFILE_COMPLETED, false);
        editor.putBoolean(KEY_SHOP_COMPLETED, false);
        editor.putBoolean(KEY_APPROVED, false);

        editor.apply();
    }

    public boolean isLoggedIn() {
        return pref.getBoolean(KEY_IS_LOGGED_IN, false)
                && pref.getString(KEY_TOKEN, null) != null;
    }

    public String getToken() {
        return pref.getString(KEY_TOKEN, null);
    }

    public int getUserId() {
        try {
            return Integer.parseInt(pref.getString(KEY_USER_ID, "0"));
        } catch (Exception e) {
            return 0;
        }
    }

    public String getMobileNumber() {
        return pref.getString(KEY_MOBILE, null);
    }

    // ================= PROFILE =================

    public void saveProfile(String name, String email, String imageUri) {
        if (name != null) editor.putString(KEY_NAME, name);
        if (email != null) editor.putString(KEY_EMAIL, email);
        if (imageUri != null) editor.putString(KEY_PROFILE_IMAGE, imageUri);
        editor.apply();
    }

    public void setProfileCompleted(boolean completed) {
        editor.putBoolean(KEY_PROFILE_COMPLETED, completed);
        editor.apply();
    }

    public boolean isProfileCompleted() {
        return pref.getBoolean(KEY_PROFILE_COMPLETED, false);
    }

    // ================= APPROVAL =================

    public void setApproved(boolean approved) {
        editor.putBoolean(KEY_APPROVED, approved);
        editor.apply();
    }

    public boolean isApproved() {
        return pref.getBoolean(KEY_APPROVED, false);
    }

    // ================= PROFILE DATA =================

    public String getName() {
        return pref.getString(KEY_NAME, null);
    }

    public String getEmail() {
        return pref.getString(KEY_EMAIL, null);
    }

    public String getProfileImage() {
        return pref.getString(KEY_PROFILE_IMAGE, null);
    }

    // ================= SHOP =================

    public void setShopCompleted(boolean completed) {
        editor.putBoolean(KEY_SHOP_COMPLETED, completed);
        editor.apply();
    }

    public boolean isShopCompleted() {
        return pref.getBoolean(KEY_SHOP_COMPLETED, false);
    }

    // ================= LOGOUT =================

    public void logout() {
        editor.clear();
        editor.apply();
    }
}
