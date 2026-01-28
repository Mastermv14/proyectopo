package com.example.punto_de_venta_jv;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.example.punto_de_venta_jv.daos.ProductoDAO;
import com.example.punto_de_venta_jv.daos.VentaDAO;
import com.example.punto_de_venta_jv.models.Producto;
import com.example.punto_de_venta_jv.models.Venta;
import java.util.ArrayList;
import java.util.List;

public class BusquedaGlobalActivity extends AppCompatActivity {

    private static final String TAG = "BusquedaGlobalActivity";

    // Views
    private TextInputEditText etBusqueda;
    private MaterialButton btnFiltroProductos, btnFiltroVentas, btnFiltroClientes;
    private ProgressBar progressBar;

    // Layouts de resultados
    private LinearLayout layoutResultadosProductos, layoutResultadosVentas, layoutResultadosClientes;
    private TextView tvEmptyProductos, tvEmptyVentas, tvEmptyClientes;
    private MaterialCardView cardProductos, cardVentas, cardClientes;

    // DAOs
    private ProductoDAO productoDAO;
    private VentaDAO ventaDAO;

    // Datos
    private List<Producto> productosEncontrados = new ArrayList<>();
    private List<Venta> ventasEncontradas = new ArrayList<>();
    private List<Object> clientesEncontrados = new ArrayList<>();

    // Estado de filtros
    private boolean filtroProductosActivo = true;
    private boolean filtroVentasActivo = true;
    private boolean filtroClientesActivo = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_menu_busqueda);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Log.d(TAG, "🔍 Iniciando Búsqueda Global");

        // Inicializar DAOs
        productoDAO = new ProductoDAO(this);
        ventaDAO = new VentaDAO(this);

        inicializarVistas();
        configurarEventos();

        Log.d(TAG, "✅ Búsqueda Global inicializada");
    }

    private void inicializarVistas() {
        Log.d(TAG, "🔄 Inicializando vistas...");

        // Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Barra de búsqueda
        etBusqueda = findViewById(R.id.etBusqueda);

        // Botones de filtro
        btnFiltroProductos = findViewById(R.id.btnFiltroProductos);
        btnFiltroVentas = findViewById(R.id.btnFiltroVentas);
        btnFiltroClientes = findViewById(R.id.btnFiltroClientes);

        // Progress bar
        progressBar = findViewById(R.id.progressBar);

        // Layouts de resultados
        layoutResultadosProductos = findViewById(R.id.layoutResultadosProductos);
        layoutResultadosVentas = findViewById(R.id.layoutResultadosVentas);
        layoutResultadosClientes = findViewById(R.id.layoutResultadosClientes);

        // Textos vacíos
        tvEmptyProductos = findViewById(R.id.tvEmptyProductos);
        tvEmptyVentas = findViewById(R.id.tvEmptyVentas);
        tvEmptyClientes = findViewById(R.id.tvEmptyClientes);

        // Cards
        cardProductos = findViewById(R.id.cardProductos);
        cardVentas = findViewById(R.id.cardVentas);
        cardClientes = findViewById(R.id.cardClientes);

        Log.d(TAG, "✅ Vistas inicializadas");
    }

    private void configurarEventos() {
        Log.d(TAG, "🔄 Configurando eventos...");

        // Listener para búsqueda en tiempo real
        etBusqueda.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                String query = s.toString().trim();
                if (query.length() >= 2) {
                    Log.d(TAG, "🔍 Buscando: " + query);
                    realizarBusqueda(query);
                } else if (query.isEmpty()) {
                    limpiarResultados();
                }
            }
        });

        // Listeners para botones de filtro
        btnFiltroProductos.setOnClickListener(v -> {
            filtroProductosActivo = !filtroProductosActivo;
            actualizarBotonFiltro(btnFiltroProductos, filtroProductosActivo);
            actualizarVisibilidadSecciones();
            String query = etBusqueda.getText().toString().trim();
            if (!query.isEmpty() && query.length() >= 2) {
                realizarBusqueda(query);
            }
        });

        btnFiltroVentas.setOnClickListener(v -> {
            filtroVentasActivo = !filtroVentasActivo;
            actualizarBotonFiltro(btnFiltroVentas, filtroVentasActivo);
            actualizarVisibilidadSecciones();
            String query = etBusqueda.getText().toString().trim();
            if (!query.isEmpty() && query.length() >= 2) {
                realizarBusqueda(query);
            }
        });

        btnFiltroClientes.setOnClickListener(v -> {
            filtroClientesActivo = !filtroClientesActivo;
            actualizarBotonFiltro(btnFiltroClientes, filtroClientesActivo);
            actualizarVisibilidadSecciones();
            String query = etBusqueda.getText().toString().trim();
            if (!query.isEmpty() && query.length() >= 2) {
                realizarBusqueda(query);
            }
        });

        // Navigation icon click
        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> {
            Log.d(TAG, "⬅️ Botón volver clickeado");
            finish();
        });

        Log.d(TAG, "✅ Eventos configurados");
    }

    private void actualizarBotonFiltro(MaterialButton boton, boolean activo) {
        if (activo) {
            boton.setBackgroundColor(getColor(R.color.primary_color));
            boton.setTextColor(getColor(R.color.white));
        } else {
            boton.setBackgroundColor(getColor(R.color.gray));
            boton.setTextColor(getColor(R.color.white));
        }
    }

    private void realizarBusqueda(String query) {
        Log.d(TAG, "🎯 Ejecutando búsqueda: " + query);

        mostrarLoading(true);

        // Ejecutar en hilo separado para no bloquear la UI
        new Thread(() -> {
            try {
                // Realizar búsquedas según los filtros activos
                if (filtroProductosActivo) {
                    buscarProductos(query);
                }

                if (filtroVentasActivo) {
                    buscarVentas(query);
                }

                if (filtroClientesActivo) {
                    buscarClientes(query);
                }

                // Actualizar UI en el hilo principal
                runOnUiThread(this::actualizarResultados);

            } catch (Exception e) {
                Log.e(TAG, "❌ Error en búsqueda: " + e.getMessage());
                runOnUiThread(() -> {
                    Toast.makeText(this, "Error en la búsqueda", Toast.LENGTH_SHORT).show();
                    mostrarLoading(false);
                });
            }
        }).start();
    }

    private void buscarProductos(String query) {
        try {
            Log.d(TAG, "📦 Buscando productos: " + query);
            productosEncontrados = productoDAO.buscarProductos(query);
            Log.d(TAG, "✅ Productos encontrados: " + productosEncontrados.size());
        } catch (Exception e) {
            Log.e(TAG, "❌ Error buscando productos: " + e.getMessage());
            productosEncontrados.clear();
        }
    }

    private void buscarVentas(String query) {
        try {
            Log.d(TAG, "💰 Buscando ventas: " + query);
            ventasEncontradas = ventaDAO.buscarVentas(query);
            Log.d(TAG, "✅ Ventas encontradas: " + ventasEncontradas.size());
        } catch (Exception e) {
            Log.e(TAG, "❌ Error buscando ventas: " + e.getMessage());
            ventasEncontradas.clear();
        }
    }

    private void buscarClientes(String query) {
        try {
            Log.d(TAG, "👥 Buscando clientes: " + query);
            // Por ahora datos de ejemplo
            clientesEncontrados.clear();

            // Aquí puedes implementar la búsqueda de clientes cuando tengas la clase Cliente
            // clientesEncontrados = clienteDAO.buscarClientes(query);

            Log.d(TAG, "✅ Clientes encontrados: " + clientesEncontrados.size());
        } catch (Exception e) {
            Log.e(TAG, "❌ Error buscando clientes: " + e.getMessage());
            clientesEncontrados.clear();
        }
    }

    private void actualizarResultados() {
        Log.d(TAG, "🔄 Actualizando resultados...");

        mostrarLoading(false);
        actualizarVisibilidadSecciones();

        // Actualizar productos
        actualizarResultadosProductos();

        // Actualizar ventas
        actualizarResultadosVentas();

        // Actualizar clientes
        actualizarResultadosClientes();

        Log.d(TAG, "✅ Resultados actualizados");
    }

    private void actualizarResultadosProductos() {
        layoutResultadosProductos.removeAllViews();

        if (productosEncontrados.isEmpty()) {
            tvEmptyProductos.setVisibility(View.VISIBLE);
        } else {
            tvEmptyProductos.setVisibility(View.GONE);

            for (Producto producto : productosEncontrados) {
                View itemView = crearItemProducto(producto);
                layoutResultadosProductos.addView(itemView);
            }
        }
    }

    private void actualizarResultadosVentas() {
        layoutResultadosVentas.removeAllViews();

        if (ventasEncontradas.isEmpty()) {
            tvEmptyVentas.setVisibility(View.VISIBLE);
        } else {
            tvEmptyVentas.setVisibility(View.GONE);

            for (Venta venta : ventasEncontradas) {
                View itemView = crearItemVenta(venta);
                layoutResultadosVentas.addView(itemView);
            }
        }
    }

    private void actualizarResultadosClientes() {
        layoutResultadosClientes.removeAllViews();

        if (clientesEncontrados.isEmpty()) {
            tvEmptyClientes.setVisibility(View.VISIBLE);
        } else {
            tvEmptyClientes.setVisibility(View.GONE);

            // Mensaje informativo
            TextView tvInfo = new TextView(this);
            tvInfo.setText("Funcionalidad de clientes en desarrollo");
            tvInfo.setTextColor(getColor(R.color.gray));
            tvInfo.setTextSize(14f);
            tvInfo.setPadding(16, 16, 16, 16);
            layoutResultadosClientes.addView(tvInfo);
        }
    }

    private View crearItemProducto(Producto producto) {
        // Crear layout dinámico para producto (mismo código que antes)
        LinearLayout itemLayout = new LinearLayout(this);
        itemLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        itemLayout.setOrientation(LinearLayout.HORIZONTAL);
        itemLayout.setPadding(32, 16, 32, 16);
        itemLayout.setBackgroundResource(android.R.drawable.list_selector_background);
        itemLayout.setClickable(true);

        // ... (resto del código igual)

        return itemLayout;
    }

    private View crearItemVenta(Venta venta) {
        // Crear layout dinámico para venta (mismo código que antes)
        LinearLayout itemLayout = new LinearLayout(this);
        itemLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        itemLayout.setOrientation(LinearLayout.HORIZONTAL);
        itemLayout.setPadding(32, 16, 32, 16);
        itemLayout.setBackgroundResource(android.R.drawable.list_selector_background);
        itemLayout.setClickable(true);

        // ... (resto del código igual)

        return itemLayout;
    }

    private void actualizarVisibilidadSecciones() {
        cardProductos.setVisibility(filtroProductosActivo ? View.VISIBLE : View.GONE);
        cardVentas.setVisibility(filtroVentasActivo ? View.VISIBLE : View.GONE);
        cardClientes.setVisibility(filtroClientesActivo ? View.VISIBLE : View.GONE);
    }

    private void mostrarLoading(boolean mostrar) {
        progressBar.setVisibility(mostrar ? View.VISIBLE : View.GONE);
    }

    private void limpiarResultados() {
        Log.d(TAG, "🧹 Limpiando resultados");

        productosEncontrados.clear();
        ventasEncontradas.clear();
        clientesEncontrados.clear();

        layoutResultadosProductos.removeAllViews();
        layoutResultadosVentas.removeAllViews();
        layoutResultadosClientes.removeAllViews();

        tvEmptyProductos.setVisibility(View.VISIBLE);
        tvEmptyVentas.setVisibility(View.VISIBLE);
        tvEmptyClientes.setVisibility(View.VISIBLE);

        mostrarLoading(false);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "🔚 Búsqueda Global finalizada");
    }
}