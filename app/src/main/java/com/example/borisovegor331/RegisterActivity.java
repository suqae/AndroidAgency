package com.example.borisovegor331;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import java.util.List;

public class RegisterActivity extends AppCompatActivity {

    private EditText etUsername, etEmail, etPhone, etPassword, etConfirmPassword;
    private Button btnRegister;
    private TextView tvLogin;
    private UserSessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        sessionManager = new UserSessionManager(this);

        etUsername = findViewById(R.id.etUsername);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnRegister = findViewById(R.id.btnRegister);
        tvLogin = findViewById(R.id.tvLogin);

        btnRegister.setOnClickListener(v -> register());
        tvLogin.setOnClickListener(v -> finish());
    }

    private void register() {
        String username = etUsername.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        if (username.isEmpty()) {
            etUsername.setError("Введите имя");
            return;
        }
        if (email.isEmpty()) {
            etEmail.setError("Введите email");
            return;
        }
        if (phone.isEmpty()) {
            etPhone.setError("Введите телефон");
            return;
        }
        if (password.isEmpty()) {
            etPassword.setError("Введите пароль");
            return;
        }
        if (password.length() < 4) {
            etPassword.setError("Пароль должен быть не менее 4 символов");
            return;
        }
        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Пароли не совпадают");
            return;
        }

        // Проверяем, не существует ли уже пользователь
        List<User> users = sessionManager.getAllUsers();
        for (User user : users) {
            if (user.getEmail().equals(email)) {
                Toast.makeText(this, "Пользователь с таким email уже существует", Toast.LENGTH_SHORT).show();
                return;
            }
        }
        User newUser = new User(email, password, username, phone);
        sessionManager.saveUser(newUser);

        // Проверяем, сохранился ли пользователь
        User savedUser = sessionManager.getUserByCredentials(email, password);
        if (savedUser != null) {
            Toast.makeText(this, "Регистрация успешна!", Toast.LENGTH_LONG).show();
            finish();
        } else {
            Toast.makeText(this, "Ошибка сохранения пользователя", Toast.LENGTH_SHORT).show();
        }

        Toast.makeText(this, "Регистрация успешна! Теперь войдите в аккаунт.", Toast.LENGTH_LONG).show();
        finish();
    }
}