package com.example.borisovegor331;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class DataManager {
    private static DataManager instance;
    private List<Property> allProperties;
    private SharedPreferences sharedPreferences;
    private Gson gson;
    private static final String PREF_NAME = "AppData";
    private static final String KEY_ALL_PROPERTIES = "allProperties";

    private DataManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new GsonBuilder().setLenient().create();
        loadProperties();
    }

    public static synchronized DataManager getInstance(Context context) {
        if (instance == null) {
            instance = new DataManager(context.getApplicationContext());
        }
        return instance;
    }

    private void loadProperties() {
        String propertiesJson = sharedPreferences.getString(KEY_ALL_PROPERTIES, "");
        if (propertiesJson.isEmpty()) {
            allProperties = new ArrayList<>();
        } else {
            Type type = new TypeToken<List<Property>>(){}.getType();
            allProperties = gson.fromJson(propertiesJson, type);
            if (allProperties == null) {
                allProperties = new ArrayList<>();
            }
        }
    }

    private void saveProperties() {
        String propertiesJson = gson.toJson(allProperties);
        sharedPreferences.edit().putString(KEY_ALL_PROPERTIES, propertiesJson).apply();
    }

    public List<Property> getAllProperties() {
        return new ArrayList<>(allProperties);
    }

    public void addProperty(Property property) {
        // Генерируем уникальный ID для объявления
        if (property.getId() == null || property.getId().isEmpty()) {
            property.setId(UUID.randomUUID().toString());
        }
        allProperties.add(property);
        saveProperties();
    }

    public void removeProperty(Property property) {
        // Удаляем по ID
        for (int i = 0; i < allProperties.size(); i++) {
            if (allProperties.get(i).getId() != null && allProperties.get(i).getId().equals(property.getId())) {
                allProperties.remove(i);
                break;
            }
        }
        saveProperties();
    }

    public List<Property> getPropertiesByUser(String userEmail) {
        List<Property> userProperties = new ArrayList<>();
        for (Property property : allProperties) {
            if (property.getOwnerEmail() != null && property.getOwnerEmail().equals(userEmail)) {
                userProperties.add(property);
            }
        }
        return userProperties;
    }
}