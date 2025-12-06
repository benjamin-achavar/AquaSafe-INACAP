package com.example.aquasafe;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.TextView;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.widget.NestedScrollView;
import androidx.drawerlayout.widget.DrawerLayout;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.*;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.List;

public class DashboardActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private Toolbar toolbar;
    private TextView tvTitulo, tvResumen, tvCantidadDispositivos;

    private PieChart pieChart;
    private BarChart barChart;
    private LineChart lineChart;
    private NestedScrollView scrollView;

    private DatabaseReference dispositivosRef;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        mAuth = FirebaseAuth.getInstance();
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        dispositivosRef = FirebaseDatabase.getInstance().getReference("dispositivos").child(user.getUid());

        // Inicialización de vistas
        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        toolbar = findViewById(R.id.toolbar);
        tvTitulo = findViewById(R.id.tvTitulo);
        tvResumen = findViewById(R.id.tvResumen);
        tvCantidadDispositivos = findViewById(R.id.tvCantidadDispositivos);
        pieChart = findViewById(R.id.pieChartCalidadAgua);
        barChart = findViewById(R.id.barChartPromedios);
        lineChart = findViewById(R.id.chartView);
        scrollView = findViewById(R.id.scrollViewDashboard);

        // Menú lateral
        setSupportActionBar(toolbar);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar, R.string.nav_open, R.string.nav_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_dispositivos) {
                startActivity(new Intent(this, DispositivoActivity.class));
                finish();
            } else if (id == R.id.nav_dashboard) {
                drawerLayout.closeDrawers();
            } else if (id == R.id.nav_cerrar_sesion) {
                FirebaseAuth.getInstance().signOut();
                startActivity(new Intent(this, LoginActivity.class));
                finish();
            }
            return true;
        });

        // Inicializar animaciones
        pieChart.setAlpha(0f);
        barChart.setAlpha(0f);
        lineChart.setAlpha(0f);

        // Cargar datos
        cargarDatosDashboard();

        // Efecto animado al hacer scroll
        scrollView.getViewTreeObserver().addOnScrollChangedListener(() -> {
            float scrollY = scrollView.getScrollY();
            animarSiVisible(pieChart, scrollY);
            animarSiVisible(barChart, scrollY);
            animarSiVisible(lineChart, scrollY);
        });

        // Animación inicial de título y resumen
        animarVista(tvTitulo, 0);
        animarVista(tvResumen, 150);
    }

    private void cargarDatosDashboard() {
        dispositivosRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                int total = 0, buenos = 0, malos = 0;
                double sumaPh = 0, sumaTurbidez = 0, sumaCond = 0;

                for (DataSnapshot dSnap : snapshot.getChildren()) {
                    Dispositivo d = dSnap.getValue(Dispositivo.class);
                    if (d != null) {
                        total++;
                        sumaPh += d.getPh();
                        sumaTurbidez += d.getTurbidez();
                        sumaCond += d.getConductividad();
                        if (esAguaPotable(d)) buenos++; else malos++;
                    }
                }

                tvCantidadDispositivos.setText("Dispositivos monitoreados: " + total);
                if (total > 0) {
                    actualizarGraficos(buenos, malos, sumaPh / total, sumaTurbidez / total, sumaCond / total);
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {}
        });
    }

    private boolean esAguaPotable(Dispositivo d) {
        return d.getPh() >= 6.5 && d.getPh() <= 8.5 &&
                d.getTurbidez() <= 5 &&
                d.getConductividad() >= 200 && d.getConductividad() <= 400;
    }

    private void actualizarGraficos(int buenos, int malos, double ph, double turbidez, double conductividadProm) {
        // PieChart
        List<PieEntry> entries = new ArrayList<>();
        entries.add(new PieEntry(buenos, "Agua Potable"));
        entries.add(new PieEntry(malos, "No Potable"));

        PieDataSet pieDataSet = new PieDataSet(entries, "");
        pieDataSet.setColors(new int[]{android.R.color.holo_blue_light, android.R.color.holo_red_light}, this);
        PieData pieData = new PieData(pieDataSet);
        pieData.setValueTextSize(14f);
        pieChart.setData(pieData);
        pieChart.setCenterText("Calidad del Agua");
        pieChart.setCenterTextSize(16f);
        pieChart.animateY(1000);
        pieChart.invalidate();

        // BarChart
        List<BarEntry> barEntries = new ArrayList<>();
        barEntries.add(new BarEntry(0, (float) ph));
        barEntries.add(new BarEntry(1, (float) turbidez));
        barEntries.add(new BarEntry(2, (float) conductividadProm));

        BarDataSet barDataSet = new BarDataSet(barEntries, "Promedios");
        barDataSet.setColors(new int[]{
                android.R.color.holo_blue_bright,
                android.R.color.holo_orange_light,
                android.R.color.holo_green_light
        }, this);
        BarData barData = new BarData(barDataSet);
        barData.setBarWidth(0.8f);
        barChart.setData(barData);
        barChart.getDescription().setText("");
        barChart.animateY(1000);
        barChart.invalidate();

        // LineChart
        List<Entry> lineEntries = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            lineEntries.add(new Entry(i, (float) (6.5 + Math.random() * 2)));
        }
        LineDataSet lineDataSet = new LineDataSet(lineEntries, "Variación de pH");
        lineDataSet.setColor(getColor(android.R.color.holo_blue_dark));
        lineDataSet.setValueTextSize(10f);
        lineDataSet.setLineWidth(2f);
        lineDataSet.setCircleRadius(3f);
        LineData lineData = new LineData(lineDataSet);
        lineChart.setData(lineData);
        lineChart.getDescription().setText("");
        lineChart.animateX(1000);
        lineChart.invalidate();
    }

    private void animarVista(View view, long delay) {
        view.setAlpha(0f);
        ObjectAnimator fade = ObjectAnimator.ofFloat(view, "alpha", 0f, 1f);
        fade.setDuration(800);
        fade.setStartDelay(delay);
        fade.setInterpolator(new AccelerateDecelerateInterpolator());
        fade.start();
    }

    private void animarSiVisible(View view, float scrollY) {
        int[] location = new int[2];
        view.getLocationOnScreen(location);
        float y = location[1];

        if (y < scrollY + getWindowManager().getDefaultDisplay().getHeight() - 200) {
            if (view.getAlpha() == 0f) {
                view.animate()
                        .alpha(1f)
                        .translationY(0)
                        .setDuration(700)
                        .setInterpolator(new AccelerateDecelerateInterpolator())
                        .start();
            }
        }
    }
}
