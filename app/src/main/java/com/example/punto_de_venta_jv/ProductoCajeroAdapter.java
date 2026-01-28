package com.example.punto_de_venta_jv;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.punto_de_venta_jv.models.Producto;
import com.example.punto_de_venta_jv.R;
import java.util.List;

public class ProductoCajeroAdapter extends RecyclerView.Adapter<ProductoCajeroAdapter.ProductoViewHolder> {

    private List<Producto> listaProductos;
    private OnProductoClickListener listener;

    public interface OnProductoClickListener {
        void onCantidadChanged(int position, int nuevaCantidad);
        void onProductoEliminado(int position);
    }

    public ProductoCajeroAdapter(List<Producto> listaProductos, OnProductoClickListener listener) {
        this.listaProductos = listaProductos;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ProductoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_producto_caja, parent, false);
        return new ProductoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductoViewHolder holder, int position) {
        Producto producto = listaProductos.get(position);
        holder.bind(producto, position);
    }

    @Override
    public int getItemCount() {
        return listaProductos.size();
    }

    public class ProductoViewHolder extends RecyclerView.ViewHolder {
        private TextView tvNombreProducto, tvCantidad, tvPrecioUnitario, tvTotalProducto;
        private Button btnMenos, btnMas, btnEliminar;

        public ProductoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombreProducto = itemView.findViewById(R.id.tvNombreProducto);
            tvCantidad = itemView.findViewById(R.id.tvCantidad);
            tvPrecioUnitario = itemView.findViewById(R.id.tvPrecioUnitario);
            tvTotalProducto = itemView.findViewById(R.id.tvTotalProducto);
            btnMenos = itemView.findViewById(R.id.btnMenos);
            btnMas = itemView.findViewById(R.id.btnMas);
            btnEliminar = itemView.findViewById(R.id.btnEliminar);
        }

        public void bind(Producto producto, int position) {
            tvNombreProducto.setText(producto.getNombre());

            // Mostrar cantidad actual (usamos stock como cantidad temporal)
            int cantidad = producto.getStock();
            tvCantidad.setText(String.valueOf(cantidad));

            // Mostrar precio unitario
            double precio = producto.getPrecioVenta() > 0 ? producto.getPrecioVenta() : producto.getPrecio();
            tvPrecioUnitario.setText(String.format("$%.2f", precio));

            // Calcular y mostrar total del producto
            double totalProducto = precio * cantidad;
            tvTotalProducto.setText(String.format("$%.2f", totalProducto));

            final int pos = position;

            btnMenos.setOnClickListener(v -> {
                if (listener != null) {
                    int nuevaCantidad = cantidad - 1;
                    listener.onCantidadChanged(pos, nuevaCantidad);
                }
            });

            btnMas.setOnClickListener(v -> {
                if (listener != null) {
                    int nuevaCantidad = cantidad + 1;
                    listener.onCantidadChanged(pos, nuevaCantidad);
                }
            });

            btnEliminar.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onProductoEliminado(pos);
                }
            });

            // Deshabilitar botón de menos si la cantidad es 1
            btnMenos.setEnabled(cantidad > 1);
            btnMenos.setAlpha(cantidad > 1 ? 1.0f : 0.5f);
        }
    }

    // Método para actualizar la lista
    public void actualizarLista(List<Producto> nuevosProductos) {
        this.listaProductos = nuevosProductos;
        notifyDataSetChanged();
    }

    // Método para obtener un producto por posición
    public Producto getProducto(int position) {
        if (position >= 0 && position < listaProductos.size()) {
            return listaProductos.get(position);
        }
        return null;
    }

    // Método para calcular el total de la venta
    public double calcularTotalVenta() {
        double total = 0.0;
        for (Producto producto : listaProductos) {
            double precio = producto.getPrecioVenta() > 0 ? producto.getPrecioVenta() : producto.getPrecio();
            total += precio * producto.getStock();
        }
        return total;
    }

    // Método para obtener la cantidad total de productos
    public int getCantidadTotalProductos() {
        int total = 0;
        for (Producto producto : listaProductos) {
            total += producto.getStock();
        }
        return total;
    }
}
