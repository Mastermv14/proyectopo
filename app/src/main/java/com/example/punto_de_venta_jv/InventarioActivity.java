package com.example.punto_de_venta_jv;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.punto_de_venta_jv.daos.ProductoDAO;
import com.example.punto_de_venta_jv.models.Producto;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class InventarioActivity extends AppCompatActivity {

    private static final String TAG = "InventarioActivity";

    // Views
    private TextView tvNombreUsuario, tvRolUsuario, tvFechaActual;
    private TextView tvTotalProductos, tvStockBajo, tvSinStock, tvAlertas;
    private Button btnVerProductos, btnAgregarProducto, btnAjustarStock, btnCerrarSesion;

    // ✅ NUEVO: Botón Volver a Admin
    private Button btnVolverAdmin;
    private boolean esUsuarioAdmin = false;

    // DAO
    private ProductoDAO productoDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventario);

        Log.d(TAG, "📦 Iniciando Gestión de Inventario");

        // Inicializar DAO
        productoDAO = new ProductoDAO(this);

        inicializarVistas();

        // ✅ DETECTAR SI EL USUARIO ES ADMIN
        detectarTipoUsuario();

        configurarEventos();
        cargarDatosUsuario();
        cargarResumenInventario();
        verificarAlertas();

        Log.d(TAG, "✅ InventarioActivity inicializada");
    }

    private void inicializarVistas() {
        Log.d(TAG, "🔄 Inicializando vistas...");

        try {
            // TextViews de información
            tvNombreUsuario = findViewById(R.id.tvNombreUsuario);
            tvRolUsuario = findViewById(R.id.tvRolUsuario);
            tvFechaActual = findViewById(R.id.tvFechaActual);

            // Resumen
            tvTotalProductos = findViewById(R.id.tvTotalProductos);
            tvStockBajo = findViewById(R.id.tvStockBajo);
            tvSinStock = findViewById(R.id.tvSinStock);
            tvAlertas = findViewById(R.id.tvAlertas);

            // Botones
            btnVerProductos = findViewById(R.id.btnVerProductos);
            btnAgregarProducto = findViewById(R.id.btnAgregarProducto);
            btnAjustarStock = findViewById(R.id.btnAjustarStock);
            btnCerrarSesion = findViewById(R.id.btnCerrarSesion);

            // ✅ AGREGAR ESTE BOTÓN NUEVO (debes agregarlo en el XML primero)
            btnVolverAdmin = findViewById(R.id.btnVolverAdmin);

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
                    (esUsuarioAdmin ? "ADMIN" : "INVENTARIO") +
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
                    btnCerrarSesion.setVisibility(View.GONE); // Ocultar botón Cerrar Sesión

                    // Mostrar indicador en nombre
                    if (tvNombreUsuario != null) {
                        tvNombreUsuario.setText("ADMIN en Inventario");
                    }
                    if (tvRolUsuario != null) {
                        tvRolUsuario.setText("Administrador");
                    }

                    Log.d(TAG, "✅ UI configurada para ADMIN");
                } else {
                    // Si es usuario de inventario normal, ocultar botón Volver a Admin
                    btnVolverAdmin.setVisibility(View.GONE);
                    btnCerrarSesion.setVisibility(View.VISIBLE); // Mostrar botón Cerrar Sesión

                    Log.d(TAG, "✅ UI configurada para INVENTARIO");
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "❌ Error configurando UI: " + e.getMessage());
        }
    }

    private void configurarEventos() {
        Log.d(TAG, "🔄 Configurando eventos...");

        // Ver Productos
        btnVerProductos.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.d(TAG, "📋 Mostrando lista de productos");
                verProductos();
            }
        });

        // Agregar Producto
        btnAgregarProducto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.d(TAG, "➕ Agregando nuevo producto");
                agregarProducto();
            }
        });

        // Ajustar Stock
        btnAjustarStock.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.d(TAG, "📊 Ajustando stock");
                ajustarStock();
            }
        });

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

        // Cerrar Sesión
        btnCerrarSesion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.d(TAG, "🔒 Cerrando sesión");
                salir();
            }
        });

        Log.d(TAG, "✅ Eventos configurados");
    }

    // ✅ MÉTODO PARA VOLVER AL ADMIN
    private void volverAlAdmin() {
        Log.d(TAG, "🏠 Volviendo al Panel de Administración");
        try {
            Intent intent = new Intent(InventarioActivity.this, admin.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();

            Toast.makeText(this, "Volviendo al panel de administración", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Log.e(TAG, "❌ Error volviendo al admin: " + e.getMessage());
            Toast.makeText(this, "Error al volver al admin", Toast.LENGTH_SHORT).show();
        }
    }

    // ✅ MÉTODO SALIR CON DETECCIÓN DE ADMIN
    private void salir() {
        try {
            if (esUsuarioAdmin) {
                // Si es admin, volver al panel de admin
                Log.d(TAG, "🏠 Admin detectado - Volviendo al panel");
                volverAlAdmin();
                return;
            }

            // Si es usuario de inventario normal, cerrar sesión
            new AlertDialog.Builder(this)
                    .setTitle("Confirmar Salida")
                    .setMessage("¿Estás seguro de que quieres cerrar sesión?")
                    .setPositiveButton("Sí", (dialog, which) -> {
                        SharedPreferences prefs = getSharedPreferences("LoginPrefs", MODE_PRIVATE);
                        SharedPreferences.Editor editor = prefs.edit();
                        editor.clear();
                        editor.apply();

                        Intent intent = new Intent(InventarioActivity.this, pantalla_login.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();

                        Toast.makeText(InventarioActivity.this, "Sesión cerrada", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("No", null)
                    .show();

        } catch (Exception e) {
            Log.e(TAG, "❌ Error al salir: " + e.getMessage());
            Toast.makeText(this, "Error al cerrar sesión", Toast.LENGTH_SHORT).show();
        }
    }

    private void cargarDatosUsuario() {
        try {
            SharedPreferences prefs = getSharedPreferences("LoginPrefs", MODE_PRIVATE);
            String nombre = prefs.getString("userName", "Usuario");
            String rol = prefs.getString("userRole", "Inventario");

            if (esUsuarioAdmin) {
                tvNombreUsuario.setText("ADMIN en Inventario");
                tvRolUsuario.setText("Administrador");
            } else {
                tvNombreUsuario.setText(nombre);
                tvRolUsuario.setText(rol);
            }

            // Fecha actual
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            String fechaActual = sdf.format(Calendar.getInstance().getTime());
            tvFechaActual.setText(fechaActual);

            Log.d(TAG, "✅ Datos de usuario cargados: " + nombre);

        } catch (Exception e) {
            Log.e(TAG, "❌ Error cargando datos de usuario: " + e.getMessage());
        }
    }

    private void cargarResumenInventario() {
        try {
            // Obtener todos los productos activos
            List<Producto> productos = productoDAO.obtenerTodosProductos();
            int totalProductos = productos.size();

            // Contar productos con stock bajo y sin stock
            int stockBajo = 0;
            int sinStock = 0;

            for (Producto producto : productos) {
                if (producto.getStock() == 0) {
                    sinStock++;
                } else if (producto.getStock() <= producto.getStockMinimo()) {
                    stockBajo++;
                }
            }

            // Actualizar UI
            tvTotalProductos.setText(String.valueOf(totalProductos));
            tvStockBajo.setText(String.valueOf(stockBajo));
            tvSinStock.setText(String.valueOf(sinStock));

            Log.d(TAG, "✅ Resumen de inventario cargado - Total: " + totalProductos);

        } catch (Exception e) {
            Log.e(TAG, "❌ Error cargando resumen de inventario: " + e.getMessage());
            // Valores por defecto
            tvTotalProductos.setText("0");
            tvStockBajo.setText("0");
            tvSinStock.setText("0");
        }
    }

    private void verificarAlertas() {
        try {
            List<Producto> productosBajoStock = productoDAO.obtenerProductosBajoStock();
            List<Producto> productosAgotados = productoDAO.obtenerProductosPorEstadoStock("agotados");

            StringBuilder alertas = new StringBuilder();

            if (productosBajoStock.isEmpty() && productosAgotados.isEmpty()) {
                tvAlertas.setText("No hay alertas en este momento");
            } else {
                if (!productosAgotados.isEmpty()) {
                    alertas.append("⚠️ ").append(productosAgotados.size())
                            .append(" producto(s) AGOTADO(S)\n");
                }
                if (!productosBajoStock.isEmpty()) {
                    alertas.append("⚠️ ").append(productosBajoStock.size())
                            .append(" producto(s) con STOCK BAJO\n");
                }
                tvAlertas.setText(alertas.toString());
            }

            Log.d(TAG, "✅ Alertas verificadas");

        } catch (Exception e) {
            Log.e(TAG, "❌ Error verificando alertas: " + e.getMessage());
            tvAlertas.setText("Error al cargar alertas");
        }
    }

    private void verProductos() {
        try {
            Intent intent = new Intent(this, GestionProductosActivity.class);
            startActivity(intent);
            Toast.makeText(this, "Cargando lista de productos", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Log.e(TAG, "❌ Error mostrando productos: " + e.getMessage());
            Toast.makeText(this, "Error al cargar productos", Toast.LENGTH_SHORT).show();
        }
    }

    private void agregarProducto() {
        try {
            Intent intent = new Intent(this, AgregarProductoActivity.class);
            startActivity(intent);
        } catch (Exception e) {
            Log.e(TAG, "❌ Error agregando producto: " + e.getMessage());
            Toast.makeText(this, "Error al agregar producto", Toast.LENGTH_SHORT).show();
        }
    }

    private void ajustarStock() {
        try {
            Intent intent = new Intent(this, Ajustar_Stock.class);
            startActivity(intent);
            Log.d(TAG, "📊 Abriendo actividad de ajuste de stock");
        } catch (Exception e) {
            Log.e(TAG, "❌ Error abriendo ajuste de stock: " + e.getMessage());
            Toast.makeText(this, "Error al abrir ajuste de stock", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "🔄 Actualizando inventario...");
        cargarResumenInventario();
        verificarAlertas();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (productoDAO != null) {
            productoDAO.cerrar();
        }
        Log.d(TAG, "🔚 InventarioActivity finalizada");
    }
}