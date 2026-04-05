package com.example.borisovegor331;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private PropertyAdapter adapter;
    private List<Property> propertyList = new ArrayList<>();
    private List<Property> fullPropertyList = new ArrayList<>();
    private UserSessionManager sessionManager;
    private User currentUser;
    private FirebaseManager firebaseManager;

    private SearchView searchView;
    private ImageView ivProfile;
    private TextView tvWelcome;
    private ExtendedFloatingActionButton btnAddProperty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        firebaseManager = FirebaseManager.getInstance();
        sessionManager = new UserSessionManager(this);
        currentUser = sessionManager.getCurrentUser();

        // Проверка авторизации
        if (currentUser == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        // Инициализация UI компонентов
        searchView = findViewById(R.id.searchView);
        ivProfile = findViewById(R.id.ivProfile);
        tvWelcome = findViewById(R.id.tvWelcome);
        btnAddProperty = findViewById(R.id.btnAddProperty);
        recyclerView = findViewById(R.id.recyclerView);

        // Установка приветствия
        if (currentUser.getUsername() != null) {
            tvWelcome.setText("Привет, " + currentUser.getUsername() + "!");
        }

        // Переход в профиль
        ivProfile.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, ProfileActivity.class));
        });

        // Кнопка добавления (Extended FAB)
        btnAddProperty.setOnClickListener(v -> {
            startActivityForResult(new Intent(MainActivity.this, AddPropertyActivity.class), 1);
        });

        // Настройка списка
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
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

            @Override
            public void onDeleteClick(Property property) {
                firebaseManager.deleteProperty(property.getId(), new FirebaseManager.FirebaseCallback<Boolean>() {
                    @Override
                    public void onSuccess(Boolean result) {
                        Toast.makeText(MainActivity.this, "Удалено", Toast.LENGTH_SHORT).show();
                        loadProperties();
                    }
                    @Override public void onError(String error) {
                        Toast.makeText(MainActivity.this, "Ошибка: " + error, Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
        recyclerView.setAdapter(adapter);

        // Логика поиска
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filter(query);
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filter(newText);
                return false;
            }
        });

        loadProperties();
    }

    private void filter(String text) {
        List<Property> filteredList = new ArrayList<>();
        for (Property item : fullPropertyList) {
            if (item.getTitle().toLowerCase().contains(text.toLowerCase()) ||
                    item.getAddress().toLowerCase().contains(text.toLowerCase())) {
                filteredList.add(item);
            }
        }
        propertyList.clear();
        propertyList.addAll(filteredList);
        adapter.notifyDataSetChanged();
    }

    private void loadProperties() {
        firebaseManager.getAllProperties(new FirebaseManager.FirebaseCallback<List<Property>>() {
            @Override
            public void onSuccess(List<Property> properties) {
                fullPropertyList.clear();
                fullPropertyList.addAll(properties);

                propertyList.clear();
                propertyList.addAll(properties);
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(MainActivity.this, "Ошибка загрузки данных", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void toggleFavorite(Property property) {
        firebaseManager.isFavorite(property.getId(), new FirebaseManager.FirebaseCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean isFav) {
                if (isFav) {
                    firebaseManager.removeFromFavorites(property.getId(), new FirebaseManager.FirebaseCallback<Boolean>() {
                        @Override
                        public void onSuccess(Boolean result) {
                            adapter.notifyDataSetChanged();
                        }
                        @Override public void onError(String error) {}
                    });
                } else {
                    firebaseManager.addToFavorites(property.getId(), new FirebaseManager.FirebaseCallback<Boolean>() {
                        @Override
                        public void onSuccess(Boolean result) {
                            adapter.notifyDataSetChanged();
                        }
                        @Override public void onError(String error) {}
                    });
                }
            }
            @Override public void onError(String error) {}
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProperties();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == RESULT_OK) {
            loadProperties();
        }
    }
}