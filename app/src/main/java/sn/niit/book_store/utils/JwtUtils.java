package sn.niit.book_store.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;

import sn.niit.book_store.models.AuthResponse;
import sn.niit.book_store.network.RetrofitClient;

public class JwtUtils {
    private static final String PREF_NAME = "auth_prefs";
    private static final String KEY_TOKEN = "auth_token";
    private static final String KEY_USER = "user";

    // stockage de données clé/valeur en local sur l’appareil de l’utilisateur
    private SharedPreferences prefs;

    private Gson gson;

    public JwtUtils(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    public void saveToken(String token) {
        prefs.edit().putString(KEY_TOKEN, token).apply();
        RetrofitClient.setToken(token);
    }

    public void saveUser(AuthResponse user){
        String userJson = gson.toJson(user);
        prefs.edit().putString(KEY_USER, userJson).apply();
    }

    public AuthResponse getUser() {
        String userJson = prefs.getString(KEY_USER, null);
        if (userJson != null) {
            return gson.fromJson(userJson, AuthResponse.class);
        }
        return null;
    }

    public String getToken() {
        return prefs.getString(KEY_TOKEN, null);
    }

    public void clearToken() {
        prefs.edit().remove(KEY_TOKEN).apply();
        RetrofitClient.setToken(null);
    }

    public boolean isLoggedIn() {
        return getToken() != null;
    }
}
