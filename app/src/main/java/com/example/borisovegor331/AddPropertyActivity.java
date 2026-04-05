package com.example.borisovegor331;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;
import com.bumptech.glide.Glide;

public class AddPropertyActivity extends AppCompatActivity {

    private EditText etTitle, etAddress, etPrice, etDescription, etImageUrl;
    private Spinner spinnerType;
    private ImageView ivPropertyImage;
    private View placeholderLayout;
    private Button btnSave, btnCancel;

    private FirebaseManager firebaseManager;
    private UserSessionManager sessionManager;
    private User currentUser;

    private String[] types = {"Квартира", "Дом", "Офис"};
    private String[] typeKeys = {"Apartment", "House", "Office"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_property);

        firebaseManager = FirebaseManager.getInstance();
        sessionManager = new UserSessionManager(this);
        currentUser = sessionManager.getCurrentUser();

        // Инициализация полей
        etTitle = findViewById(R.id.etTitle);
        etAddress = findViewById(R.id.etAddress);
        etPrice = findViewById(R.id.etPrice);
        etDescription = findViewById(R.id.etDescription);
        etImageUrl = findViewById(R.id.etImageUrl);
        ivPropertyImage = findViewById(R.id.ivPropertyImage);
        placeholderLayout = findViewById(R.id.placeholderLayout);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);
        spinnerType = findViewById(R.id.spinnerType);

        // Настройка выпадающего списка (Spinner)
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                R.layout.spinner_item, types);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType.setAdapter(adapter);

        // Логика предпросмотра изображения при вводе URL
        etImageUrl.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                String url = etImageUrl.getText().toString().trim();
                if (!url.isEmpty()) {
                    // Скрываем иконку-заглушку и текст
                    placeholderLayout.setVisibility(View.GONE);

                    // Загружаем превью
                    Glide.with(this)
                            .load(url)
                            .centerCrop()
                            .placeholder(R.drawable.ic_apartment)
                            .into(ivPropertyImage);
                } else {
                    placeholderLayout.setVisibility(View.VISIBLE);
                    ivPropertyImage.setImageDrawable(null);
                }
            }
        });

        btnSave.setOnClickListener(v -> saveProperty());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void saveProperty() {
        String title = etTitle.getText().toString().trim();
        String address = etAddress.getText().toString().trim();
        String price = etPrice.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String imageUrl = etImageUrl.getText().toString().trim();

        // Получаем ключ типа ("Apartment", "House" и т.д.)
        int selectedPos = spinnerType.getSelectedItemPosition();
        String type = typeKeys[selectedPos];

        // Валидация
        if (title.isEmpty() || address.isEmpty() || price.isEmpty()) {
            Toast.makeText(this, "Пожалуйста, заполните основные поля", Toast.LENGTH_SHORT).show();
            return;
        }

        if (currentUser == null) {
            Toast.makeText(this, "Ошибка авторизации", Toast.LENGTH_SHORT).show();
            return;
        }

        // Создаем объект Property
        Property newProperty = new Property(title, address, price, description, imageUrl.isEmpty() ? null : imageUrl);
        newProperty.setOwnerEmail(currentUser.getEmail());
        newProperty.setOwnerName(currentUser.getUsername());
        newProperty.setOwnerPhone(currentUser.getPhone()); // Обязательно для функции "Позвонить"
        newProperty.setType(type);

        // Сохранение в Firebase через менеджер
        firebaseManager.addProperty(newProperty, null, new FirebaseManager.FirebaseCallback<Property>() {
            @Override
            public void onSuccess(Property property) {
                Toast.makeText(AddPropertyActivity.this, "Объявление успешно опубликовано!", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(AddPropertyActivity.this, "Ошибка сохранения: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }
}