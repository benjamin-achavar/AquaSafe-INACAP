package com.example.aquasafe;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.text.Editable;
import android.text.TextWatcher;

import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AdminClientesActivity extends AppCompatActivity implements AdminClientesAdapter.OnClienteClickListener {

    private RecyclerView rvClientes;
    private AdminClientesAdapter adapter;
    private List<Cliente> listaClientesOriginal;
    private List<Cliente> listaClientesFiltrada;
    private MaterialToolbar toolbar;

    private DatabaseReference usuariosRef;
    private DatabaseReference dispositivosRef;

    // Resumen
    private TextView tvResumenClientes, tvResumenDispositivos, tvResumenFacturacion, tvResumenMorosos;

    // Filtros
    private TextInputEditText etBuscarCliente;
    private SwitchMaterial swSoloConDispositivos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_clientes);

        // Toolbar
        toolbar = findViewById(R.id.toolbarAdmin);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Panel Administrador");
        }

        // Resumen
        tvResumenClientes = findViewById(R.id.tvResumenClientes);
        tvResumenDispositivos = findViewById(R.id.tvResumenDispositivos);
        tvResumenFacturacion = findViewById(R.id.tvResumenFacturacion);
        tvResumenMorosos = findViewById(R.id.tvResumenMorosos);

        // Filtros
        etBuscarCliente = findViewById(R.id.etBuscarCliente);
        swSoloConDispositivos = findViewById(R.id.swSoloConDispositivos);

        // Recycler
        rvClientes = findViewById(R.id.rvClientes);
        rvClientes.setLayoutManager(new LinearLayoutManager(this));

        listaClientesOriginal = new ArrayList<>();
        listaClientesFiltrada = new ArrayList<>();
        adapter = new AdminClientesAdapter(this, listaClientesFiltrada, this);
        rvClientes.setAdapter(adapter);

        usuariosRef = FirebaseDatabase.getInstance().getReference("usuarios");
        dispositivosRef = FirebaseDatabase.getInstance().getReference("dispositivos");

        configurarFiltros();
        cargarClientesDesdeFirebase();
    }

    // ========================== FILTROS ==========================
    private void configurarFiltros() {
        etBuscarCliente.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                aplicarFiltros();
            }
            @Override public void afterTextChanged(Editable s) { }
        });

        swSoloConDispositivos.setOnCheckedChangeListener((buttonView, isChecked) -> aplicarFiltros());
    }

    // ========================== MENÚ DE OPCIONES ==========================
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_admin, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        // Logout
        if (item.getItemId() == R.id.action_logout) {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(AdminClientesActivity.this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
            return true;

            // Mapa de sensores
        } else if (item.getItemId() == R.id.action_mapa) {
            startActivity(new Intent(this, AdminMapaSensoresActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // ========================== CLICK EN CLIENTE ==========================
    @Override
    public void onClienteClick(Cliente cliente) {
        Intent intent = new Intent(AdminClientesActivity.this, AdminDetalleClienteActivity.class);
        intent.putExtra("uidCliente", cliente.getUid());
        intent.putExtra("emailCliente", cliente.getEmail());
        startActivity(intent);
    }

    // ========================== CARGAR USUARIOS (REALTIME) ==========================
    private void cargarClientesDesdeFirebase() {
        usuariosRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                listaClientesOriginal.clear();

                for (DataSnapshot usuarioSnap : snapshot.getChildren()) {
                    String uid = usuarioSnap.getKey();
                    String email = usuarioSnap.child("email").getValue(String.class);
                    String fechaAsociacion = usuarioSnap.child("fechaAsociacion").getValue(String.class);

                    if (uid == null || email == null) continue;

                    // No mostrar al admin como cliente
                    if (email.equalsIgnoreCase(LoginActivity.ADMIN_EMAIL)) continue;

                    Cliente cliente = new Cliente(
                            uid,
                            email,
                            fechaAsociacion != null ? fechaAsociacion : "-"
                    );

                    // Por ahora todos pendientes (si después manejas pagos, aquí se usa)
                    cliente.setPagado(false);

                    listaClientesOriginal.add(cliente);

                    // Dispositivos en tiempo real
                    contarDispositivosCliente(cliente);
                }

                aplicarFiltros();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        });
    }

    // ========================== CONTAR DISPOSITIVOS (REALTIME) ==========================
    private void contarDispositivosCliente(Cliente cliente) {
        String uid = cliente.getUid();

        dispositivosRef.child(uid)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        int count = (int) snapshot.getChildrenCount();
                        cliente.setCantidadDispositivos(count);

                        // Facturación estimada (ej: 5000 CLP por dispositivo)
                        int facturacion = count * 5000;
                        cliente.setFacturacionMensual(facturacion);

                        aplicarFiltros();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) { }
                });
    }

    // ========================== APLICAR FILTROS ==========================
    private void aplicarFiltros() {
        String query = etBuscarCliente.getText() != null
                ? etBuscarCliente.getText().toString().trim().toLowerCase()
                : "";
        boolean soloConDispositivos = swSoloConDispositivos.isChecked();

        listaClientesFiltrada.clear();

        for (Cliente c : listaClientesOriginal) {
            boolean coincideBusqueda = query.isEmpty()
                    || c.getEmail().toLowerCase().contains(query);

            boolean coincideDispositivos = !soloConDispositivos
                    || c.getCantidadDispositivos() > 0;

            if (coincideBusqueda && coincideDispositivos) {
                listaClientesFiltrada.add(c);
            }
        }

        adapter.notifyDataSetChanged();
        actualizarResumen();
    }

    // ========================== RESUMEN GENERAL ==========================
    private void actualizarResumen() {
        int totalClientes = listaClientesFiltrada.size();
        int totalDispositivos = 0;
        int totalMorosos = 0;
        int totalFacturacion = 0;

        for (Cliente c : listaClientesFiltrada) {
            totalDispositivos += c.getCantidadDispositivos();
            totalFacturacion += c.getFacturacionMensual();
            if (!c.isPagado()) {
                totalMorosos++;
            }
        }

        NumberFormat clpFormat = NumberFormat.getCurrencyInstance(new Locale("es", "CL"));

        tvResumenClientes.setText("Clientes (filtrados): " + totalClientes);
        tvResumenDispositivos.setText("Dispositivos totales: " + totalDispositivos);
        tvResumenFacturacion.setText("Facturación total estimada: " + clpFormat.format(totalFacturacion));
        tvResumenMorosos.setText("Clientes morosos: " + totalMorosos);
    }
}
