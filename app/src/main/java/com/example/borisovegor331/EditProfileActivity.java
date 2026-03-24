package com.example.borisovegor331;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class EditProfileActivity extends AppCompatActivity {

    private EditText etUsername, etPhone, etOldPassword, etNewPassword;
    private Button btnSave;
    private UserSessionManager sessionManager;
    private User currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        sessionManager = new UserSessionManager(this);
        currentUser = sessionManager.getCurrentUser();

        etUsername = findViewById(R.id.etUsername);
        etPhone = findViewById(R.id.etPhone);
        etOldPassword = findViewById(R.id.etOldPassword);
        etNewPassword = findViewById(R.id.etNewPassword);
        btnSave = findViewById(R.id.btnSave);

        etUsername.setText(currentUser.getUsername());
        etPhone.setText(currentUser.getPhone());

        btnSave.setOnClickListener(v -> saveProfile());
    }

    private void saveProfile() {
        String newUsername = etUsername.getText().toString().trim();
        String newPhone = etPhone.getText().toString().trim();
        String oldPassword = etOldPassword.getText().toString().trim();
        String newPassword = etNewPassword.getText().toString().trim();

        if (newUsername.isEmpty()) {
            etUsername.setError("Введите имя");
            return;
        }
        if (newPhone.isEmpty()) {
            etPhone.setError("Введите телефон");
            return;
        }

        currentUser.setUsername(newUsername);
        currentUser.setPhone(newPhone);

        if (!oldPassword.isEmpty() && !newPassword.isEmpty()) {
            if (currentUser.getPassword().equals(oldPassword)) {
                currentUser.setPassword(newPassword);
            } else {
                Toast.makeText(this, "Неверный старый пароль", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        sessionManager.updateCurrentUser(currentUser);
        Toast.makeText(this, "Профиль обновлен", Toast.LENGTH_SHORT).show();
        setResult(RESULT_OK);
        finish();
    }
}