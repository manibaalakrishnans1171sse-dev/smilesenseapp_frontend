package com.simats.ssai;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import androidx.appcompat.app.AppCompatActivity;

public class ForgotPasswordActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        LinearLayout btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        LinearLayout btnReturnToLogin = findViewById(R.id.btnReturnToLogin);
        btnReturnToLogin.setOnClickListener(v -> finish());

        Button btnSendResetLink = findViewById(R.id.btnSendResetLink);
        btnSendResetLink.setOnClickListener(v -> {
            Intent intent = new Intent(ForgotPasswordActivity.this, ResetSuccessActivity.class);
            startActivity(intent);
        });
    }
}