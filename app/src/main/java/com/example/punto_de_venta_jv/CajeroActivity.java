package com.example.punto_de_venta_jv;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.punto_de_venta_jv.daos.VentaDAO;
import com.example.punto_de_venta_jv.daos.ReporteDAO;
import com.example.punto_de_venta_jv.daos.ProductoDAO;
import com.example.punto_de_venta_jv.models.ReporteVentas;
import com.example.punto_de_venta_jv.models.Producto;
import com.example.punto_de_venta_jv.ProductoVentaAdapter;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Calendar;
import java.util.Locale;
import java.util.Map;

public class CajeroActivity extends AppCompatActivity {

    private static final String TAG = "CajeroActivity";
    private static final int REQUEST_FINALIZAR_VENTA = 100;
    private static final int REQUEST_CAMERA_PERMISSION = 200;

    // Views
    private TextView tvNombreCajero, tvEstadoTurno, tvHoraInicio, tvTotalTurno;
    private TextView tvSubtotal, tvTotalVenta, tvListaProductos;
    private EditText etBusquedaRapida;
    private Button btnBuscarRapido, btnFinalizarVenta, btnCancelarVenta, btnSalir, btnEscanearCodigo;
    private RecyclerView recyclerViewProductosDisponibles;

    private Button btnVolverAdmin;
    private boolean esUsuarioAdmin = false;

    // DAOs
    private VentaDAO ventaDAO;
    private ReporteDAO reporteDAO;
    private ProductoDAO productoDAO;

    // Variables para productos
    private List<Producto> todosLosProductos;
    private List<Producto> productosFiltrados;
    private Map<Integer, Integer> productosCarrito;

    private static final int REQUEST_SCAN_BARCODE = 200;
    // Adapters
    private ProductoVentaAdapter productosDisponiblesAdapter;

    // Variables de cálculo
    private double subtotal = 0.0;
    private double total = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cajero);

        Log.d(TAG, "💰 Iniciando Pantalla de Cajero");

        // Inicializar DAOs
        ventaDAO = new VentaDAO(this);
        reporteDAO = new ReporteDAO(this);
        productoDAO = new ProductoDAO(this);

        // Inicializar listas
        todosLosProductos = new ArrayList<>();
        productosFiltrados = new ArrayList<>();
        productosCarrito = new HashMap<>();

        inicializarVistas();

        // ✅ DETECTAR SI EL USUARIO ES ADMIN
        detectarTipoUsuario();

        configurarRecyclerView();
        configurarEventos();
        cargarDatosUsuario();

        // Cargar productos
        cargarProductosDesdeBD();

        actualizarResumenVenta();

        Log.d(TAG, "✅ CajeroActivity inicializada");
    }

    private void inicializarVistas() {
        Log.d(TAG, "🔄 Inicializando vistas...");

        try {
            // Header y información del turno
            tvNombreCajero = findViewById(R.id.tvNombreCajero);
            tvEstadoTurno = findViewById(R.id.tvEstadoTurno);
            tvHoraInicio = findViewById(R.id.tvHoraInicio);
            tvTotalTurno = findViewById(R.id.tvTotalTurno);

            // ✅ AGREGAR ESTE BOTÓN NUEVO
            btnVolverAdmin = findViewById(R.id.btnVolverAdmin);

            // Búsqueda rápida
            etBusquedaRapida = findViewById(R.id.etBusquedaRapida);
            btnBuscarRapido = findViewById(R.id.btnBuscarRapido);
            btnEscanearCodigo = findViewById(R.id.btnEscanearCodigo);

            // Botón Salir
            btnSalir = findViewById(R.id.btnSalir);

            // Lista simple de productos
            tvListaProductos = findViewById(R.id.tvListaProductos);

            // RecyclerView
            recyclerViewProductosDisponibles = findViewById(R.id.recyclerViewProductosDisponibles);

            // Resumen de venta
            tvSubtotal = findViewById(R.id.tvSubtotal);
            tvTotalVenta = findViewById(R.id.tvTotalVenta);

            // Botones de acción
            btnFinalizarVenta = findViewById(R.id.btnFinalizarVenta);
            btnCancelarVenta = findViewById(R.id.btnCancelarVenta);

            Log.d(TAG, "✅ Vistas inicializadas correctamente");

        } catch (Exception e) {
            Log.e(TAG, "❌ Error inicializando vistas: " + e.getMessage());
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    // ✅ MÉTODO PARA DETECTAR TIPO DE USUARIO
    private void detectarTipoUsuario() {
        try {
            SharedPreferences prefs = getSharedPreferences("LoginPrefs", MODE_PRIVATE);
            String userName = prefs.getString("userName", "");

            // Verificar si es admin
            esUsuarioAdmin = userName.equalsIgnoreCase("admin1") ||
                    userName.equalsIgnoreCase("admin");

            // Verificar si viene del admin
            if (getIntent() != null) {
                boolean vieneDelAdmin = getIntent().getBooleanExtra("ES_ADMIN", false);
                if (vieneDelAdmin) {
                    esUsuarioAdmin = true;
                }
            }

            Log.d(TAG, "👤 Tipo de usuario detectado: " +
                    (esUsuarioAdmin ? "ADMIN" : "CAJERO") +
                    " - Nombre: " + userName);

            // Configurar UI según tipo de usuario
            configurarUIporTipoUsuario();

        } catch (Exception e) {
            Log.e(TAG, "❌ Error detectando tipo de usuario: " + e.getMessage());
        }
    }

    // ✅ CONFIGURAR UI SEGÚN TIPO DE USUARIO
    private void configurarUIporTipoUsuario() {
        try {
            if (btnVolverAdmin != null) {
                if (esUsuarioAdmin) {
                    // Si es admin, mostrar botón Volver a Admin
                    btnVolverAdmin.setVisibility(View.VISIBLE);

                    // Cambiar color del botón Salir para admin
                    if (btnSalir != null) {
                        btnSalir.setBackgroundColor(getResources().getColor(android.R.color.holo_orange_dark));
                        btnSalir.setText("🏠 Salir a Admin");
                    }

                    // Mostrar indicador en nombre
                    if (tvNombreCajero != null) {
                        tvNombreCajero.setText("ADMIN en Cajero");
                    }

                    Log.d(TAG, "✅ UI configurada para ADMIN");
                } else {
                    // Si es cajero normal, ocultar botón Volver a Admin
                    btnVolverAdmin.setVisibility(View.GONE);

                    // Restaurar botón Salir para cajero
                    if (btnSalir != null) {
                        btnSalir.setBackgroundColor(getResources().getColor(android.R.color.holo_red_dark));
                        btnSalir.setText("Salir");
                    }

                    Log.d(TAG, "✅ UI configurada para CAJERO");
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "❌ Error configurando UI: " + e.getMessage());
        }
    }

    private void configurarRecyclerView() {
        try {
            Log.d(TAG, "🔄 Configurando RecyclerView...");

            productosDisponiblesAdapter = new ProductoVentaAdapter(
                    productosFiltrados,
                    productosCarrito,
                    new ProductoVentaAdapter.OnProductoClickListener() {
                        @Override
                        public void onAgregarAlCarrito(Producto producto) {
                            agregarProductoAlCarrito(producto);
                        }
                    }
            );

            GridLayoutManager gridLayoutManager = new GridLayoutManager(this, 2);
            recyclerViewProductosDisponibles.setLayoutManager(gridLayoutManager);
            recyclerViewProductosDisponibles.setAdapter(productosDisponiblesAdapter);

            Log.d(TAG, "✅ RecyclerView configurado");

        } catch (Exception e) {
            Log.e(TAG, "❌ Error configurando RecyclerView: " + e.getMessage());
            Toast.makeText(this, "Error configurando lista de productos", Toast.LENGTH_SHORT).show();
        }
    }

    private void configurarEventos() {
        Log.d(TAG, "🔄 Configurando eventos...");

        // ✅ CONFIGURAR BOTÓN VOLVER A ADMIN
        if (btnVolverAdmin != null) {
            btnVolverAdmin.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Log.d(TAG, "🏠 Botón Volver a Admin presionado");
                    volverAlAdmin();
                }
            });
            Log.d(TAG, "✅ Botón Volver a Admin configurado");
        }

        // ✅ BÚSQUEDA EN TIEMPO REAL
        etBusquedaRapida.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.toString().trim().isEmpty()) {
                    filtrarProductos("");
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // ✅ ENTER en el EditText
        etBusquedaRapida.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH ||
                        actionId == EditorInfo.IME_ACTION_DONE ||
                        (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {

                    String query = etBusquedaRapida.getText().toString().trim();
                    if (!query.isEmpty()) {
                        buscarProductoInteligente(query);
                    }

                    // Ocultar teclado
                    InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                    imm.hideSoftInputFromWindow(etBusquedaRapida.getWindowToken(), 0);

                    return true;
                }
                return false;
            }
        });

        // ✅ BOTÓN BUSCAR
        btnBuscarRapido.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String query = etBusquedaRapida.getText().toString().trim();
                if (!query.isEmpty()) {
                    buscarProductoInteligente(query);
                } else {
                    filtrarProductos("");
                }
                Log.d(TAG, "🔍 Botón buscar presionado: " + query);
            }
        });

        // ✅ BOTÓN ESCANEAR CÓDIGO
        btnEscanearCodigo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.d(TAG, "📷 Botón escanear presionado");
                iniciarEscaneoCodigoBarras();
            }
        });

        // ✅ BOTÓN SALIR
        btnSalir.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.d(TAG, "🚪 Botón salir presionado");
                salir();
            }
        });

        // ✅ BOTÓN FINALIZAR VENTA
        btnFinalizarVenta.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.d(TAG, "💳 Botón finalizar venta presionado");
                finalizarVenta();
            }
        });

        // ✅ BOTÓN CANCELAR VENTA
        btnCancelarVenta.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.d(TAG, "❌ Botón cancelar venta presionado");
                cancelarVenta();
            }
        });

        Log.d(TAG, "✅ Todos los eventos configurados");
    }

    // ✅ MÉTODO PARA VOLVER AL ADMIN
    private void volverAlAdmin() {
        Log.d(TAG, "🏠 Volviendo al Panel de Administración");
        try {
            Intent intent = new Intent(CajeroActivity.this, admin.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();

            Toast.makeText(this, "Volviendo al panel de administración", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Log.e(TAG, "❌ Error volviendo al admin: " + e.getMessage());
            Toast.makeText(this, "Error al volver al admin", Toast.LENGTH_SHORT).show();
        }
    }

    // ✅ MÉTODO PARA INICIAR ESCANEO DE CÓDIGO DE BARRAS
    private void iniciarEscaneoCodigoBarras() {
        try {
            Log.d(TAG, "📷 Iniciando escaneo...");

            // Verificar permiso de cámara
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                    != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.CAMERA},
                        REQUEST_CAMERA_PERMISSION);
                return;
            }

            // Iniciar actividad de escaneo
            Intent intent = new Intent(CajeroActivity.this, CustomScannerActivity.class);
            startActivityForResult(intent, REQUEST_SCAN_BARCODE);

        } catch (Exception e) {
            Log.e(TAG, "❌ Error iniciando escaneo: " + e.getMessage());
            Toast.makeText(this, "Error al abrir escáner", Toast.LENGTH_SHORT).show();

            // Fallback: entrada manual
            mostrarDialogoManualComoFallback();
        }
    }

    // ✅ VERIFICAR PERMISO DE CÁMARA
    private boolean checkCameraPermission() {
        return ContextCompat.checkSelfPermission(this,
                Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED;
    }

    // ✅ SOLICITAR PERMISO DE CÁMARA
    private void solicitarPermisoCamara() {
        ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.CAMERA},
                REQUEST_CAMERA_PERMISSION);
    }

    // ✅ MANEJAR RESULTADO DE PERMISOS
    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String[] permissions,
                                           int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_CAMERA_PERMISSION) {
            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permiso concedido, iniciar escaneo
                iniciarEscaneoCodigoBarras();
            } else {
                // Permiso denegado
                Toast.makeText(this,
                        "Se necesita permiso de cámara para escanear",
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    // ✅ MÉTODO FALLBACK PARA ENTRADA MANUAL
    private void mostrarDialogoManualComoFallback() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Ingresar Código Manualmente");
        builder.setMessage("Escribe el código de barras:");

        final EditText input = new EditText(this);
        input.setHint("Ej: 750100123456");
        input.setSingleLine(true);
        builder.setView(input);

        builder.setPositiveButton("Buscar", (dialog, which) -> {
            String codigo = input.getText().toString().trim();
            if (!codigo.isEmpty()) {
                buscarPorCodigoBarras(codigo);
            }
        });

        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }

    // ✅ MANEJAR RESULTADO DEL ESCANEO
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_SCAN_BARCODE) {
            if (resultCode == RESULT_OK && data != null) {
                String codigoBarras = data.getStringExtra("CODIGO_BARRAS");
                if (codigoBarras != null && !codigoBarras.isEmpty()) {
                    Log.d(TAG, "✅ Código escaneado recibido: " + codigoBarras);
                    buscarPorCodigoBarras(codigoBarras);
                }
            } else if (resultCode == RESULT_CANCELED) {
                Log.d(TAG, "❌ Escaneo cancelado por el usuario");
            }
        }
    }
    // ✅ BÚSQUEDA INTELIGENTE - CORREGIDA
    private void buscarProductoInteligente(String query) {
        try {
            Log.d(TAG, "🤖 Búsqueda inteligente: " + query);

            String queryTrim = query.trim();

            // Intentar como código de barras
            if (queryTrim.length() >= 3) {
                // Asegurar que la BD esté abierta
                productoDAO.abrir();
                Producto porCodigoBarras = productoDAO.buscarPorCodigoBarras(queryTrim);

                if (porCodigoBarras != null) {
                    Log.d(TAG, "✅ Encontrado por código de barras: " + porCodigoBarras.getNombre());

                    // Agregar al carrito
                    agregarProductoAlCarrito(porCodigoBarras);
                    etBusquedaRapida.setText("");

                    // Reproducir sonido de éxito
                    try {
                        android.media.ToneGenerator toneGen = new android.media.ToneGenerator(
                                android.media.AudioManager.STREAM_MUSIC, 100);
                        toneGen.startTone(android.media.ToneGenerator.TONE_PROP_BEEP, 150);
                    } catch (Exception e) {
                        // Ignorar error de sonido
                    }

                    return;
                }
            }

            // Si no se encontró por código, filtrar por nombre
            filtrarProductos(queryTrim);

        } catch (Exception e) {
            Log.e(TAG, "❌ Error en búsqueda inteligente: " + e.getMessage());
            filtrarProductos(query);
        }
    }

    // ✅ BUSCAR POR CÓDIGO DE BARRAS - VERSIÓN CORREGIDA
    private void buscarPorCodigoBarras(String codigoBarras) {
        try {
            Log.d(TAG, "🔍 Buscando por código de barras: " + codigoBarras);

            if (codigoBarras == null || codigoBarras.trim().isEmpty()) {
                Toast.makeText(this, "Código vacío", Toast.LENGTH_SHORT).show();
                return;
            }

            codigoBarras = codigoBarras.trim();

            if (codigoBarras.length() < 3) {
                Toast.makeText(this, "Código de barras muy corto", Toast.LENGTH_SHORT).show();
                return;
            }

            // Asegurar que la BD esté abierta
            productoDAO.abrir();

            // Buscar producto
            Producto producto = productoDAO.buscarPorCodigoBarras(codigoBarras);

            if (producto != null) {
                // Producto encontrado - agregar al carrito
                int idProducto = producto.getIdProducto();
                int stockDisponible = calcularStockDisponible(idProducto);

                if (stockDisponible > 0) {
                    int cantidadActual = productosCarrito.getOrDefault(idProducto, 0);
                    productosCarrito.put(idProducto, cantidadActual + 1);

                    actualizarListaProductos();
                    actualizarResumenVenta();

                    Toast.makeText(this,
                            "✓ " + producto.getNombre() + " agregado",
                            Toast.LENGTH_SHORT).show();

                    etBusquedaRapida.setText("");

                    // Reproducir sonido de éxito
                    try {
                        android.media.ToneGenerator toneGen = new android.media.ToneGenerator(
                                android.media.AudioManager.STREAM_MUSIC, 100);
                        toneGen.startTone(android.media.ToneGenerator.TONE_PROP_BEEP, 150);
                    } catch (Exception e) {
                        // Ignorar error de sonido
                    }
                } else {
                    Toast.makeText(this,
                            producto.getNombre() + " - Sin stock disponible",
                            Toast.LENGTH_LONG).show();
                }
            } else {
                // Producto no encontrado
                mostrarDialogoProductoNoEncontrado(codigoBarras);
            }

        } catch (Exception e) {
            Log.e(TAG, "❌ Error en búsqueda por código de barras: " + e.getMessage());
            Toast.makeText(this, "Error al buscar producto", Toast.LENGTH_SHORT).show();
        }
    }

    // ✅ MOSTRAR DIÁLOGO PRODUCTO NO ENCONTRADO
    private void mostrarDialogoProductoNoEncontrado(String codigoBarras) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Producto no encontrado");
        builder.setMessage("Código: " + codigoBarras + "\n\n¿Qué quieres hacer?");

        builder.setPositiveButton("Buscar de nuevo", (dialog, which) -> {
            etBusquedaRapida.setText("");
            etBusquedaRapida.requestFocus();
        });

        builder.setNegativeButton("Cancelar", (dialog, which) -> {
            dialog.dismiss();
        });

        builder.show();
    }

    // ✅ FILTRAR PRODUCTOS
    private void filtrarProductos(String query) {
        try {
            productosFiltrados.clear();

            if (query.isEmpty()) {
                productosFiltrados.addAll(todosLosProductos);
            } else {
                String queryLower = query.toLowerCase();
                for (Producto producto : todosLosProductos) {
                    boolean coincide = false;

                    if (producto.getNombre().toLowerCase().contains(queryLower)) {
                        coincide = true;
                    }
                    else if (producto.getCodigoBarras() != null &&
                            producto.getCodigoBarras().toLowerCase().contains(queryLower)) {
                        coincide = true;
                    }
                    else if (producto.getCodigo() != null &&
                            producto.getCodigo().toLowerCase().contains(queryLower)) {
                        coincide = true;
                    }

                    if (coincide) {
                        productosFiltrados.add(producto);
                    }
                }
            }

            if (productosDisponiblesAdapter != null) {
                productosDisponiblesAdapter.actualizarLista(productosFiltrados);
            }

            Log.d(TAG, "🔍 Filtrado: " + productosFiltrados.size() + " productos");

        } catch (Exception e) {
            Log.e(TAG, "❌ Error filtrando productos: " + e.getMessage());
        }
    }

    // ✅ AGREGAR PRODUCTO AL CARRITO
    private void agregarProductoAlCarrito(Producto producto) {
        try {
            int idProducto = producto.getIdProducto();
            int cantidadActual = productosCarrito.getOrDefault(idProducto, 0);

            if (!verificarStockDisponible(idProducto, 1)) {
                int stockDisponible = calcularStockDisponible(idProducto);
                Toast.makeText(this,
                        "No hay suficiente stock: " + producto.getNombre() +
                                "\nDisponible: " + stockDisponible,
                        Toast.LENGTH_LONG).show();
                return;
            }

            productosCarrito.put(idProducto, cantidadActual + 1);
            actualizarListaProductos();
            actualizarResumenVenta();

            Toast.makeText(this, "Agregado: " + producto.getNombre() +
                            " (Total: " + (cantidadActual + 1) + ")",
                    Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Log.e(TAG, "❌ Error agregando producto al carrito: " + e.getMessage());
            Toast.makeText(this, "Error al agregar producto", Toast.LENGTH_SHORT).show();
        }
    }

    // ✅ CALCULAR STOCK DISPONIBLE
    private int calcularStockDisponible(int idProducto) {
        try {
            Producto producto = obtenerProductoPorId(idProducto);
            if (producto != null) {
                int stockBase = producto.getStock();
                int cantidadEnCarrito = productosCarrito.getOrDefault(idProducto, 0);
                int stockDisponible = stockBase - cantidadEnCarrito;
                return Math.max(stockDisponible, 0);
            }
            return 0;
        } catch (Exception e) {
            Log.e(TAG, "❌ Error calculando stock: " + e.getMessage());
            return 0;
        }
    }

    // ✅ VERIFICAR STOCK DISPONIBLE
    private boolean verificarStockDisponible(int idProducto, int cantidadDeseada) {
        try {
            int stockDisponible = calcularStockDisponible(idProducto);
            return cantidadDeseada <= stockDisponible;
        } catch (Exception e) {
            Log.e(TAG, "❌ Error verificando stock: " + e.getMessage());
            return false;
        }
    }

    // ✅ OBTENER PRODUCTO POR ID
    private Producto obtenerProductoPorId(int idProducto) {
        for (Producto producto : todosLosProductos) {
            if (producto.getIdProducto() == idProducto) {
                return producto;
            }
        }
        return null;
    }

    // ✅ ACTUALIZAR RESUMEN DE VENTA
    private void actualizarResumenVenta() {
        try {
            subtotal = 0.0;

            for (Map.Entry<Integer, Integer> entry : productosCarrito.entrySet()) {
                int idProducto = entry.getKey();
                int cantidad = entry.getValue();

                Producto producto = obtenerProductoPorId(idProducto);
                if (producto != null) {
                    double precio = producto.getPrecioVenta() > 0 ? producto.getPrecioVenta() : producto.getPrecio();
                    subtotal += precio * cantidad;
                }
            }

            total = subtotal;

            tvSubtotal.setText(String.format("$%.2f", subtotal));
            tvTotalVenta.setText(String.format("$%.2f", total));

        } catch (Exception e) {
            Log.e(TAG, "❌ Error actualizando resumen: " + e.getMessage());
        }
    }

    // ✅ ACTUALIZAR LISTA DE PRODUCTOS
    private void actualizarListaProductos() {
        try {
            if (productosCarrito.isEmpty()) {
                tvListaProductos.setText("No hay productos agregados");
            } else {
                StringBuilder lista = new StringBuilder();
                int contador = 1;

                for (Map.Entry<Integer, Integer> entry : productosCarrito.entrySet()) {
                    int idProducto = entry.getKey();
                    int cantidad = entry.getValue();

                    Producto producto = obtenerProductoPorId(idProducto);
                    if (producto != null) {
                        if (contador > 1) {
                            lista.append("\n");
                        }
                        lista.append(cantidad).append("x ").append(producto.getNombre())
                                .append(" - $").append(String.format("%.2f", producto.getPrecioVenta() * cantidad));
                        contador++;
                    }
                }

                tvListaProductos.setText(lista.toString());
            }

            if (productosDisponiblesAdapter != null) {
                productosDisponiblesAdapter.actualizarCarrito(productosCarrito);
            }

        } catch (Exception e) {
            Log.e(TAG, "❌ Error actualizando lista: " + e.getMessage());
        }
    }

    // ✅ CARGAR PRODUCTOS DESDE BD
    private void cargarProductosDesdeBD() {
        Log.d(TAG, "🔄 Cargando productos desde BD...");

        try {
            // Asegurar que la BD esté abierta
            productoDAO.abrir();

            List<Producto> productosBD = productoDAO.obtenerTodosProductos();

            if (productosBD != null && !productosBD.isEmpty()) {
                Log.d(TAG, "✅ Productos cargados: " + productosBD.size());

                todosLosProductos.clear();
                todosLosProductos.addAll(productosBD);

                productosFiltrados.clear();
                productosFiltrados.addAll(todosLosProductos);

                if (productosDisponiblesAdapter != null) {
                    runOnUiThread(() -> {
                        productosDisponiblesAdapter.actualizarLista(productosFiltrados);
                        Log.d(TAG, "✅ Adapter actualizado");
                    });
                }

            } else {
                Log.w(TAG, "⚠️ No hay productos en BD");
                runOnUiThread(() -> {
                    Toast.makeText(this, "No hay productos en la base de datos", Toast.LENGTH_LONG).show();
                });
            }

        } catch (Exception e) {
            Log.e(TAG, "❌ ERROR cargando productos: " + e.getMessage());
            e.printStackTrace();
            runOnUiThread(() -> {
                Toast.makeText(this, "Error cargando productos: " + e.getMessage(), Toast.LENGTH_LONG).show();
            });
        }
    }

    // ✅ CARGAR DATOS DEL USUARIO
    private void cargarDatosUsuario() {
        try {
            SharedPreferences prefs = getSharedPreferences("LoginPrefs", MODE_PRIVATE);
            String nombre = prefs.getString("userName", "Usuario");

            if (esUsuarioAdmin) {
                tvNombreCajero.setText("ADMIN en Cajero");
            } else {
                tvNombreCajero.setText("Cajero: " + nombre);
            }

            tvEstadoTurno.setText("Turno Activo");

            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
            String horaInicio = sdf.format(Calendar.getInstance().getTime());
            tvHoraInicio.setText("Inicio: " + horaInicio);

            cargarTotalTurno();

            Log.d(TAG, "✅ Datos de usuario cargados: " + nombre);

        } catch (Exception e) {
            Log.e(TAG, "❌ Error cargando datos de usuario: " + e.getMessage());
            tvNombreCajero.setText("Cajero");
            tvEstadoTurno.setText("Turno Activo");
            tvHoraInicio.setText("Inicio: --:--");
            tvTotalTurno.setText("$0.00");
        }
    }

    // ✅ CARGAR TOTAL DEL TURNO
    private void cargarTotalTurno() {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            String fechaHoy = sdf.format(Calendar.getInstance().getTime());

            ReporteVentas reporteHoy = reporteDAO.obtenerReportePeriodo(fechaHoy, fechaHoy);
            if (reporteHoy != null) {
                tvTotalTurno.setText(String.format("$%.2f", reporteHoy.getTotalIngresos()));
            } else {
                tvTotalTurno.setText("$0.00");
            }

        } catch (Exception e) {
            Log.e(TAG, "❌ Error cargando total del turno: " + e.getMessage());
            tvTotalTurno.setText("$0.00");
        }
    }

    // ✅ FINALIZAR VENTA
    private void finalizarVenta() {
        try {
            if (productosCarrito.isEmpty()) {
                Toast.makeText(this, "No hay productos en la venta", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(CajeroActivity.this, FinalizarVentaActivity.class);
            intent.putExtra("productosCarrito", convertirCarritoAMap(productosCarrito));
            intent.putExtra("subtotal", subtotal);
            intent.putExtra("total", total);
            startActivityForResult(intent, REQUEST_FINALIZAR_VENTA);

            Log.d(TAG, "🚀 Iniciando FinalizarVentaActivity con " + productosCarrito.size() + " productos");

        } catch (Exception e) {
            Log.e(TAG, "❌ Error finalizando venta: " + e.getMessage());
            Toast.makeText(this, "Error al procesar venta", Toast.LENGTH_SHORT).show();
        }
    }

    // ✅ CONVERTIR CARRITO A MAP
    private HashMap<String, String> convertirCarritoAMap(Map<Integer, Integer> carrito) {
        HashMap<String, String> carritoMap = new HashMap<>();

        for (Map.Entry<Integer, Integer> entry : carrito.entrySet()) {
            int idProducto = entry.getKey();
            int cantidad = entry.getValue();

            Producto producto = obtenerProductoPorId(idProducto);
            if (producto != null) {
                String clave = String.valueOf(idProducto);
                String valor = cantidad + "|" + producto.getNombre() + "|" + producto.getPrecioVenta();
                carritoMap.put(clave, valor);
            }
        }

        return carritoMap;
    }

    // ✅ MANEJAR VENTA COMPLETADA
    private void manejarVentaCompletada(Intent data) {
        try {
            if (data != null && data.hasExtra("ventaGuardada") && data.getBooleanExtra("ventaGuardada", false)) {
                // Actualizar stock local
                actualizarStockLocal();

                // Limpiar carrito
                int productosVendidos = productosCarrito.size();
                productosCarrito.clear();
                actualizarListaProductos();
                actualizarResumenVenta();

                // Actualizar total del turno
                cargarTotalTurno();

                // Actualizar adapter
                if (productosDisponiblesAdapter != null) {
                    productosDisponiblesAdapter.actualizarLista(productosFiltrados);
                }

                String mensaje = String.format(
                        "✅ Venta completada\n%d productos vendidos",
                        productosVendidos
                );
                Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show();

            } else {
                Toast.makeText(this, "Error al guardar la venta", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e(TAG, "❌ Error manejando venta completada: " + e.getMessage());
            Toast.makeText(this, "Error al procesar venta", Toast.LENGTH_SHORT).show();
        }
    }

    // ✅ ACTUALIZAR STOCK LOCAL
    private void actualizarStockLocal() {
        try {
            for (Map.Entry<Integer, Integer> entry : productosCarrito.entrySet()) {
                int idProducto = entry.getKey();
                int cantidadVendida = entry.getValue();

                // Actualizar stock en listas
                for (Producto producto : todosLosProductos) {
                    if (producto.getIdProducto() == idProducto) {
                        producto.setStock(producto.getStock() - cantidadVendida);
                        break;
                    }
                }

                for (Producto producto : productosFiltrados) {
                    if (producto.getIdProducto() == idProducto) {
                        producto.setStock(producto.getStock() - cantidadVendida);
                        break;
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "❌ Error actualizando stock local: " + e.getMessage());
        }
    }

    // ✅ CANCELAR VENTA
    private void cancelarVenta() {
        try {
            if (productosCarrito.isEmpty()) {
                Toast.makeText(this, "No hay venta que cancelar", Toast.LENGTH_SHORT).show();
                return;
            }

            int productosCancelados = productosCarrito.size();
            productosCarrito.clear();
            actualizarListaProductos();
            actualizarResumenVenta();

            Toast.makeText(this, "Venta cancelada - " + productosCancelados + " productos eliminados", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Log.e(TAG, "❌ Error cancelando venta: " + e.getMessage());
            Toast.makeText(this, "Error al cancelar venta", Toast.LENGTH_SHORT).show();
        }
    }

    // ✅ SALIR
    private void salir() {
        try {
            if (esUsuarioAdmin) {
                // Si es admin, volver al panel de admin
                Log.d(TAG, "🏠 Admin detectado - Volviendo al panel");
                volverAlAdmin();
                return;
            }

            // Si es cajero normal, cerrar sesión
            new AlertDialog.Builder(this)
                    .setTitle("Confirmar Salida")
                    .setMessage("¿Estás seguro de que quieres cerrar sesión?")
                    .setPositiveButton("Sí", (dialog, which) -> {
                        SharedPreferences prefs = getSharedPreferences("LoginPrefs", MODE_PRIVATE);
                        SharedPreferences.Editor editor = prefs.edit();
                        editor.clear();
                        editor.apply();

                        Intent intent = new Intent(CajeroActivity.this, pantalla_login.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();

                        Toast.makeText(CajeroActivity.this, "Sesión cerrada", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("No", null)
                    .show();

        } catch (Exception e) {
            Log.e(TAG, "❌ Error al salir: " + e.getMessage());
            Toast.makeText(this, "Error al cerrar sesión", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarProductosDesdeBD();
        cargarTotalTurno();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (productoDAO != null) {
            productoDAO.cerrar();
        }
    }
}