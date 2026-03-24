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
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private PropertyAdapter adapter;
    private List<Property> propertyList;
    private UserSessionManager sessionManager;
    private User currentUser;

    private final ActivityResultLauncher<Intent> addPropertyLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Property newProperty = (Property) result.getData().getSerializableExtra("new_property");
                    if (newProperty != null) {
                        propertyList.add(newProperty);
                        adapter.notifyItemInserted(propertyList.size() - 1);
                        recyclerView.smoothScrollToPosition(propertyList.size() - 1);

                        if (currentUser != null) {
                            currentUser.addProperty(newProperty);
                            sessionManager.updateCurrentUser(currentUser);
                            Toast.makeText(this, "Объявление добавлено в ваш профиль", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sessionManager = new UserSessionManager(this);
        currentUser = sessionManager.getCurrentUser();

        // Настройка Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Настройка кнопок в Toolbar
        ImageView ivFavorites = findViewById(R.id.ivFavorites);
        ImageView ivProfile = findViewById(R.id.ivProfile);

        ivFavorites.setOnClickListener(v -> {
            if (sessionManager.isLoggedIn()) {
                Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
                intent.putExtra("openFavorites", true);
                startActivity(intent);
            } else {
                Toast.makeText(this, "Войдите в аккаунт", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, LoginActivity.class));
            }
        });

        ivProfile.setOnClickListener(v -> {
            if (sessionManager.isLoggedIn()) {
                startActivity(new Intent(MainActivity.this, ProfileActivity.class));
            } else {
                Toast.makeText(this, "Войдите в аккаунт", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, LoginActivity.class));
            }
        });

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        propertyList = new ArrayList<>();

        if (currentUser != null && !currentUser.getMyProperties().isEmpty()) {
            propertyList.addAll(currentUser.getMyProperties());
        } else {
            propertyList.add(new Property("Квартира в центре", "Москва, ул. Тверская, 15", "12 000 000 ₽", "3 комнаты, 75 м², евроремонт, мебель", R.drawable.ic_apartment));
            propertyList.add(new Property("Дом у озера", "Московская обл., Истра", "25 000 000 ₽", "5 комнат, 200 м², участок 10 соток, гараж", R.drawable.ic_house));
            propertyList.add(new Property("Студия в новостройке", "Москва, Ходынский бульвар, 5", "8 500 000 ₽", "студия, 32 м², отделка, 1 этаж", R.drawable.ic_apartment));
            propertyList.add(new Property("Таунхаус", "Красногорск, Павшинская пойма", "15 500 000 ₽", "4 комнаты, 120 м², терраса", R.drawable.ic_house));
            propertyList.add(new Property("Офисное помещение", "Москва, ММДЦ 'Москва-Сити'", "45 000 000 ₽", "150 м², открытая планировка, ремонт", R.drawable.ic_office));
        }

        adapter = new PropertyAdapter(propertyList, new PropertyAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Property property) {
                Intent intent = new Intent(MainActivity.this, PropertyDetailActivity.class);
                intent.putExtra("property", property);
                startActivity(intent);
            }
        });

        recyclerView.setAdapter(adapter);

        Button btnAddProperty = findViewById(R.id.btnAddProperty);
        btnAddProperty.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (sessionManager.isLoggedIn()) {
                    Intent intent = new Intent(MainActivity.this, AddPropertyActivity.class);
                    addPropertyLauncher.launch(intent);
                } else {
                    Toast.makeText(MainActivity.this, "Для добавления объявления необходимо войти в аккаунт", Toast.LENGTH_LONG).show();
                    startActivity(new Intent(MainActivity.this, LoginActivity.class));
                }
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        currentUser = sessionManager.getCurrentUser();
        if (currentUser != null && !currentUser.getMyProperties().isEmpty()) {
            propertyList.clear();
            propertyList.addAll(currentUser.getMyProperties());
            adapter.notifyDataSetChanged();
        }
    }
}