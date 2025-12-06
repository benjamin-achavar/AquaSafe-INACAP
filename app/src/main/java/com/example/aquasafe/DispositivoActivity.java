package com.example.aquasafe;

import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.NotificationCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class DispositivoActivity extends AppCompatActivity {

    private ListView listViewDispositivos;
    private FloatingActionButton fabAgregar;
    private ArrayList<Dispositivo> listaDispositivos;
    private DatabaseReference dispositivosRef;
    private FirebaseAuth mAuth;

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private Toolbar toolbar;

    private static final int REQUEST_AGREGAR = 1001;

    // 🔹 Mapa para recordar si ya estaba en estado "no potable"
    // key = id del dispositivo, value = true si actualmente está no potable
    private final Map<String, Boolean> ultimoEstadoNoPotable = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Permisos de notificaciones (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 1);
            }
        }

        NotificacionHelper.crearCanalNotificaciones(this);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dispositivo);

        // Firebase
        mAuth = FirebaseAuth.getInstance();
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            startActivity(new Intent(this, LoginActivity.class));
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            finish();
            return;
        }

        String uid = user.getUid();
        dispositivosRef = FirebaseDatabase.getInstance().getReference("dispositivos").child(uid);

        // Referencias UI
        listViewDispositivos = findViewById(R.id.listViewDispositivos);
        fabAgregar = findViewById(R.id.fabAgregar);
        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        toolbar = findViewById(R.id.toolbar);

        // Toolbar y menú lateral
        setSupportActionBar(toolbar);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.nav_open, R.string.nav_close
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Lista de dispositivos
        listaDispositivos = new ArrayList<>();
        cargarDispositivos();

        // Escuchar cambios de mediciones (para historial)
        escucharCambiosDeMediciones(uid);

        // Botón agregar
        fabAgregar.setOnClickListener(v -> {
            Intent intent = new Intent(this, AgregarDispositivoActivity.class);
            startActivityForResult(intent, REQUEST_AGREGAR);
        });

        // Navegación menú lateral
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_dashboard) {
                startActivity(new Intent(DispositivoActivity.this, DashboardActivity.class));
                finish();

            } else if (id == R.id.nav_dispositivos) {
                drawerLayout.closeDrawers();

            } else if (id == R.id.nav_reportes) {
                Intent intent = new Intent(DispositivoActivity.this, HistorialMedicionesActivity.class);
                startActivity(intent);

            } else if (id == R.id.nav_cerrar_sesion) {
                FirebaseAuth.getInstance().signOut();
                Toast.makeText(DispositivoActivity.this, "Sesión cerrada", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(DispositivoActivity.this, LoginActivity.class));
                finish();
            }

            drawerLayout.closeDrawers();
            return true;
        });
    }

    // ============================================================
    // Cargar dispositivos del usuario
    // ============================================================
    private void cargarDispositivos() {
        dispositivosRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                listaDispositivos.clear();

                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    Dispositivo dispositivo = dataSnapshot.getValue(Dispositivo.class);
                    if (dispositivo != null) {

                        // Asegurar que el id esté seteado con la key de Firebase
                        if (dispositivo.getId() == null || dispositivo.getId().isEmpty()) {
                            dispositivo.setId(dataSnapshot.getKey());
                        }

                        listaDispositivos.add(dispositivo);

                        // ----------- LÓGICA NUEVA DE NOTIFICACIÓN ÚNICA -----------
                        boolean ahoraNoPotable = !esAguaPotable(dispositivo);

                        Boolean antesNoPotable = ultimoEstadoNoPotable.get(dispositivo.getId());
                        if (antesNoPotable == null) {
                            antesNoPotable = false; // por defecto asumimos que antes estaba bien
                        }

                        // Solo notificamos cuando pasa de "potable" -> "no potable"
                        if (ahoraNoPotable && !antesNoPotable) {
                            mostrarNotificacion(dispositivo);
                        }

                        // Guardar estado actual
                        ultimoEstadoNoPotable.put(dispositivo.getId(), ahoraNoPotable);
                        // ----------------------------------------------------------
                    }
                }

                DispositivoAdapter adapter = new DispositivoAdapter(DispositivoActivity.this, listaDispositivos);
                listViewDispositivos.setAdapter(adapter);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(DispositivoActivity.this, "Error al cargar dispositivos", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ============================================================
    // Escuchar cambios en las mediciones (para historial automático)
    // ============================================================
    private void escucharCambiosDeMediciones(String uid) {
        DatabaseReference dispositivosUsuarioRef = FirebaseDatabase.getInstance()
                .getReference("dispositivos")
                .child(uid);

        dispositivosUsuarioRef.addChildEventListener(new ChildEventListener() {
            @Override
            public void onChildAdded(@NonNull DataSnapshot snapshot, String previousChildName) {
                Dispositivo dispositivo = snapshot.getValue(Dispositivo.class);
                if (dispositivo != null) actualizarHistorial(snapshot.getRef(), dispositivo);
            }

            @Override
            public void onChildChanged(@NonNull DataSnapshot snapshot, String previousChildName) {
                Dispositivo dispositivo = snapshot.getValue(Dispositivo.class);
                if (dispositivo != null) actualizarHistorial(snapshot.getRef(), dispositivo);
            }

            @Override
            public void onChildRemoved(@NonNull DataSnapshot snapshot) {
                // Si quieres, aquí podrías limpiar el map:
                Dispositivo d = snapshot.getValue(Dispositivo.class);
                if (d != null && d.getId() != null) {
                    ultimoEstadoNoPotable.remove(d.getId());
                }
            }

            @Override public void onChildMoved(@NonNull DataSnapshot snapshot, String previousChildName) { }
            @Override public void onCancelled(@NonNull DatabaseError error) { }
        });
    }

    // ============================================================
    // Guardar nueva medición en historial
    // ============================================================
    private void actualizarHistorial(DatabaseReference dispositivoRef, Dispositivo dispositivo) {
        if (dispositivo == null) return;

        DatabaseReference historialRef = dispositivoRef.child("historial");

        // Evitar duplicados: comparar con última medición
        historialRef.limitToLast(1).get().addOnSuccessListener(snapshot -> {
            boolean agregar = true;

            for (DataSnapshot ds : snapshot.getChildren()) {
                Medicion ultima = ds.getValue(Medicion.class);
                if (ultima != null &&
                        ultima.getPh() == dispositivo.getPh() &&
                        ultima.getTurbidez() == dispositivo.getTurbidez() &&
                        ultima.getConductividad() == dispositivo.getConductividad()) {
                    agregar = false; // Los valores son idénticos, no registrar duplicado
                }
            }

            if (agregar) {
                Medicion nuevaMedicion = new Medicion(
                        dispositivo.getPh(),
                        dispositivo.getTurbidez(),
                        dispositivo.getConductividad(),
                        System.currentTimeMillis()
                );
                historialRef.push().setValue(nuevaMedicion);
            }
        });
    }

    // ============================================================
    // Verificación y notificaciones
    // ============================================================
    // ⚠️ Aquí sigues usando tu lógica actual. Más adelante podemos
    // ajustarla a “verde / amarillo / rojo” si quieres que la
    // notificación solo salte en el caso rojo.
    private boolean esAguaPotable(Dispositivo d) {
        return d.getPh() >= 6.5 && d.getPh() <= 8.5 &&
                d.getTurbidez() <= 5 &&
                d.getConductividad() >= 200 && d.getConductividad() <= 1200;
    }

    private void mostrarNotificacion(Dispositivo dispositivo) {
        NotificacionHelper.crearCanalNotificaciones(this);

        Intent intent = new Intent(this, DetalleDispositivoActivity.class);
        intent.putExtra("dispositivo", dispositivo);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                this,
                dispositivo.getId().hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        String mensaje = "El agua del sensor \"" + dispositivo.getNombre() + "\" no es potable.\n"
                + "Revísala en el panel.";

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(this, NotificacionHelper.CHANNEL_ID)
                        .setSmallIcon(R.drawable.ic_alert)
                        .setContentTitle("⚠️ Alerta de Calidad del Agua")
                        .setContentText(mensaje)
                        .setStyle(new NotificationCompat.BigTextStyle().bigText(mensaje))
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setAutoCancel(true)
                        .setContentIntent(pendingIntent);

        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        manager.notify((int) System.currentTimeMillis(), builder.build());
    }

    // ============================================================
    // Recarga lista al volver de "Agregar"
    // ============================================================
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_AGREGAR && resultCode == RESULT_OK) {
            cargarDispositivos();
        }
    }
}
