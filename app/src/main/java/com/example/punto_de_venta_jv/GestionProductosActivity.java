package com.example.punto_de_venta_jv;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.punto_de_venta_jv.daos.ProductoDAO;
import com.example.punto_de_venta_jv.models.Producto;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class GestionProductosActivity extends AppCompatActivity {

    private static final String TAG = "GestionProductos";
    private RecyclerView recyclerViewProductos;
    private TextView tvContadorProductos;
    private TextView tvMensajeVacio;
    private TextView tvSubtituloVacio;
    private View layoutVacio;
    private FloatingActionButton fabAgregarProducto;
    private EditText etBuscarProducto;
    private ImageButton btnBuscar;
    private ImageButton btnLimpiarBusqueda;

    private List<Producto> listaProductosCompleta;
    private ProductoAdapter adapter;
    private Timer timerBusqueda;
    private boolean busquedaActiva = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_gestion_productos);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Log.d(TAG, "✅ onCreate iniciado");
        Toast.makeText(this, "Iniciando gestión de productos...", Toast.LENGTH_SHORT).show();

        inicializarVistas();
        configurarEventos();
        configurarBusqueda();
        cargarProductos();
    }

    private void inicializarVistas() {
        Log.d(TAG, "🔄 Inicializando vistas...");

        try {
            // Buscar vistas por ID
            recyclerViewProductos = findViewById(R.id.recyclerViewProductos);
            tvContadorProductos = findViewById(R.id.tvContadorProductos);
            layoutVacio = findViewById(R.id.layoutVacio);
            fabAgregarProducto = findViewById(R.id.fabAgregarProducto);
            etBuscarProducto = findViewById(R.id.etBuscarProducto);
            btnBuscar = findViewById(R.id.btnBuscar);
            btnLimpiarBusqueda = findViewById(R.id.btnLimpiarBusqueda);
            tvMensajeVacio = findViewById(R.id.tvMensajeVacio);
            tvSubtituloVacio = findViewById(R.id.tvSubtituloVacio);

            // Debug de vistas encontradas
            Log.d(TAG, "recyclerView: " + (recyclerViewProductos != null ? "ENCONTRADO" : "NO ENCONTRADO"));
            Log.d(TAG, "etBuscar: " + (etBuscarProducto != null ? "ENCONTRADO" : "NO ENCONTRADO"));
            Log.d(TAG, "btnBuscar: " + (btnBuscar != null ? "ENCONTRADO" : "NO ENCONTRADO"));
            Log.d(TAG, "btnLimpiar: " + (btnLimpiarBusqueda != null ? "ENCONTRADO" : "NO ENCONTRADO"));

            // Configurar RecyclerView
            if (recyclerViewProductos != null) {
                recyclerViewProductos.setLayoutManager(new LinearLayoutManager(this));
                Log.d(TAG, "✅ RecyclerView configurado");
            } else {
                Log.e(TAG, "❌ RecyclerView es NULL");
                Toast.makeText(this, "Error: RecyclerView no encontrado", Toast.LENGTH_LONG).show();
            }

        } catch (Exception e) {
            Log.e(TAG, "❌ Error inicializando vistas: " + e.getMessage());
            Toast.makeText(this, "Error inicializando: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void configurarEventos() {
        Log.d(TAG, "🔄 Configurando eventos...");

        // Configurar FAB
        if (fabAgregarProducto != null) {
            fabAgregarProducto.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Log.d(TAG, "🎯 FAB Agregar Producto CLICKEADO");
                    abrirAgregarProducto();
                }
            });
            Log.d(TAG, "✅ FAB configurado correctamente");
        } else {
            Log.e(TAG, "❌ FAB no encontrado");
        }
    }

    private void configurarBusqueda() {
        Log.d(TAG, "🔄 Configurando sistema de búsqueda...");

        // Configurar botón de búsqueda
        if (btnBuscar != null) {
            btnBuscar.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    buscarProductos();
                }
            });
        }

        // Configurar botón de limpiar búsqueda
        if (btnLimpiarBusqueda != null) {
            btnLimpiarBusqueda.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    limpiarBusqueda();
                }
            });
        }

        // Configurar búsqueda en tiempo real con TextWatcher
        if (etBuscarProducto != null) {
            etBuscarProducto.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    // Cancelar timer anterior si existe
                    if (timerBusqueda != null) {
                        timerBusqueda.cancel();
                    }

                    // Mostrar/ocultar botón de limpiar
                    if (btnLimpiarBusqueda != null) {
                        btnLimpiarBusqueda.setVisibility(
                                s.length() > 0 ? View.VISIBLE : View.GONE
                        );
                    }
                }

                @Override
                public void afterTextChanged(Editable s) {
                    // Búsqueda con delay para evitar múltiples consultas rápidas
                    timerBusqueda = new Timer();
                    timerBusqueda.schedule(new TimerTask() {
                        @Override
                        public void run() {
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    String query = s.toString().trim();
                                    if (query.length() >= 1) {
                                        buscarProductos();
                                    } else if (query.isEmpty() && busquedaActiva) {
                                        limpiarBusqueda();
                                    }
                                }
                            });
                        }
                    }, 500); // 500ms de delay
                }
            });
        }

        // Configurar búsqueda al presionar Enter
        if (etBuscarProducto != null) {
            etBuscarProducto.setOnEditorActionListener((v, actionId, event) -> {
                buscarProductos();
                return true;
            });
        }
    }

    private void buscarProductos() {
        String query = etBuscarProducto.getText().toString().trim();

        if (query.isEmpty()) {
            // Si la búsqueda está vacía, mostrar todos los productos
            limpiarBusqueda();
            return;
        }

        Log.d(TAG, "🔍 Buscando productos con query: " + query);
        busquedaActiva = true;

        try {
            ProductoDAO productoDAO = new ProductoDAO(this);
            List<Producto> resultados;

            // Verificar si es un código de barras (solo números)
            if (query.matches("\\d+")) {
                // Buscar por código de barras o ID
                Log.d(TAG, "🔢 Buscando por código/ID numérico");

                // Primero intentar por código de barras exacto
                Producto porCodigo = productoDAO.buscarPorCodigoBarras(query);
                if (porCodigo != null) {
                    resultados = new ArrayList<>();
                    resultados.add(porCodigo);
                } else {
                    // Si no encuentra por código, buscar por nombre
                    resultados = productoDAO.buscarProductos(query);
                }
            } else {
                // Buscar por nombre o categoría
                Log.d(TAG, "🔤 Buscando por texto: " + query);
                resultados = productoDAO.buscarProductos(query);
            }

            productoDAO.cerrar();

            // Actualizar UI con resultados
            actualizarUIResultados(resultados, query);

        } catch (Exception e) {
            Log.e(TAG, "❌ Error buscando productos: " + e.getMessage());
            Toast.makeText(this, "Error en búsqueda: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void actualizarUIResultados(List<Producto> resultados, String query) {
        if (adapter != null) {
            adapter.actualizarLista(resultados);
        } else {
            adapter = new ProductoAdapter(resultados,
                    new ProductoAdapter.OnProductoClickListener() {
                        @Override
                        public void onEditarClick(Producto producto) {
                            editarProducto(producto);
                        }

                        @Override
                        public void onEliminarClick(Producto producto) {
                            eliminarProducto(producto);
                        }

                        @Override
                        public void onProductoClick(Producto producto) {
                            mostrarDetallesProducto(producto);
                        }
                    },
                    ProductoAdapter.ModoVista.GESTION_COMPLETA);

            recyclerViewProductos.setAdapter(adapter);
        }

        // Actualizar contador
        if (tvContadorProductos != null) {
            String textoContador = resultados.size() + " producto" +
                    (resultados.size() != 1 ? "s" : "") +
                    " encontrado" + (resultados.size() != 1 ? "s" : "");

            if (busquedaActiva) {
                textoContador += " para '" + query + "'";
            }

            tvContadorProductos.setText(textoContador);
        }

        // Manejar estado vacío
        if (layoutVacio != null) {
            if (resultados.isEmpty()) {
                layoutVacio.setVisibility(View.VISIBLE);
                recyclerViewProductos.setVisibility(View.GONE);

                if (tvMensajeVacio != null) {
                    tvMensajeVacio.setText("No se encontraron productos");
                }

                if (tvSubtituloVacio != null) {
                    tvSubtituloVacio.setText("No hay resultados para: \"" + query + "\"");
                }
            } else {
                layoutVacio.setVisibility(View.GONE);
                recyclerViewProductos.setVisibility(View.VISIBLE);
            }
        }
    }

    private void limpiarBusqueda() {
        Log.d(TAG, "🧹 Limpiando búsqueda...");

        busquedaActiva = false;

        if (etBuscarProducto != null) {
            etBuscarProducto.setText("");
        }

        if (btnLimpiarBusqueda != null) {
            btnLimpiarBusqueda.setVisibility(View.GONE);
        }

        // Restaurar lista completa
        if (adapter != null && listaProductosCompleta != null) {
            adapter.actualizarLista(listaProductosCompleta);
        }

        // Actualizar UI
        actualizarUI(listaProductosCompleta != null ? listaProductosCompleta.size() : 0);
    }

    private void cargarProductos() {
        Log.d(TAG, "🔄 Cargando productos...");

        try {
            ProductoDAO productoDAO = new ProductoDAO(this);

            // Verificar tabla
            productoDAO.verificarTablaProductos();

            listaProductosCompleta = productoDAO.obtenerTodosProductos();
            Log.d(TAG, "📊 Productos obtenidos: " + listaProductosCompleta.size());

            // Si no hay productos, mostrar mensaje
            if (listaProductosCompleta.isEmpty()) {
                mostrarMensajeSinProductos();
            }

            // Configurar adapter
            if (recyclerViewProductos != null) {
                adapter = new ProductoAdapter(listaProductosCompleta,
                        new ProductoAdapter.OnProductoClickListener() {
                            @Override
                            public void onEditarClick(Producto producto) {
                                editarProducto(producto);
                            }

                            @Override
                            public void onEliminarClick(Producto producto) {
                                eliminarProducto(producto);
                            }

                            @Override
                            public void onProductoClick(Producto producto) {
                                mostrarDetallesProducto(producto);
                            }
                        },
                        ProductoAdapter.ModoVista.GESTION_COMPLETA);

                recyclerViewProductos.setAdapter(adapter);
                Log.d(TAG, "✅ Adapter configurado con " + listaProductosCompleta.size() + " productos");
            }

            // Actualizar UI
            actualizarUI(listaProductosCompleta.size());

            productoDAO.cerrar();

        } catch (Exception e) {
            Log.e(TAG, "❌ Error cargando productos: " + e.getMessage());
            Toast.makeText(this, "Error cargando productos: " + e.getMessage(), Toast.LENGTH_LONG).show();
            actualizarUI(0);
        }
    }

    private void actualizarUI(int cantidadProductos) {
        if (tvContadorProductos != null) {
            tvContadorProductos.setText(cantidadProductos + " producto" +
                    (cantidadProductos != 1 ? "s" : ""));
        }

        if (layoutVacio != null && recyclerViewProductos != null) {
            if (cantidadProductos == 0 && !busquedaActiva) {
                layoutVacio.setVisibility(View.VISIBLE);
                recyclerViewProductos.setVisibility(View.GONE);

                if (tvMensajeVacio != null) {
                    tvMensajeVacio.setText("No hay productos");
                }

                if (tvSubtituloVacio != null) {
                    tvSubtituloVacio.setText("Agrega tu primer producto");
                }
            } else {
                layoutVacio.setVisibility(View.GONE);
                recyclerViewProductos.setVisibility(View.VISIBLE);
            }
        }
    }

    // El resto de los métodos permanecen igual...
    private void abrirAgregarProducto() {
        Log.d(TAG, "➡️ Intentando abrir AgregarProductoActivity");
        try {
            Intent intent = new Intent(GestionProductosActivity.this, AgregarProductoActivity.class);
            startActivity(intent);
            Toast.makeText(this, "Abriendo formulario de producto", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Log.e(TAG, "❌ Error al abrir AgregarProductoActivity: " + e.getMessage());
            Toast.makeText(this, "Error: No se pudo abrir agregar producto", Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }

    private void mostrarMensajeSinProductos() {
        new AlertDialog.Builder(this)
                .setTitle("Sin Productos")
                .setMessage("No se encontraron productos en la base de datos.\n\n" +
                        "¿Desea agregar un producto de prueba para comenzar?")
                .setPositiveButton("Sí", (dialog, which) -> {
                    crearProductoPrueba();
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void crearProductoPrueba() {
        ProductoDAO productoDAO = new ProductoDAO(this);
        boolean creado = productoDAO.agregarProducto(
                "Producto de Prueba",
                100.00,
                80.00,
                "General",
                "PRUEBA001",
                10,
                "Unidad"
        );

        if (creado) {
            Toast.makeText(this, "✅ Producto de prueba creado", Toast.LENGTH_SHORT).show();
            cargarProductos();
        } else {
            Toast.makeText(this, "❌ Error al crear producto", Toast.LENGTH_SHORT).show();
        }

        productoDAO.cerrar();
    }

    private void mostrarDialogoDiagnostico(String diagnostico) {
        new AlertDialog.Builder(this)
                .setTitle("Diagnóstico de Base de Datos")
                .setMessage("No se encontraron productos activos.\n\n" + diagnostico)
                .setPositiveButton("Agregar Producto", (dialog, which) -> {
                    abrirAgregarProducto();
                })
                .setNegativeButton("Cerrar", null)
                .show();
    }

    private void mostrarDetallesProducto(Producto producto) {
        new AlertDialog.Builder(this)
                .setTitle("Detalles del Producto")
                .setMessage(
                        "Nombre: " + producto.getNombre() + "\n" +
                                "Precio: $" + producto.getPrecio() + "\n" +
                                "Stock: " + producto.getStock() + "\n" +
                                "Categoría: " + (producto.getCategoria() != null ? producto.getCategoria() : "Sin categoría") + "\n" +
                                "Código: " + (producto.getCodigoBarras() != null ? producto.getCodigoBarras() : "N/A")
                )
                .setPositiveButton("Aceptar", null)
                .show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == RESULT_OK) {
            Log.d(TAG, "🔄 Recargando productos después de edición/eliminación");
            cargarProductos();
        }
    }

    private void editarProducto(Producto producto) {
        Log.d(TAG, "✏️ Abriendo edición para: " + producto.getNombre());
        try {
            Intent intent = new Intent(GestionProductosActivity.this, EditarProductoActivity.class);
            intent.putExtra("producto_id", producto.getIdProducto());
            startActivityForResult(intent, 1);
        } catch (Exception e) {
            Log.e(TAG, "❌ Error al abrir edición: " + e.getMessage());
            Toast.makeText(this, "Error al abrir edición", Toast.LENGTH_SHORT).show();
        }
    }

    private void eliminarProducto(Producto producto) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar Producto")
                .setMessage("¿Estás seguro de que quieres eliminar \"" + producto.getNombre() + "\"?")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    ProductoDAO productoDAO = new ProductoDAO(this);
                    boolean eliminado = productoDAO.desactivarProducto(producto.getIdProducto());
                    productoDAO.cerrar();

                    if (eliminado) {
                        Toast.makeText(this, "Producto eliminado: " + producto.getNombre(), Toast.LENGTH_SHORT).show();
                        Log.d(TAG, "✅ Producto eliminado: " + producto.getNombre());
                        cargarProductos();
                    } else {
                        Toast.makeText(this, "Error al eliminar producto", Toast.LENGTH_SHORT).show();
                        Log.e(TAG, "❌ Error al eliminar producto: " + producto.getNombre());
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    public void volver(View view) {
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "🔄 onResume - Recargando productos");
        cargarProductos();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timerBusqueda != null) {
            timerBusqueda.cancel();
        }
        Log.d(TAG, "🔚 onDestroy");
    }
}