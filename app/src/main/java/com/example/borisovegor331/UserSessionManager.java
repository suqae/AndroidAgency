package com.example.borisovegor331;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class UserSessionManager {
    private static final String PREF_NAME = "UserSession";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_CURRENT_USER = "currentUser";
    private static final String KEY_USERS_LIST = "usersList";

    private SharedPreferences sharedPreferences;
    private Gson gson;

    public UserSessionManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    // Сохранение пользователя
    public void saveUser(User user) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        String userJson = gson.toJson(user);
        editor.putString(KEY_CURRENT_USER, userJson);
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.apply();

        // Сохраняем в список всех пользователей
        saveUserToList(user);
    }

    // Сохранение в список всех пользователей
    private void saveUserToList(User user) {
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
    }

    // Получение всех пользователей
    public List<User> getAllUsers() {
        String usersJson = sharedPreferences.getString(KEY_USERS_LIST, "");
        if (usersJson.isEmpty()) {
            return new ArrayList<>();
        }
        Type type = new TypeToken<List<User>>(){}.getType();
        return gson.fromJson(usersJson, type);
    }

    // Получение текущего пользователя
    public User getCurrentUser() {
        String userJson = sharedPreferences.getString(KEY_CURRENT_USER, "");
        if (userJson.isEmpty()) {
            return null;
        }
        return gson.fromJson(userJson, User.class);
    }

    // Обновление текущего пользователя
    public void updateCurrentUser(User user) {
        String userJson = gson.toJson(user);
        sharedPreferences.edit().putString(KEY_CURRENT_USER, userJson).apply();
        saveUserToList(user);
    }

    // Проверка авторизации
    public boolean isLoggedIn() {
        return sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    // Выход из аккаунта
    public void logout() {
        sharedPreferences.edit().putBoolean(KEY_IS_LOGGED_IN, false)
                .remove(KEY_CURRENT_USER).apply();
    }

    // Проверка существования пользователя
    public boolean checkUserExists(String email, String password) {
        List<User> users = getAllUsers();
        for (User user : users) {
            if (user.getEmail().equals(email) && user.getPassword().equals(password)) {
                return true;
            }
        }
        return false;
    }

    // Получение пользователя по email и паролю
    public User getUserByCredentials(String email, String password) {
        List<User> users = getAllUsers();
        for (User user : users) {
            if (user.getEmail().equals(email) && user.getPassword().equals(password)) {
                return user;
            }
        }
        return null;
    }
}