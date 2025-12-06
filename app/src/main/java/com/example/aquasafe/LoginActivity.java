package com.example.aquasafe;

import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class LoginActivity extends AppCompatActivity {

    // Correo del administrador
    public static final String ADMIN_EMAIL = "benja105.achavar@gmail.com";

    private TextInputEditText etNombreUsuario, etContrasena;
    private MaterialButton btnIniciarSesion, btnCrearCuenta;
    private FirebaseAuth mAuth;
    private MediaPlayer mediaPlayer;
    private TextView tvOlvidoContrasena;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Inicializar vistas
        etNombreUsuario = findViewById(R.id.etNombreUsuario);
        etContrasena = findViewById(R.id.etContrasena);
        btnIniciarSesion = findViewById(R.id.btnIniciarSesion);
        btnCrearCuenta = findViewById(R.id.btnCrearCuenta);
        tvOlvidoContrasena = findViewById(R.id.tvOlvidoContrasena);

        // Inicializar FirebaseAuth
        mAuth = FirebaseAuth.getInstance();

        // Inicializar MediaPlayer con sonido
        mediaPlayer = MediaPlayer.create(this, R.raw.clicklogin);

        // Botón de iniciar sesión
        btnIniciarSesion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mediaPlayer.start();
                String email = etNombreUsuario.getText().toString().trim();
                String contrasena = etContrasena.getText().toString().trim();

                if (!email.isEmpty() && !contrasena.isEmpty()) {
                    iniciarSesion(email, contrasena);
                } else {
                    Toast.makeText(LoginActivity.this, "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Botón de crear cuenta (registro)
        btnCrearCuenta.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mediaPlayer.start();
                String email = etNombreUsuario.getText().toString().trim();
                String contrasena = etContrasena.getText().toString().trim();

                if (!email.isEmpty() && !contrasena.isEmpty()) {
                    registrarUsuario(email, contrasena);
                } else {
                    Toast.makeText(LoginActivity.this, "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Olvidó contraseña
        tvOlvidoContrasena.setOnClickListener(v -> {
            String email = etNombreUsuario.getText().toString().trim();

            if (email.isEmpty()) {
                Toast.makeText(LoginActivity.this, "Ingresa tu correo electrónico para restablecer la contraseña", Toast.LENGTH_SHORT).show();
                return;
            }

            mAuth.sendPasswordResetEmail(email)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Intent intent = new Intent(LoginActivity.this, ConfirmacionCorreoActivity.class);
                            intent.putExtra("email", email);
                            startActivity(intent);
                            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                        } else {
                            Toast.makeText(LoginActivity.this, "Error al enviar el correo. Verifica que el correo sea válido.", Toast.LENGTH_SHORT).show();
                        }
                    });
        });
    }

    // ======================== INICIO DE SESIÓN ========================
    private void iniciarSesion(String email, String contrasena) {
        mAuth.signInWithEmailAndPassword(email, contrasena)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();

                        if (user != null && user.isEmailVerified()) {

                            String userEmail = user.getEmail();

                            // Si es admin, va directo al panel admin (no chequeamos estado)
                            if (userEmail != null && userEmail.equalsIgnoreCase(ADMIN_EMAIL)) {
                                Toast.makeText(LoginActivity.this, "Inicio de sesión exitoso (ADMIN)", Toast.LENGTH_SHORT).show();
                                Intent intent = new Intent(LoginActivity.this, AdminClientesActivity.class);
                                startActivity(intent);
                                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                                finish();
                                return;
                            }

                            // Si es usuario normal, revisamos si la cuenta está activa o desactivada
                            DatabaseReference userRef = FirebaseDatabase.getInstance()
                                    .getReference("usuarios")
                                    .child(user.getUid());

                            userRef.child("estado").get().addOnCompleteListener(estadoTask -> {
                                if (estadoTask.isSuccessful()) {
                                    String estado = estadoTask.getResult().getValue(String.class);

                                    if (estado != null && estado.equalsIgnoreCase("desactivado")) {
                                        Toast.makeText(LoginActivity.this,
                                                "Tu cuenta ha sido desactivada por el administrador.",
                                                Toast.LENGTH_LONG).show();
                                        FirebaseAuth.getInstance().signOut();
                                    } else {
                                        Toast.makeText(LoginActivity.this, "Inicio de sesión exitoso", Toast.LENGTH_SHORT).show();
                                        Intent intent = new Intent(LoginActivity.this, DispositivoActivity.class);
                                        startActivity(intent);
                                        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                                        finish();
                                    }
                                } else {
                                    // Si no se pudo leer el estado, por seguridad no dejamos entrar
                                    Toast.makeText(LoginActivity.this,
                                            "No se pudo verificar el estado de tu cuenta.",
                                            Toast.LENGTH_LONG).show();
                                    FirebaseAuth.getInstance().signOut();
                                }
                            });

                        } else {
                            Toast.makeText(LoginActivity.this,
                                    "Debes verificar tu correo antes de iniciar sesión.",
                                    Toast.LENGTH_LONG).show();

                            FirebaseAuth.getInstance().signOut();
                        }
                    } else {
                        Toast.makeText(LoginActivity.this,
                                "Usuario o contraseña incorrectos.",
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // ======================== REGISTRO DE USUARIO ========================
    private void registrarUsuario(String email, String contrasena) {
        mAuth.createUserWithEmailAndPassword(email, contrasena)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();

                        if (user != null) {
                            String uid = user.getUid();

                            // Guardar datos básicos del usuario en Realtime Database
                            String fechaAsociacion = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
                                    .format(new Date());

                            DatabaseReference usuariosRef = FirebaseDatabase.getInstance()
                                    .getReference("usuarios");

                            Map<String, Object> userData = new HashMap<>();
                            userData.put("email", email);
                            userData.put("fechaAsociacion", fechaAsociacion);
                            userData.put("estado", "activo"); // NUEVO: por defecto activo

                            usuariosRef.child(uid).setValue(userData);

                            // Enviar correo de verificación
                            user.sendEmailVerification()
                                    .addOnCompleteListener(verificationTask -> {
                                        if (verificationTask.isSuccessful()) {
                                            Toast.makeText(LoginActivity.this,
                                                    "Cuenta creada. Revisa tu correo y verifica tu cuenta antes de iniciar sesión.",
                                                    Toast.LENGTH_LONG).show();

                                            etNombreUsuario.setText("");
                                            etContrasena.setText("");

                                            // Cerrar sesión temporalmente
                                            FirebaseAuth.getInstance().signOut();
                                        } else {
                                            Toast.makeText(LoginActivity.this,
                                                    "Error al enviar correo de verificación.",
                                                    Toast.LENGTH_SHORT).show();
                                        }
                                    });
                        }
                    } else {
                        Toast.makeText(LoginActivity.this,
                                "Error al crear cuenta: " + task.getException().getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // ======================== VALIDAR SESIÓN ACTIVA ========================
    @Override
    protected void onStart() {
        super.onStart();
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            String userEmail = user.getEmail();

            // Si ya está logueado y es admin → directo al panel admin
            if (userEmail != null && userEmail.equalsIgnoreCase(ADMIN_EMAIL)) {
                Intent intent = new Intent(LoginActivity.this, AdminClientesActivity.class);
                startActivity(intent);
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                finish();
            } else {
                // Si es usuario normal, revisamos el estado antes de dejarlo entrar
                DatabaseReference userRef = FirebaseDatabase.getInstance()
                        .getReference("usuarios")
                        .child(user.getUid());

                userRef.child("estado").get().addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        String estado = task.getResult().getValue(String.class);
                        if (estado != null && estado.equalsIgnoreCase("desactivado")) {
                            // Cuenta desactivada → lo sacamos al login
                            FirebaseAuth.getInstance().signOut();
                        } else {
                            Intent intent = new Intent(LoginActivity.this, DispositivoActivity.class);
                            startActivity(intent);
                            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                            finish();
                        }
                    } else {
                        FirebaseAuth.getInstance().signOut();
                    }
                });
            }
        }
    }

    // ======================== LIMPIEZA DE AUDIO ========================
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}
