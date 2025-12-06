package com.example.aquasafe;

import android.Manifest;
import android.content.ContentValues;
import android.content.pm.PackageManager;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class HistorialMedicionesActivity extends AppCompatActivity {

    public static final String EXTRA_DISPOSITIVO_ID = "extra_dispositivo_id";
    public static final String EXTRA_DISPOSITIVO_NOMBRE = "extra_dispositivo_nombre";

    private ListView listViewHistorial;
    private Button btnExportarPDF;
    private ArrayList<Medicion> listaMediciones;
    private DatabaseReference historialRef;
    private FirebaseAuth mAuth;

    private static final int REQUEST_PERMISSION = 2001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historial_mediciones);

        listViewHistorial = findViewById(R.id.listViewHistorial);
        btnExportarPDF = findViewById(R.id.btnExportarPDF);
        listaMediciones = new ArrayList<>();
        mAuth = FirebaseAuth.getInstance();

        FirebaseAuth auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() == null) {
            Toast.makeText(this, "Error: usuario no autenticado", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // ✅ Obtener ID del dispositivo recibido desde DetalleDispositivoActivity
        String dispositivoId = getIntent().getStringExtra(EXTRA_DISPOSITIVO_ID);
        if (dispositivoId == null || dispositivoId.isEmpty()) {
            Toast.makeText(this, "Error: ID del dispositivo no recibido", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String uid = auth.getCurrentUser().getUid();
        historialRef = FirebaseDatabase.getInstance()
                .getReference("dispositivos")
                .child(uid)
                .child(dispositivoId)
                .child("historial");

        cargarMediciones();

        btnExportarPDF.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                        != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(this,
                            new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},
                            REQUEST_PERMISSION);
                    return;
                }
            }
            exportarPDF(dispositivoId);
        });
    }

    private void cargarMediciones() {
        historialRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                listaMediciones.clear();

                for (DataSnapshot medSnap : snapshot.getChildren()) {
                    Medicion medicion = medSnap.getValue(Medicion.class);
                    if (medicion != null) {
                        listaMediciones.add(medicion);
                    }
                }

                HistorialMedicionesAdapter adapter =
                        new HistorialMedicionesAdapter(HistorialMedicionesActivity.this, listaMediciones);
                listViewHistorial.setAdapter(adapter);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(HistorialMedicionesActivity.this,
                        "Error al cargar mediciones: " + error.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void exportarPDF(String dispositivoId) {
        if (listaMediciones.isEmpty()) {
            Toast.makeText(this, "No hay mediciones para exportar", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            PdfDocument pdf = new PdfDocument();
            Paint paint = new Paint();
            int y = 100;
            int pageHeight = 1120, pageWidth = 792;
            int currentPage = 1;

            PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(pageWidth, pageHeight, currentPage).create();
            PdfDocument.Page page = pdf.startPage(pageInfo);
            Canvas canvas = page.getCanvas();
            paint.setTextSize(18);
            canvas.drawText("Historial de Mediciones - Dispositivo " + dispositivoId, 150, y, paint);
            y += 50;

            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            for (Medicion m : listaMediciones) {
                if (y > pageHeight - 100) {
                    pdf.finishPage(page);
                    currentPage++;
                    pageInfo = new PdfDocument.PageInfo.Builder(pageWidth, pageHeight, currentPage).create();
                    page = pdf.startPage(pageInfo);
                    canvas = page.getCanvas();
                    y = 100;
                }
                String texto = "Fecha: " + sdf.format(new Date(m.getTimestamp())) +
                        "\n - pH: " + m.getPh() +
                        "\n - Turbidez: " + m.getTurbidez() + " NTU" +
                        "\n - Conductividad: " + m.getConductividad() + " µS/cm";
                canvas.drawText(texto, 50, y, paint);
                y += 100;
            }

            pdf.finishPage(page);

            String fileName = "Historial_AquaSafe_" + dispositivoId + "_" +
                    new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date()) + ".pdf";

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                guardarEnMediaStore(pdf, fileName);
            } else {
                File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                File file = new File(downloadsDir, fileName);
                pdf.writeTo(new FileOutputStream(file));
                Toast.makeText(this, "PDF guardado en Descargas", Toast.LENGTH_LONG).show();
            }

            pdf.close();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error al exportar PDF: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.Q)
    private void guardarEnMediaStore(PdfDocument pdf, String fileName) {
        try {
            ContentValues values = new ContentValues();
            values.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
            values.put(MediaStore.Downloads.MIME_TYPE, "application/pdf");
            values.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);

            Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
            if (uri != null) {
                OutputStream outputStream = getContentResolver().openOutputStream(uri);
                pdf.writeTo(outputStream);
                outputStream.close();
                Toast.makeText(this, "✅ PDF guardado en Descargas", Toast.LENGTH_LONG).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error guardando PDF: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Permiso concedido, intenta exportar de nuevo", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Permiso denegado para guardar PDF", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
