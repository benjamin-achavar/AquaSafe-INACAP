package com.example.aquasafe;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class AdminGraficoDispositivoActivity extends AppCompatActivity {

    private MaterialToolbar toolbar;
    private LineChart chartLecturas;

    private String uidCliente;
    private String idDispositivo;
    private String nombreDispositivo;

    private DatabaseReference historialRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_grafico_dispositivo);

        uidCliente = getIntent().getStringExtra("uidCliente");
        idDispositivo = getIntent().getStringExtra("idDispositivo");
        nombreDispositivo = getIntent().getStringExtra("nombreDispositivo");

        toolbar = findViewById(R.id.toolbarGrafico);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Historial sensor");
            getSupportActionBar().setSubtitle(nombreDispositivo);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        chartLecturas = findViewById(R.id.chartLecturas);

        historialRef = FirebaseDatabase.getInstance()
                .getReference("dispositivos")
                .child(uidCliente)
                .child(idDispositivo)
                .child("historial");

        configurarChart();
        cargarHistorial();
    }

    private void configurarChart() {
        chartLecturas.getDescription().setEnabled(false);
        chartLecturas.setPinchZoom(true);
        chartLecturas.setDoubleTapToZoomEnabled(true);

        XAxis xAxis = chartLecturas.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);

        Legend legend = chartLecturas.getLegend();
        legend.setEnabled(true);
    }

    private void cargarHistorial() {
        historialRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Entry> entriesPh = new ArrayList<>();
                List<Entry> entriesTurbidez = new ArrayList<>();
                List<Entry> entriesConductividad = new ArrayList<>();

                int index = 0;

                for (DataSnapshot histSnap : snapshot.getChildren()) {
                    // Asumimos estructura: historial/{timestamp}/{ph,turbidez,conductividad}
                    Double ph = asDouble(histSnap.child("ph"));
                    Double turb = asDouble(histSnap.child("turbidez"));
                    Double cond = asDouble(histSnap.child("conductividad"));

                    if (ph != null) {
                        entriesPh.add(new Entry(index, ph.floatValue()));
                    }
                    if (turb != null) {
                        entriesTurbidez.add(new Entry(index, turb.floatValue()));
                    }
                    if (cond != null) {
                        entriesConductividad.add(new Entry(index, cond.floatValue()));
                    }
                    index++;
                }

                LineDataSet setPh = new LineDataSet(entriesPh, "pH");
                LineDataSet setTurb = new LineDataSet(entriesTurbidez, "Turbidez");
                LineDataSet setCond = new LineDataSet(entriesConductividad, "Conductividad");

                // Opcional: estilos básicos
                setPh.setLineWidth(2f);
                setTurb.setLineWidth(2f);
                setCond.setLineWidth(2f);

                LineData data = new LineData();
                data.addDataSet(setPh);
                data.addDataSet(setTurb);
                data.addDataSet(setCond);

                chartLecturas.setData(data);
                chartLecturas.invalidate(); // refrescar
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        });
    }

    private Double asDouble(DataSnapshot snap) {
        Object value = snap.getValue();
        if (value == null) return null;
        if (value instanceof Double) return (Double) value;
        if (value instanceof Long) return ((Long) value).doubleValue();
        if (value instanceof Integer) return ((Integer) value).doubleValue();
        if (value instanceof String) {
            try { return Double.parseDouble((String) value); } catch (Exception ignored) {}
        }
        return null;
    }
}
