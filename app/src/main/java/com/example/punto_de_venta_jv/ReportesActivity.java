package com.example.punto_de_venta_jv;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.punto_de_venta_jv.ProductosTopAdapter;
import com.example.punto_de_venta_jv.daos.ReporteDAO;
import com.example.punto_de_venta_jv.daos.VentaDAO;
import com.example.punto_de_venta_jv.models.ProductoTop;
import com.example.punto_de_venta_jv.models.ReporteVentas;
import com.example.punto_de_venta_jv.models.Venta;
import com.example.punto_de_venta_jv.models.VentaPorDia;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class ReportesActivity extends AppCompatActivity {

    private static final String TAG = "ReportesActivity";

    // Views
    private TextInputEditText etFechaInicio, etFechaFin;
    private MaterialButton btnFiltrar, btnVolverAdmin;
    private TextView tvTotalVentas, tvIngresosTotales, tvProductosVendidos, tvTicketPromedio;
    private TextView tvHoraPico, tvVentaMasAlta;
    private LinearLayout layoutVentasDia, layoutMetodosPago;
    private RecyclerView recyclerProductosTop;


    // DAOs
    private ReporteDAO reporteDAO;
    private VentaDAO ventaDAO;
    private ProductosTopAdapter productosTopAdapter;
    private Calendar calendarInicio, calendarFin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reportes);

        Log.d(TAG, "📊 Iniciando Centro de Reportes");

        // Inicializar DAOs
        reporteDAO = new ReporteDAO(this);
        ventaDAO = new VentaDAO(this);

        inicializarVistas();
        configurarEventos();
        cargarDatosIniciales();

        Log.d(TAG, "✅ Centro de Reportes inicializado");
    }

    private void inicializarVistas() {
        Log.d(TAG, "🔄 Inicializando vistas...");

        // Filtros
        etFechaInicio = findViewById(R.id.etFechaInicio);
        etFechaFin = findViewById(R.id.etFechaFin);
        btnFiltrar = findViewById(R.id.btnFiltrar);
        btnVolverAdmin = findViewById(R.id.btnVolverAdmin);

        // Resumen
        tvTotalVentas = findViewById(R.id.tvTotalVentas);
        tvIngresosTotales = findViewById(R.id.tvIngresosTotales);
        tvProductosVendidos = findViewById(R.id.tvProductosVendidos);
        tvTicketPromedio = findViewById(R.id.tvTicketPromedio);

        // Layouts dinámicos
        layoutVentasDia = findViewById(R.id.layoutVentasDia);
        layoutMetodosPago = findViewById(R.id.layoutMetodosPago);

        // Productos Top
        recyclerProductosTop = findViewById(R.id.recyclerProductosTop);

        // Estadísticas adicionales
        tvHoraPico = findViewById(R.id.tvHoraPico);
        tvVentaMasAlta = findViewById(R.id.tvVentaMasAlta);

        // Configurar RecyclerView
        productosTopAdapter = new ProductosTopAdapter(new ArrayList<>());
        recyclerProductosTop.setLayoutManager(new LinearLayoutManager(this));
        recyclerProductosTop.setAdapter(productosTopAdapter);
        recyclerProductosTop.setNestedScrollingEnabled(false);

        Log.d(TAG, "✅ Vistas inicializadas");
    }

    private void configurarEventos() {
        Log.d(TAG, "🔄 Configurando eventos...");

        // Fecha Inicio
        etFechaInicio.setOnClickListener(v -> mostrarDatePicker(true));

        // Fecha Fin
        etFechaFin.setOnClickListener(v -> mostrarDatePicker(false));

        // Botón Filtrar
        btnFiltrar.setOnClickListener(v -> {
            Log.d(TAG, "🎯 Botón Filtrar clickeado");
            aplicarFiltros();
        });

        // ✅ NUEVO: Botón Volver al Admin
        btnVolverAdmin.setOnClickListener(v -> {
            Log.d(TAG, "🎯 Botón Volver clickeado");
            volverAAdmin();
        });
        // Establecer fechas por defecto (últimos 7 días)
        calendarInicio = Calendar.getInstance();
        calendarInicio.add(Calendar.DAY_OF_YEAR, -7);
        calendarFin = Calendar.getInstance();

        actualizarTextosFecha();

        Log.d(TAG, "✅ Eventos configurados");
    }
    // ✅ MÉTODO PARA VOLVER AL PANEL DE ADMINISTRACIÓN
    private void volverAAdmin() {
        Log.d(TAG, "⬅️ Volviendo al Panel de Administración");

        try {
            Intent intent = new Intent(this, admin.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish(); // Cierra esta actividad
            Toast.makeText(this, "Volviendo al panel principal", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Log.e(TAG, "❌ Error al volver al admin: " + e.getMessage());
            Toast.makeText(this, "Error al volver al panel principal", Toast.LENGTH_SHORT).show();
            finish(); // Si hay error, al menos cierra esta actividad
        }
    }
    private void mostrarDatePicker(boolean esFechaInicio) {
        Calendar calendar = esFechaInicio ? calendarInicio : calendarFin;

        DatePickerDialog datePicker = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(year, month, dayOfMonth);
                    if (esFechaInicio) {
                        calendarInicio = calendar;
                    } else {
                        calendarFin = calendar;
                    }
                    actualizarTextosFecha();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        datePicker.show();
    }

    private void actualizarTextosFecha() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        etFechaInicio.setText(sdf.format(calendarInicio.getTime()));
        etFechaFin.setText(sdf.format(calendarFin.getTime()));
    }

    private void aplicarFiltros() {
        Log.d(TAG, "🔍 Aplicando filtros...");

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String fechaInicio = sdf.format(calendarInicio.getTime());
        String fechaFin = sdf.format(calendarFin.getTime());

        cargarDatosReportes(fechaInicio, fechaFin);
    }


    private void cargarDatosIniciales() {
        Log.d(TAG, "📥 Cargando datos iniciales...");

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String fechaInicio = sdf.format(calendarInicio.getTime());
        String fechaFin = sdf.format(calendarFin.getTime());

        cargarDatosReportes(fechaInicio, fechaFin);
    }

    private void cargarDatosReportes(String fechaInicio, String fechaFin) {
        Log.d(TAG, "📊 Cargando reportes desde " + fechaInicio + " hasta " + fechaFin);

        try {
            // Obtener todos los datos del período usando ReporteDAO
            ReporteVentas reportePeriodo = reporteDAO.obtenerReportePeriodo(fechaInicio, fechaFin);
            List<ProductoVendido> productosMasVendidos = reporteDAO.obtenerProductosMasVendidosPeriodo(fechaInicio, fechaFin);
            List<VentaPorMetodoPago> ventasPorMetodoPago = reporteDAO.obtenerVentasPorMetodoPagoPeriodo(fechaInicio, fechaFin);
            List<VentaPorDia> ventasPorDia = reporteDAO.obtenerVentasPorDiaPeriodo(fechaInicio, fechaFin);
            EstadisticasAdicionales estadisticas = reporteDAO.obtenerEstadisticasAdicionales(fechaInicio, fechaFin);

            // Actualizar interfaz con datos REALES
            actualizarResumenGeneral(reportePeriodo, productosMasVendidos);
            actualizarVentasPorDia(ventasPorDia);
            actualizarMetodosPago(ventasPorMetodoPago);
            actualizarProductosTop(productosMasVendidos);
            actualizarEstadisticasAdicionales(estadisticas);

            Toast.makeText(this, "Reportes actualizados", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Log.e(TAG, "❌ Error cargando reportes: " + e.getMessage());
            Toast.makeText(this, "Error al cargar reportes", Toast.LENGTH_SHORT).show();
        }
    }
    // ✅ ACTUALIZAR INTERFAZ CON DATOS REALES
    private void actualizarResumenGeneral(ReporteVentas reporte, List<ProductoVendido> productos) {
        tvTotalVentas.setText(String.valueOf(reporte.getTotalVentas()));
        tvIngresosTotales.setText(String.format("$%.2f", reporte.getTotalIngresos()));

        // Calcular total de productos vendidos
        int totalProductos = 0;
        for (ProductoVendido producto : productos) {
            totalProductos += producto.getCantidadVendida();
        }
        tvProductosVendidos.setText(String.valueOf(totalProductos));

        // Calcular ticket promedio
        double ticketPromedio = reporte.getTotalVentas() > 0 ?
                reporte.getTotalIngresos() / reporte.getTotalVentas() : 0;
        tvTicketPromedio.setText(String.format("$%.2f", ticketPromedio));
    }
    private void actualizarVentasPorDia(List<VentaPorDia> ventasPorDia) {
        // Limpiar layout
        layoutVentasDia.removeAllViews();

        try {
            if (ventasPorDia.isEmpty()) {
                TextView tvEmpty = new TextView(this);
                tvEmpty.setText("No hay datos de ventas para este período");
                tvEmpty.setTextColor(getColor(R.color.gray));
                tvEmpty.setTextSize(14f);
                layoutVentasDia.addView(tvEmpty);
                return;
            }

            // Encontrar el máximo para calcular proporciones
            double maxIngreso = 0;
            for (VentaPorDia ventaDia : ventasPorDia) {
                if (ventaDia.getTotalIngresos() > maxIngreso) {
                    maxIngreso = ventaDia.getTotalIngresos();
                }
            }

            // Formateador de fecha para mostrar día de la semana
            SimpleDateFormat sdfDisplay = new SimpleDateFormat("EEEE", new Locale("es", "ES"));
            SimpleDateFormat sdfParse = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

            for (VentaPorDia ventaDia : ventasPorDia) {
                View itemView = LayoutInflater.from(this).inflate(R.layout.item_venta_dia, layoutVentasDia, false);

                TextView tvDia = itemView.findViewById(R.id.tvDia);
                TextView tvMonto = itemView.findViewById(R.id.tvMonto);
                View progressBar = itemView.findViewById(R.id.progressBar);

                try {
                    // Convertir fecha a día de la semana
                    java.util.Date fecha = sdfParse.parse(ventaDia.getDia());
                    String diaSemana = sdfDisplay.format(fecha);
                    tvDia.setText(diaSemana);
                } catch (Exception e) {
                    tvDia.setText(ventaDia.getDia());
                }

                tvMonto.setText(String.format("$%.2f", ventaDia.getTotalIngresos()));

                // Configurar barra de progreso (ancho relativo)
                LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) progressBar.getLayoutParams();
                params.weight = maxIngreso > 0 ? (float) (ventaDia.getTotalIngresos() / maxIngreso) : 0;
                progressBar.setLayoutParams(params);

                layoutVentasDia.addView(itemView);
            }

        } catch (Exception e) {
            Log.e(TAG, "❌ Error actualizando ventas por día: " + e.getMessage());
        }
    }


    // ✅ MÉTODOS PARA OBTENER DATOS DEL PERIODO
    private ReporteVentas obtenerReportePeriodo(String fechaInicio, String fechaFin) {
        ReporteVentas reporte = new ReporteVentas();

        try {
            // Usar VentaDAO para obtener ventas del período
            List<Venta> ventas = ventaDAO.obtenerHistorialVentas(fechaInicio, fechaFin);

            int totalVentas = ventas.size();
            double totalIngresos = 0;
            double ventaMasAlta = 0;

            for (Venta venta : ventas) {
                totalIngresos += venta.getTotal();
                if (venta.getTotal() > ventaMasAlta) {
                    ventaMasAlta = venta.getTotal();
                }
            }

            reporte.setTotalVentas(totalVentas);
            reporte.setTotalIngresos(totalIngresos);
            reporte.setPromedioVenta(totalVentas > 0 ? totalIngresos / totalVentas : 0);

        } catch (Exception e) {
            Log.e(TAG, "❌ Error obteniendo reporte del período: " + e.getMessage());
        }

        return reporte;
    }

    private List<ProductoVendido> obtenerProductosMasVendidosPeriodo(String fechaInicio, String fechaFin) {
        List<ProductoVendido> productos = new ArrayList<>();

        try {
            // Consulta para productos más vendidos en el período
            String query = "SELECT p.nombre, SUM(dv.cantidad) as total_vendido " +
                    "FROM Detalle_Venta dv " +
                    "INNER JOIN Productos p ON dv.Id_producto = p.Id_producto " +
                    "INNER JOIN Ventas v ON dv.Id_venta = v.Id_venta " +
                    "WHERE date(v.fecha) BETWEEN date(?) AND date(?) " +
                    "GROUP BY p.Id_producto, p.nombre " +
                    "ORDER BY total_vendido DESC " +
                    "LIMIT 5";

            // Esta consulta necesitarías implementarla en tu VentaDAO
            // Por ahora uso datos de ejemplo
            productos.add(new ProductoVendido("Coca Cola", 25, 500.0));
            productos.add(new ProductoVendido("Sabritas", 18, 324.0));
            productos.add(new ProductoVendido("Galletas", 15, 225.0));
            productos.add(new ProductoVendido("Agua", 12, 120.0));
            productos.add(new ProductoVendido("Chocolate", 10, 150.0));

        } catch (Exception e) {
            Log.e(TAG, "❌ Error obteniendo productos más vendidos: " + e.getMessage());
        }

        return productos;
    }

    private List<VentaPorMetodoPago> obtenerVentasPorMetodoPagoPeriodo(String fechaInicio, String fechaFin) {
        List<VentaPorMetodoPago> ventas = new ArrayList<>();

        try {
            // Consulta para ventas por método de pago en el período
            String query = "SELECT metodo_pago, COUNT(*) as cantidad, SUM(total) as total " +
                    "FROM Ventas " +
                    "WHERE date(fecha) BETWEEN date(?) AND date(?) " +
                    "GROUP BY metodo_pago";

            // Esta consulta necesitarías implementarla en tu VentaDAO
            // Por ahora uso datos de ejemplo
            ventas.add(new VentaPorMetodoPago("Efectivo", 15, 2500.0));
            ventas.add(new VentaPorMetodoPago("Tarjeta", 8, 1200.0));
            ventas.add(new VentaPorMetodoPago("Transferencia", 3, 450.0));

        } catch (Exception e) {
            Log.e(TAG, "❌ Error obteniendo ventas por método de pago: " + e.getMessage());
        }

        return ventas;
    }

    // ✅ ACTUALIZAR INTERFAZ
    private void actualizarResumenGeneral(ReporteVentas reporte) {
        tvTotalVentas.setText(String.valueOf(reporte.getTotalVentas()));
        tvIngresosTotales.setText(String.format("$%.2f", reporte.getTotalIngresos()));

        // Calcular productos vendidos (sumar cantidad de todos los productos)
        int totalProductos = 0;
        List<ProductoVendido> productos = obtenerProductosMasVendidosPeriodo(
                new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendarInicio.getTime()),
                new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendarFin.getTime())
        );

        for (ProductoVendido producto : productos) {
            totalProductos += producto.getCantidadVendida();
        }

        tvProductosVendidos.setText(String.valueOf(totalProductos));

        // Calcular ticket promedio
        double ticketPromedio = reporte.getTotalVentas() > 0 ?
                reporte.getTotalIngresos() / reporte.getTotalVentas() : 0;
        tvTicketPromedio.setText(String.format("$%.2f", ticketPromedio));
    }

    private void actualizarVentasPorDia(String fechaInicio, String fechaFin) {
        // Limpiar layout
        layoutVentasDia.removeAllViews();

        try {
            // Obtener ventas por día del período
            List<Venta> ventas = ventaDAO.obtenerHistorialVentas(fechaInicio, fechaFin);

            // Agrupar por día (esto es un ejemplo simplificado)
            // En una implementación real, harías una consulta SQL para agrupar por día
            String[] dias = {"Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom"};
            double[] ventasPorDia = {1200, 1800, 1500, 2100, 1900, 2300, 2000};

            // Encontrar el máximo para calcular proporciones
            double maxVenta = 0;
            for (double venta : ventasPorDia) {
                if (venta > maxVenta) maxVenta = venta;
            }

            for (int i = 0; i < dias.length; i++) {
                View itemView = LayoutInflater.from(this).inflate(R.layout.item_venta_dia, layoutVentasDia, false);

                TextView tvDia = itemView.findViewById(R.id.tvDia);
                TextView tvMonto = itemView.findViewById(R.id.tvMonto);
                View progressBar = itemView.findViewById(R.id.progressBar);

                tvDia.setText(dias[i]);
                tvMonto.setText(String.format("$%.2f", ventasPorDia[i]));

                // Configurar barra de progreso (ancho relativo)
                LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) progressBar.getLayoutParams();
                params.weight = maxVenta > 0 ? (float) (ventasPorDia[i] / maxVenta) : 0;
                progressBar.setLayoutParams(params);

                layoutVentasDia.addView(itemView);
            }

        } catch (Exception e) {
            Log.e(TAG, "❌ Error actualizando ventas por día: " + e.getMessage());
        }
    }

    private void actualizarMetodosPago(List<VentaPorMetodoPago> ventasPorMetodo) {
        // Limpiar layout
        layoutMetodosPago.removeAllViews();

        try {
            // Calcular total para porcentajes
            double totalGeneral = 0;
            for (VentaPorMetodoPago venta : ventasPorMetodo) {
                totalGeneral += venta.getTotal();
            }

            int[] colores = {R.color.green, R.color.blue, R.color.orange, R.color.gray};
            int colorIndex = 0;

            for (VentaPorMetodoPago venta : ventasPorMetodo) {
                View itemView = LayoutInflater.from(this).inflate(R.layout.item_metodo_pago, layoutMetodosPago, false);

                TextView tvMetodo = itemView.findViewById(R.id.tvMetodo);
                TextView tvPorcentaje = itemView.findViewById(R.id.tvPorcentaje);
                View colorIndicator = itemView.findViewById(R.id.colorIndicator);
                View progressBar = itemView.findViewById(R.id.progressBar);

                tvMetodo.setText(venta.getMetodoPago());

                double porcentaje = totalGeneral > 0 ? (venta.getTotal() / totalGeneral) * 100 : 0;
                tvPorcentaje.setText(String.format("%.0f%%", porcentaje));

                // Configurar color del indicador
                colorIndicator.setBackgroundColor(getColor(colores[colorIndex % colores.length]));
                progressBar.setBackgroundColor(getColor(colores[colorIndex % colores.length]));
                colorIndex++;

                // Configurar barra de progreso
                LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) progressBar.getLayoutParams();
                params.weight = (float) (porcentaje / 100);
                progressBar.setLayoutParams(params);

                layoutMetodosPago.addView(itemView);
            }

        } catch (Exception e) {
            Log.e(TAG, "❌ Error actualizando métodos de pago: " + e.getMessage());
        }
    }

    private void actualizarProductosTop(List<ProductoVendido> productosMasVendidos) {
        List<ProductoTop> productosTop = new ArrayList<>();

        int rank = 1;
        for (ProductoVendido producto : productosMasVendidos) {
            productosTop.add(new ProductoTop(rank, producto.getNombre(), producto.getCantidadVendida()));
            rank++;

            // Solo mostrar top 5
            if (rank > 5) break;
        }

        productosTopAdapter.actualizarLista(productosTop);
    }

    private void actualizarEstadisticasAdicionales(EstadisticasAdicionales estadisticas) {
        try {
            if (estadisticas.getHoraPico() != null) {
                tvHoraPico.setText(estadisticas.getHoraPico());
            } else {
                tvHoraPico.setText("--:--");
            }

            if (estadisticas.getVentaMasAlta() > 0) {
                tvVentaMasAlta.setText(String.format("$%.2f", estadisticas.getVentaMasAlta()));
            } else {
                tvVentaMasAlta.setText("$0.00");
            }

        } catch (Exception e) {
            Log.e(TAG, "❌ Error actualizando estadísticas adicionales: " + e.getMessage());
            tvHoraPico.setText("--:--");
            tvVentaMasAlta.setText("$0.00");
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "🔚 ReportesActivity finalizada");
    }
}