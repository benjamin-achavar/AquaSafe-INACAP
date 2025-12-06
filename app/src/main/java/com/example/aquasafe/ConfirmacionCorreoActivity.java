package com.example.aquasafe;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ConfirmacionCorreoActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_confirmacion_correo);

        TextView tvMensaje = findViewById(R.id.tvMensajeConfirmacion);
        Button btnVolverLogin = findViewById(R.id.btnVolverLogin);

        // Recuperar el correo enviado desde LoginActivity
        String email = getIntent().getStringExtra("email");
        tvMensaje.setText("Hemos enviado un correo de recuperación a:\n" + email);

        btnVolverLogin.setOnClickListener(v -> {
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            finish();
        });
    }
}
