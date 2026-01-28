package com.example.punto_de_venta_jv;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.punto_de_venta_jv.R;
import com.example.punto_de_venta_jv.models.ProductoTop;
import java.util.List;

public class ProductosTopAdapter extends RecyclerView.Adapter<ProductosTopAdapter.ViewHolder> {

    private List<ProductoTop> productosTop;

    public ProductosTopAdapter(List<ProductoTop> productosTop) {
        this.productosTop = productosTop;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_producto_top, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ProductoTop producto = productosTop.get(position);
        holder.bind(producto);
    }

    @Override
    public int getItemCount() {
        return productosTop.size();
    }

    public void actualizarLista(List<ProductoTop> nuevaLista) {
        this.productosTop = nuevaLista;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private TextView tvRank, tvNombre, tvCantidad;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRank = itemView.findViewById(R.id.tvRank);
            tvNombre = itemView.findViewById(R.id.tvNombre);
            tvCantidad = itemView.findViewById(R.id.tvCantidad);
        }

        public void bind(ProductoTop producto) {
            tvRank.setText(String.valueOf(producto.getRank()));
            tvNombre.setText(producto.getNombre());
            tvCantidad.setText(producto.getCantidad() + " unidades");
        }
    }
}
