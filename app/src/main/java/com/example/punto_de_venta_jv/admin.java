package com.example.punto_de_venta_jv;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.punto_de_venta_jv.daos.ProductoDAO;
import com.example.punto_de_venta_jv.daos.ReporteDAO;
import com.example.punto_de_venta_jv.daos.VentaDAO;
import com.example.punto_de_venta_jv.models.ReporteVentas;
import com.google.android.material.button.MaterialButton;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class admin extends AppCompatActivity {

    private static final String TAG = "AdminActivity";

    // DAOs para obtener datos reales
    private VentaDAO ventaDAO;
    private ProductoDAO productoDAO;
    private ReporteDAO reporteDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            EdgeToEdge.enable(this);
            setContentView(R.layout.activity_admin);
            Log.d(TAG, "✅ Layout activity_admin cargado");

            ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });

            // Inicializar DAOs
            ventaDAO = new VentaDAO(this);
            productoDAO = new ProductoDAO(this);
            reporteDAO = new ReporteDAO(this);

            inicializarVistas();
            configurarEventos();
            cargarDatosBasicos();

            Log.d(TAG, "✅ AdminActivity completamente inicializada");

        } catch (Exception e) {
            Log.e(TAG, "❌ Error en onCreate: " + e.getMessage());
            e.printStackTrace();
            Toast.makeText(this, "Error al iniciar la aplicación", Toast.LENGTH_LONG).show();
        }
    }

    private void inicializarVistas() {
        Log.d(TAG, "🔄 Inicializando vistas...");

        // TextViews de estadísticas
        TextView tvVentasHoy = findViewById(R.id.tvVentasHoy);
        TextView tvIngresosHoy = findViewById(R.id.tvIngresosHoy);
        TextView tvProductosBajos = findViewById(R.id.tvProductosBajos);

        if (tvVentasHoy != null) {
            tvVentasHoy.setText("0");
            Log.d(TAG, "✅ tvVentasHoy inicializado");
        }
        if (tvIngresosHoy != null) {
            tvIngresosHoy.setText("$0.00");
            Log.d(TAG, "✅ tvIngresosHoy inicializado");
        }
        if (tvProductosBajos != null) {
            tvProductosBajos.setText("0");
            Log.d(TAG, "✅ tvProductosBajos inicializado");
        }

        Log.d(TAG, "✅ Todas las vistas inicializadas");
    }

    private void configurarEventos() {
        Log.d(TAG, "🔄 Configurando eventos...");

        // Botones de acciones rápidas
        MaterialButton btnNuevaVenta = findViewById(R.id.btnNuevaVenta);
        MaterialButton btnAgregarProducto = findViewById(R.id.btnAgregarProducto);
        MaterialButton btnVerInventario = findViewById(R.id.btnVerInventario);
        MaterialButton btnCerrarSesion = findViewById(R.id.btnCerrarSesion);

        if (btnNuevaVenta != null) {
            btnNuevaVenta.setOnClickListener(v -> {
                Log.d(TAG, "🎯 Botón Nueva Venta clickeado");
                abrirVentaRapida();
            });
            Log.d(TAG, "✅ Botón Nueva Venta configurado");
        }

        if (btnAgregarProducto != null) {
            btnAgregarProducto.setOnClickListener(v -> {
                Log.d(TAG, "🎯 Botón Agregar Producto clickeado");
                abrirAgregarProducto();
            });
            Log.d(TAG, "✅ Botón Agregar Producto configurado");
        }

        if (btnVerInventario != null) {
            btnVerInventario.setOnClickListener(v -> {
                Log.d(TAG, "🎯 Botón Ver Inventario clickeado");
                abrirInventario();
            });
            Log.d(TAG, "✅ Botón Ver Inventario configurado");
        }

        if (btnCerrarSesion != null) {
            btnCerrarSesion.setOnClickListener(v -> {
                Log.d(TAG, "🎯 Botón Cerrar Sesión clickeado");
                cerrarSesion();
            });
            Log.d(TAG, "✅ Botón Cerrar Sesión configurado");
        }

        // Cards clickeables
        configurarCard(R.id.cardProductos, "Productos");
        configurarCard(R.id.cardVentas, "Ventas");
        configurarCard(R.id.cardReportes, "Reportes");
        configurarCard(R.id.cardUsuarios, "Usuarios");
        configurarCard(R.id.cardInventario, "Inventario");
        configurarCard(R.id.cardCajero, "Cajero");

        Log.d(TAG, "✅ Todos los eventos configurados");
    }

    private void configurarCard(int cardId, String nombre) {
        View card = findViewById(cardId);
        if (card != null) {
            Log.d(TAG, "🔍 Card " + nombre + " encontrada - Configurando click...");

            card.setOnClickListener(v -> {
                Log.d(TAG, "🎯 Card " + nombre + " CLICKEADA - Ejecutando acción");
                Toast.makeText(admin.this, "Card " + nombre + " clickeada", Toast.LENGTH_SHORT).show();
                manejarCardClickeada(nombre);
            });

            // Hacer la card clickeable y enfocable
            card.setClickable(true);
            card.setFocusable(true);
            card.setFocusableInTouchMode(true);

            Log.d(TAG, "Card " + nombre + " - Clickable: " + card.isClickable());
            Log.d(TAG, "Card " + nombre + " - Enabled: " + card.isEnabled());
            Log.d(TAG, "Card " + nombre + " - Focusable: " + card.isFocusable());

        } else {
            Log.e(TAG, "❌ Card " + nombre + " NO ENCONTRADA - ID: " + cardId);
        }
    }

    private void manejarCardClickeada(String nombreCard) {
        switch (nombreCard) {
            case "Productos":
                abrirGestionProductos();
                break;
            case "Ventas":
                abrirHistorialVentas();
                break;
            case "Reportes":
                abrirReportes();
                break;
            case "Usuarios":
                abrirGestionUsuarios();
                break;
            case "Inventario":
                abrirInventario();
                break;
            case "Cajero":
                abrirCajero();
                break;
        }
    }

    // 📦 FUNCIONALIDADES DE PRODUCTOS
    private void abrirGestionProductos() {
        Log.d(TAG, "➡️ Abriendo Gestión de Productos");
        try {
            Intent intent = new Intent(this, GestionProductosActivity.class);
            startActivity(intent);
            Toast.makeText(this, "Abriendo gestión de productos", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Log.e(TAG, "❌ Error abriendo Gestión Productos: " + e.getMessage());
            Toast.makeText(this, "Error al abrir gestión de productos", Toast.LENGTH_SHORT).show();
        }
    }

    private void abrirAgregarProducto() {
        Log.d(TAG, "➡️ Abriendo Agregar Producto");
        try {
            Intent intent = new Intent(this, AgregarProductoActivity.class);
            startActivity(intent);
            Toast.makeText(this, "Abriendo agregar producto", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Log.e(TAG, "❌ Error abriendo Agregar Producto: " + e.getMessage());
            Toast.makeText(this, "Error al abrir agregar producto", Toast.LENGTH_SHORT).show();
        }
    }

    // 🏪 FUNCIONALIDADES DE INVENTARIO - NUEVA

    private void abrirInventario() {
        Log.d(TAG, "📦 Abriendo Inventario");
        try {
            Intent intent = new Intent(this, InventarioActivity.class);

            // Agregar flag para indicar que viene del admin
            intent.putExtra("ES_ADMIN", true);

            startActivity(intent);
            Toast.makeText(this, "Abriendo módulo de inventario", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Log.e(TAG, "❌ Error abriendo Inventario: " + e.getMessage());
            Toast.makeText(this, "Error al abrir inventario", Toast.LENGTH_SHORT).show();
        }
    }

    // 💰 FUNCIONALIDADES DE CAJERO - NUEVA
    // En admin.java, modifica el método abrirCajero():
    private void abrirCajero() {
        Log.d(TAG, "💰 Abriendo Cajero");
        try {
            Intent intent = new Intent(this, CajeroActivity.class);

            // Agregar flag para indicar que viene del admin
            intent.putExtra("ES_ADMIN", true);

            startActivity(intent);
            Toast.makeText(this, "Abriendo módulo de cajero", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Log.e(TAG, "❌ Error abriendo Cajero: " + e.getMessage());
            Toast.makeText(this, "Error al abrir cajero", Toast.LENGTH_SHORT).show();
        }
    }

    // 💰 FUNCIONALIDADES DE VENTAS
    private void abrirVentaRapida() {
        Log.d(TAG, "🛒 Abriendo Venta Rápida");
        try {
            Intent intent = new Intent(this, VentaRapidaActivity.class);
            startActivity(intent);
            Toast.makeText(this, "Iniciando venta rápida", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Log.e(TAG, "❌ Error abriendo Venta Rápida: " + e.getMessage());
            Toast.makeText(this, "Error al abrir venta rápida", Toast.LENGTH_SHORT).show();
        }
    }

    private void abrirHistorialVentas() {
        Log.d(TAG, "🎯 Abriendo Historial de Ventas");
        try {
            Intent intent = new Intent(this, HistorialVentasActivity.class);
            startActivity(intent);
        } catch (Exception e) {
            Log.e(TAG, "❌ Error abriendo Historial Ventas: " + e.getMessage());
            Toast.makeText(this, "Error al abrir historial de ventas", Toast.LENGTH_SHORT).show();
        }
    }

    // 📊 FUNCIONALIDADES DE REPORTES
    private void abrirReportes() {
        Log.d(TAG, "➡️ Abriendo Reportes");
        try {
            Intent intent = new Intent(this, ReportesActivity.class);
            startActivity(intent);
            Toast.makeText(this, "Abriendo Reportes", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Log.e(TAG, "❌ Error abriendo Reportes: " + e.getMessage());
            Toast.makeText(this, "Error al abrir Reportes", Toast.LENGTH_SHORT).show();
        }
    }

    // 👥 FUNCIONALIDADES DE USUARIOS
    private void abrirGestionUsuarios() {
        Log.d(TAG, "➡️ Abriendo Gestión de Usuarios");
        try {
            Intent intent = new Intent(this, gestion_usuario.class);
            startActivity(intent);
            Toast.makeText(this, "Abriendo gestión de usuarios", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Log.e(TAG, "❌ Error abriendo Gestión Usuarios: " + e.getMessage());
            Toast.makeText(this, "Error al abrir gestión de usuarios", Toast.LENGTH_SHORT).show();
        }
    }

    // 🔍 BÚSQUEDA GLOBAL
    private void abrirBusquedaGlobal() {
        Log.d(TAG, "🔍 Abriendo Búsqueda Global");
        try {
            Intent intent = new Intent(this, BusquedaGlobalActivity.class);
            startActivity(intent);
        } catch (Exception e) {
            Log.e(TAG, "❌ Error abriendo Búsqueda Global: " + e.getMessage());
            Toast.makeText(this, "Error al abrir búsqueda", Toast.LENGTH_SHORT).show();
        }
    }

    // 📊 CARGA DE DATOS BÁSICOS
    private void cargarDatosBasicos() {
        Log.d(TAG, "🔄 Cargando datos básicos...");

        try {
            // Obtener fecha de hoy
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            String fechaHoy = sdf.format(Calendar.getInstance().getTime());

            // Obtener estadísticas del día
            ReporteVentas reporteHoy = reporteDAO.obtenerReportePeriodo(fechaHoy, fechaHoy);
            int productosBajosStock = productoDAO.obtenerProductosBajoStock().size();

            // Actualizar interfaz
            actualizarEstadisticas(reporteHoy, productosBajosStock);

            Log.d(TAG, "✅ Datos básicos cargados - Ventas hoy: " + reporteHoy.getTotalVentas());

        } catch (Exception e) {
            Log.e(TAG, "❌ Error cargando datos básicos: " + e.getMessage());
            // En caso de error, mostrar datos por defecto
            actualizarEstadisticas(new ReporteVentas(), 0);
        }

        Toast.makeText(this, "Panel de Administración cargado", Toast.LENGTH_SHORT).show();
    }

    private void actualizarEstadisticas(ReporteVentas reporte, int productosBajosStock) {
        TextView tvVentasHoy = findViewById(R.id.tvVentasHoy);
        TextView tvIngresosHoy = findViewById(R.id.tvIngresosHoy);
        TextView tvProductosBajos = findViewById(R.id.tvProductosBajos);

        if (tvVentasHoy != null) {
            tvVentasHoy.setText(String.valueOf(reporte.getTotalVentas()));
        }
        if (tvIngresosHoy != null) {
            tvIngresosHoy.setText(String.format("$%.2f", reporte.getTotalIngresos()));
        }
        if (tvProductosBajos != null) {
            tvProductosBajos.setText(String.valueOf(productosBajosStock));

            // Cambiar color si hay productos bajos de stock
            if (productosBajosStock > 0) {
                tvProductosBajos.setTextColor(getColor(R.color.red));
            }
        }
    }

    private void cerrarSesion() {
        Log.d(TAG, "🔒 Cerrando sesión...");

        // Limpiar preferencias
        SharedPreferences prefs = getSharedPreferences("LoginPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.clear();
        editor.apply();

        // Ir a pantalla de login
        Intent intent = new Intent(this, pantalla_login.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();

        Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show();
        Log.d(TAG, "✅ Sesión cerrada correctamente");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "🔄 onResume - Actualizando interfaz");
        cargarDatosBasicos(); // Actualizar datos cuando se regresa a esta actividad
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "🔚 onDestroy - Limpiando recursos");

        // Cerrar conexiones de base de datos si es necesario
        if (ventaDAO != null) {
            ventaDAO.cerrar();
        }
        if (productoDAO != null) {
            productoDAO.cerrar();
        }
    }
}