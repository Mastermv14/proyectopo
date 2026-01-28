package com.example.punto_de_venta_jv;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.punto_de_venta_jv.models.Producto;
import java.util.ArrayList;
import java.util.List;

public class ProductoAdapter extends RecyclerView.Adapter<ProductoAdapter.ProductoViewHolder> {

    private List<Producto> listaProductos;
    private OnProductoClickListener listener;
    private int modoVista;

    public interface OnProductoClickListener {
        void onEditarClick(Producto producto);
        void onEliminarClick(Producto producto);
        void onProductoClick(Producto producto);
    }

    public ProductoAdapter(List<Producto> listaProductos, OnProductoClickListener listener) {
        this.listaProductos = listaProductos != null ? listaProductos : new ArrayList<>();
        this.listener = listener;
        this.modoVista = ModoVista.GESTION_COMPLETA;
    }

    public ProductoAdapter(List<Producto> listaProductos, OnProductoClickListener listener, int modoVista) {
        this.listaProductos = listaProductos != null ? listaProductos : new ArrayList<>();
        this.listener = listener;
        this.modoVista = modoVista;
    }

    @NonNull
    @Override
    public ProductoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // ✅ TODAS las pantallas usan el mismo layout base
        int layoutRes = R.layout.item_producto;

        View view = LayoutInflater.from(parent.getContext())
                .inflate(layoutRes, parent, false);
        return new ProductoViewHolder(view, modoVista);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductoViewHolder holder, int position) {
        holder.bind(listaProductos.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return listaProductos.size();
    }

    public void actualizarLista(List<Producto> nuevosProductos) {
        this.listaProductos = nuevosProductos != null ? nuevosProductos : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void filtrar(List<Producto> productosFiltrados) {
        this.listaProductos = productosFiltrados != null ? productosFiltrados : new ArrayList<>();
        notifyDataSetChanged();
    }

    public static class ModoVista {
        public static final int GESTION_COMPLETA = 0;
        public static final int SOLO_LECTURA = 1;
        public static final int SELECCION_VENTA = 2;
        public static final int AJUSTE_STOCK = 3;
    }

    public class ProductoViewHolder extends RecyclerView.ViewHolder {
        private TextView tvNombreProducto, tvPrecioProducto, tvCategoriaProducto,
                tvStockProducto, tvCodigoBarras;
        private Button btnEditar, btnEliminar;
        private int modoVista;
        private View itemView;

        public ProductoViewHolder(@NonNull View itemView, int modoVista) {
            super(itemView);
            this.modoVista = modoVista;
            this.itemView = itemView;

            // ✅ Inicializar TODOS los elementos que existen en item_producto.xml
            tvNombreProducto = itemView.findViewById(R.id.tvNombreProducto);
            tvPrecioProducto = itemView.findViewById(R.id.tvPrecioProducto);
            tvCategoriaProducto = itemView.findViewById(R.id.tvCategoriaProducto);
            tvStockProducto = itemView.findViewById(R.id.tvStockProducto);
            tvCodigoBarras = itemView.findViewById(R.id.tvCodigoBarras);
            btnEditar = itemView.findViewById(R.id.btnEditarProducto);
            btnEliminar = itemView.findViewById(R.id.btnEliminarProducto);
        }

        public void bind(Producto producto, OnProductoClickListener listener) {
            // ✅ DATOS COMUNES para TODAS las pantallas
            tvNombreProducto.setText(producto.getNombre());

            double precio = producto.getPrecioVenta() > 0 ? producto.getPrecioVenta() : producto.getPrecio();
            tvPrecioProducto.setText(String.format("$%.2f", precio));

            tvCategoriaProducto.setText(producto.getCategoria() != null ? producto.getCategoria() : "General");
            tvStockProducto.setText("Stock: " + producto.getStock());

            String codigo = producto.getCodigo() != null ? producto.getCodigo() :
                    (producto.getCodigoBarras() != null ? producto.getCodigoBarras() : "N/A");
            tvCodigoBarras.setText("Código: " + codigo);

            // ✅ CONFIGURACIÓN ESPECÍFICA POR MODO (sin afectar otras pantallas)
            if (modoVista == ModoVista.AJUSTE_STOCK) {
                // 🎯 MODO AJUSTE STOCK - Cambios VISUALES únicamente
                configurarModoAjusteStock(producto, listener);
            }
            else if (modoVista == ModoVista.SELECCION_VENTA) {
                // 🛒 MODO SELECCIÓN VENTA - Mantener como está
                configurarModoSeleccionVenta(producto, listener);
            }
            else {
                // 📋 MODOS GESTIÓN (0, 1) - Mantener funcionamiento original
                configurarModoGestion(producto, listener);
            }
        }

        // ✅ MÉTODO PARA AJUSTE STOCK - SOLO CAMBIOS VISUALES
        // En ProductoAdapter.java - MEJORA el método configurarModoAjusteStock:
        private void configurarModoAjusteStock(Producto producto, OnProductoClickListener listener) {
            int stock = producto.getStock();
            int stockMinimo = producto.getStockMinimo();
            int posicion = getAdapterPosition();

            // ✅ CALCULAR SUGERENCIA INTELIGENTE
            int sugerenciaStock = calcularSugerenciaStock(stock, stockMinimo);
            int faltanteParaMinimo = Math.max(0, stockMinimo - stock);

            // 1️⃣ MOSTRAR PRIORIDAD EN EL NOMBRE (sin TextView adicional)
            String nombreConPrioridad;
            int prioridad = posicion + 1;

            if (stock == 0) {
                nombreConPrioridad = String.format("🔥 #%d %s", prioridad, producto.getNombre());
            } else if (stock <= stockMinimo) {
                nombreConPrioridad = String.format("⚠️ #%d %s", prioridad, producto.getNombre());
            } else {
                nombreConPrioridad = String.format("📊 #%d %s", prioridad, producto.getNombre());
            }

            tvNombreProducto.setText(nombreConPrioridad);

            // 2️⃣ MOSTRAR STOCK CON SUGERENCIA
            String stockText;
            int colorStock;

            if (stock == 0) {
                // AGOTADO - Urgencia máxima
                stockText = String.format("🅾️ AGOTADO\nSugerido: +%d", sugerenciaStock);
                colorStock = 0xFFFF0000; // Rojo
                itemView.setBackgroundColor(0xFFFFEBEE); // Fondo rojo claro

                // Nombre en rojo y negrita
                tvNombreProducto.setTextColor(0xFFD32F2F);
                tvNombreProducto.setTypeface(tvNombreProducto.getTypeface(),
                        android.graphics.Typeface.BOLD);

            } else if (stock <= stockMinimo) {
                // BAJO STOCK - Urgencia media
                int faltante = stockMinimo - stock;
                stockText = String.format("⚠️ %d (Mín: %d)\nFaltan: %d | Sug: +%d",
                        stock, stockMinimo, faltante, sugerenciaStock);
                colorStock = 0xFFFF9800; // Naranja
                itemView.setBackgroundColor(0xFFFFF3E0); // Fondo naranja claro

                // Nombre en naranja y negrita
                tvNombreProducto.setTextColor(0xFFF57C00);
                tvNombreProducto.setTypeface(tvNombreProducto.getTypeface(),
                        android.graphics.Typeface.BOLD);

            } else if (stock <= stockMinimo * 2) {
                // STOCK NORMAL pero no alto
                stockText = String.format("📊 %d unidades\nSugerido: +%d", stock, sugerenciaStock);
                colorStock = 0xFF2196F3; // Azul
                itemView.setBackgroundColor(0xFFE3F2FD); // Fondo azul claro

                // Nombre normal
                tvNombreProducto.setTextColor(0xFF000000);
                tvNombreProducto.setTypeface(tvNombreProducto.getTypeface(),
                        android.graphics.Typeface.NORMAL);

            } else {
                // STOCK SUFICIENTE
                stockText = String.format("✅ %d unidades\nSugerido: +%d", stock, sugerenciaStock);
                colorStock = 0xFF4CAF50; // Verde
                itemView.setBackgroundColor(0xFFE8F5E9); // Fondo verde claro

                // Nombre normal
                tvNombreProducto.setTextColor(0xFF000000);
                tvNombreProducto.setTypeface(tvNombreProducto.getTypeface(),
                        android.graphics.Typeface.NORMAL);
            }

            tvStockProducto.setText(stockText);
            tvStockProducto.setTextColor(colorStock);

            // 3️⃣ MOSTRAR INFORMACIÓN DE FALTANTE EN CATEGORÍA
            if (tvCategoriaProducto != null) {
                String categoria = producto.getCategoria() != null ? producto.getCategoria() : "General";

                if (stock == 0) {
                    tvCategoriaProducto.setText(String.format("%s | 🅾️ COMPLETAMENTE AGOTADO", categoria));
                    tvCategoriaProducto.setTextColor(0xFFD32F2F);
                } else if (stock <= stockMinimo) {
                    int faltante = stockMinimo - stock;
                    tvCategoriaProducto.setText(String.format("%s | ⚠️ Faltan %d para mínimo", categoria, faltante));
                    tvCategoriaProducto.setTextColor(0xFFF57C00);
                } else {
                    tvCategoriaProducto.setText(categoria);
                    tvCategoriaProducto.setTextColor(0xFF666666);
                }
            }

            // 4️⃣ MOSTRAR SUGERENCIA EN CÓDIGO DE BARRAS
            if (tvCodigoBarras != null) {
                String codigo = producto.getCodigo() != null ? producto.getCodigo() :
                        (producto.getCodigoBarras() != null ? producto.getCodigoBarras() : "N/A");

                String infoSugerencia;
                if (sugerenciaStock > 50) {
                    infoSugerencia = String.format("📋 %s | 📦 SURTIR %d UNIDADES", codigo, sugerenciaStock);
                } else if (sugerenciaStock > 20) {
                    infoSugerencia = String.format("📋 %s | 📥 Agregar %d unidades", codigo, sugerenciaStock);
                } else {
                    infoSugerencia = String.format("📋 %s | ➕ %d unidades", codigo, sugerenciaStock);
                }

                tvCodigoBarras.setText(infoSugerencia);
            }

            // 5️⃣ OCULTAR BOTONES
            btnEditar.setVisibility(View.GONE);
            btnEliminar.setVisibility(View.GONE);

            // 6️⃣ GUARDAR SUGERENCIA COMO TAG
            itemView.setTag(sugerenciaStock);

            // 7️⃣ CLICK LISTENER
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onProductoClick(producto);
                }
            });
        }

        // ✅ MÉTODO PARA CALCULAR SUGERENCIA (MANTENER IGUAL)
        private int calcularSugerenciaStock(int stockActual, int stockMinimo) {
            if (stockActual == 0) {
                // Si está agotado: stock mínimo + 50% extra
                return (int) Math.ceil(stockMinimo * 1.5);
            } else if (stockActual <= stockMinimo) {
                // Si está bajo stock: calcular para llegar al mínimo + 25% extra
                int faltante = stockMinimo - stockActual;
                return (int) Math.ceil(faltante * 1.25);
            } else if (stockActual <= stockMinimo * 2) {
                // Si tiene stock pero no mucho: sugerir 25% del mínimo
                return (int) Math.ceil(stockMinimo * 0.25);
            } else {
                // Si tiene buen stock: sugerir solo 10 unidades para mantener
                return Math.max(10, (int) Math.ceil(stockMinimo * 0.1));
            }
        }


        // ✅ MÉTODO PARA GENERAR BARRA DE PROGRESO VISUAL
        private String generarBarraProgreso(double porcentaje) {
            int barras = (int) (porcentaje / 10);
            StringBuilder progreso = new StringBuilder();

            if (porcentaje <= 25) {
                progreso.append("▁▁▁▁▁▁▁▁▁▁"); // Rojo
            } else if (porcentaje <= 50) {
                progreso.append("▅▅▅▅▅▅▅▅▅▅"); // Naranja
            } else if (porcentaje <= 75) {
                progreso.append("▇▇▇▇▇▇▇▇▇▇"); // Azul
            } else {
                progreso.append("██████████"); // Verde
            }

            return String.format("%.0f%% %s", porcentaje, progreso.toString());
        }

        // ✅ MÉTODO PARA SELECCIÓN VENTA - SIN CAMBIOS
        private void configurarModoSeleccionVenta(Producto producto, OnProductoClickListener listener) {
            // Stock normal
            tvStockProducto.setTextColor(0xFF2196F3); // Azul

            // Ocultar botones
            btnEditar.setVisibility(View.GONE);
            btnEliminar.setVisibility(View.GONE);

            // Fondo normal
            itemView.setBackgroundColor(0xFFFFFFFF); // Blanco

            // Click listener
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onProductoClick(producto);
                }
            });
        }

        // ✅ MÉTODO PARA GESTIÓN - COMPORTAMIENTO ORIGINAL
        private void configurarModoGestion(Producto producto, OnProductoClickListener listener) {
            // Stock normal
            tvStockProducto.setTextColor(0xFF000000); // Negro

            // Fondo normal
            itemView.setBackgroundColor(0xFFFFFFFF); // Blanco

            // Configurar botones según modo
            if (modoVista == ModoVista.GESTION_COMPLETA) {
                btnEditar.setVisibility(View.VISIBLE);
                btnEliminar.setVisibility(View.VISIBLE);

                btnEditar.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onEditarClick(producto);
                    }
                });

                btnEliminar.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onEliminarClick(producto);
                    }
                });

                // No hacer click en item cuando hay botones
                itemView.setOnClickListener(null);
            } else {
                // Modo solo lectura
                btnEditar.setVisibility(View.GONE);
                btnEliminar.setVisibility(View.GONE);

                // Permitir click en item
                itemView.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onProductoClick(producto);
                    }
                });
            }
        }
    }
}


