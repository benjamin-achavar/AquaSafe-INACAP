package com.example.aquasafe;

import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class DispositivoActivity extends AppCompatActivity {

    private static final int REQUEST_CODE_AGREGAR_DISPOSITIVO = 1;
    private ListView listViewDispositivos;
    private DispositivoAdapter dispositivoAdapter;
    private List<Dispositivo> dispositivos;
    private DatabaseReference dispositivosRef;
    private MediaPlayer mediaPlayer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dispositivo);

        // Inicializar Firebase Database
        dispositivosRef = FirebaseDatabase.getInstance().getReference("dispositivos");

        // Inicializar la lista de dispositivos y el adaptador
        dispositivos = new ArrayList<>();
        listViewDispositivos = findViewById(R.id.listViewDispositivos);
        dispositivoAdapter = new DispositivoAdapter(this, dispositivos);
        listViewDispositivos.setAdapter(dispositivoAdapter);

        mediaPlayer = MediaPlayer.create(this, R.raw.clickdispositivo);

        // Configurar el evento de selección del ListView
        listViewDispositivos.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Dispositivo dispositivoSeleccionado = dispositivos.get(position);
                Intent intent = new Intent(DispositivoActivity.this, DetalleDispositivoActivity.class);
                intent.putExtra("dispositivo", dispositivoSeleccionado);
                mediaPlayer.start();
                startActivity(intent); // Iniciar la actividad de detalles
            }
        });

        // Configurar el botón flotante para agregar un nuevo dispositivo
        FloatingActionButton fabAgregar = findViewById(R.id.fabAgregar);
        fabAgregar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DispositivoActivity.this, AgregarDispositivoActivity.class);
                startActivityForResult(intent, REQUEST_CODE_AGREGAR_DISPOSITIVO); // Iniciar la actividad para agregar dispositivo
            }
        });

        // Cargar dispositivos desde Firebase
        cargarDispositivosDesdeFirebase();
    }

    private void cargarDispositivosDesdeFirebase() {
        dispositivosRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                dispositivos.clear(); // Limpiar la lista antes de agregar nuevos datos
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Dispositivo dispositivo = snapshot.getValue(Dispositivo.class);
                    dispositivos.add(dispositivo);
                }
                dispositivoAdapter.notifyDataSetChanged(); // Actualizar la lista en la interfaz
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(DispositivoActivity.this, "Error al cargar dispositivos", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE_AGREGAR_DISPOSITIVO && resultCode == RESULT_OK) {
            if (data != null) {
                Dispositivo nuevoDispositivo = (Dispositivo) data.getSerializableExtra("nuevoDispositivo");
                guardarDispositivoEnFirebase(nuevoDispositivo); // Guardar el dispositivo en Firebase
            }
        }
    }

    private void guardarDispositivoEnFirebase(Dispositivo dispositivo) {
        // Genera un ID único para el nuevo dispositivo y guárdalo en Firebase
        String dispositivoId = dispositivosRef.push().getKey();
        dispositivo.setId(dispositivoId); // Asignar el ID al objeto dispositivo (si tu clase Dispositivo tiene un campo de ID)
        dispositivosRef.child(dispositivoId).setValue(dispositivo)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(DispositivoActivity.this, "Dispositivo guardado", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(DispositivoActivity.this, "Error al guardar dispositivo", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}









