package com.example.punto_de_venta_jv;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.punto_de_venta_jv.R;
import com.example.punto_de_venta_jv.models.Venta;
import java.util.List;

public class HistorialVentasAdapter extends RecyclerView.Adapter<HistorialVentasAdapter.VentaViewHolder> {

    private List<Venta> ventas;
    private OnVentaClickListener listener;

    public interface OnVentaClickListener {
        void onVentaClick(Venta venta);
    }

    public HistorialVentasAdapter(List<Venta> ventas, OnVentaClickListener listener) {
        this.ventas = ventas;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VentaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_venta, parent, false);
        return new VentaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VentaViewHolder holder, int position) {
        Venta venta = ventas.get(position);
        holder.bind(venta);
    }

    @Override
    public int getItemCount() {
        return ventas.size();
    }

    public class VentaViewHolder extends RecyclerView.ViewHolder {
        private TextView tvFolio, tvFecha, tvTotal, tvMetodoPago;

        public VentaViewHolder(@NonNull View itemView) {
            super(itemView);
            tvFolio = itemView.findViewById(R.id.tvFolio);
            tvFecha = itemView.findViewById(R.id.tvFecha);
            tvTotal = itemView.findViewById(R.id.tvTotal);
            tvMetodoPago = itemView.findViewById(R.id.tvMetodoPago);

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onVentaClick(ventas.get(getAdapterPosition()));
                }
            });
        }

        public void bind(Venta venta) {
            tvFolio.setText(venta.getFolio());
            tvFecha.setText(venta.getFecha());
            tvTotal.setText(String.format("$%.2f", venta.getTotal()));
            tvMetodoPago.setText(venta.getMetodoPago());
        }
    }

    public void actualizarLista(List<Venta> nuevasVentas) {
        this.ventas = nuevasVentas;
        notifyDataSetChanged();
    }
}