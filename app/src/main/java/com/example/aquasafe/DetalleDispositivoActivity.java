package com.example.aquasafe;

import android.animation.ValueAnimator;
import android.content.DialogInterface;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class DetalleDispositivoActivity extends AppCompatActivity {

    private TextView tvNombre, tvUbicacion, tvPh, tvTurbidez, tvConductividad;
    private TextView phAnalysisTextView, turbidityAnalysisTextView, conductivityAnalysisTextView, generalWaterQualityTextView;
    private ImageView imageWaterQuality;
    private Dispositivo dispositivo;
    private DatabaseReference dispositivoRef;
    private MediaPlayer mediaPlayer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalle_dispositivo);

        // Referenciar las vistas
        tvNombre = findViewById(R.id.tvNombre);
        tvUbicacion = findViewById(R.id.tvUbicacion);
        tvPh = findViewById(R.id.tvPh);
        tvTurbidez = findViewById(R.id.tvTurbidez);
        tvConductividad = findViewById(R.id.tvConductividad);
        Button btnInfo = findViewById(R.id.btnInfo); // Referencia al nuevo botón

        // Nuevas referencias para los análisis
        phAnalysisTextView = findViewById(R.id.phAnalysisTextView);
        turbidityAnalysisTextView = findViewById(R.id.turbidityAnalysisTextView);
        conductivityAnalysisTextView = findViewById(R.id.conductivityAnalysisTextView);
        generalWaterQualityTextView = findViewById(R.id.generalWaterQualityTextView);
        imageWaterQuality = findViewById(R.id.imageWaterQuality);

        mediaPlayer = MediaPlayer.create(this, R.raw.clickmedir);

        // Obtener el dispositivo del intent
        dispositivo = (Dispositivo) getIntent().getSerializableExtra("dispositivo");

        // Configurar referencia a Firebase para este dispositivo
        dispositivoRef = FirebaseDatabase.getInstance().getReference("dispositivos").child(dispositivo.getId());

        // Mostrar los datos del dispositivo
        dispositivoRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                // Verifica si los datos existen y actualiza el dispositivo
                if (snapshot.exists()) {
                    dispositivo = snapshot.getValue(Dispositivo.class);
                    mostrarDatosDispositivo(); // Actualiza la vista con los nuevos datos
                } else {
                    Snackbar.make(tvNombre, "Dispositivo no encontrado", Snackbar.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Snackbar.make(tvNombre, "Error al cargar datos: " + error.getMessage(), Snackbar.LENGTH_SHORT).show();
            }
        });

        // Configurar el botón de información
        btnInfo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mostrarInfoMediciones();
            }
        });
    }

    private void actualizarDatosEnFirebase() {
        if (dispositivo != null) {
            dispositivoRef.child("ph").setValue(dispositivo.getPh());
            dispositivoRef.child("turbidez").setValue(dispositivo.getTurbidez());
            dispositivoRef.child("conductividad").setValue(dispositivo.getConductividad());
        }
    }

    private void mostrarInfoMediciones() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Información sobre Mediciones");

        // Información preestablecida sobre mediciones
        String mensaje = "1. pH: \n\n" +
                "   - Descripción: El pH mide la acidez o alcalinidad del agua. \n\n" +
                "   - Importancia: Un pH equilibrado es esencial para la salud de los ecosistemas acuáticos y puede afectar la calidad del agua potable. \n\n" +
                "   - Cómo se mide: Se utiliza un medidor de pH o tiras reactivas que cambian de color según el nivel de pH del agua. \n\n" +
                "   - Unidad de medida: El pH se mide en una escala que va de 0 a 14, donde 7 es neutro, valores menores son ácidos y mayores son alcalinos.\n\n" +
                "2. Conductividad: \n\n" +
                "   - Descripción: La conductividad mide la capacidad del agua para conducir electricidad, lo que está directamente relacionado con la cantidad de minerales disueltos (sales) en ella. \n\n" +
                "   - Importancia: La conductividad es un indicador clave de la calidad del agua, ya que niveles altos pueden sugerir contaminación o una alta concentración de minerales. \n\n" +
                "   - Cómo se mide: Se utiliza un medidor de conductividad que mide la cantidad de corriente eléctrica que pasa a través del agua. \n\n" +
                "   - Unidad de medida: La conductividad se mide en microsiemens por centímetro (µS/cm).\n\n" +
                "3. Turbidez: \n\n" +
                "   - Descripción: La turbidez mide la claridad del agua y se refiere a la presencia de partículas suspendidas que pueden ser orgánicas (como algas) o inorgánicas (como barro). \n\n" +
                "   - Importancia: Valores altos de turbidez pueden indicar contaminación y afectar la salud de organismos acuáticos, así como la calidad del agua potable. \n\n" +
                "   - Cómo se mide: Se utilizan turbidímetros que iluminan el agua y miden la luz que se dispersa debido a las partículas. \n\n" +
                "   - Unidad de medida: La turbidez se mide en unidades de NTU (Nephelometric Turbidity Units).";

        builder.setMessage(mensaje);

        builder.setPositiveButton("Aceptar", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss(); // Cerrar el diálogo
            }
        });

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private void mostrarDatosDispositivo() {
        if (dispositivo != null) {
            tvNombre.setText(dispositivo.getNombre());
            tvUbicacion.setText("Ubicación: " + dispositivo.getUbicacion());

            // Animar texto de mediciones
            animarTexto(tvPh, "pH: " + dispositivo.getPh() + " (unidad: pH)");
            animarTexto(tvTurbidez, "Turbidez: " + dispositivo.getTurbidez() + " NTU (unidad: NTU)");
            animarTexto(tvConductividad, "Conductividad: " + dispositivo.getConductividad() + " µS/cm (unidad: µS/cm)");

            // Configurar colores de alerta
            configurarColorAlerta(tvPh, dispositivo.getPh(), 6.5, 8.5);
            configurarColorAlerta(tvTurbidez, dispositivo.getTurbidez(), 0, 5); // Ideal: turbidez < 5 NTU
            configurarColorAlerta(tvConductividad, dispositivo.getConductividad(), 200, 400); // Ideal: 200-400 µS/cm

            // Análisis de las mediciones
            analizarCalidadAgua();
        } else {
            // Manejo de error si no hay dispositivo
            Snackbar.make(tvNombre, "Error al cargar el dispositivo", Snackbar.LENGTH_SHORT).show();
        }
    }

    private void configurarColorAlerta(TextView textView, double valor, double limiteBajo, double limiteAlto) {
        if (valor < limiteBajo || valor > limiteAlto) {
            textView.setTextColor(Color.RED);
        } else {
            textView.setTextColor(Color.GREEN);
        }
    }

    private void analizarCalidadAgua() {
        // Análisis de pH
        String phAnalysis;
        if (dispositivo.getPh() < 6.5) {
            phAnalysis = "El pH es demasiado bajo, el agua puede ser ácida.";
        } else if (dispositivo.getPh() > 8.5) {
            phAnalysis = "El pH es demasiado alto, el agua puede ser básica.";
        } else {
            phAnalysis = "El pH está en un rango aceptable.";
        }
        animarTexto(phAnalysisTextView, phAnalysis);

        // Análisis de turbidez
        String turbidityAnalysis;
        if (dispositivo.getTurbidez() > 5) {
            turbidityAnalysis = "La turbidez es alta, el agua no es potable.";
        } else {
            turbidityAnalysis = "La turbidez es aceptable, el agua es potable.";
        }
        animarTexto(turbidityAnalysisTextView, turbidityAnalysis);

        // Análisis de conductividad
        String conductivityAnalysis;
        if (dispositivo.getConductividad() < 200) {
            conductivityAnalysis = "La conductividad es baja, puede indicar falta de minerales.";
        } else if (dispositivo.getConductividad() > 400) {
            conductivityAnalysis = "La conductividad es alta, puede indicar alta concentración de sales.";
        } else {
            conductivityAnalysis = "La conductividad está en un rango aceptable.";
        }
        animarTexto(conductivityAnalysisTextView, conductivityAnalysis);

        // Resultados generales
        String generalWaterQuality;
        if (dispositivo.getPh() >= 6.5 && dispositivo.getPh() <= 8.5 && dispositivo.getTurbidez() <= 5 && dispositivo.getConductividad() >= 200 && dispositivo.getConductividad() <= 400) {
            generalWaterQuality = "El agua es potable.";
            generalWaterQualityTextView.setTextColor(Color.GREEN);
            imageWaterQuality.setImageResource(R.drawable.gotafeliz); // Imagen feliz
        } else {
            generalWaterQuality = "El agua NO es potable.";
            generalWaterQualityTextView.setTextColor(Color.RED);
            imageWaterQuality.setImageResource(R.drawable.gotatriste); // Imagen triste
        }
        animarTexto(generalWaterQualityTextView, generalWaterQuality);
    }

    private void animarTexto(final TextView textView, final String nuevoTexto) {
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(500);
        animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animation) {
                float alpha = (float) animation.getAnimatedValue();
                textView.setAlpha(alpha);
                if (alpha == 1f) {
                    textView.setText(nuevoTexto);
                }
            }
        });
        animator.start();
    }
}







