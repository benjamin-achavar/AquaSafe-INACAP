package com.example.aquasafe;

import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class DetalleDispositivoActivity extends AppCompatActivity implements OnMapReadyCallback {

    private TextView tvNombre, tvUbicacion, tvPh, tvTurbidez, tvConductividad;
    private TextView phAnalysisTextView, turbidityAnalysisTextView, conductivityAnalysisTextView, generalWaterQualityTextView;

    private Dispositivo dispositivo;
    private DatabaseReference dispositivoRef;
    private MediaPlayer mediaPlayer;
    private GoogleMap mMap;

    // 🔥 VARIABLE IMPORTANTE:
    // Guarda el último estado potable/no potable para evitar toasts repetidos
    private Boolean lastPotableState = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalle_dispositivo);

        tvNombre = findViewById(R.id.tvNombre);
        tvUbicacion = findViewById(R.id.tvUbicacion);
        tvPh = findViewById(R.id.tvPh);
        tvTurbidez = findViewById(R.id.tvTurbidez);
        tvConductividad = findViewById(R.id.tvConductividad);

        phAnalysisTextView = findViewById(R.id.phAnalysisTextView);
        turbidityAnalysisTextView = findViewById(R.id.turbidityAnalysisTextView);
        conductivityAnalysisTextView = findViewById(R.id.conductivityAnalysisTextView);
        generalWaterQualityTextView = findViewById(R.id.generalWaterQualityTextView);

        Button btnInfo = findViewById(R.id.btnInfo);
        mediaPlayer = MediaPlayer.create(this, R.raw.clickmedir);

        dispositivo = (Dispositivo) getIntent().getSerializableExtra("dispositivo");

        if (dispositivo == null || dispositivo.getId() == null) {
            Toast.makeText(this, "Error al cargar los datos del dispositivo", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "Error: usuario no autenticado", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        dispositivoRef = FirebaseDatabase.getInstance()
                .getReference("dispositivos")
                .child(user.getUid())
                .child(dispositivo.getId());

        // MAPA
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.mapFragment);
        if (mapFragment != null) mapFragment.getMapAsync(this);

        MaterialButton btnVerHistorial = findViewById(R.id.btnVerHistorial);
        btnVerHistorial.setOnClickListener(v -> {
            Intent intent = new Intent(this, HistorialMedicionesActivity.class);
            intent.putExtra(HistorialMedicionesActivity.EXTRA_DISPOSITIVO_ID, dispositivo.getId());
            intent.putExtra(HistorialMedicionesActivity.EXTRA_DISPOSITIVO_NOMBRE, dispositivo.getNombre());
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });

        // ESCUCHAR DATOS
        dispositivoRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Dispositivo data = snapshot.getValue(Dispositivo.class);
                if (data != null) {
                    dispositivo = data;
                    mostrarDatos();
                    actualizarMapa();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(DetalleDispositivoActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        btnInfo.setOnClickListener(v -> mostrarInfoMediciones());
    }

    // ========================= MAPA =============================
    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        actualizarMapa();
    }

    private void actualizarMapa() {
        if (mMap == null || dispositivo == null) return;

        mMap.clear();
        if (dispositivo.getLatitud() != 0 && dispositivo.getLongitud() != 0) {
            LatLng pos = new LatLng(dispositivo.getLatitud(), dispositivo.getLongitud());
            mMap.addMarker(new MarkerOptions().position(pos).title(dispositivo.getNombre()));
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(pos, 15));
        } else {
            LatLng chile = new LatLng(-33.45, -70.66);
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(chile, 5));
        }
    }

    // ======================= MOSTRAR DATOS =======================
    private void mostrarDatos() {
        tvNombre.setText(dispositivo.getNombre());
        tvUbicacion.setText("Ubicación: " + dispositivo.getUbicacion());
        tvPh.setText("pH: " + dispositivo.getPh());
        tvTurbidez.setText("Turbidez: " + dispositivo.getTurbidez() + " NTU");
        tvConductividad.setText("Conductividad: " + dispositivo.getConductividad() + " µS/cm");

        analizarCalidadAgua();
    }

    // ======================= ANÁLISIS ===========================
    private void analizarCalidadAgua() {
        double ph = dispositivo.getPh();
        int turbidez = dispositivo.getTurbidez();
        int conductividad = dispositivo.getConductividad();

        phAnalysisTextView.setText(
                (ph < 6.5) ? "El pH es bajo (agua ácida)." :
                        (ph > 8.5) ? "El pH es alto (agua básica)." :
                                "El pH está en un rango adecuado."
        );

        turbidityAnalysisTextView.setText(
                (turbidez > 5) ? "Alta turbidez, agua no potable." : "Turbidez aceptable."
        );

        conductivityAnalysisTextView.setText(
                (conductividad < 200) ? "Baja conductividad (pocos minerales)." :
                        (conductividad > 1200) ? "Alta conductividad (exceso de sales)." :
                                "Conductividad normal."
        );

        boolean esPotable = ph >= 6.5 && ph <= 8.5 && turbidez <= 5 && conductividad >= 200 && conductividad <= 1200;

        generalWaterQualityTextView.setText(esPotable ? "El agua es potable" : "El agua NO es potable");
        generalWaterQualityTextView.setTextColor(
                getResources().getColor(esPotable ? android.R.color.holo_green_light : android.R.color.holo_red_light)
        );

        // ===================================================
        //        🔥 TOAST INTELIGENTE — SOLO CUANDO CAMBIA
        // ===================================================
        if (lastPotableState == null) {
            lastPotableState = esPotable; // primera vez no mostrar nada
            return;
        }

        if (!esPotable && lastPotableState) {
            Toast.makeText(this, "⚠️ El agua dejó de ser potable", Toast.LENGTH_LONG).show();
        }

        lastPotableState = esPotable;
    }

    // ========================
    private void mostrarInfoMediciones() {
        mediaPlayer.start();
        new AlertDialog.Builder(this)
                .setTitle("Información sobre mediciones")
                .setMessage("• pH: 6.5–8.5 ideal\n\n" +
                        "• Turbidez: < 5 NTU\n\n" +
                        "• Conductividad: 200–1200 µS/cm")
                .setPositiveButton("Entendido", (d, w) -> d.dismiss())
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) mediaPlayer.release();
    }
}
