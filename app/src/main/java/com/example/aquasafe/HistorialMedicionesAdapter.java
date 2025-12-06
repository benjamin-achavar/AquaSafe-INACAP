package com.example.aquasafe;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;
import java.util.Date;

public class HistorialMedicionesAdapter extends ArrayAdapter<Medicion> {

    public HistorialMedicionesAdapter(Context context, List<Medicion> mediciones) {
        super(context, 0, mediciones);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        Medicion medicion = getItem(position);

        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_medicion, parent, false);
        }

        TextView tvFecha = convertView.findViewById(R.id.tvFecha);
        TextView tvPh = convertView.findViewById(R.id.tvPh);
        TextView tvTurbidez = convertView.findViewById(R.id.tvTurbidez);
        TextView tvConductividad = convertView.findViewById(R.id.tvConductividad);

        if (medicion != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            String fechaFormateada = sdf.format(new Date(medicion.getTimestamp()));

            tvFecha.setText("📅 Fecha: " + fechaFormateada);
            tvPh.setText("pH: " + medicion.getPh());
            tvTurbidez.setText("Turbidez: " + medicion.getTurbidez() + " NTU");
            tvConductividad.setText("Conductividad: " + medicion.getConductividad() + " µS/cm");
        }

        return convertView;
    }
}
