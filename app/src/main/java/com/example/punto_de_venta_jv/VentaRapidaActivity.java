package com.example.punto_de_venta_jv;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.punto_de_venta_jv.daos.ProductoDAO;
import com.example.punto_de_venta_jv.daos.VentaDAO;
import com.example.punto_de_venta_jv.models.DetalleVenta;
import com.example.punto_de_venta_jv.models.ItemCarrito;
import com.example.punto_de_venta_jv.models.Producto;
import com.example.punto_de_venta_jv.models.Venta;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class VentaRapidaActivity extends AppCompatActivity implements CarritoVentaAdapter.OnItemCarritoClickListener {

    private static final String TAG = "VentaRapidaActivity";

    // Views
    private EditText etCodigoProducto;
    private TextView tvNombreProducto, tvCodigoProducto, tvStock, tvPrecio, tvCantidad, tvTotal;
    private MaterialButton btnBuscar, btnAgregar, btnCancelar, btnFinalizar;
    private View cardProducto;
    private RecyclerView recyclerViewCarrito;

    // Data
    private ProductoDAO productoDAO;
    private VentaDAO ventaDAO;
    private CarritoVentaAdapter carritoAdapter;
    private List<ItemCarrito> carrito;
    private Producto productoActual;
    private int cantidadActual = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_venta_rapida);

        Log.d(TAG, "🚀 ========== INICIANDO VENTA RÁPIDA ==========");

        // Inicializar DAOs
        productoDAO = new ProductoDAO(this);
        ventaDAO = new VentaDAO(this);
        carrito = new ArrayList<>();

        inicializarVistas();
        configurarEventos();
        configurarCarrito();

        Log.d(TAG, "✅ ========== VENTA RÁPIDA INICIALIZADA ==========");
    }

    private void inicializarVistas() {
        Log.d(TAG, "🔄 INICIALIZANDO VISTAS...");

        // Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                Log.d(TAG, "✅ Toolbar configurada");
            }
        } else {
            Log.e(TAG, "❌ Toolbar NO encontrada");
        }

        // Views principales
        etCodigoProducto = findViewById(R.id.etCodigoProducto);
        tvNombreProducto = findViewById(R.id.tvNombreProducto);
        tvCodigoProducto = findViewById(R.id.tvCodigoProducto);
        tvStock = findViewById(R.id.tvStock);
        tvPrecio = findViewById(R.id.tvPrecio);
        tvCantidad = findViewById(R.id.tvCantidad);
        tvTotal = findViewById(R.id.tvTotal);
        btnBuscar = findViewById(R.id.btnBuscar);
        btnAgregar = findViewById(R.id.btnAgregar);
        btnCancelar = findViewById(R.id.btnCancelar);
        btnFinalizar = findViewById(R.id.btnFinalizar);
        cardProducto = findViewById(R.id.cardProducto);
        recyclerViewCarrito = findViewById(R.id.recyclerViewCarrito);

        Log.d(TAG, "✅ Vistas inicializadas");
    }

    private void configurarCarrito() {
        Log.d(TAG, "🛒 CONFIGURANDO CARRITO...");

        carritoAdapter = new CarritoVentaAdapter(carrito, this);

        if (recyclerViewCarrito != null) {
            recyclerViewCarrito.setLayoutManager(new LinearLayoutManager(this));
            recyclerViewCarrito.setAdapter(carritoAdapter);
            recyclerViewCarrito.setVisibility(View.GONE);
            Log.d(TAG, "✅ RecyclerView configurado y oculto");
        }
    }

    private void configurarEventos() {
        Log.d(TAG, "⚙️ CONFIGURANDO EVENTOS...");

        // Botón buscar
        if (btnBuscar != null) {
            btnBuscar.setOnClickListener(v -> {
                Log.d(TAG, "🎯 BOTÓN BUSCAR CLICKEADO");
                buscarProducto();
            });
        }

        // Botones de cantidad
        View btnMenos = findViewById(R.id.btnMenos);
        View btnMas = findViewById(R.id.btnMas);

        if (btnMenos != null) {
            btnMenos.setOnClickListener(v -> {
                Log.d(TAG, "🎯 Botón Menos clickeado");
                disminuirCantidad();
            });
        }

        if (btnMas != null) {
            btnMas.setOnClickListener(v -> {
                Log.d(TAG, "🎯 Botón Mas clickeado");
                aumentarCantidad();
            });
        }

        // Botón agregar al carrito
        if (btnAgregar != null) {
            btnAgregar.setOnClickListener(v -> {
                Log.d(TAG, "🎯 BOTÓN AGREGAR CLICKEADO");
                agregarAlCarrito();
            });
        }

        // Botones de acción
        if (btnCancelar != null) {
            btnCancelar.setOnClickListener(v -> {
                Log.d(TAG, "🎯 Botón Cancelar clickeado");
                cancelarVenta();
            });
        }

        if (btnFinalizar != null) {
            btnFinalizar.setOnClickListener(v -> {
                Log.d(TAG, "🎯 Botón Finalizar clickeado");
                finalizarVenta();
            });
        }

        Log.d(TAG, "✅ Todos los eventos configurados");
    }

    private void buscarProducto() {
        String busqueda = etCodigoProducto.getText().toString().trim();

        if (busqueda.isEmpty()) {
            Toast.makeText(this, "Ingresa un código o nombre de producto", Toast.LENGTH_SHORT).show();
            return;
        }

        Log.d(TAG, "🔍 INICIANDO BÚSQUEDA: '" + busqueda + "'");

        Producto producto = buscarProductoEnBD(busqueda);

        if (producto != null) {
            mostrarProductoEncontrado(producto);
        } else {
            Log.d(TAG, "❌ Producto NO encontrado");
            ocultarProducto();
            Toast.makeText(this, "Producto no encontrado: " + busqueda, Toast.LENGTH_LONG).show();
        }
    }

    private Producto buscarProductoEnBD(String busqueda) {
        Log.d(TAG, "🔍 BUSCANDO EN BD: '" + busqueda + "'");

        try {
            Log.d(TAG, "🔍 BUSCANDO POR CÓDIGO...");
            Producto producto = productoDAO.obtenerProductoPorCodigo(busqueda);
            if (producto != null) {
                Log.d(TAG, "✅ Encontrado por CÓDIGO: " + producto.getCodigo());
                return producto;
            }

            Log.d(TAG, "🔍 BUSCANDO POR NOMBRE...");
            producto = productoDAO.buscarPorNombre(busqueda);
            if (producto != null) {
                Log.d(TAG, "✅ Encontrado por NOMBRE: " + producto.getNombre());
                return producto;
            }

            Log.d(TAG, "🔍 BUSCANDO POR ID...");
            try {
                int idBuscado = Integer.parseInt(busqueda);
                producto = productoDAO.obtenerProductoPorId(idBuscado);
                if (producto != null) {
                    Log.d(TAG, "✅ Encontrado por ID: " + producto.getIdProducto());
                    return producto;
                }
            } catch (NumberFormatException e) {
                Log.d(TAG, "🔢 Búsqueda no es un número: " + busqueda);
            }

        } catch (Exception e) {
            Log.e(TAG, "❌ Error buscando en BD: " + e.getMessage());
        }

        Log.d(TAG, "❌ No se encontró producto con: '" + busqueda + "'");
        return null;
    }

    private void mostrarProductoEncontrado(Producto producto) {
        Log.d(TAG, "🎯 MOSTRANDO PRODUCTO ENCONTRADO");
        Log.d(TAG, "📦 INFORMACIÓN DEL PRODUCTO:");
        Log.d(TAG, "   Nombre: " + producto.getNombre());
        Log.d(TAG, "   Stock: " + producto.getStock());
        Log.d(TAG, "   Precio: " + producto.getPrecio());

        productoActual = producto;
        cantidadActual = 1;

        // Asignar valores a las vistas
        if (tvNombreProducto != null) {
            tvNombreProducto.setText(producto.getNombre());
        }
        if (tvCodigoProducto != null) {
            tvCodigoProducto.setText("Código: " + producto.getCodigo());
        }
        if (tvStock != null) {
            tvStock.setText("Stock: " + producto.getStock());
        }
        if (tvPrecio != null) {
            tvPrecio.setText(String.format("$%.2f", producto.getPrecio()));
        }
        if (tvCantidad != null) {
            tvCantidad.setText("1");
        }

        // Mostrar card y habilitar botón
        if (cardProducto != null) {
            cardProducto.setVisibility(View.VISIBLE);
        }

        if (btnAgregar != null) {
            btnAgregar.setEnabled(true);
        }

        Log.d(TAG, "✅ PRODUCTO MOSTRADO CORRECTAMENTE");
    }

    private void ocultarProducto() {
        Log.d(TAG, "👻 OCULTANDO PRODUCTO");

        if (cardProducto != null) {
            cardProducto.setVisibility(View.GONE);
        }
        productoActual = null;
        if (btnAgregar != null) {
            btnAgregar.setEnabled(false);
        }
    }

    private void aumentarCantidad() {
        Log.d(TAG, "➕ AUMENTANDO CANTIDAD");

        if (productoActual != null && cantidadActual < productoActual.getStock()) {
            cantidadActual++;
            if (tvCantidad != null) {
                tvCantidad.setText(String.valueOf(cantidadActual));
            }
        } else {
            Toast.makeText(this, "No hay suficiente stock", Toast.LENGTH_SHORT).show();
        }
    }

    private void disminuirCantidad() {
        Log.d(TAG, "➖ DISMINUYENDO CANTIDAD");

        if (cantidadActual > 1) {
            cantidadActual--;
            if (tvCantidad != null) {
                tvCantidad.setText(String.valueOf(cantidadActual));
            }
        }
    }

    private void agregarAlCarrito() {
        Log.d(TAG, "=== AGREGAR AL CARRITO INICIADO ===");

        try {
            if (productoActual == null) {
                Toast.makeText(this, "Selecciona un producto primero", Toast.LENGTH_SHORT).show();
                return;
            }

            // Verificar stock
            if (productoActual.getStock() < cantidadActual) {
                Toast.makeText(this, "Stock insuficiente. Disponible: " + productoActual.getStock(), Toast.LENGTH_SHORT).show();
                return;
            }

            // Buscar si el producto ya está en el carrito
            boolean productoExistente = false;
            for (ItemCarrito item : carrito) {
                if (item.getProducto().getIdProducto() == productoActual.getIdProducto()) {
                    int nuevaCantidad = item.getCantidad() + cantidadActual;
                    if (nuevaCantidad <= productoActual.getStock()) {
                        item.setCantidad(nuevaCantidad);
                        Log.d(TAG, "✅ Cantidad actualizada: " + productoActual.getNombre() + " x" + nuevaCantidad);
                    } else {
                        Toast.makeText(this, "Stock insuficiente. Máximo: " + productoActual.getStock(), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    productoExistente = true;
                    break;
                }
            }

            // Si es un producto nuevo, agregarlo al carrito
            if (!productoExistente) {
                ItemCarrito nuevoItem = new ItemCarrito(productoActual, cantidadActual);
                carrito.add(nuevoItem);
                Log.d(TAG, "✅ Nuevo producto agregado: " + productoActual.getNombre() + " x" + cantidadActual);
            }

            actualizarCarrito();
            limpiarBusqueda();

            Toast.makeText(this,
                    productoActual.getNombre() + " x" + cantidadActual + " agregado al carrito",
                    Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Log.e(TAG, "❌ ERROR: " + e.getMessage(), e);
            Toast.makeText(this, "Error al agregar producto: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void finalizarVenta() {
        Log.d(TAG, "💰 FINALIZANDO VENTA EN BD");

        if (carrito.isEmpty()) {
            Toast.makeText(this, "No hay productos en la venta", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            // ✅ CALCULAR TOTAL SIN IVA
            double total = 0;
            for (ItemCarrito item : carrito) {
                total += item.getSubtotal();
            }

            // ✅ CREAR OBJETO VENTA SIN IVA
            Venta venta = new Venta();
            venta.setIdUsuario(1);
            venta.setIdCliente(1);
            venta.setSubtotal(total);
            venta.setIva(0.0); // IVA CERO
            venta.setTotal(total);
            venta.setEfectivo(total);
            venta.setCambio(0.0);
            venta.setMetodoPago("efectivo");

            // ✅ INSERTAR VENTA EN BD
            long idVenta = ventaDAO.insertarVenta(venta);

            if (idVenta != -1) {
                Log.d(TAG, "✅ Venta guardada con ID: " + idVenta);

                // ✅ INSERTAR DETALLES Y ACTUALIZAR STOCK
                boolean exito = true;
                for (ItemCarrito item : carrito) {
                    DetalleVenta detalle = new DetalleVenta();
                    detalle.setIdVenta((int) idVenta);
                    detalle.setIdProducto(item.getProducto().getIdProducto());
                    detalle.setCantidad(item.getCantidad());
                    detalle.setPrecioUnitario(item.getProducto().getPrecio());
                    detalle.setImporte(item.getSubtotal());

                    long idDetalle = ventaDAO.insertarDetalleVenta(detalle);

                    if (idDetalle != -1) {
                        // ✅✅✅ ACTUALIZAR STOCK USANDO ProductoDAO (CORRECTO)
                        boolean stockActualizado = productoDAO.actualizarStock(
                                item.getProducto().getIdProducto(),
                                item.getCantidad()
                        );

                        if (stockActualizado) {
                            Log.d(TAG, "✅ Stock actualizado para: " + item.getProducto().getNombre() +
                                    " - Cantidad vendida: " + item.getCantidad());

                            // Actualizar el producto en memoria
                            int nuevoStock = item.getProducto().getStock() - item.getCantidad();
                            item.getProducto().setStock(nuevoStock);

                        } else {
                            Log.e(TAG, "❌ Error actualizando stock para: " + item.getProducto().getNombre());
                            exito = false;
                        }
                    } else {
                        Log.e(TAG, "❌ Error insertando detalle para: " + item.getProducto().getNombre());
                        exito = false;
                    }
                }

                if (exito) {
                    // Mostrar resumen exitoso
                    mostrarResumenVenta(venta, total);
                    Log.d(TAG, "💰 VENTA FINALIZADA EXITOSAMENTE - TOTAL: $" + total);

                } else {
                    // ✅ REVERTIR LA VENTA SI HUBO ERRORES
                    ventaDAO.eliminarVenta((int) idVenta);
                    Toast.makeText(this, "Error al procesar la venta. Se ha cancelado.", Toast.LENGTH_LONG).show();
                    Log.e(TAG, "❌ Venta revertida por errores en el procesamiento");
                }

            } else {
                Toast.makeText(this, "Error al guardar la venta", Toast.LENGTH_SHORT).show();
                Log.e(TAG, "❌ Error insertando venta en BD");
            }

        } catch (Exception e) {
            Log.e(TAG, "❌ ERROR CRÍTICO AL FINALIZAR VENTA: " + e.getMessage(), e);
            Toast.makeText(this, "Error crítico: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    // ✅ MÉTODO PARA MOSTRAR RESUMEN DE VENTA
    private void mostrarResumenVenta(Venta venta, double total) {
        try {
            StringBuilder resumen = new StringBuilder();
            resumen.append("🎉 VENTA COMPLETADA 🎉\n\n");

            // Información de la venta
            resumen.append("📋 Folio: ").append(venta.getFolio()).append("\n");
            resumen.append("📅 Fecha: ").append(new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date())).append("\n\n");

            // Productos vendidos
            resumen.append("📦 PRODUCTOS VENDIDOS:\n");
            for (ItemCarrito item : carrito) {
                resumen.append("• ")
                        .append(item.getProducto().getNombre())
                        .append(" x").append(item.getCantidad())
                        .append(" = $").append(String.format("%.2f", item.getSubtotal()))
                        .append("\n");
            }

            // Totales
            resumen.append("\n💰 TOTAL: $").append(String.format("%.2f", total));

            // Información de pago
            resumen.append("\n\n💳 Método de Pago: ").append(venta.getMetodoPago());
            resumen.append("\n💵 Efectivo: $").append(String.format("%.2f", venta.getEfectivo()));
            resumen.append("\n🔄 Cambio: $").append(String.format("%.2f", venta.getCambio()));

            // Mostrar diálogo
            new android.app.AlertDialog.Builder(this)
                    .setTitle("Venta Exitosa")
                    .setMessage(resumen.toString())
                    .setPositiveButton("Aceptar", (dialog, which) -> {
                        // Limpiar todo después de aceptar
                        limpiarDespuesDeVenta();
                    })
                    .setCancelable(false)
                    .show();

            Log.d(TAG, "✅ Resumen de venta mostrado - Folio: " + venta.getFolio());

        } catch (Exception e) {
            Log.e(TAG, "❌ Error mostrando resumen de venta: " + e.getMessage());
            // Fallback: mostrar mensaje simple
            Toast.makeText(this, "Venta completada - Total: $" + total, Toast.LENGTH_LONG).show();
            limpiarDespuesDeVenta();
        }
    }

    // ✅ MÉTODO PARA LIMPIAR DESPUÉS DE VENTA EXITOSA
    private void limpiarDespuesDeVenta() {
        carrito.clear();
        actualizarCarrito();
        limpiarBusqueda();
        Log.d(TAG, "🧹 Interfaz limpiada después de venta exitosa");
    }
    private void limpiarBusqueda() {
        Log.d(TAG, "🧹 LIMPIANDO BÚSQUEDA");

        if (etCodigoProducto != null) {
            etCodigoProducto.setText("");
        }
        ocultarProducto();
        cantidadActual = 1;
    }

    private void actualizarCarrito() {
        Log.d(TAG, "🔄 ACTUALIZANDO CARRITO");
        Log.d(TAG, "📊 carrito size: " + carrito.size());

        // Actualizar adaptador
        if (carritoAdapter != null) {
            carritoAdapter.actualizarLista(carrito);
        }

        // Mostrar/ocultar RecyclerView
        if (recyclerViewCarrito != null) {
            if (carrito.isEmpty()) {
                recyclerViewCarrito.setVisibility(View.GONE);
            } else {
                recyclerViewCarrito.setVisibility(View.VISIBLE);
            }
        }

        // Calcular total
        double total = calcularTotalCarrito();

        if (tvTotal != null) {
            tvTotal.setText(String.format("$%.2f", total));
        }

        // Habilitar/deshabilitar botón finalizar
        if (btnFinalizar != null) {
            btnFinalizar.setEnabled(!carrito.isEmpty());
        }
    }

    private double calcularTotalCarrito() {
        double total = 0;
        for (ItemCarrito item : carrito) {
            total += item.getSubtotal();
        }
        return total;
    }

    @Override
    public void onEliminarClick(int position) {
        Log.d(TAG, "🗑️ ELIMINANDO ITEM DEL CARRITO - Posición: " + position);

        if (position >= 0 && position < carrito.size()) {
            String nombreProducto = carrito.get(position).getProducto().getNombre();
            carrito.remove(position);
            actualizarCarrito();
            Toast.makeText(this, "Producto eliminado: " + nombreProducto, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onCantidadChange(int position, int nuevaCantidad) {
        Log.d(TAG, "🔢 CAMBIANDO CANTIDAD - Posición: " + position + ", Nueva cantidad: " + nuevaCantidad);

        if (position >= 0 && position < carrito.size()) {
            ItemCarrito item = carrito.get(position);
            if (nuevaCantidad <= item.getProducto().getStock()) {
                item.setCantidad(nuevaCantidad);
                actualizarCarrito();
            } else {
                Toast.makeText(this, "Stock insuficiente", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void cancelarVenta() {
        Log.d(TAG, "❌ CANCELANDO VENTA");

        if (!carrito.isEmpty()) {
            new android.app.AlertDialog.Builder(this)
                    .setTitle("Cancelar Venta")
                    .setMessage("¿Estás seguro de cancelar esta venta? Se perderán todos los productos.")
                    .setPositiveButton("Sí, cancelar", (dialog, which) -> {
                        finish();
                    })
                    .setNegativeButton("Continuar", null)
                    .show();
        } else {
            finish();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        cancelarVenta();
        return true;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (productoDAO != null) {
            productoDAO.cerrar();
        }
        Log.d(TAG, "🔚 onDestroy - VentaRapidaActivity finalizada");
    }
}