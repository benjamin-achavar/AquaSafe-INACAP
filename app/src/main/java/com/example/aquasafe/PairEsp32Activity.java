package com.example.aquasafe;

import android.os.Bundle;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import android.net.nsd.NsdManager;
import android.net.nsd.NsdServiceInfo;

import com.google.firebase.auth.FirebaseAuth;

import org.json.JSONObject;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

public class PairEsp32Activity extends AppCompatActivity {

    private static final String SERVICE_TYPE = "_aquasafe._tcp."; // mDNS
    private NsdManager nsdManager;
    private NsdManager.DiscoveryListener discoveryListener;

    private ListView listView;
    private Button btnReintentar;
    private ArrayAdapter<String> adapter;
    private ArrayList<NsdServiceInfo> servicios = new ArrayList<>();
    private ArrayList<String> nombres = new ArrayList<>();

    private String uid, deviceId, deviceName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pair_esp32);

        uid = getIntent().getStringExtra("uid");
        deviceId = getIntent().getStringExtra("deviceId");
        deviceName = getIntent().getStringExtra("deviceName");

        listView = findViewById(R.id.listViewEsp32);
        btnReintentar = findViewById(R.id.btnReintentar);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, nombres);
        listView.setAdapter(adapter);

        nsdManager = (NsdManager) getSystemService(NSD_SERVICE);

        btnReintentar.setOnClickListener(v -> {
            stopDiscovery();
            nombres.clear(); servicios.clear(); adapter.notifyDataSetChanged();
            startDiscovery();
        });

        listView.setOnItemClickListener((parent, view, position, id) -> {
            NsdServiceInfo svc = servicios.get(position);
            // Resuelve IP/puerto y luego llama a /pair
            nsdManager.resolveService(svc, new NsdManager.ResolveListener() {
                @Override public void onResolveFailed(NsdServiceInfo serviceInfo, int errorCode) {
                    runOnUiThread(() -> Toast.makeText(PairEsp32Activity.this, "No se pudo resolver el dispositivo", Toast.LENGTH_SHORT).show());
                }

                @Override public void onServiceResolved(NsdServiceInfo serviceInfo) {
                    String host = serviceInfo.getHost().getHostAddress();
                    int port = serviceInfo.getPort();
                    // Envía pair
                    new Thread(() -> doPair(host, port)).start();
                }
            });
        });

        startDiscovery();
    }

    private void startDiscovery() {
        discoveryListener = new NsdManager.DiscoveryListener() {
            @Override public void onDiscoveryStarted(String serviceType) {
                runOnUiThread(() -> Toast.makeText(PairEsp32Activity.this, "Buscando ESP32...", Toast.LENGTH_SHORT).show());
            }
            @Override public void onServiceFound(NsdServiceInfo serviceInfo) {
                if (!serviceInfo.getServiceType().equals(SERVICE_TYPE)) return;
                servicios.add(serviceInfo);
                nombres.add(serviceInfo.getServiceName());
                runOnUiThread(() -> adapter.notifyDataSetChanged());
            }
            @Override public void onServiceLost(NsdServiceInfo serviceInfo) { /* noop */ }
            @Override public void onDiscoveryStopped(String serviceType) { }
            @Override public void onStartDiscoveryFailed(String serviceType, int errorCode) { }
            @Override public void onStopDiscoveryFailed(String serviceType, int errorCode) { }
        };
        nsdManager.discoverServices(SERVICE_TYPE, NsdManager.PROTOCOL_DNS_SD, discoveryListener);
    }

    private void stopDiscovery() {
        if (nsdManager != null && discoveryListener != null) {
            try { nsdManager.stopServiceDiscovery(discoveryListener); } catch (Exception ignored) {}
        }
    }

    @Override
    protected void onDestroy() {
        stopDiscovery();
        super.onDestroy();
    }

    private void doPair(String host, int port) {
        try {
            // Datos que el ESP32 guardará para escribir en tu RTDB
            JSONObject body = new JSONObject();
            body.put("uid", uid);
            body.put("deviceId", deviceId);
            body.put("rtdbHost", "aquasafe-dafde-default-rtdb.firebaseio.com"); // <- tu host
            body.put("legacyToken", "yeWo9LxUAkwRee3sCUfgual8AoR2cCAYVsMHFgMV");
            body.put("deviceName", deviceName);

            URL url = new URL("http://" + host + ":" + port + "/pair");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(4000);
            conn.setReadTimeout(4000);
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json");

            try (OutputStream os = conn.getOutputStream()) {
                os.write(body.toString().getBytes());
            }
            int code = conn.getResponseCode();
            runOnUiThread(() -> {
                if (code == 200) {
                    Toast.makeText(this, "Emparejado con éxito", Toast.LENGTH_LONG).show();
                    finish();
                } else {
                    Toast.makeText(this, "Error al emparejar (" + code + ")", Toast.LENGTH_LONG).show();
                }
            });
        } catch (Exception e) {
            runOnUiThread(() ->
                    Toast.makeText(this, "Fallo de red: " + e.getMessage(), Toast.LENGTH_LONG).show()
            );
        }
    }
}
