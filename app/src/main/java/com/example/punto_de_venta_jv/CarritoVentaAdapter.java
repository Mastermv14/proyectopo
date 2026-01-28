package com.example.punto_de_venta_jv;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.punto_de_venta_jv.R;
import com.example.punto_de_venta_jv.models.ItemCarrito;
import java.util.List;

public class CarritoVentaAdapter extends RecyclerView.Adapter<CarritoVentaAdapter.CarritoViewHolder> {

    private List<ItemCarrito> itemsCarrito;
    private OnItemCarritoClickListener listener;

    public interface OnItemCarritoClickListener {
        void onEliminarClick(int position);
        void onCantidadChange(int position, int nuevaCantidad);
    }

    public CarritoVentaAdapter(List<ItemCarrito> itemsCarrito, OnItemCarritoClickListener listener) {
        this.itemsCarrito = itemsCarrito;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CarritoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_carrito_venta, parent, false);
        return new CarritoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CarritoViewHolder holder, int position) {
        ItemCarrito item = itemsCarrito.get(position);
        holder.bind(item, listener, position);
    }

    @Override
    public int getItemCount() {
        return itemsCarrito != null ? itemsCarrito.size() : 0;
    }

    public void actualizarLista(List<ItemCarrito> nuevosItems) {
        this.itemsCarrito = nuevosItems;
        notifyDataSetChanged();
    }

    static class CarritoViewHolder extends RecyclerView.ViewHolder {
        private TextView tvProducto, tvPrecio, tvCantidad, tvSubtotal;
        private ImageButton btnEliminar, btnMenos, btnMas;

        public CarritoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvProducto = itemView.findViewById(R.id.tvProducto);
            tvPrecio = itemView.findViewById(R.id.tvPrecio);
            tvCantidad = itemView.findViewById(R.id.tvCantidad);
            tvSubtotal = itemView.findViewById(R.id.tvSubtotal);
            btnEliminar = itemView.findViewById(R.id.btnEliminar);
            btnMenos = itemView.findViewById(R.id.btnMenos);
            btnMas = itemView.findViewById(R.id.btnMas);
        }

        public void bind(ItemCarrito item, OnItemCarritoClickListener listener, int position) {
            // Verificar que los elementos no sean nulos
            if (tvProducto != null) {
                tvProducto.setText(item.getProducto().getNombre());
            }
            if (tvPrecio != null) {
                tvPrecio.setText(String.format("$%.2f", item.getProducto().getPrecio()));
            }
            if (tvCantidad != null) {
                tvCantidad.setText(String.valueOf(item.getCantidad()));
            }
            if (tvSubtotal != null) {
                tvSubtotal.setText(String.format("$%.2f", item.getSubtotal()));
            }

            // Configurar botones con verificación de nulos
            if (btnEliminar != null) {
                btnEliminar.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onEliminarClick(position);
                    }
                });
            }

            if (btnMenos != null) {
                btnMenos.setOnClickListener(v -> {
                    if (listener != null) {
                        int nuevaCantidad = item.getCantidad() - 1;
                        if (nuevaCantidad > 0) {
                            listener.onCantidadChange(position, nuevaCantidad);
                        }
                    }
                });
            }

            if (btnMas != null) {
                btnMas.setOnClickListener(v -> {
                    if (listener != null) {
                        int nuevaCantidad = item.getCantidad() + 1;
                        if (nuevaCantidad <= item.getProducto().getStock()) {
                            listener.onCantidadChange(position, nuevaCantidad);
                        }
                    }
                });
            }
        }
    }
}
