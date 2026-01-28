package com.example.punto_de_venta_jv;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.punto_de_venta_jv.daos.ProductoDAO;
import com.example.punto_de_venta_jv.models.Producto;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;
import com.journeyapps.barcodescanner.ScanOptions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NuevaVentaActivity extends AppCompatActivity {

    // Views
    private EditText etBuscarProducto;
    private Button btnEscanear;
    private Button btnLimpiarBusqueda;
    private RecyclerView recyclerViewProductos;
    private TextView tvCarritoContador;
    private TextView tvSubtotal, tvIva, tvTotal;
    private Button btnVerCarrito;
    private Button btnFinalizarVenta;

    // Variables
    private ProductoVentaAdapter productoAdapter;
    private List<Producto> listaProductos;
    private Map<Integer, Integer> productosCarrito;
    private ProductoDAO productoDAO;

    // Constantes
    private static final int REQUEST_CAMERA_PERMISSION = 101;
    private static final int REQUEST_FINALIZAR_VENTA = 102;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nueva_venta);

        // Inicializar
        productoDAO = new ProductoDAO(this);
        productosCarrito = new HashMap<>();
        listaProductos = new ArrayList<>();

        // Inicializar vistas
        initViews();

        // Configurar RecyclerView
        setupRecyclerView();

        // Configurar listeners
        setupListeners();

        // Cargar productos iniciales
        cargarProductos();
    }

    private void initViews() {
        // Buscador
        etBuscarProducto = findViewById(R.id.etBuscarProducto);
        btnEscanear = findViewById(R.id.btnEscanear);
        btnLimpiarBusqueda = findViewById(R.id.btnLimpiarBusqueda);

        // Lista de productos
        recyclerViewProductos = findViewById(R.id.recyclerViewProductos);

        // Carrito
        tvCarritoContador = findViewById(R.id.tvCarritoContador);

        // Totales
        tvSubtotal = findViewById(R.id.tvSubtotal);
        tvIva = findViewById(R.id.tvIva);
        tvTotal = findViewById(R.id.tvTotal);

        // Botones
        btnVerCarrito = findViewById(R.id.btnVerCarrito);
        btnFinalizarVenta = findViewById(R.id.btnFinalizarVenta);

        // Actualizar contador del carrito
        actualizarContadorCarrito();
    }

    private void setupRecyclerView() {
        productoAdapter = new ProductoVentaAdapter(listaProductos, productosCarrito,
                new ProductoVentaAdapter.OnProductoClickListener() {
                    @Override
                    public void onAgregarAlCarrito(Producto producto) {
                        agregarProductoAlCarrito(producto);
                    }
                });

        recyclerViewProductos.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewProductos.setAdapter(productoAdapter);
    }

    private void setupListeners() {
        // Buscar producto por texto
        etBuscarProducto.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();
                if (query.length() >= 2) {
                    buscarProductos(query);
                } else if (query.isEmpty()) {
                    cargarProductos();
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Botón escanear
        btnEscanear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                iniciarEscaneo();
            }
        });

        // Botón limpiar búsqueda
        btnLimpiarBusqueda.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                etBuscarProducto.setText("");
                cargarProductos();
            }
        });

        // Botón ver carrito
        btnVerCarrito.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mostrarCarrito();
            }
        });

        // Botón finalizar venta
        btnFinalizarVenta.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finalizarVenta();
            }
        });
    }

    private void cargarProductos() {
        try {
            productoDAO.abrir();
            List<Producto> productos = productoDAO.obtenerTodosProductos();
            productoDAO.cerrar();

            listaProductos.clear();
            listaProductos.addAll(productos);
            productoAdapter.notifyDataSetChanged();

            Log.d("NuevaVenta", "✅ Productos cargados: " + listaProductos.size());
        } catch (Exception e) {
            Log.e("NuevaVenta", "❌ Error cargando productos: " + e.getMessage());
            Toast.makeText(this, "Error al cargar productos", Toast.LENGTH_SHORT).show();
        }
    }

    private void buscarProductos(String query) {
        try {
            productoDAO.abrir();
            List<Producto> productos = productoDAO.buscarProductos(query);
            productoDAO.cerrar();

            listaProductos.clear();
            listaProductos.addAll(productos);
            productoAdapter.notifyDataSetChanged();

            Log.d("NuevaVenta", "🔍 Buscando: '" + query + "' - Encontrados: " + listaProductos.size());
        } catch (Exception e) {
            Log.e("NuevaVenta", "❌ Error buscando productos: " + e.getMessage());
        }
    }

    // ✅ MÉTODO PARA INICIAR EL ESCANEO
    private void iniciarEscaneo() {
        // Verificar permiso de cámara
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA},
                    REQUEST_CAMERA_PERMISSION);
        } else {
            // Permiso ya concedido, iniciar escaneo
            escanearCodigoBarras();
        }
    }

    // ✅ MÉTODO PARA ESCANEAR CÓDIGO DE BARRAS
    private void escanearCodigoBarras() {
        try {
            ScanOptions options = new ScanOptions();
            options.setDesiredBarcodeFormats(ScanOptions.ALL_CODE_TYPES);
            options.setPrompt("Escanea un código de barras");
            options.setCameraId(0); // Cámara trasera
            options.setBeepEnabled(true);
            options.setBarcodeImageEnabled(true);
            options.setOrientationLocked(false);
            options.setCaptureActivity(CaptureActivityPortrait.class); // Actividad personalizada

            IntentIntegrator integrator = new IntentIntegrator(this);
            integrator.setPrompt("Coloca el código de barras dentro del marco");
            integrator.setCameraId(0);
            integrator.setBeepEnabled(true);
            integrator.setBarcodeImageEnabled(true);
            integrator.initiateScan();

            Log.d("NuevaVenta", "📷 Iniciando escáner de cámara...");

        } catch (Exception e) {
            Log.e("NuevaVenta", "❌ Error iniciando escáner: " + e.getMessage());
            Toast.makeText(this, "Error al iniciar el escáner", Toast.LENGTH_SHORT).show();
        }
    }

    // ✅ MANEJAR RESULTADO DEL ESCANEO
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        if (result != null) {
            if (result.getContents() == null) {
                Toast.makeText(this, "Escaneo cancelado", Toast.LENGTH_SHORT).show();
            } else {
                String codigoBarras = result.getContents();
                Log.d("NuevaVenta", "✅ Código escaneado: " + codigoBarras);
                procesarCodigoEscaneado(codigoBarras);
            }
        } else if (requestCode == REQUEST_FINALIZAR_VENTA && resultCode == RESULT_OK) {
            // Venta finalizada, limpiar carrito
            productosCarrito.clear();
            actualizarContadorCarrito();
            calcularTotales();
            Toast.makeText(this, "Venta completada exitosamente", Toast.LENGTH_SHORT).show();
        }
    }

    // ✅ PROCESAR EL CÓDIGO ESCANEADO
    private void procesarCodigoEscaneado(String codigoBarras) {
        Log.d("NuevaVenta", "🔍 Procesando código: " + codigoBarras);

        // Buscar producto por código de barras
        Producto producto = productoDAO.buscarPorCodigoBarras(codigoBarras);

        if (producto != null) {
            // Verificar stock disponible
            int stockDisponible = producto.getStock() -
                    productosCarrito.getOrDefault(producto.getIdProducto(), 0);

            if (stockDisponible > 0) {
                // Agregar al carrito
                agregarProductoAlCarrito(producto);

                // Mostrar notificación
                Toast.makeText(this,
                        "✅ " + producto.getNombre() + " agregado al carrito",
                        Toast.LENGTH_SHORT).show();

                // Opcional: Agregar a la lista si no está
                agregarProductoALista(producto);

            } else {
                Toast.makeText(this,
                        "❌ " + producto.getNombre() + " - Stock agotado",
                        Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this,
                    "⚠️ Producto no encontrado: " + codigoBarras,
                    Toast.LENGTH_LONG).show();

            // Mostrar diálogo para agregar manualmente
            mostrarDialogoProductoNoEncontrado(codigoBarras);
        }
    }

    private void agregarProductoALista(Producto producto) {
        // Verificar si el producto ya está en la lista
        boolean encontrado = false;
        for (Producto p : listaProductos) {
            if (p.getIdProducto() == producto.getIdProducto()) {
                encontrado = true;
                break;
            }
        }

        // Si no está en la lista, agregarlo al principio
        if (!encontrado) {
            listaProductos.add(0, producto);
            productoAdapter.notifyItemInserted(0);
            recyclerViewProductos.scrollToPosition(0);
        }
    }

    private void agregarProductoAlCarrito(Producto producto) {
        int productoId = producto.getIdProducto();
        int cantidadActual = productosCarrito.getOrDefault(productoId, 0);
        int nuevoStockDisponible = producto.getStock() - cantidadActual;

        if (nuevoStockDisponible > 0) {
            productosCarrito.put(productoId, cantidadActual + 1);

            // Actualizar adapter
            productoAdapter.actualizarCarrito(productosCarrito);

            // Actualizar UI
            actualizarContadorCarrito();
            calcularTotales();

            Log.d("NuevaVenta", "🛒 Producto agregado: " + producto.getNombre() +
                    " - Cantidad: " + (cantidadActual + 1));
        } else {
            Toast.makeText(this,
                    "No hay suficiente stock de " + producto.getNombre(),
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void actualizarContadorCarrito() {
        int totalItems = 0;
        for (int cantidad : productosCarrito.values()) {
            totalItems += cantidad;
        }
        tvCarritoContador.setText(String.valueOf(totalItems));
    }

    private void calcularTotales() {
        double subtotal = 0.0;

        // Calcular subtotal sumando todos los productos en el carrito
        for (Map.Entry<Integer, Integer> entry : productosCarrito.entrySet()) {
            int productoId = entry.getKey();
            int cantidad = entry.getValue();

            // Buscar el producto en la lista
            for (Producto producto : listaProductos) {
                if (producto.getIdProducto() == productoId) {
                    subtotal += producto.getPrecioVenta() * cantidad;
                    break;
                }
            }
        }

        // Calcular IVA (16%)
        double iva = subtotal * 0.16;
        double total = subtotal + iva;

        // Actualizar TextViews
        tvSubtotal.setText(String.format("$%.2f", subtotal));
        tvIva.setText(String.format("$%.2f", iva));
        tvTotal.setText(String.format("$%.2f", total));
    }

    private void mostrarCarrito() {
        if (productosCarrito.isEmpty()) {
            Toast.makeText(this, "El carrito está vacío", Toast.LENGTH_SHORT).show();
            return;
        }

        // Crear mensaje con los productos del carrito
        StringBuilder mensaje = new StringBuilder("🛒 Productos en el carrito:\n\n");
        double subtotal = 0.0;

        for (Map.Entry<Integer, Integer> entry : productosCarrito.entrySet()) {
            int productoId = entry.getKey();
            int cantidad = entry.getValue();

            // Buscar el producto
            for (Producto producto : listaProductos) {
                if (producto.getIdProducto() == productoId) {
                    double totalProducto = producto.getPrecioVenta() * cantidad;
                    subtotal += totalProducto;

                    mensaje.append("• ").append(producto.getNombre())
                            .append(" x").append(cantidad)
                            .append(" = $").append(String.format("%.2f", totalProducto))
                            .append("\n");
                    break;
                }
            }
        }

        mensaje.append("\nSubtotal: $").append(String.format("%.2f", subtotal));

        // Mostrar diálogo
        new android.app.AlertDialog.Builder(this)
                .setTitle("Carrito de Compras")
                .setMessage(mensaje.toString())
                .setPositiveButton("Cerrar", null)
                .show();
    }

    private void finalizarVenta() {
        if (productosCarrito.isEmpty()) {
            Toast.makeText(this, "No hay productos en el carrito", Toast.LENGTH_SHORT).show();
            return;
        }

        // Convertir carrito a formato para pasar a FinalizarVentaActivity
        HashMap<String, String> carritoConvertido = new HashMap<>();
        double subtotal = 0.0;

        for (Map.Entry<Integer, Integer> entry : productosCarrito.entrySet()) {
            int productoId = entry.getKey();
            int cantidad = entry.getValue();

            for (Producto producto : listaProductos) {
                if (producto.getIdProducto() == productoId) {
                    double totalProducto = producto.getPrecioVenta() * cantidad;
                    subtotal += totalProducto;

                    String valor = cantidad + "|" + producto.getNombre() + "|" + producto.getPrecioVenta();
                    carritoConvertido.put(String.valueOf(productoId), valor);
                    break;
                }
            }
        }

        double iva = subtotal * 0.16;
        double total = subtotal + iva;

        // Ir a la actividad de finalizar venta
        Intent intent = new Intent(this, FinalizarVentaActivity.class);
        intent.putExtra("productosCarrito", carritoConvertido);
        intent.putExtra("subtotal", subtotal);
        intent.putExtra("iva", iva);
        intent.putExtra("total", total);

        startActivityForResult(intent, REQUEST_FINALIZAR_VENTA);
    }

    private void mostrarDialogoProductoNoEncontrado(String codigoBarras) {
        new android.app.AlertDialog.Builder(this)
                .setTitle("Producto No Encontrado")
                .setMessage("El código de barras " + codigoBarras + " no está registrado en el sistema.\n\n" +
                        "¿Desea agregar el producto manualmente?")
                .setPositiveButton("Buscar Manualmente", (dialog, which) -> {
                    etBuscarProducto.requestFocus();
                    etBuscarProducto.setText(codigoBarras);
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    // ✅ MANEJAR PERMISOS DE CÁMARA
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_CAMERA_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permiso concedido, iniciar escaneo
                escanearCodigoBarras();
            } else {
                Toast.makeText(this, "Permiso de cámara denegado", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Actualizar lista de productos al regresar
        cargarProductos();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (productoDAO != null) {
            productoDAO.cerrar();
        }
    }
}