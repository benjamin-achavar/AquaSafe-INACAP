package com.example.aquasafe;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class AdminDispositivosAdapter extends RecyclerView.Adapter<AdminDispositivosAdapter.DispositivoViewHolder> {

    public interface OnDispositivoClickListener {
        void onDispositivoClick(Dispositivo dispositivo);
    }

    private List<Dispositivo> dispositivos;
    private Context context;
    private OnDispositivoClickListener listener;

    public AdminDispositivosAdapter(Context context, List<Dispositivo> dispositivos, OnDispositivoClickListener listener) {
        this.context = context;
        this.dispositivos = dispositivos;
        this.listener = listener;
    }

    @NonNull
    @Override
    public DispositivoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_dispositivo_admin, parent, false);
        return new DispositivoViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull DispositivoViewHolder holder, int position) {
        Dispositivo d = dispositivos.get(position);

        holder.tvNombre.setText(d.getNombre());
        holder.tvUbicacion.setText("Ubicación: " + d.getUbicacion());

        Double ph = d.getPh();
        String phText = (ph != null) ?
                String.format(Locale.getDefault(), "pH: %.2f", ph) : "pH: -";
        holder.tvPh.setText(phText);

        Integer turbidez = d.getTurbidez();
        String turbText = (turbidez != null) ?
                "Turbidez: " + turbidez + " NTU" : "Turbidez: -";
        holder.tvTurbidez.setText(turbText);

        Integer conductividad = d.getConductividad();
        String condText = (conductividad != null) ?
                "Conductividad: " + conductividad + " µS/cm" : "Conductividad: -";
        holder.tvConductividad.setText(condText);

        long ultimaLectura = d.getUltimaLectura();
        long ahora = System.currentTimeMillis();
        long UMBRAL_ONLINE_MS = 2 * 60 * 1000;

        String estadoTexto;
        int colorEstado;

        if (ultimaLectura <= 0) {
            estadoTexto = "Estado: desconocido";
            colorEstado = ContextCompat.getColor(context, android.R.color.darker_gray);
        } else {
            long diff = ahora - ultimaLectura;

            if (diff <= UMBRAL_ONLINE_MS) {
                long segundos = diff / 1000;
                long minutos = segundos / 60;
                if (minutos > 0) {
                    estadoTexto = "Estado: EN LÍNEA (hace " + minutos + " min)";
                } else {
                    estadoTexto = "Estado: EN LÍNEA (hace " + segundos + " s)";
                }
                colorEstado = ContextCompat.getColor(context, android.R.color.holo_green_dark);
            } else {
                long minutos = diff / 60000;
                estadoTexto = "Estado: DESCONECTADO (hace " + minutos + " min)";
                colorEstado = ContextCompat.getColor(context, android.R.color.holo_red_dark);
            }
        }

        holder.tvEstado.setText(estadoTexto);
        holder.tvEstado.setTextColor(colorEstado);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDispositivoClick(d);
            }
        });
    }

    @Override
    public int getItemCount() {
        return dispositivos.size();
    }

    public static class DispositivoViewHolder extends RecyclerView.ViewHolder {

        TextView tvNombre, tvUbicacion, tvPh, tvTurbidez, tvConductividad, tvEstado;

        public DispositivoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombreDispositivo);
            tvUbicacion = itemView.findViewById(R.id.tvUbicacionDispositivo);
            tvPh = itemView.findViewById(R.id.tvPhDispositivo);
            tvTurbidez = itemView.findViewById(R.id.tvTurbidezDispositivo);
            tvConductividad = itemView.findViewById(R.id.tvConductividadDispositivo);
            tvEstado = itemView.findViewById(R.id.tvEstadoDispositivo);
        }
    }
}
