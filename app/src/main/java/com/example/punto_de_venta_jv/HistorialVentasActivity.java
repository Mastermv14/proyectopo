package com.example.punto_de_venta_jv;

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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.punto_de_venta_jv.daos.VentaDAO;
import com.example.punto_de_venta_jv.models.Venta;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.List;

public class HistorialVentasActivity extends AppCompatActivity {

    private static final String TAG = "HistorialVentas";

    private RecyclerView recyclerViewVentas;
    private TextView tvTotalVentas, tvTotalIngresos;
    private VentaDAO ventaDAO;
    private List<Venta> listaVentas;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_historial_ventas);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // ✅ INICIALIZACIÓN CORREGIDA - Sin duplicados
        inicializarToolbar();
        inicializarDAOs();
        inicializarVistas();
        cargarHistorialVentas();

        Log.d(TAG, "✅ HistorialVentasActivity iniciada correctamente");
        Toast.makeText(this, "Historial de Ventas", Toast.LENGTH_SHORT).show();
    }

    private void inicializarToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // ✅ Configurar navegación de manera segura
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Historial de Ventas");
        }

        // ✅ Configurar click del botón de navegación
        toolbar.setNavigationOnClickListener(v -> {
            Log.d(TAG, "🔙 Navegación hacia atrás");
            finish();
        });
    }

    private void inicializarDAOs() {
        ventaDAO = new VentaDAO(this);
    }

    private void inicializarVistas() {
        recyclerViewVentas = findViewById(R.id.recyclerViewVentas);
        tvTotalVentas = findViewById(R.id.tvTotalVentas);
        tvTotalIngresos = findViewById(R.id.tvTotalIngresos);

        // ✅ Configurar LayoutManager para el RecyclerView
        if (recyclerViewVentas != null) {
            recyclerViewVentas.setLayoutManager(new LinearLayoutManager(this));
            Log.d(TAG, "✅ RecyclerView configurado");
        } else {
            Log.e(TAG, "❌ RecyclerView no encontrado");
        }

        // ✅ Verificar que las vistas de texto existen
        if (tvTotalVentas == null) {
            Log.e(TAG, "❌ tvTotalVentas no encontrado");
        }
        if (tvTotalIngresos == null) {
            Log.e(TAG, "❌ tvTotalIngresos no encontrado");
        }
    }

    private void cargarHistorialVentas() {
        Log.d(TAG, "🔄 Cargando historial de ventas...");

        try {
            listaVentas = ventaDAO.obtenerHistorialVentas();

            if (listaVentas != null) {
                Log.d(TAG, "📊 Ventas obtenidas: " + listaVentas.size());

                // ✅ Configurar adapter de manera segura
                if (recyclerViewVentas != null) {
                    HistorialVentasAdapter adapter = new HistorialVentasAdapter(listaVentas, this::mostrarDetallesVenta);
                    recyclerViewVentas.setAdapter(adapter);
                    Log.d(TAG, "✅ Adapter configurado");
                }

                // ✅ Calcular y mostrar totales
                calcularYMostrarTotales();

                // ✅ Mostrar/ocultar estado vacío
                mostrarEstadoVacio();

            } else {
                Log.e(TAG, "❌ Lista de ventas es null");
                Toast.makeText(this, "Error al cargar el historial", Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            Log.e(TAG, "❌ Error cargando historial: " + e.getMessage());
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void calcularYMostrarTotales() {
        double totalIngresos = 0;
        for (Venta venta : listaVentas) {
            totalIngresos += venta.getTotal();
        }

        // ✅ Actualizar vistas de manera segura
        if (tvTotalVentas != null) {
            tvTotalVentas.setText("Total Ventas: " + listaVentas.size());
        }

        if (tvTotalIngresos != null) {
            tvTotalIngresos.setText("Ingresos Totales: $" + String.format("%.2f", totalIngresos));
        }

        Log.d(TAG, "💰 Total ventas: " + listaVentas.size() + " - Ingresos: $" + totalIngresos);
    }

    private void mostrarEstadoVacio() {
        View layoutVacio = findViewById(R.id.layoutVacio);
        if (layoutVacio != null) {
            if (listaVentas.isEmpty()) {
                layoutVacio.setVisibility(View.VISIBLE);
                if (recyclerViewVentas != null) {
                    recyclerViewVentas.setVisibility(View.GONE);
                }
                Log.d(TAG, "📭 Mostrando estado vacío");
            } else {
                layoutVacio.setVisibility(View.GONE);
                if (recyclerViewVentas != null) {
                    recyclerViewVentas.setVisibility(View.VISIBLE);
                }
            }
        }
    }

    private void mostrarDetallesVenta(Venta venta) {
        Log.d(TAG, "📋 Mostrando detalles de venta: " + venta.getFolio());

        // ✅ Implementación básica con Toast - puedes expandir esto
        String mensajeDetalles =
                "Folio: " + venta.getFolio() + "\n" +
                        "Fecha: " + venta.getFecha() + "\n" +
                        "Total: $" + String.format("%.2f", venta.getTotal()) + "\n" +
                        "Método Pago: " + venta.getMetodoPago() + "\n" +
                        "Subtotal: $" + String.format("%.2f", venta.getSubtotal()) + "\n" +
                        "IVA: $" + String.format("%.2f", venta.getIva());

        Toast.makeText(this, mensajeDetalles, Toast.LENGTH_LONG).show();

        // ✅ Para una implementación más avanzada, puedes usar:
        // mostrarDialogoDetalles(venta);
        // o iniciar una nueva actividad:
        // startActivity(new Intent(this, DetalleVentaActivity.class));
    }

    // ✅ Método opcional para mostrar diálogo de detalles
    /*
    private void mostrarDialogoDetalles(Venta venta) {
        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Detalles de Venta - " + venta.getFolio())
            .setMessage("Fecha: " + venta.getFecha() + "\n" +
                       "Total: $" + venta.getTotal() + "\n" +
                       "Método de Pago: " + venta.getMetodoPago() + "\n" +
                       "Subtotal: $" + venta.getSubtotal() + "\n" +
                       "IVA: $" + venta.getIva())
            .setPositiveButton("Cerrar", null)
            .show();
    }
    */

    @Override
    public boolean onSupportNavigateUp() {
        Log.d(TAG, "🔙 onSupportNavigateUp llamado");
        finish();
        return true;
    }

    public void volver(View view) {
        Log.d(TAG, "🔙 Botón volver clickeado");
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "🔚 Activity destruida");

        // ✅ Cerrar conexiones si es necesario
        if (ventaDAO != null) {
            // Si tu VentaDAO tiene método cerrar()
            // ventaDAO.cerrar();
        }
    }
}