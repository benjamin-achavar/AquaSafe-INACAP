package com.example.aquasafe;

import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class AgregarDispositivoActivity extends AppCompatActivity {

    private EditText inputNombre, inputUbicacion;
    private MaterialButton buttonAgregar;
    private DatabaseReference dispositivosRef;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agregar_dispositivo);

        inputNombre = findViewById(R.id.inputNombre);
        inputUbicacion = findViewById(R.id.inputUbicacion);
        buttonAgregar = findViewById(R.id.buttonAgregar);

        mAuth = FirebaseAuth.getInstance();
        FirebaseUser user = mAuth.getCurrentUser();

        if (user == null) {
            Toast.makeText(this, "Error: usuario no autenticado", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        dispositivosRef = FirebaseDatabase.getInstance().getReference("dispositivos").child(user.getUid());

        buttonAgregar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                agregarDispositivo();
            }
        });
    }

    private void agregarDispositivo() {
        String nombre = inputNombre.getText().toString().trim();
        String ubicacion = inputUbicacion.getText().toString().trim();

        if (nombre.isEmpty() || ubicacion.isEmpty()) {
            Toast.makeText(this, "Por favor completa todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        // Generar ID único para el nuevo dispositivo
        String id = dispositivosRef.push().getKey();
        if (id == null) {
            Toast.makeText(this, "Error al generar ID del dispositivo", Toast.LENGTH_SHORT).show();
            return;
        }

        Dispositivo nuevoDispositivo = new Dispositivo(nombre, ubicacion);
        nuevoDispositivo.setId(id);

        // Generar valores aleatorios de pH, turbidez y conductividad


        // Convertir dirección en coordenadas usando Geocoder
        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
        try {
            List<Address> addressList = geocoder.getFromLocationName(ubicacion + ", Chile", 1);
            if (addressList != null && !addressList.isEmpty()) {
                Address address = addressList.get(0);
                nuevoDispositivo.setLatitud(address.getLatitude());
                nuevoDispositivo.setLongitud(address.getLongitude());
            } else {
                // Si no se encuentra la dirección, usar Santiago por defecto
                nuevoDispositivo.setLatitud(-33.45);
                nuevoDispositivo.setLongitud(-70.66);
                Toast.makeText(this, "Ubicación no encontrada. Se usó Santiago como referencia.", Toast.LENGTH_SHORT).show();
            }
        } catch (IOException e) {
            e.printStackTrace();
            nuevoDispositivo.setLatitud(-33.45);
            nuevoDispositivo.setLongitud(-70.66);
            Toast.makeText(this, "Error al obtener coordenadas. Se usó Santiago.", Toast.LENGTH_SHORT).show();
        }

        // Guardar el dispositivo completo en Firebase
        dispositivosRef.child(id).setValue(nuevoDispositivo).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Toast.makeText(AgregarDispositivoActivity.this, "Dispositivo agregado correctamente", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(AgregarDispositivoActivity.this, "Error al agregar el dispositivo", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
