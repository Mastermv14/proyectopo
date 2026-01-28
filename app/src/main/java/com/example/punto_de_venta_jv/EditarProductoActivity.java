package com.example.punto_de_venta_jv;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.example.punto_de_venta_jv.daos.ProductoDAO;
import com.example.punto_de_venta_jv.models.Producto;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class EditarProductoActivity extends AppCompatActivity {

    private static final String TAG = "EditarProducto";

    private TextInputEditText etNombre, etPrecioVenta, etPrecioCompra, etCategoria,
            etCodigoBarras, etStock, etStockMinimo, etUnidadMedida;
    private MaterialButton btnGuardar, btnCancelar, btnEliminar;

    private Producto producto;
    private int productoId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_editar_producto);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Log.d(TAG, "✅ EditarProductoActivity iniciada");

        // Obtener ID del producto del Intent
        productoId = getIntent().getIntExtra("producto_id", -1);
        Log.d(TAG, "📦 ID del producto recibido: " + productoId);

        inicializarVistas();
        cargarDatosProducto();
        configurarEventos();
    }

    private void inicializarVistas() {
        Log.d(TAG, "🔄 Inicializando vistas...");

        // TextInputEditText
        etNombre = findViewById(R.id.etNombre);
        etPrecioVenta = findViewById(R.id.etPrecioVenta);
        etPrecioCompra = findViewById(R.id.etPrecioCompra);
        etCategoria = findViewById(R.id.etCategoria);
        etCodigoBarras = findViewById(R.id.etCodigoBarras);
        etStock = findViewById(R.id.etStock);
        etStockMinimo = findViewById(R.id.etStockMinimo);
        etUnidadMedida = findViewById(R.id.etUnidadMedida);

        // Botones
        btnGuardar = findViewById(R.id.btnGuardar);
        btnCancelar = findViewById(R.id.btnCancelar);
        btnEliminar = findViewById(R.id.btnEliminar);

        Log.d(TAG, "✅ Vistas inicializadas");
    }

    private void cargarDatosProducto() {
        Log.d(TAG, "🔄 Cargando datos del producto...");

        if (productoId == -1) {
            Log.e(TAG, "❌ No se recibió ID de producto");
            Toast.makeText(this, "Error: No se pudo cargar el producto", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        ProductoDAO productoDAO = new ProductoDAO(this);
        producto = productoDAO.obtenerProductoPorId(productoId);
        productoDAO.cerrar();

        if (producto != null) {
            // Llenar los campos con los datos del producto
            etNombre.setText(producto.getNombre());
            etPrecioVenta.setText(String.valueOf(producto.getPrecioVenta()));
            etPrecioCompra.setText(String.valueOf(producto.getPrecioCompra()));
            etCategoria.setText(producto.getCategoria());
            etCodigoBarras.setText(producto.getCodigoBarras());
            etStock.setText(String.valueOf(producto.getStock()));
            etStockMinimo.setText(String.valueOf(producto.getStockMinimo()));
            etUnidadMedida.setText(producto.getUnidadMedida());

            Log.d(TAG, "✅ Datos del producto cargados: " + producto.getNombre());
        } else {
            Log.e(TAG, "❌ Producto no encontrado con ID: " + productoId);
            Toast.makeText(this, "Error: Producto no encontrado", Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void configurarEventos() {
        Log.d(TAG, "🔄 Configurando eventos...");

        // Botón Guardar
        btnGuardar.setOnClickListener(v -> {
            Log.d(TAG, "💾 Guardando cambios del producto...");
            guardarCambios();
        });

        // Botón Cancelar
        btnCancelar.setOnClickListener(v -> {
            Log.d(TAG, "❌ Cancelando edición...");
            finish();
        });

        // Botón Eliminar
        btnEliminar.setOnClickListener(v -> {
            Log.d(TAG, "🗑️ Solicitando eliminación del producto...");
            confirmarEliminacion();
        });

        Log.d(TAG, "✅ Eventos configurados");
    }

    private void guardarCambios() {
        ProductoDAO productoDAO = new ProductoDAO(this);

        boolean pruebaExitosa = productoDAO.pruebaActualizacionDirecta(productoId);
        Log.d(TAG, "🧪 Resultado prueba: " + pruebaExitosa);


        Log.d(TAG, "🔄 Validando y guardando cambios...");
        Log.d(TAG, "📋 Producto ID a actualizar: " + productoId); // <-- Agregar esto

        // Validar campos obligatorios
        if (etNombre.getText().toString().trim().isEmpty()) {
            etNombre.setError("El nombre es obligatorio");
            return;
        }

        if (etPrecioVenta.getText().toString().trim().isEmpty()) {
            etPrecioVenta.setError("El precio de venta es obligatorio");
            return;
        }

        try {
            // Obtener valores de los campos
            String nombre = etNombre.getText().toString().trim();
            double precioVenta = Double.parseDouble(etPrecioVenta.getText().toString());
            double precioCompra = etPrecioCompra.getText().toString().isEmpty() ? 0 :
                    Double.parseDouble(etPrecioCompra.getText().toString());
            String categoria = etCategoria.getText().toString().trim();
            String codigoBarras = etCodigoBarras.getText().toString().trim();
            int stock = etStock.getText().toString().isEmpty() ? 0 :
                    Integer.parseInt(etStock.getText().toString());
            int stockMinimo = etStockMinimo.getText().toString().isEmpty() ? 5 :
                    Integer.parseInt(etStockMinimo.getText().toString());
            String unidadMedida = etUnidadMedida.getText().toString().trim();

            // ✅ DEBUG: Mostrar todos los valores
            Log.d(TAG, "📝 Valores a actualizar:");
            Log.d(TAG, "   ID: " + productoId);
            Log.d(TAG, "   Nombre: " + nombre);
            Log.d(TAG, "   Precio Venta: " + precioVenta);
            Log.d(TAG, "   Stock: " + stock);
            Log.d(TAG, "   Stock Mínimo: " + stockMinimo);

            // Actualizar producto en la base de datos

            boolean actualizado = productoDAO.actualizarProducto(
                    productoId, nombre, precioVenta, precioCompra, categoria,
                    codigoBarras, stock, stockMinimo, unidadMedida
            );
            productoDAO.cerrar();

            if (actualizado) {
                Log.d(TAG, "✅ Producto actualizado correctamente");
                Toast.makeText(this, "Producto actualizado correctamente", Toast.LENGTH_SHORT).show();

                // Devolver resultado a la actividad anterior
                Intent resultIntent = new Intent();
                resultIntent.putExtra("producto_actualizado", true);
                setResult(RESULT_OK, resultIntent);
                finish();
            } else {
                Log.e(TAG, "❌ Error al actualizar producto");

                // ✅ VERIFICAR SI EL PRODUCTO EXISTE
                productoDAO = new ProductoDAO(this);
                Producto productoVerificado = productoDAO.obtenerProductoPorId(productoId);
                productoDAO.cerrar();

                if (productoVerificado == null) {
                    Toast.makeText(this, "Error: Producto no encontrado (ID: " + productoId + ")", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(this, "Error al actualizar. Intenta nuevamente.", Toast.LENGTH_SHORT).show();
                }
            }

        } catch (NumberFormatException e) {
            Log.e(TAG, "❌ Error en formato de números: " + e.getMessage());
            Toast.makeText(this, "Error: Verifica los formatos de precios y stock", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Log.e(TAG, "❌ Error al guardar cambios: " + e.getMessage());
            e.printStackTrace(); // <-- Agregar esto
            Toast.makeText(this, "Error al guardar cambios: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
    private void confirmarEliminacion() {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar Producto")
                .setMessage("¿Estás seguro de que quieres eliminar \"" + producto.getNombre() + "\"?\n\nEsta acción no se puede deshacer.")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    eliminarProducto();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void eliminarProducto() {
        Log.d(TAG, "🗑️ Eliminando producto...");

        ProductoDAO productoDAO = new ProductoDAO(this);
        boolean eliminado = productoDAO.desactivarProducto(productoId);
        productoDAO.cerrar();

        if (eliminado) {
            Log.d(TAG, "✅ Producto eliminado correctamente");
            Toast.makeText(this, "Producto eliminado: " + producto.getNombre(), Toast.LENGTH_SHORT).show();

            // Devolver resultado a la actividad anterior
            Intent resultIntent = new Intent();
            resultIntent.putExtra("producto_eliminado", true);
            setResult(RESULT_OK, resultIntent);
            finish();
        } else {
            Log.e(TAG, "❌ Error al eliminar producto");
            Toast.makeText(this, "Error al eliminar producto", Toast.LENGTH_SHORT).show();
        }
    }
}