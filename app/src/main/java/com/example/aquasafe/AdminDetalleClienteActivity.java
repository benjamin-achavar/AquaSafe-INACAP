package com.example.aquasafe;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class AdminDetalleClienteActivity extends AppCompatActivity
        implements AdminDispositivosAdapter.OnDispositivoClickListener {

    private MaterialToolbar toolbar;
    private RecyclerView rvDispositivos;
    private AdminDispositivosAdapter adapter;
    private List<Dispositivo> listaDispositivos;

    private DatabaseReference dispositivosRef;
    private DatabaseReference usuariosRef;

    private String uidCliente;
    private String emailCliente;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_detalle_cliente);

        uidCliente = getIntent().getStringExtra("uidCliente");
        emailCliente = getIntent().getStringExtra("emailCliente");

        // Toolbar
        toolbar = findViewById(R.id.toolbarAdminDetalle);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Dispositivos del cliente");
            getSupportActionBar().setSubtitle(emailCliente);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        // Recycler
        rvDispositivos = findViewById(R.id.rvDispositivosCliente);
        rvDispositivos.setLayoutManager(new LinearLayoutManager(this));

        listaDispositivos = new ArrayList<>();
        adapter = new AdminDispositivosAdapter(this, listaDispositivos, this);
        rvDispositivos.setAdapter(adapter);

        dispositivosRef = FirebaseDatabase.getInstance().getReference("dispositivos");
        usuariosRef = FirebaseDatabase.getInstance().getReference("usuarios");

        cargarDispositivosCliente();
    }

    // ========================== MENÚ (ACTIVAR / DESACTIVAR CUENTA) ==========================
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_admin_cliente, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_toggle_estado) {
            if (uidCliente == null) return true;

            DatabaseReference userRef = usuariosRef.child(uidCliente);

            userRef.child("estado").get().addOnSuccessListener(snap -> {
                String estado = snap.getValue(String.class);

                if (estado != null && estado.equalsIgnoreCase("desactivado")) {
                    userRef.child("estado").setValue("activo");
                    Toast.makeText(this, "Cuenta activada", Toast.LENGTH_SHORT).show();
                } else {
                    userRef.child("estado").setValue("desactivado");
                    Toast.makeText(this, "Cuenta desactivada", Toast.LENGTH_SHORT).show();
                }
            }).addOnFailureListener(e ->
                    Toast.makeText(this, "Error al cambiar el estado", Toast.LENGTH_SHORT).show()
            );

            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // ========================== CARGAR DISPOSITIVOS (REALTIME) ==========================
    private void cargarDispositivosCliente() {
        if (uidCliente == null) return;

        dispositivosRef.child(uidCliente)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        listaDispositivos.clear();

                        for (DataSnapshot dispSnap : snapshot.getChildren()) {
                            String id = dispSnap.getKey();
                            String nombre = dispSnap.child("nombre").getValue(String.class);
                            String ubicacion = dispSnap.child("ubicacion").getValue(String.class);

                            // Valores numéricos seguros
                            Double ph = null;
                            Integer turbidez = null;
                            Integer conductividad = null;

                            Number phVal = getNumber(dispSnap.child("ph"));
                            Number turbVal = getNumber(dispSnap.child("turbidez"));
                            Number condVal = getNumber(dispSnap.child("conductividad"));

                            if (phVal != null) ph = phVal.doubleValue();
                            if (turbVal != null) turbidez = turbVal.intValue();
                            if (condVal != null) conductividad = condVal.intValue();

                            Double latitud = null;
                            Double longitud = null;

                            Number latVal = getNumber(dispSnap.child("latitud"));
                            Number lonVal = getNumber(dispSnap.child("longitud"));

                            if (latVal != null) latitud = latVal.doubleValue();
                            if (lonVal != null) longitud = lonVal.doubleValue();

                            Long ultimaLectura = null;
                            Number ultimaVal = getNumber(dispSnap.child("ultimaLectura"));
                            if (ultimaVal != null) {
                                ultimaLectura = ultimaVal.longValue();
                            }

                            // Crear objeto Dispositivo con tu constructor adaptado
                            Dispositivo d = new Dispositivo(
                                    id,
                                    nombre,
                                    ubicacion,
                                    ph,
                                    turbidez,
                                    conductividad,
                                    latitud,
                                    longitud
                            );

                            if (ultimaLectura != null) {
                                d.setUltimaLectura(ultimaLectura);
                            }

                            listaDispositivos.add(d);
                        }

                        adapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) { }
                });
    }

    // Helper para leer Double/Long/Int/String numéricos desde Firebase
    private Number getNumber(DataSnapshot snap) {
        Object value = snap.getValue();
        if (value == null) return null;

        if (value instanceof Long) return (Long) value;
        if (value instanceof Double) return (Double) value;
        if (value instanceof Integer) return (Integer) value;

        if (value instanceof String) {
            try {
                return Double.parseDouble((String) value);
            } catch (NumberFormatException ignored) { }
        }
        return null;
    }

    // ========================== CLICK EN DISPOSITIVO → GRÁFICO ==========================
    @Override
    public void onDispositivoClick(Dispositivo dispositivo) {
        if (uidCliente == null || dispositivo.getId() == null) return;

        Intent intent = new Intent(this, AdminGraficoDispositivoActivity.class);
        intent.putExtra("uidCliente", uidCliente);
        intent.putExtra("idDispositivo", dispositivo.getId());
        intent.putExtra("nombreDispositivo", dispositivo.getNombre());
        startActivity(intent);
    }
}
