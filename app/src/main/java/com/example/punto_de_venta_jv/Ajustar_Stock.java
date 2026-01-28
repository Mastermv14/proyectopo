package com.example.punto_de_venta_jv;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.punto_de_venta_jv.daos.MovimientoStockDAO;
import com.example.punto_de_venta_jv.daos.ProductoDAO;
import com.example.punto_de_venta_jv.models.MovimientoStock;
import com.example.punto_de_venta_jv.models.Producto;

import java.util.ArrayList;
import java.util.List;

public class Ajustar_Stock extends AppCompatActivity {

    private static final String TAG = "AjustarStockActivity";

    // Variables para las vistas
    private EditText etBuscarProducto, etCantidad;
    private Button btnBuscar, btnActualizarStock, btnSalir, btnVerProductosBajoStock;
    private TextView tvNombreProducto, tvStockActual, tvPrecioProducto, tvStockResultante, tvMensaje;
    private LinearLayout layoutInfoProducto, layoutAjusteStock, layoutListaProductos;
    private RadioGroup radioGroupTipoAjuste;
    private RecyclerView recyclerViewProductos;

    // DAOs
    private ProductoDAO productoDAO;
    private MovimientoStockDAO movimientoStockDAO;

    // Variables para el producto seleccionado
    private Producto productoSeleccionado;
    private int stockActual = 0;

    // Adapter para la lista
    private ProductoAdapter adapter;
    private List<Producto> listaProductosBajoStock;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_ajustar_stock);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Log.d(TAG, "📊 Iniciando Ajustar Stock - Modo Surtir");

        // Inicializar DAOs
        productoDAO = new ProductoDAO(this);
        movimientoStockDAO = new MovimientoStockDAO(this);

        // Inicializar vistas
        inicializarVistas();

        // Configurar eventos
        configurarEventos();

        // Cargar productos que necesitan surtir al iniciar
        cargarProductosNecesitanSurtir();

        Log.d(TAG, "✅ Ajustar_Stock inicializada correctamente");
    }

    private void inicializarVistas() {
        Log.d(TAG, "🔍 Inicializando vistas...");

        // Buscar vistas principales
        etBuscarProducto = findViewById(R.id.etBuscarProducto);
        btnBuscar = findViewById(R.id.btnBuscar);
        btnVerProductosBajoStock = findViewById(R.id.btnVerProductosBajoStock); // NUEVO BOTÓN
        layoutInfoProducto = findViewById(R.id.layoutInfoProducto);
        layoutAjusteStock = findViewById(R.id.layoutAjusteStock);
        layoutListaProductos = findViewById(R.id.layoutListaProductos); // NUEVO LAYOUT

        // Información del producto
        tvNombreProducto = findViewById(R.id.tvNombreProducto);
        tvStockActual = findViewById(R.id.tvStockActual);
        tvPrecioProducto = findViewById(R.id.tvPrecioProducto);

        // Ajuste de stock
        etCantidad = findViewById(R.id.etCantidad);
        tvStockResultante = findViewById(R.id.tvStockResultante);
        radioGroupTipoAjuste = findViewById(R.id.radioGroupTipoAjuste);

        // BOTONES PRINCIPALES
        btnActualizarStock = findViewById(R.id.btnActualizarStock);
        btnSalir = findViewById(R.id.btnSalir);

        // Mensaje
        tvMensaje = findViewById(R.id.tvMensaje);

        // RecyclerView para mostrar productos
        recyclerViewProductos = findViewById(R.id.recyclerViewProductos);
        if (recyclerViewProductos != null) {
            recyclerViewProductos.setLayoutManager(new LinearLayoutManager(this));
            Log.d(TAG, "✅ RecyclerView configurado");
        }

        // Verificar que todas las vistas se encontraron
        verificarVistasEncontradas();
    }

    private void verificarVistasEncontradas() {
        Log.d(TAG, "✅ VISTAS ENCONTRADAS:");

        // Listar todas las vistas encontradas
        if (etBuscarProducto != null) Log.d(TAG, "✅ etBuscarProducto");
        if (btnBuscar != null) Log.d(TAG, "✅ btnBuscar");
        if (btnVerProductosBajoStock != null) Log.d(TAG, "✅ btnVerProductosBajoStock");
        if (recyclerViewProductos != null) Log.d(TAG, "✅ recyclerViewProductos");

        if (radioGroupTipoAjuste != null) {
            Log.d(TAG, "✅ radioGroupTipoAjuste");
        }

        if (btnActualizarStock != null) {
            Log.d(TAG, "🎯 ✅ btnActualizarStock - ENCONTRADO!");
        }
    }

    private void configurarEventos() {
        // Buscar producto
        btnBuscar.setOnClickListener(v -> buscarProducto());

        // Botón para ver productos bajo stock
        if (btnVerProductosBajoStock != null) {
            btnVerProductosBajoStock.setOnClickListener(v -> {
                Log.d(TAG, "📦 Mostrando productos que necesitan surtir");
                cargarProductosNecesitanSurtir();
            });
        }

        // Cambio en tipo de ajuste
        radioGroupTipoAjuste.setOnCheckedChangeListener((group, checkedId) -> {
            Log.d(TAG, "📻 RADIOBUTTON CAMBIADO - Checked ID: " + checkedId);
            calcularStockResultante();
        });

        // Cambio en cantidad
        etCantidad.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                calcularStockResultante();
            }
        });

        // También calcular cuando el texto cambia
        etCantidad.setOnKeyListener((v, keyCode, event) -> {
            etCantidad.postDelayed(this::calcularStockResultante, 100);
            return false;
        });

        // BOTÓN ACTUALIZAR STOCK
        btnActualizarStock.setOnClickListener(v -> {
            Log.d(TAG, "🎯 BOTÓN ACTUALIZAR STOCK PRESIONADO");
            aplicarAjuste();
        });

        // BOTÓN SALIR
        btnSalir.setOnClickListener(v -> {
            Log.d(TAG, "⬅️ Saliendo de Ajustar Stock");
            finish();
        });


        Button btn10 = findViewById(R.id.btnCantidad10);
        Button btn25 = findViewById(R.id.btnCantidad25);
        Button btn50 = findViewById(R.id.btnCantidad50);
        Button btn100 = findViewById(R.id.btnCantidad100);

        if (btn10 != null) btn10.setOnClickListener(v -> agregarCantidad(10));
        if (btn25 != null) btn25.setOnClickListener(v -> agregarCantidad(25));
        if (btn50 != null) btn50.setOnClickListener(v -> agregarCantidad(50));
        if (btn100 != null) btn100.setOnClickListener(v -> agregarCantidad(100));

    }

    private void agregarCantidad(int cantidad) {
        String cantidadActual = etCantidad.getText().toString().trim();
        int actual = 0;

        try {
            actual = Integer.parseInt(cantidadActual);
        } catch (NumberFormatException e) {
            // Si no hay número, empezar desde 0
        }

        int nuevaCantidad = actual + cantidad;
        etCantidad.setText(String.valueOf(nuevaCantidad));
        calcularStockResultante();

        Toast.makeText(this, "Cantidad: " + nuevaCantidad, Toast.LENGTH_SHORT).show();
    }

    // ✅ NUEVO MÉTODO: Cargar productos que necesitan surtir
    // En Ajustar_Stock.java - Corrige el método cargarProductosNecesitanSurtir
    // En cargarProductosNecesitanSurtir() de Ajustar_Stock.java:
    // En Ajustar_Stock.java, en el método cargarProductosNecesitanSurtir():
    // En Ajustar_Stock.java - VERIFICA que estás usando AJUSTE_STOCK
// En Ajustar_Stock.java - MODIFICA cargarProductosNecesitanSurtir:
    private void cargarProductosNecesitanSurtir() {
        Log.d(TAG, "🔄 Cargando productos ordenados por urgencia...");

        try {
            // ✅ USAR EL NUEVO MÉTODO ORDENADO
            List<Producto> productosParaSurtir = productoDAO.obtenerProductosNecesitanSurtirOrdenados();

            if (productosParaSurtir == null || productosParaSurtir.isEmpty()) {
                mostrarMensaje("✅ Todos los productos tienen stock suficiente", false);
                if (layoutListaProductos != null) {
                    layoutListaProductos.setVisibility(View.GONE);
                }
                return;
            }

            listaProductosBajoStock = new ArrayList<>(productosParaSurtir);

            // ✅ MOSTRAR RESUMEN DE PRIORIDADES
            int agotados = 0, bajoStock = 0, normal = 0;
            for (Producto p : listaProductosBajoStock) {
                if (p.getStock() == 0) agotados++;
                else if (p.getStock() <= p.getStockMinimo()) bajoStock++;
                else normal++;
            }

            String resumen = String.format(
                    "📊 PRIORIDAD DE SURTIDO:\n" +
                            "🔥 %d Agotados (URGENTE)\n" +
                            "⚠️ %d Bajo stock (ALTA)\n" +
                            "📈 %d Mantenimiento (MEDIA)",
                    agotados, bajoStock, normal
            );

            mostrarMensaje(resumen, false);

            // ✅ CREAR ADAPTER CON MODO AJUSTE
            adapter = new ProductoAdapter(listaProductosBajoStock,
                    new ProductoAdapter.OnProductoClickListener() {
                        @Override
                        public void onEditarClick(Producto producto) {
                            // No usado
                        }

                        @Override
                        public void onEliminarClick(Producto producto) {
                            // No usado
                        }

                        @Override
                        public void onProductoClick(Producto producto) {
                            seleccionarProductoParaAjustar(producto);
                        }
                    },
                    ProductoAdapter.ModoVista.AJUSTE_STOCK);

            if (recyclerViewProductos != null) {
                recyclerViewProductos.setAdapter(adapter);

                if (layoutListaProductos != null) {
                    layoutListaProductos.setVisibility(View.VISIBLE);
                }

                if (layoutInfoProducto != null) {
                    layoutInfoProducto.setVisibility(View.GONE);
                }
                if (layoutAjusteStock != null) {
                    layoutAjusteStock.setVisibility(View.GONE);
                }
            }

            Log.d(TAG, "✅ " + listaProductosBajoStock.size() + " productos ordenados por urgencia");

        } catch (Exception e) {
            Log.e(TAG, "❌ Error: " + e.getMessage(), e);
            mostrarMensaje("Error: " + e.getMessage(), true);
        }
    }
    // ✅ NUEVO MÉTODO: Seleccionar producto de la lista
    // En Ajustar_Stock.java - MEJORAR seleccionarProductoParaAjustar:
    private void seleccionarProductoParaAjustar(Producto producto) {
        Log.d(TAG, "🎯 Producto seleccionado: " + producto.getNombre());

        productoSeleccionado = producto;
        stockActual = producto.getStock();
        int stockMinimo = producto.getStockMinimo();

        // ✅ CALCULAR SUGERENCIA INTELIGENTE
        int sugerencia = calcularSugerenciaInteligente(stockActual, stockMinimo);
        int faltante = Math.max(0, stockMinimo - stockActual);

        // Mostrar información del producto CON SUGERENCIA
        tvNombreProducto.setText(producto.getNombre());
        tvStockActual.setText(String.format("%d unidades (Mínimo: %d)", stockActual, stockMinimo));
        tvPrecioProducto.setText(String.format("$%.2f", producto.getPrecioVenta()));

        // ✅ MOSTRAR SUGERENCIA AL USUARIO
        String mensajeSugerencia;
        if (stockActual == 0) {
            mensajeSugerencia = String.format(
                    "🔥 PRODUCTO AGOTADO\n" +
                            "Sugerencia: +%d unidades\n" +
                            "(Mínimo %d + 50%% extra)",
                    sugerencia, stockMinimo
            );
        } else if (faltante > 0) {
            mensajeSugerencia = String.format(
                    "⚠️ BAJO STOCK\n" +
                            "Faltan %d para el mínimo\n" +
                            "Sugerencia: +%d unidades",
                    faltante, sugerencia
            );
        } else {
            mensajeSugerencia = String.format(
                    "📈 MANTENIMIENTO\n" +
                            "Stock actual: %d\n" +
                            "Sugerencia: +%d unidades",
                    stockActual, sugerencia
            );
        }

        // Poner sugerencia en el campo de cantidad
        etCantidad.setText(String.valueOf(sugerencia));
        etCantidad.selectAll(); // Seleccionar todo para fácil edición

        // Mostrar formularios
        if (layoutInfoProducto != null) {
            layoutInfoProducto.setVisibility(View.VISIBLE);
        }
        if (layoutAjusteStock != null) {
            layoutAjusteStock.setVisibility(View.VISIBLE);
        }

        // Ocultar lista
        if (layoutListaProductos != null) {
            layoutListaProductos.setVisibility(View.GONE);
        }

        // Calcular stock resultante inicial
        calcularStockResultante();

        // Mostrar mensaje completo
        mostrarMensaje(mensajeSugerencia, false);

        // Hacer focus en cantidad
        etCantidad.requestFocus();

        Toast.makeText(this,
                String.format("%s - Sugerencia: %d unidades", producto.getNombre(), sugerencia),
                Toast.LENGTH_SHORT).show();
    }

    // ✅ MÉTODO PARA CALCULAR SUGERENCIA INTELIGENTE
    private int calcularSugerenciaInteligente(int stockActual, int stockMinimo) {
        if (stockActual == 0) {
            // Agotado: stock mínimo + 50% extra
            return (int) Math.ceil(stockMinimo * 1.5);
        } else if (stockActual <= stockMinimo) {
            // Bajo stock: faltante + 25% extra
            int faltante = stockMinimo - stockActual;
            return (int) Math.ceil(faltante * 1.25);
        } else if (stockActual <= stockMinimo * 3) {
            // Stock moderado: 25% del mínimo
            return Math.max(10, (int) Math.ceil(stockMinimo * 0.25));
        } else {
            // Stock bueno: solo 10 unidades
            return 10;
        }
    }
    private void buscarProducto() {
        String busqueda = etBuscarProducto.getText().toString().trim();

        if (TextUtils.isEmpty(busqueda)) {
            mostrarMensaje("Ingrese un código de barras o nombre del producto", true);
            return;
        }

        Log.d(TAG, "🔍 Buscando producto: " + busqueda);

        // Buscar producto
        boolean encontrado = buscarProductoEnBaseDeDatos(busqueda);

        if (encontrado && productoSeleccionado != null) {
            stockActual = productoSeleccionado.getStock();
            mostrarInformacionProducto();

            // Mostrar formularios
            if (layoutInfoProducto != null) {
                layoutInfoProducto.setVisibility(View.VISIBLE);
            }
            if (layoutAjusteStock != null) {
                layoutAjusteStock.setVisibility(View.VISIBLE);
            }

            // Ocultar lista
            if (layoutListaProductos != null) {
                layoutListaProductos.setVisibility(View.GONE);
            }

            mostrarMensaje("Producto encontrado: " + productoSeleccionado.getNombre(), false);
        } else {
            mostrarMensaje("Producto no encontrado", true);
        }
    }

    private boolean buscarProductoEnBaseDeDatos(String busqueda) {
        try {
            Log.d(TAG, "🔍 Ejecutando búsqueda en BD: " + busqueda);

            productoSeleccionado = productoDAO.obtenerProductoPorCodigo(busqueda);

            if (productoSeleccionado == null) {
                productoSeleccionado = productoDAO.buscarPorNombre(busqueda);
            }

            if (productoSeleccionado == null) {
                List<Producto> productos = productoDAO.buscarProductos(busqueda);
                if (productos != null && !productos.isEmpty()) {
                    productoSeleccionado = productos.get(0);
                }
            }

            if (productoSeleccionado != null) {
                stockActual = productoSeleccionado.getStock();
                Log.d(TAG, "✅ Producto encontrado: " + productoSeleccionado.getNombre());
                return true;
            } else {
                Log.d(TAG, "❌ Producto no encontrado");
                return false;
            }

        } catch (Exception e) {
            Log.e(TAG, "❌ Error buscando producto: " + e.getMessage());
            return false;
        }
    }

    private void mostrarInformacionProducto() {
        if (productoSeleccionado != null) {
            tvNombreProducto.setText(productoSeleccionado.getNombre());
            tvStockActual.setText(String.valueOf(stockActual));
            tvPrecioProducto.setText(String.format("$%.2f", productoSeleccionado.getPrecioVenta()));

            // Calcular stock resultante inicial
            calcularStockResultante();

            Log.d(TAG, "✅ Información del producto mostrada");
        }
    }

    private void calcularStockResultante() {
        if (productoSeleccionado == null) {
            return;
        }

        String cantidadStr = etCantidad.getText().toString().trim();
        if (TextUtils.isEmpty(cantidadStr)) {
            tvStockResultante.setText(String.valueOf(stockActual));
            return;
        }

        try {
            int cantidad = Integer.parseInt(cantidadStr);
            int stockResultante = stockActual;

            int radioSeleccionado = radioGroupTipoAjuste.getCheckedRadioButtonId();

            if (radioSeleccionado == R.id.radioEntrada) {
                stockResultante = stockActual + cantidad;
            } else if (radioSeleccionado == R.id.radioSalida) {
                stockResultante = Math.max(0, stockActual - cantidad);
            } else if (radioSeleccionado == R.id.radioAjuste) {
                stockResultante = Math.max(0, cantidad);
            } else {
                stockResultante = stockActual;
            }

            tvStockResultante.setText(String.valueOf(stockResultante));

        } catch (NumberFormatException e) {
            tvStockResultante.setText(String.valueOf(stockActual));
        }
    }

    private void aplicarAjuste() {
        Log.d(TAG, "🎯 INICIANDO ACTUALIZACIÓN DE STOCK");

        if (productoSeleccionado == null) {
            mostrarMensaje("Primero seleccione un producto", true);
            return;
        }

        // Validar campos
        if (!validarFormulario()) {
            return;
        }

        try {
            // Obtener datos
            int cantidad = Integer.parseInt(etCantidad.getText().toString().trim());
            int nuevoStock = Integer.parseInt(tvStockResultante.getText().toString());

            // Determinar tipo de ajuste
            String tipoAjuste = "ENTRADA";
            int radioSeleccionado = radioGroupTipoAjuste.getCheckedRadioButtonId();

            if (radioSeleccionado == R.id.radioSalida) {
                tipoAjuste = "SALIDA";
            } else if (radioSeleccionado == R.id.radioAjuste) {
                tipoAjuste = "AJUSTE_MANUAL";
            }

            Log.d(TAG, "💾 Actualizando stock de " + productoSeleccionado.getNombre());

            // Actualizar stock en base de datos
            if (productoDAO.actualizarStockDirecto(productoSeleccionado.getIdProducto(), nuevoStock)) {
                // Registrar movimiento
                registrarMovimientoStock(cantidad, tipoAjuste, "Surtir producto",
                        "Producto " + (stockActual == 0 ? "AGOTADO" : "BAJO STOCK"),
                        nuevoStock);

                // Mostrar éxito
                String mensajeExito = String.format(
                        "✅ %s surtido\nStock anterior: %d → Nuevo stock: %d\nCantidad agregada: %d",
                        productoSeleccionado.getNombre(),
                        stockActual,
                        nuevoStock,
                        cantidad
                );

                mostrarMensaje(mensajeExito, false);
                Toast.makeText(this, "✅ Stock actualizado", Toast.LENGTH_LONG).show();

                // Actualizar en memoria
                stockActual = nuevoStock;
                productoSeleccionado.setStock(nuevoStock);
                tvStockActual.setText(String.valueOf(nuevoStock));

                // Limpiar y preparar para siguiente producto
                etCantidad.setText("");
                productoSeleccionado = null;

                // Volver a mostrar la lista de productos que necesitan surtir
                cargarProductosNecesitanSurtir();

            } else {
                mostrarMensaje("❌ Error al actualizar el stock", true);
            }

        } catch (Exception e) {
            Log.e(TAG, "❌ Error al aplicar ajuste: " + e.getMessage(), e);
            mostrarMensaje("Error al procesar el ajuste", true);
        }
    }

    private boolean validarFormulario() {
        String cantidadStr = etCantidad.getText().toString().trim();
        if (TextUtils.isEmpty(cantidadStr)) {
            mostrarMensaje("Ingrese la cantidad", true);
            etCantidad.requestFocus();
            return false;
        }

        try {
            int cantidad = Integer.parseInt(cantidadStr);
            if (cantidad <= 0) {
                mostrarMensaje("La cantidad debe ser mayor a 0", true);
                etCantidad.requestFocus();
                return false;
            }

            return true;

        } catch (NumberFormatException e) {
            mostrarMensaje("Cantidad inválida", true);
            etCantidad.requestFocus();
            return false;
        }
    }

    private void registrarMovimientoStock(int cantidad, String tipo, String motivo,
                                          String observaciones, int stockFinal) {
        try {
            MovimientoStock movimiento = new MovimientoStock();
            movimiento.setProductoId(productoSeleccionado.getIdProducto());
            movimiento.setTipoMovimiento(tipo);
            movimiento.setCantidad(cantidad);
            movimiento.setMotivo(motivo);
            movimiento.setObservaciones(observaciones);
            movimiento.setStockAnterior(stockActual);
            movimiento.setStockFinal(stockFinal);
            movimiento.setFecha(System.currentTimeMillis());
            movimiento.setUsuario("Usuario");

            long id = movimientoStockDAO.agregarMovimientoStock(movimiento);

            if (id != -1) {
                Log.d(TAG, "✅ Movimiento registrado");
            }
        } catch (Exception e) {
            Log.e(TAG, "❌ Error registrando movimiento: " + e.getMessage());
        }
    }

    private void mostrarMensaje(String mensaje, boolean esError) {
        if (tvMensaje != null) {
            tvMensaje.setText(mensaje);
            tvMensaje.setBackgroundColor(esError ? 0xFFFF4444 : 0xFFCCCCCC);
            tvMensaje.setTextColor(esError ? 0xFFFFFFFF : 0xFF000000);
        }

        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show();
        Log.d(TAG, "💬 " + mensaje);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Si hay lista de productos, recargarla
        if (listaProductosBajoStock != null && !listaProductosBajoStock.isEmpty()) {
            cargarProductosNecesitanSurtir();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (productoDAO != null) {
            productoDAO.cerrar();
        }
        Log.d(TAG, "🔚 Ajustar_Stock finalizada");
    }
}