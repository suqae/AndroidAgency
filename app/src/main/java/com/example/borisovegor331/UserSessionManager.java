package com.example.borisovegor331;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class UserSessionManager {
    private static final String TAG = "UserSessionManager";
    private static final String PREF_NAME = "UserSession";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_CURRENT_USER = "currentUser";
    private static final String KEY_USERS_LIST = "usersList";

    private SharedPreferences sharedPreferences;
    private Gson gson;
    private Context context;

    public UserSessionManager(Context context) {
        this.context = context;
        if (context != null) {
            sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        }
        gson = new GsonBuilder().setLenient().create();
    }

    // Сохранение пользователя
    public void saveUser(User user) {
        if (sharedPreferences == null) {
            Log.e(TAG, "sharedPreferences is null");
            return;
        }
        try {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            String userJson = gson.toJson(user);
            editor.putString(KEY_CURRENT_USER, userJson);
            editor.putBoolean(KEY_IS_LOGGED_IN, true);
            editor.apply();

            saveUserToList(user);

            Log.d(TAG, "Пользователь сохранен: " + user.getEmail());
        } catch (Exception e) {
            Log.e(TAG, "Ошибка сохранения пользователя: " + e.getMessage());
        }
    }

    private void saveUserToList(User user) {
        if (sharedPreferences == null) return;
        try {
            List<User> users = getAllUsers();
            boolean exists = false;

            for (int i = 0; i < users.size(); i++) {
                if (users.get(i).getEmail().equals(user.getEmail())) {
                    users.set(i, user);
                    exists = true;
                    break;
                }
            }

            if (!exists) {
                users.add(user);
            }

            String usersJson = gson.toJson(users);
            sharedPreferences.edit().putString(KEY_USERS_LIST, usersJson).apply();

            Log.d(TAG, "Список пользователей сохранен. Всего: " + users.size());
        } catch (Exception e) {
            Log.e(TAG, "Ошибка сохранения списка пользователей: " + e.getMessage());
        }
    }

    public List<User> getAllUsers() {
        if (sharedPreferences == null) return new ArrayList<>();
        try {
            String usersJson = sharedPreferences.getString(KEY_USERS_LIST, "");
            if (usersJson.isEmpty()) {
                return new ArrayList<>();
            }
            Type type = new TypeToken<List<User>>(){}.getType();
            List<User> users = gson.fromJson(usersJson, type);
            return users != null ? users : new ArrayList<>();
        } catch (Exception e) {
            Log.e(TAG, "Ошибка загрузки списка пользователей: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public User getCurrentUser() {
        if (sharedPreferences == null) return null;
        try {
            String userJson = sharedPreferences.getString(KEY_CURRENT_USER, "");
            if (userJson.isEmpty()) {
                return null;
            }
            return gson.fromJson(userJson, User.class);
        } catch (Exception e) {
            Log.e(TAG, "Ошибка загрузки текущего пользователя: " + e.getMessage());
            return null;
        }
    }

    public void updateCurrentUser(User user) {
        if (sharedPreferences == null) return;
        try {
            String userJson = gson.toJson(user);
            sharedPreferences.edit().putString(KEY_CURRENT_USER, userJson).apply();
            saveUserToList(user);
            Log.d(TAG, "Пользователь обновлен: " + user.getEmail());
        } catch (Exception e) {
            Log.e(TAG, "Ошибка обновления пользователя: " + e.getMessage());
        }
    }

    public boolean isLoggedIn() {
        if (sharedPreferences == null) return false;
        return sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public void logout() {
        if (sharedPreferences == null) return;
        sharedPreferences.edit().putBoolean(KEY_IS_LOGGED_IN, false)
                .remove(KEY_CURRENT_USER).apply();
        Log.d(TAG, "Пользователь вышел из аккаунта");
    }

    public User getUserByCredentials(String email, String password) {
        try {
            List<User> users = getAllUsers();
            for (User user : users) {
                if (user.getEmail().equals(email) && user.getPassword().equals(password)) {
                    return user;
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Ошибка поиска пользователя: " + e.getMessage());
        }
        return null;
    }
}