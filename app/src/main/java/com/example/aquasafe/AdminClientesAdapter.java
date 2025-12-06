package com.example.aquasafe;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class AdminClientesAdapter extends RecyclerView.Adapter<AdminClientesAdapter.ClienteViewHolder> {

    public interface OnClienteClickListener {
        void onClienteClick(Cliente cliente);
    }

    private List<Cliente> clientes;
    private Context context;
    private OnClienteClickListener listener;

    public AdminClientesAdapter(Context context, List<Cliente> clientes, OnClienteClickListener listener) {
        this.context = context;
        this.clientes = clientes;
        this.listener = listener;
    }

    @Override
    public ClienteViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cliente, parent, false);
        return new ClienteViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(ClienteViewHolder holder, int position) {
        Cliente cliente = clientes.get(position);

        holder.tvNombre.setText(cliente.getNombre());
        holder.tvEmail.setText(cliente.getEmail());
        holder.tvFechaAsociacion.setText("Asociado desde: " + cliente.getFechaAsociacion());
        holder.tvCantidadDispositivos.setText("Dispositivos: " + cliente.getCantidadDispositivos());

        NumberFormat formatCLP = NumberFormat.getCurrencyInstance(new Locale("es", "CL"));
        holder.tvFacturacion.setText("Facturación mensual: " + formatCLP.format(cliente.getFacturacionMensual()));

        if (cliente.isPagado()) {
            holder.tvEstadoPago.setText("Pagado");
            holder.tvEstadoPago.setTextColor(ContextCompat.getColor(context, android.R.color.holo_green_dark));
        } else {
            holder.tvEstadoPago.setText("Pendiente");
            holder.tvEstadoPago.setTextColor(ContextCompat.getColor(context, android.R.color.holo_red_dark));
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onClienteClick(cliente);
            }
        });
    }

    @Override
    public int getItemCount() {
        return clientes.size();
    }

    public static class ClienteViewHolder extends RecyclerView.ViewHolder {

        TextView tvNombre, tvEmail, tvFechaAsociacion, tvCantidadDispositivos, tvFacturacion, tvEstadoPago;

        public ClienteViewHolder(View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombreCliente);
            tvEmail = itemView.findViewById(R.id.tvEmailCliente);
            tvFechaAsociacion = itemView.findViewById(R.id.tvFechaAsociacion);
            tvCantidadDispositivos = itemView.findViewById(R.id.tvCantidadDispositivos);
            tvFacturacion = itemView.findViewById(R.id.tvFacturacion);
            tvEstadoPago = itemView.findViewById(R.id.tvEstadoPago);
        }
    }
}
