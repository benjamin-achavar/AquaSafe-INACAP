package com.example.aquasafe;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

public class SplashActivity extends AppCompatActivity {

    private ImageView logoImageView;
    private TextView developedText1;
    private TextView developedText2;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        logoImageView = findViewById(R.id.logoImageView);
        developedText1 = findViewById(R.id.developedText1);
        developedText2 = findViewById(R.id.developedText2);

        // Cargar la animación
        Animation fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);
        logoImageView.startAnimation(fadeIn);
        developedText1.startAnimation(fadeIn);
        developedText2.startAnimation(fadeIn);

        // Esperar un momento y luego iniciar la actividad de login
        new android.os.Handler().postDelayed(() -> {
            Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
            startActivity(intent);
            finish(); // Finaliza la SplashActivity
        }, 3000); // Tiempo de espera (2 segundos)
    }
}

