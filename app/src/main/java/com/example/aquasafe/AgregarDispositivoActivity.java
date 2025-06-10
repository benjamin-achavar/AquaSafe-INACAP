package com.example.aquasafe;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;

public class AgregarDispositivoActivity extends AppCompatActivity {

    private EditText inputNombre, inputUbicacion;
    private Button buttonAgregar;
    private DispositivoController dispositivoController; // Agregar controlador

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agregar_dispositivo);

        inputNombre = findViewById(R.id.inputNombre);
        inputUbicacion = findViewById(R.id.inputUbicacion);
        buttonAgregar = findViewById(R.id.buttonAgregar);

        // Obtener controlador desde el intent
        dispositivoController = (DispositivoController) getIntent().getSerializableExtra("dispositivoController");

        buttonAgregar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                agregarDispositivo(); // Método para agregar el dispositivo
            }
        });
    }

    private void agregarDispositivo() {
        String nombre = inputNombre.getText().toString().trim();
        String ubicacion = inputUbicacion.getText().toString().trim();

        if (!nombre.isEmpty() && !ubicacion.isEmpty()) {
            Dispositivo nuevoDispositivo = new Dispositivo(nombre, ubicacion);

            // Crear un Intent para pasar el nuevo dispositivo a DispositivoActivity
            Intent intent = new Intent();
            intent.putExtra("nuevoDispositivo", nuevoDispositivo);
            setResult(RESULT_OK, intent); // Configurar el resultado para DispositivoActivity
            finish(); // Cerrar esta actividad y volver a DispositivoActivity
        }
    }
}

