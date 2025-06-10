package com.example.aquasafe;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

public class DispositivoAdapter extends ArrayAdapter<Dispositivo> {
    private List<Dispositivo> dispositivos; // Campo para la lista de dispositivos
    private Context context;
    private DatabaseReference databaseReference; // Referencia a Firebase

    public DispositivoAdapter(Context context, List<Dispositivo> dispositivos) {
        super(context, 0, dispositivos);
        this.context = context;
        this.dispositivos = dispositivos; // Inicializar el campo con la lista recibida
        databaseReference = FirebaseDatabase.getInstance().getReference("dispositivos"); // Inicializar referencia a Firebase
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        // Obtener el dispositivo actual
        final Dispositivo dispositivo = getItem(position);

        // Inflar el diseño personalizado si es necesario
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.dispositivo_item, parent, false);
        }

        // Referenciar las vistas
        TextView tvNombreDispositivo = convertView.findViewById(R.id.tvNombreDispositivo);
        TextView tvUbicacionDispositivo = convertView.findViewById(R.id.tvUbicacionDispositivo);
        MaterialButton btnEditar = convertView.findViewById(R.id.btnEditar); // Botón editar de Material Design
        Button btnEliminar = convertView.findViewById(R.id.btnEliminar);
        MaterialCardView cardView = convertView.findViewById(R.id.cardViewDispositivo); // La tarjeta del dispositivo

        // Configurar las vistas con los datos del dispositivo
        tvNombreDispositivo.setText(dispositivo.getNombre());
        tvUbicacionDispositivo.setText("Ubicación: " + dispositivo.getUbicacion());

        // Configurar el evento del botón de eliminación
        btnEliminar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Confirmar eliminación del dispositivo
                new AlertDialog.Builder(context)
                        .setTitle("Eliminar dispositivo")
                        .setMessage("¿Estás seguro de que deseas eliminar este dispositivo?")
                        .setPositiveButton("Sí", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                // Eliminar el dispositivo de Firebase y de la lista
                                databaseReference.child(dispositivo.getId()).removeValue();
                                dispositivos.remove(dispositivo);
                                notifyDataSetChanged(); // Notificar cambios al adaptador
                            }
                        })
                        .setNegativeButton("No", null)
                        .show();
            }
        });

        // Configurar el evento de clic en la tarjeta para abrir los detalles del dispositivo
        cardView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Crear un Intent para abrir DetalleDispositivoActivity
                Intent intent = new Intent(context, DetalleDispositivoActivity.class);
                intent.putExtra("dispositivo", dispositivo); // Pasar el dispositivo seleccionado a la nueva actividad
                context.startActivity(intent);
            }
        });

        // Configurar el evento del botón de edición
        btnEditar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Crear un diálogo para editar el nombre y ubicación del dispositivo
                AlertDialog.Builder builder = new AlertDialog.Builder(context);
                builder.setTitle("Editar dispositivo");

                // Crear un layout con campos de texto para el nombre y la ubicación
                LinearLayout layout = new LinearLayout(context);
                layout.setOrientation(LinearLayout.VERTICAL);

                final EditText inputNombre = new EditText(context);
                inputNombre.setHint("Nombre del dispositivo");
                inputNombre.setText(dispositivo.getNombre());
                layout.addView(inputNombre);

                final EditText inputUbicacion = new EditText(context);
                inputUbicacion.setHint("Ubicación del dispositivo");
                inputUbicacion.setText(dispositivo.getUbicacion());
                layout.addView(inputUbicacion);

                builder.setView(layout);

                // Configurar botones del diálogo
                builder.setPositiveButton("Guardar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String nuevoNombre = inputNombre.getText().toString();
                        String nuevaUbicacion = inputUbicacion.getText().toString();

                        // Actualizar el dispositivo localmente y en Firebase
                        dispositivo.setNombre(nuevoNombre);
                        dispositivo.setUbicacion(nuevaUbicacion);

                        databaseReference.child(dispositivo.getId()).setValue(dispositivo);
                        notifyDataSetChanged(); // Notificar cambios al adaptador
                    }
                });
                builder.setNegativeButton("Cancelar", null);

                // Mostrar el diálogo
                builder.show();
            }
        });

        // Devolver la vista configurada
        return convertView;
    }
}





