package com.example.punto_de_venta_jv;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.punto_de_venta_jv.models.ItemCarrito; // ← IMPORT CORRECTO
import java.util.List;

public class CarritoAdapter extends RecyclerView.Adapter<CarritoAdapter.CarritoViewHolder> {

    private List<ItemCarrito> itemsCarrito; // ← CORREGIDO: ItemCarrito
    private OnCarritoClickListener listener;

    public interface OnCarritoClickListener {
        void onEliminarItem(int position);
        void onModificarCantidad(int position, int nuevaCantidad);
    }

    public CarritoAdapter(List<ItemCarrito> itemsCarrito, OnCarritoClickListener listener) { // ← CORREGIDO
        this.itemsCarrito = itemsCarrito;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CarritoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_carrito, parent, false); // ← Asegúrate que sea item_carrito
        return new CarritoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CarritoViewHolder holder, int position) {
        ItemCarrito item = itemsCarrito.get(position); // ← CORREGIDO
        holder.bind(item, position);
    }

    @Override
    public int getItemCount() {
        return itemsCarrito.size();
    }

    public class CarritoViewHolder extends RecyclerView.ViewHolder {
        private TextView tvNombre, tvPrecio, tvCantidad, tvSubtotal;
        private Button btnEliminar, btnMenos, btnMas;

        public CarritoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombreCarrito);
            tvPrecio = itemView.findViewById(R.id.tvPrecioCarrito);
            tvCantidad = itemView.findViewById(R.id.tvCantidadCarrito);
            tvSubtotal = itemView.findViewById(R.id.tvSubtotalCarrito);
            btnEliminar = itemView.findViewById(R.id.btnEliminarCarrito);
            btnMenos = itemView.findViewById(R.id.btnMenos);
            btnMas = itemView.findViewById(R.id.btnMas);
        }

        public void bind(ItemCarrito item, int position) { // ← CORREGIDO
            tvNombre.setText(item.getProducto().getNombre());
            tvPrecio.setText(String.format("$%.2f", item.getProducto().getPrecioVenta()));
            tvCantidad.setText(String.valueOf(item.getCantidad()));
            tvSubtotal.setText(String.format("$%.2f", item.getSubtotal()));

            btnEliminar.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEliminarItem(position);
                }
            });

            btnMenos.setOnClickListener(v -> {
                int nuevaCantidad = item.getCantidad() - 1;
                if (nuevaCantidad > 0 && listener != null) {
                    listener.onModificarCantidad(position, nuevaCantidad);
                }
            });

            btnMas.setOnClickListener(v -> {
                int nuevaCantidad = item.getCantidad() + 1;
                if (nuevaCantidad <= item.getProducto().getStock() && listener != null) {
                    listener.onModificarCantidad(position, nuevaCantidad);
                }
            });
        }
    }
}
