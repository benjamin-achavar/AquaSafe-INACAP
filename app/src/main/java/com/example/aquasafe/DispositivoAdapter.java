package com.example.aquasafe;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

public class DispositivoAdapter extends android.widget.ArrayAdapter<Dispositivo> {

    private final List<Dispositivo> dispositivos;
    private final Context context;

    public DispositivoAdapter(Context context, List<Dispositivo> dispositivos) {
        super(context, 0, dispositivos);
        this.context = context;
        this.dispositivos = dispositivos;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        final Dispositivo dispositivo = getItem(position);

        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.dispositivo_item, parent, false);
        }

        TextView tvNombreDispositivo = convertView.findViewById(R.id.tvNombreDispositivo);
        TextView tvUbicacionDispositivo = convertView.findViewById(R.id.tvUbicacionDispositivo);
        MaterialButton btnEditar = convertView.findViewById(R.id.btnEditar);
        MaterialButton btnEliminar = convertView.findViewById(R.id.btnEliminar);
        MaterialCardView cardView = convertView.findViewById(R.id.cardViewDispositivo);

        // Mostrar datos del dispositivo
        tvNombreDispositivo.setText(dispositivo.getNombre() != null ? dispositivo.getNombre() : "Sin nombre");
        tvUbicacionDispositivo.setText("Ubicación: " + (dispositivo.getUbicacion() != null ? dispositivo.getUbicacion() : "Sin ubicación"));

        // 🔹 Obtener UID del usuario autenticado
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Toast.makeText(context, "Error: usuario no autenticado", Toast.LENGTH_SHORT).show();
            return convertView;
        }

        DatabaseReference userDevicesRef = FirebaseDatabase.getInstance()
                .getReference("dispositivos")
                .child(user.getUid());

        // 🔹 Eliminar dispositivo con confirmación
        btnEliminar.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Eliminar dispositivo")
                    .setMessage("¿Seguro que deseas eliminar este dispositivo?")
                    .setPositiveButton("Sí", (dialog, which) -> {
                        if (user == null) {  // reutiliza la variable declarada arriba
                            Toast.makeText(context, "Error: usuario no autenticado", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        if (dispositivo.getId() == null) {
                            Toast.makeText(context, "Error: el dispositivo no tiene ID", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        DatabaseReference ref = FirebaseDatabase.getInstance()
                                .getReference("dispositivos")
                                .child(user.getUid())
                                .child(dispositivo.getId());

                        ref.removeValue().addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                ((android.app.Activity) context).runOnUiThread(() -> {
                                    dispositivos.remove(dispositivo);
                                    notifyDataSetChanged();
                                    Toast.makeText(context, "Dispositivo eliminado correctamente", Toast.LENGTH_SHORT).show();
                                });
                            } else {
                                Toast.makeText(context, "Error al eliminar el dispositivo", Toast.LENGTH_SHORT).show();
                            }
                        });
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        });

        // 🔹 Editar dispositivo
        btnEditar.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            builder.setTitle("Editar dispositivo");

            View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_editar_dispositivo, null);
            builder.setView(dialogView);

            EditText inputNombre = dialogView.findViewById(R.id.inputNombreEditar);
            EditText inputUbicacion = dialogView.findViewById(R.id.inputUbicacionEditar);

            inputNombre.setText(dispositivo.getNombre());
            inputUbicacion.setText(dispositivo.getUbicacion());

            builder.setPositiveButton("Guardar", (dialog, which) -> {
                String nuevoNombre = inputNombre.getText().toString().trim();
                String nuevaUbicacion = inputUbicacion.getText().toString().trim();

                if (nuevoNombre.isEmpty() || nuevaUbicacion.isEmpty()) {
                    Toast.makeText(context, "Completa todos los campos", Toast.LENGTH_SHORT).show();
                    return;
                }

                dispositivo.setNombre(nuevoNombre);
                dispositivo.setUbicacion(nuevaUbicacion);

                userDevicesRef.child(dispositivo.getId()).setValue(dispositivo)
                        .addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                notifyDataSetChanged();
                                Toast.makeText(context, "Dispositivo actualizado", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(context, "Error al actualizar", Toast.LENGTH_SHORT).show();
                            }
                        });
            });

            builder.setNegativeButton("Cancelar", null);
            builder.show();
        });

        MaterialButton btnAsignar = convertView.findViewById(R.id.btnAsignar);

        btnAsignar.setOnClickListener(v -> {
            // UID actual
            String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

            Intent intent = new Intent(context, PairEsp32Activity.class);
            intent.putExtra("uid", uid);
            intent.putExtra("deviceId", dispositivo.getId());
            intent.putExtra("deviceName", dispositivo.getNombre());
            context.startActivity(intent);
        });


        // 🔹 Abrir detalles
        cardView.setOnClickListener(v -> {
            Intent intent = new Intent(context, DetalleDispositivoActivity.class);
            intent.putExtra("dispositivo", dispositivo);
            context.startActivity(intent);
        });

        return convertView;
    }
}





