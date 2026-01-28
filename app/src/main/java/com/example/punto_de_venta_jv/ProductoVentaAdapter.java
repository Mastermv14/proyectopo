package com.example.punto_de_venta_jv;

import android.graphics.Color;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.punto_de_venta_jv.models.Producto;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProductoVentaAdapter extends RecyclerView.Adapter<ProductoVentaAdapter.ProductoViewHolder> {

    private List<Producto> listaProductos;
    private OnProductoClickListener listener;
    private Map<Integer, Integer> productosCarrito; // ✅ Referencia al carrito

    public interface OnProductoClickListener {
        void onAgregarAlCarrito(Producto producto);
    }

    // ✅ CONSTRUCTOR ACTUALIZADO
    // ✅ CONSTRUCTOR ORIGINAL (3 parámetros - para CajeroActivity)
    public ProductoVentaAdapter(List<Producto> listaProductos,
                                Map<Integer, Integer> productosCarrito,
                                OnProductoClickListener listener) {
        this.listaProductos = listaProductos;
        this.productosCarrito = productosCarrito;
        this.listener = listener;
    }
    // ✅ CONSTRUCTOR ALTERNATIVO (2 parámetros - para NuevaVentaActivity)
    public ProductoVentaAdapter(List<Producto> listaProductos,
                                OnProductoClickListener listener) {
        this.listaProductos = listaProductos;
        this.listener = listener;
        this.productosCarrito = new HashMap<>(); // Carrito vacío por defecto
    }
    @NonNull
    @Override
    public ProductoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_producto_venta, parent, false);
        return new ProductoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductoViewHolder holder, int position) {
        Producto producto = listaProductos.get(position);
        holder.bind(producto);

        // DEBUG: Verificar que los precios se están cargando correctamente
        Log.d("ProductoAdapter", "🛒 Adapter - Producto: " + producto.getNombre() +
                " | Precio Venta: $" + producto.getPrecioVenta() +
                " | Stock: " + producto.getStock());
    }

    @Override
    public int getItemCount() {
        return listaProductos != null ? listaProductos.size() : 0;
    }

    public class ProductoViewHolder extends RecyclerView.ViewHolder {
        private TextView tvNombreProducto, tvPrecioProducto, tvStockProducto, tvCodigoProducto;
        private Button btnAgregarCarrito;

        public ProductoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombreProducto = itemView.findViewById(R.id.tvNombreProducto);
            tvPrecioProducto = itemView.findViewById(R.id.tvPrecioProducto);
            tvStockProducto = itemView.findViewById(R.id.tvStockProducto);
            tvCodigoProducto = itemView.findViewById(R.id.tvCodigoProducto);
            btnAgregarCarrito = itemView.findViewById(R.id.btnAgregarCarrito);
        }

        public void bind(Producto producto) {
            tvNombreProducto.setText(producto.getNombre());

            // ✅ CORREGIDO: Usar precioVenta directamente
            double precioAMostrar = producto.getPrecioVenta();
            tvPrecioProducto.setText(String.format("$%.2f", precioAMostrar));

            // ✅ OBTENER CANTIDAD EN CARRITO DESDE EL ADAPTER PRINCIPAL
            int cantidadEnCarrito = ProductoVentaAdapter.this.obtenerCantidadEnCarrito(producto.getIdProducto());
            int stockDisponible = producto.getStock() - cantidadEnCarrito;

            // ✅ MOSTRAR STOCK DISPONIBLE REAL (considerando carrito)
            if (cantidadEnCarrito > 0) {
                tvStockProducto.setText("Stock: " + producto.getStock() +
                        " | En carrito: " + cantidadEnCarrito +
                        " | Disponible: " + stockDisponible);
            } else {
                tvStockProducto.setText("Stock: " + producto.getStock());
            }

            String codigo = producto.getCodigo() != null ? producto.getCodigo() :
                    (producto.getCodigoBarras() != null ? producto.getCodigoBarras() : "N/A");
            tvCodigoProducto.setText(codigo);

            btnAgregarCarrito.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onAgregarAlCarrito(producto);
                }
            });

            // ✅ DESHABILITAR BOTÓN SI NO HAY STOCK DISPONIBLE
            boolean tieneStockDisponible = stockDisponible > 0;
            btnAgregarCarrito.setEnabled(tieneStockDisponible);
            btnAgregarCarrito.setAlpha(tieneStockDisponible ? 1.0f : 0.5f);

            // ✅ CAMBIAR COLOR DEL STOCK SEGÚN DISPONIBILIDAD REAL
            if (stockDisponible <= 0) {
                tvStockProducto.setTextColor(Color.RED);
                if (cantidadEnCarrito > 0) {
                    tvStockProducto.setText("AGOTADO (En carrito: " + cantidadEnCarrito + ")");
                } else {
                    tvStockProducto.setText("SIN STOCK");
                }
            } else if (stockDisponible <= 3) {
                tvStockProducto.setTextColor(Color.RED);
                tvStockProducto.setText("Stock: " + stockDisponible + " (BAJO)" +
                        (cantidadEnCarrito > 0 ? " | Carrito: " + cantidadEnCarrito : ""));
            } else if (stockDisponible <= 10) {
                tvStockProducto.setTextColor(Color.parseColor("#FFA500")); // Naranja
                tvStockProducto.setText("Stock: " + stockDisponible + " (MEDIO)" +
                        (cantidadEnCarrito > 0 ? " | Carrito: " + cantidadEnCarrito : ""));
            } else {
                tvStockProducto.setTextColor(Color.GREEN);
                tvStockProducto.setText("Stock: " + stockDisponible + " (ALTO)" +
                        (cantidadEnCarrito > 0 ? " | Carrito: " + cantidadEnCarrito : ""));
            }

            // DEBUG en cada item
            Log.d("ProductoAdapter", "📱 Item - " + producto.getNombre() +
                    " | Stock base: " + producto.getStock() +
                    " | En carrito: " + cantidadEnCarrito +
                    " | Stock disponible: " + stockDisponible +
                    " | Botón activo: " + tieneStockDisponible);
        }

        // ✅ MÉTODO PARA OBTENER PRECIO VÁLIDO (POR SI ACASO)
        private double obtenerPrecioVentaValido(Producto producto) {
            // Priorizar precio_venta, si es 0 o negativo, usar precio normal
            if (producto.getPrecioVenta() > 0) {
                return producto.getPrecioVenta();
            } else if (producto.getPrecio() > 0) {
                return producto.getPrecio();
            } else {
                return 0.0; // Precio por defecto
            }
        }
    }

    public void actualizarLista(List<Producto> nuevosProductos) {
        this.listaProductos = nuevosProductos;
        notifyDataSetChanged();

        // DEBUG después de actualizar
        if (nuevosProductos != null && !nuevosProductos.isEmpty()) {
            Log.d("ProductoAdapter", "🔄 Lista actualizada - Total productos: " + nuevosProductos.size());
            for (Producto p : nuevosProductos) {
                Log.d("ProductoAdapter", "   • " + p.getNombre() +
                        " - Precio Venta: $" + p.getPrecioVenta() +
                        " - Stock: " + p.getStock());
            }
        } else {
            Log.d("ProductoAdapter", "🔄 Lista actualizada - Sin productos");
        }
    }

    // ✅ MÉTODO PARA ACTUALIZAR EL CARRITO DESDE FUERA
    public void actualizarCarrito(Map<Integer, Integer> nuevoCarrito) {
        this.productosCarrito = nuevoCarrito;
        notifyDataSetChanged(); // Actualizar toda la lista
        Log.d("ProductoAdapter", "🔄 Carrito actualizado en adapter - " +
                (nuevoCarrito != null ? nuevoCarrito.size() : "0") + " productos");
    }

    // ✅ MÉTODO PARA OBTENER CANTIDAD EN CARRITO (CORREGIDO - ahora es público)
    public int obtenerCantidadEnCarrito(int idProducto) {
        if (productosCarrito != null) {
            return productosCarrito.getOrDefault(idProducto, 0);
        }
        return 0;
    }

    // ✅ MÉTODO PARA ACTUALIZAR STOCK DE UN PRODUCTO ESPECÍFICO
    public void actualizarStockProducto(int idProducto, int nuevoStock) {
        if (listaProductos != null) {
            for (Producto producto : listaProductos) {
                if (producto.getIdProducto() == idProducto) {
                    int stockAnterior = producto.getStock();
                    producto.setStock(nuevoStock);
                    Log.d("ProductoAdapter", "📦 Stock actualizado en adapter - " +
                            producto.getNombre() + ": " + stockAnterior + " → " + nuevoStock);
                    break;
                }
            }
            notifyDataSetChanged();
        }
    }

    // ✅ MÉTODO PARA OBTENER UN PRODUCTO POR ID
    public Producto obtenerProductoPorId(int idProducto) {
        if (listaProductos != null) {
            for (Producto producto : listaProductos) {
                if (producto.getIdProducto() == idProducto) {
                    return producto;
                }
            }
        }
        return null;
    }
}