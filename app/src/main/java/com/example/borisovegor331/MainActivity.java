package com.example.borisovegor331;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.Toast;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private PropertyAdapter adapter;
    private List<Property> propertyList;
    private UserSessionManager sessionManager;
    private User currentUser;
    private ImageView ivFavorites;
    private RelativeLayout favoritesLayout, profileLayout;
    private DataManager dataManager;

    private final ActivityResultLauncher<Intent> addPropertyLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Property newProperty = (Property) result.getData().getSerializableExtra("new_property");
                    if (newProperty != null) {
                        // Обновляем список (объявление уже добавлено в DataManager в AddPropertyActivity)
                        refreshPropertyList();
                        Toast.makeText(this, "Объявление добавлено в общий каталог", Toast.LENGTH_SHORT).show();
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dataManager = DataManager.getInstance(this);
        sessionManager = new UserSessionManager(this);
        currentUser = sessionManager.getCurrentUser();

        // Настройка Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Настройка кнопок в Toolbar
        favoritesLayout = findViewById(R.id.favoritesLayout);
        profileLayout = findViewById(R.id.profileLayout);
        ivFavorites = findViewById(R.id.ivFavorites);

        updateFavoriteIcon();

        favoritesLayout.setOnClickListener(v -> {
            if (sessionManager.isLoggedIn()) {
                Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
                intent.putExtra("openFavorites", true);
                startActivity(intent);
            } else {
                Toast.makeText(MainActivity.this, "Войдите в аккаунт", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(MainActivity.this, LoginActivity.class));
            }
        });

        profileLayout.setOnClickListener(v -> {
            if (sessionManager.isLoggedIn()) {
                startActivity(new Intent(MainActivity.this, ProfileActivity.class));
            } else {
                Toast.makeText(MainActivity.this, "Войдите в аккаунт", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(MainActivity.this, LoginActivity.class));
            }
        });

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        refreshPropertyList();

        adapter = new PropertyAdapter(propertyList, new PropertyAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Property property) {
                Intent intent = new Intent(MainActivity.this, PropertyDetailActivity.class);
                intent.putExtra("property", property);
                startActivity(intent);
            }

            @Override
            public void onFavoriteClick(Property property) {
                toggleFavorite(property);
            }
        }, true);

        recyclerView.setAdapter(adapter);

        Button btnAddProperty = findViewById(R.id.btnAddProperty);
        btnAddProperty.setOnClickListener(v -> {
            if (sessionManager.isLoggedIn()) {
                Intent intent = new Intent(MainActivity.this, AddPropertyActivity.class);
                addPropertyLauncher.launch(intent);
            } else {
                Toast.makeText(MainActivity.this, "Для добавления объявления необходимо войти в аккаунт", Toast.LENGTH_LONG).show();
                startActivity(new Intent(MainActivity.this, LoginActivity.class));
            }
        });
    }

    private void refreshPropertyList() {
        // Получаем все объявления из общей базы
        propertyList = dataManager.getAllProperties();
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    private void toggleFavorite(Property property) {
        if (!sessionManager.isLoggedIn()) {
            Toast.makeText(this, "Войдите в аккаунт, чтобы добавлять в избранное", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            return;
        }

        currentUser = sessionManager.getCurrentUser();

        // Проверяем, не пытается ли пользователь добавить в избранное свое объявление
        if (property.getOwnerEmail() != null && property.getOwnerEmail().equals(currentUser.getEmail())) {
            Toast.makeText(this, "Вы не можете добавить в избранное свое объявление", Toast.LENGTH_SHORT).show();
            return;
        }

        if (currentUser.isFavorite(property)) {
            currentUser.removeFavorite(property);
            Toast.makeText(this, "Удалено из избранного", Toast.LENGTH_SHORT).show();
        } else {
            currentUser.addFavorite(property);
            Toast.makeText(this, "Добавлено в избранное", Toast.LENGTH_SHORT).show();
        }
        sessionManager.updateCurrentUser(currentUser);
        updateFavoriteIcon();
        adapter.notifyDataSetChanged();
    }

    private void updateFavoriteIcon() {
        if (sessionManager.isLoggedIn()) {
            currentUser = sessionManager.getCurrentUser();
            if (currentUser != null && !currentUser.getFavorites().isEmpty()) {
                ivFavorites.setImageResource(R.drawable.ic_favorite_filled);
            } else {
                ivFavorites.setImageResource(R.drawable.ic_favorite_border);
            }
        } else {
            ivFavorites.setImageResource(R.drawable.ic_favorite_border);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        currentUser = sessionManager.getCurrentUser();
        updateFavoriteIcon();
        refreshPropertyList();
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }
}