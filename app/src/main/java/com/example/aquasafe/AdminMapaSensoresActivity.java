package com.example.aquasafe;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.AdapterView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Mapa con todos los sensores + filtro por cliente
public class AdminMapaSensoresActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private Spinner spinnerFiltroCliente;
    private MaterialToolbar toolbar;

    private DatabaseReference usuariosRef;
    private DatabaseReference dispositivosRef;

    // uid -> email
    private Map<String, String> mapaEmailsPorUid = new HashMap<>();

    // lista de todos los sensores
    private List<DispositivoMapa> listaSensores = new ArrayList<>();

    // lista de correos para el spinner
    private List<String> listaOpcionesSpinner = new ArrayList<>();
    // correo seleccionado ("Todos los clientes" o un email)
    private String filtroSeleccionado = "Todos los clientes";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_mapa_sensores);

        toolbar = findViewById(R.id.toolbarMapaAdmin);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Mapa de sensores");
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        spinnerFiltroCliente = findViewById(R.id.spinnerFiltroCliente);

        usuariosRef = FirebaseDatabase.getInstance().getReference("usuarios");
        dispositivosRef = FirebaseDatabase.getInstance().getReference("dispositivos");

        // Configurar mapa
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.mapFragment);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        cargarUsuariosYDispositivos();
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        // Posición inicial (ej: Santiago de Chile)
        LatLng chile = new LatLng(-33.45, -70.65);
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(chile, 5f));

        // cuando el mapa esté listo, si ya cargamos sensores, los dibujamos
        actualizarMarcadores();
    }

    private void cargarUsuariosYDispositivos() {
        // Primero cargamos usuarios para tener uid -> email
        usuariosRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                mapaEmailsPorUid.clear();
                for (DataSnapshot userSnap : snapshot.getChildren()) {
                    String uid = userSnap.getKey();
                    String email = userSnap.child("email").getValue(String.class);
                    if (uid != null && email != null) {
                        mapaEmailsPorUid.put(uid, email);
                    }
                }

                configurarSpinnerClientes();
                cargarSensoresRealtime();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        });
    }

    private void configurarSpinnerClientes() {
        listaOpcionesSpinner.clear();
        listaOpcionesSpinner.add("Todos los clientes");
        listaOpcionesSpinner.addAll(mapaEmailsPorUid.values());

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                listaOpcionesSpinner
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFiltroCliente.setAdapter(adapter);

        spinnerFiltroCliente.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, android.view.View view, int position, long id) {
                filtroSeleccionado = listaOpcionesSpinner.get(position);
                actualizarMarcadores();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });
    }

    // Cargar sensores en tiempo real
    private void cargarSensoresRealtime() {
        dispositivosRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                listaSensores.clear();

                for (DataSnapshot uidSnap : snapshot.getChildren()) {
                    String uid = uidSnap.getKey();
                    String email = mapaEmailsPorUid.get(uid);

                    for (DataSnapshot dispSnap : uidSnap.getChildren()) {
                        String id = dispSnap.getKey();
                        String nombre = dispSnap.child("nombre").getValue(String.class);
                        Double lat = asDouble(dispSnap.child("latitud"));
                        Double lon = asDouble(dispSnap.child("longitud"));

                        if (lat == null || lon == null) {
                            continue; // si no tiene coordenadas, lo saltamos
                        }

                        DispositivoMapa d = new DispositivoMapa();
                        d.id = id;
                        d.uidCliente = uid;
                        d.emailCliente = email;
                        d.nombre = nombre != null ? nombre : "Sensor";
                        d.latitud = lat;
                        d.longitud = lon;

                        listaSensores.add(d);
                    }
                }

                actualizarMarcadores();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        });
    }

    private void actualizarMarcadores() {
        if (mMap == null) return;

        mMap.clear();

        for (DispositivoMapa d : listaSensores) {
            if (d.emailCliente == null) continue;

            if (!"Todos los clientes".equals(filtroSeleccionado)
                    && !d.emailCliente.equalsIgnoreCase(filtroSeleccionado)) {
                continue;
            }

            LatLng pos = new LatLng(d.latitud, d.longitud);
            String title = d.nombre;
            String snippet = d.emailCliente;

            mMap.addMarker(new MarkerOptions()
                    .position(pos)
                    .title(title)
                    .snippet(snippet));
        }
    }

    private Double asDouble(DataSnapshot snap) {
        Object value = snap.getValue();
        if (value == null) return null;
        if (value instanceof Double) return (Double) value;
        if (value instanceof Long) return ((Long) value).doubleValue();
        if (value instanceof Integer) return ((Integer) value).doubleValue();
        if (value instanceof String) {
            try {
                return Double.parseDouble((String) value);
            } catch (Exception ignored) {}
        }
        return null;
    }

    // Clase interna para representar el sensor en el mapa
    private static class DispositivoMapa {
        String id;
        String uidCliente;
        String emailCliente;
        String nombre;
        double latitud;
        double longitud;
    }
}
