package com.gnupr.postureteacher;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKeys;

// 얼굴 로그인용 계정 정보. 서버가 아니라 이 기기에만 암호화해서 저장한다.
public final class FaceCredentials {
    private static final String FILE = "face_credentials";

    private FaceCredentials() {}

    private static SharedPreferences prefs(Context context) throws Exception {
        String key = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC);
        return EncryptedSharedPreferences.create(FILE, key, context,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM);
    }

    public static void save(Context context, String email, String password) {
        if (email == null || password == null) return;
        try {
            prefs(context).edit().putString(email, password).apply();
        } catch (Exception ignored) {
        }
    }

    public static String get(Context context, String email) {
        try {
            return prefs(context).getString(email, null);
        } catch (Exception e) {
            return null;
        }
    }
}
