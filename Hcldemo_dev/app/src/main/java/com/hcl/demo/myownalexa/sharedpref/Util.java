package com.hcl.demo.myownalexa.sharedpref;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;

/**
 *
 */

public class Util {

    private static SharedPreferences mPreferences;
    public static final String SESSION_ID = "sessionId";

    private static final String KEY_CLIENT_ID = "clientId";
    private static final String KEY_REDIRECT_URI = "redirectUri";
    private static final String KEY_AUTH_CODE = "authCode";

    private static final String CODE_CHALLENGE = "codeChallenge";
    private static final String CODE_CHALLENGE_METHOD = "codeChallengeMethod";
    private static final String DSN = "dsn";
    private static final String PRODUCT_ID = "productId";
    private static final String KEY_DEVICE_ADDRESS = "deviceaddress";
    public static final String KEY_ACCOUNT_NAME = "accountname";


    public static SharedPreferences getPrefernces(Context context){
        if(mPreferences==null)
        {
            mPreferences = PreferenceManager.getDefaultSharedPreferences(context);
        }
        return mPreferences;
    }

    public static SharedPreferences get(Context context) {
        return context.getSharedPreferences(context.getPackageName().concat(Util.class.getSimpleName()),0);
    }

    public static void clearPreference(Context context) {
        String x = getaccountname(context);
        get(context).edit().clear().apply();
        setaccountname(context,x);
    }

    public static String getclientId(Context context) {
        return get(context).getString(KEY_CLIENT_ID, null);
    }
    public static void setclientId(Context context, String iv) {
        get(context).edit().putString(KEY_CLIENT_ID, iv).apply();
    }
    public static String getredirectUri(Context context) {
        return get(context).getString(KEY_REDIRECT_URI, null);
    }
    public static void setredirectUri(Context context, String iv) {
        get(context).edit().putString(KEY_REDIRECT_URI, iv).apply();
    }
    public static String getauthCode(Context context) {
        return get(context).getString(KEY_AUTH_CODE, null);
    }
    public static void setauthCode(Context context, String iv) {
        get(context).edit().putString(KEY_AUTH_CODE, iv).apply();
    }
    public static String getdeviceAddress(Context context) {
        return get(context).getString(KEY_DEVICE_ADDRESS, null);
    }
    public static void setdeviceAddress(Context context, String iv) {
        get(context).edit().putString(KEY_DEVICE_ADDRESS, iv).apply();
    }
    public static String getaccountname(Context context) {
        return get(context).getString(KEY_ACCOUNT_NAME, null);
    }
    public static  void setaccountname(Context context,String accountname) {
        get(context).edit().putString(KEY_ACCOUNT_NAME, accountname).apply();
    }

//    public static OkHttpClient getOkhttp() {
//        if (client == null)
//            client = new OkHttpClient();
//        return client;
//    }


}
