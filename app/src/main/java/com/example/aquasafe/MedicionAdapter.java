package com.example.aquasafe;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MedicionAdapter extends RecyclerView.Adapter<MedicionAdapter.VH> {

    private final List<Medicion> data;
    private final SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

    public MedicionAdapter(List<Medicion> data) {
        this.data = data;
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_medicion, parent, false);
        return new VH(v);
    }

    @Override public void onBindViewHolder(@NonNull VH h, int position) {
        Medicion m = data.get(position);
        h.tvFecha.setText(sdf.format(new Date(m.getTimestamp())));
        String valores = "pH " + String.format(Locale.getDefault(),"%.2f", m.getPh())
                + " • Turbidez " + m.getTurbidez() + " NTU"
                + " • Conductividad " + m.getConductividad() + " µS/cm";
        h.tvValores.setText(valores);
    }

    @Override public int getItemCount() { return data.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvFecha, tvValores;
        VH(@NonNull View itemView) {
            super(itemView);
            tvFecha = itemView.findViewById(R.id.tvFecha);
            tvValores = itemView.findViewById(R.id.tvValores);
        }
    }
}
