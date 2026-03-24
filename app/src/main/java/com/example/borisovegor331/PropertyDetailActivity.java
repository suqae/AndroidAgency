package com.example.borisovegor331;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

public class PropertyDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_property_detail);

        // Получение данных из Intent
        Property property = (Property) getIntent().getSerializableExtra("property");

        // Инициализация Views
        ImageView imageView = findViewById(R.id.detailImage);
        TextView titleView = findViewById(R.id.detailTitle);
        TextView addressView = findViewById(R.id.detailAddress);
        TextView priceView = findViewById(R.id.detailPrice);
        TextView descriptionView = findViewById(R.id.detailDescription);
        Button btnContact = findViewById(R.id.btnContact);
        Button btnBack = findViewById(R.id.btnBack);

        // Установка данных
        if (property != null) {
            imageView.setImageResource(property.getImageResource());
            titleView.setText(property.getTitle());
            addressView.setText(property.getAddress());
            priceView.setText(property.getPrice());
            descriptionView.setText(property.getDescription());
        }

        // Обработчик кнопки "Связаться"
        btnContact.setOnClickListener(v ->
                Toast.makeText(PropertyDetailActivity.this,
                        "Заявка отправлена! Менеджер свяжется с вами",
                        Toast.LENGTH_LONG).show()
        );

        // Обработчик кнопки "Назад"
        btnBack.setOnClickListener(v -> finish());
    }
}