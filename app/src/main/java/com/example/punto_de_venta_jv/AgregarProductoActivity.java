package com.example.punto_de_venta_jv;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.punto_de_venta_jv.daos.ProductoDAO;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;

public class AgregarProductoActivity extends AppCompatActivity {

    private static final String TAG = "AgregarProductoActivity";
    private static final int CAMERA_PERMISSION_REQUEST = 101;

    private TextInputEditText etNombre, etPrecioVenta, etPrecioCompra, etCategoria,
            etCodigoBarras, etStock, etStockMinimo, etUnidadMedida;
    private TextInputLayout layoutCodigoBarras;
    private MaterialButton btnGuardar, btnCancelar, btnEscanearCodigo;
    private ProductoDAO productoDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agregar_producto);

        Log.d(TAG, "🔄 Iniciando AgregarProductoActivity");

        inicializarVistas();
        configurarEventos();

        verificarCodigoBarrasEntrante();
    }

    private void inicializarVistas() {
        try {
            // Campos de texto
            etNombre = findViewById(R.id.etNombre);
            etPrecioVenta = findViewById(R.id.etPrecioVenta);
            etPrecioCompra = findViewById(R.id.etPrecioCompra);
            etCategoria = findViewById(R.id.etCategoria);
            etCodigoBarras = findViewById(R.id.etCodigoBarras);
            etStock = findViewById(R.id.etStock);
            etStockMinimo = findViewById(R.id.etStockMinimo);
            etUnidadMedida = findViewById(R.id.etUnidadMedida);

            // Layout del código de barras (para el icono)
            layoutCodigoBarras = findViewById(R.id.layoutCodigoBarras);

            // Botones
            btnGuardar = findViewById(R.id.btnGuardar);
            btnCancelar = findViewById(R.id.btnCancelar);
            btnEscanearCodigo = findViewById(R.id.btnEscanearCodigo);

            productoDAO = new ProductoDAO(this);

            Log.d(TAG, "✅ Vistas inicializadas correctamente");

        } catch (Exception e) {
            Log.e(TAG, "❌ Error inicializando vistas: " + e.getMessage());
            Toast.makeText(this, "Error inicializando", Toast.LENGTH_SHORT).show();
        }
    }

    private void verificarCodigoBarrasEntrante() {
        try {
            Intent intent = getIntent();
            if (intent != null && intent.hasExtra("CODIGO_BARRAS")) {
                String codigoBarras = intent.getStringExtra("CODIGO_BARRAS");
                if (codigoBarras != null && !codigoBarras.isEmpty() && etCodigoBarras != null) {
                    etCodigoBarras.setText(codigoBarras);
                    Log.d(TAG, "✅ Código de barras recibido: " + codigoBarras);

                    if (etNombre != null) {
                        etNombre.requestFocus();
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "❌ Error verificando código entrante: " + e.getMessage());
        }
    }

    private void configurarEventos() {
        // Botón Guardar
        btnGuardar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                guardarProducto();
            }
        });

        // Botón Cancelar
        btnCancelar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Botón Escanear Código (si existe)
        if (btnEscanearCodigo != null) {
            btnEscanearCodigo.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Log.d(TAG, "📷 Botón escanear presionado");
                    iniciarEscaneoCodigoBarras();
                }
            });
        }

        // Configurar el icono del TextInputLayout para escanear
        if (layoutCodigoBarras != null) {
            layoutCodigoBarras.setEndIconOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Log.d(TAG, "📷 Icono de escáner presionado");
                    iniciarEscaneoCodigoBarras();
                }
            });
        }

        // También configurar clic en el campo de código de barras
        if (etCodigoBarras != null) {
            etCodigoBarras.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    mostrarOpcionesCodigoBarras();
                }
            });

            etCodigoBarras.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    mostrarOpcionesCodigoBarras();
                    return true;
                }
            });
        }

        Log.d(TAG, "✅ Eventos configurados");
    }

    private void mostrarOpcionesCodigoBarras() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Código de Barras");
        builder.setMessage("¿Cómo quieres ingresar el código?");

        String[] opciones = {"Escanear con cámara", "Ingresar manualmente", "Generar automático", "Cancelar"};

        builder.setItems(opciones, (dialog, which) -> {
            switch (which) {
                case 0: // Escanear
                    iniciarEscaneoCodigoBarras();
                    break;

                case 1: // Ingresar manualmente
                    mostrarDialogoIngresoManual();
                    break;

                case 2: // Generar automático
                    generarCodigoBarrasAutomatico();
                    break;

                case 3: // Cancelar
                    dialog.dismiss();
                    break;
            }
        });

        builder.show();
    }

    private void iniciarEscaneoCodigoBarras() {
        try {
            if (checkCameraPermission()) {
                iniciarEscaneoZXing();
            } else {
                solicitarPermisoCamara();
            }
        } catch (Exception e) {
            Log.e(TAG, "❌ Error iniciando escaneo: " + e.getMessage());
            mostrarDialogoIngresoManual();
        }
    }

    private boolean checkCameraPermission() {
        return ContextCompat.checkSelfPermission(this,
                Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED;
    }

    private void solicitarPermisoCamara() {
        ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.CAMERA},
                CAMERA_PERMISSION_REQUEST);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == CAMERA_PERMISSION_REQUEST) {
            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                iniciarEscaneoZXing();
            } else {
                Toast.makeText(this,
                        "Se necesita permiso de cámara para escanear",
                        Toast.LENGTH_LONG).show();
                mostrarDialogoIngresoManual();
            }
        }
    }

    private void iniciarEscaneoZXing() {
        try {
            IntentIntegrator integrator = new IntentIntegrator(this);
            integrator.setPrompt("Escanea el código de barras");
            integrator.setBeepEnabled(true);
            integrator.setOrientationLocked(true);
            integrator.setDesiredBarcodeFormats(IntentIntegrator.ALL_CODE_TYPES);
            integrator.setCameraId(0);
            integrator.setBarcodeImageEnabled(false);
            integrator.initiateScan();

        } catch (Exception e) {
            Log.e(TAG, "❌ Error con ZXing: " + e.getMessage());
            mostrarDialogoIngresoManual();
        }
    }

    private void mostrarDialogoIngresoManual() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Ingresar Código Manualmente");

        final android.widget.EditText input = new android.widget.EditText(this);
        input.setHint("Ej: 750100123456");
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setSingleLine(true);

        if (etCodigoBarras != null && etCodigoBarras.getText() != null) {
            String codigoActual = etCodigoBarras.getText().toString();
            if (!codigoActual.isEmpty()) {
                input.setText(codigoActual);
                input.setSelection(codigoActual.length());
            }
        }

        builder.setView(input);

        builder.setPositiveButton("Aceptar", (dialog, which) -> {
            String codigo = input.getText().toString().trim();
            if (!codigo.isEmpty() && etCodigoBarras != null) {
                etCodigoBarras.setText(codigo);
            }
        });

        builder.setNegativeButton("Cancelar", null);

        builder.show();
    }

    private void generarCodigoBarrasAutomatico() {
        try {
            String codigoGenerado = productoDAO.generarCodigoBarrasUnico();
            if (codigoGenerado != null && !codigoGenerado.isEmpty() && etCodigoBarras != null) {
                etCodigoBarras.setText(codigoGenerado);
                Toast.makeText(this, "Código generado", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e(TAG, "❌ Error generando código: " + e.getMessage());
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        if (result != null) {
            if (result.getContents() != null) {
                String codigoEscaneado = result.getContents();
                Log.d(TAG, "✅ Código escaneado: " + codigoEscaneado);

                if (etCodigoBarras != null) {
                    etCodigoBarras.setText(codigoEscaneado);
                    verificarCodigoExistente(codigoEscaneado);
                }
            } else {
                Log.d(TAG, "❌ Escaneo cancelado");
            }
        }
    }

    private void verificarCodigoExistente(String codigoBarras) {
        try {
            if (codigoBarras.length() >= 3) {
                productoDAO.abrir();
                boolean existe = productoDAO.existeCodigoBarras(codigoBarras);

                if (existe) {
                    AlertDialog.Builder builder = new AlertDialog.Builder(this);
                    builder.setTitle("⚠️ Código Ya Existe");
                    builder.setMessage("Este código ya está registrado.\n¿Quieres usar otro código?");

                    builder.setPositiveButton("Cambiar", (dialog, which) -> {
                        etCodigoBarras.setText("");
                        etCodigoBarras.requestFocus();
                    });

                    builder.setNegativeButton("Continuar", null);

                    builder.show();
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "❌ Error verificando código: " + e.getMessage());
        }
    }

    private void guardarProducto() {
        try {
            // Obtener valores de los campos
            String nombre = etNombre.getText().toString().trim();
            String precioVentaStr = etPrecioVenta.getText().toString().trim();
            String precioCompraStr = etPrecioCompra.getText().toString().trim();
            String categoria = etCategoria.getText().toString().trim(); // Cambiado de Categoria a categoria
            String codigoBarras = etCodigoBarras.getText().toString().trim();
            String stockStr = etStock.getText().toString().trim();
            String stockMinimoStr = etStockMinimo.getText().toString().trim();
            String unidadMedida = etUnidadMedida.getText().toString().trim();

            Log.d(TAG, "💾 Validando datos del producto:");
            Log.d(TAG, "   Nombre: " + nombre);
            Log.d(TAG, "   Precio Venta: " + precioVentaStr);
            Log.d(TAG, "   Código Barras: " + codigoBarras);
            Log.d(TAG, "   Categoría: " + categoria);

            // Validaciones básicas
            if (nombre.isEmpty()) {
                etNombre.setError("Ingrese el nombre del producto");
                etNombre.requestFocus();
                Toast.makeText(this, "❌ Ingrese el nombre del producto", Toast.LENGTH_SHORT).show();
                return;
            }

            if (precioVentaStr.isEmpty()) {
                etPrecioVenta.setError("Ingrese el precio de venta");
                etPrecioVenta.requestFocus();
                Toast.makeText(this, "❌ Ingrese el precio de venta", Toast.LENGTH_SHORT).show();
                return;
            }

            if (categoria.isEmpty()) {
                categoria = "General";
            }

            if (unidadMedida.isEmpty()) {
                unidadMedida = "Unidad";
            }

            // Convertir valores numéricos
            double precioVenta;
            double precioCompra;
            int stock;
            int stockMinimo;

            try {
                precioVenta = Double.parseDouble(precioVentaStr);
                if (precioVenta <= 0) {
                    etPrecioVenta.setError("El precio debe ser mayor a 0");
                    etPrecioVenta.requestFocus();
                    Toast.makeText(this, "❌ El precio debe ser mayor a 0", Toast.LENGTH_SHORT).show();
                    return;
                }
            } catch (NumberFormatException e) {
                etPrecioVenta.setError("Precio inválido");
                etPrecioVenta.requestFocus();
                Toast.makeText(this, "❌ Precio de venta inválido", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                precioCompra = precioCompraStr.isEmpty() ? 0 : Double.parseDouble(precioCompraStr);
            } catch (NumberFormatException e) {
                precioCompra = 0;
            }

            try {
                stock = stockStr.isEmpty() ? 0 : Integer.parseInt(stockStr);
                if (stock < 0) {
                    etStock.setError("El stock no puede ser negativo");
                    etStock.requestFocus();
                    Toast.makeText(this, "❌ Stock no puede ser negativo", Toast.LENGTH_SHORT).show();
                    return;
                }
            } catch (NumberFormatException e) {
                stock = 0;
            }

            try {
                stockMinimo = stockMinimoStr.isEmpty() ? 5 : Integer.parseInt(stockMinimoStr);
                if (stockMinimo < 0) {
                    etStockMinimo.setError("Stock mínimo no puede ser negativo");
                    etStockMinimo.requestFocus();
                    Toast.makeText(this, "❌ Stock mínimo no puede ser negativo", Toast.LENGTH_SHORT).show();
                    return;
                }
            } catch (NumberFormatException e) {
                stockMinimo = 5;
            }

            Log.d(TAG, "📊 Datos validados - Listos para guardar:");
            Log.d(TAG, "   Precio Venta: " + precioVenta);
            Log.d(TAG, "   Precio Compra: " + precioCompra);
            Log.d(TAG, "   Stock: " + stock);

            // Hacer las variables final para usar en la lambda
            final String finalNombre = nombre;
            final double finalPrecioVenta = precioVenta;
            final double finalPrecioCompra = precioCompra;
            final String finalCategoria = categoria;
            final String finalCodigoBarras = codigoBarras;
            final int finalStock = stock;
            final int finalStockMinimo = stockMinimo;
            final String finalUnidadMedida = unidadMedida;

            // Verificar si el código de barras ya existe
            if (!codigoBarras.isEmpty()) {
                productoDAO.abrir();
                boolean existeCodigo = productoDAO.existeCodigoBarras(codigoBarras);

                if (existeCodigo) {
                    AlertDialog.Builder builder = new AlertDialog.Builder(this);
                    builder.setTitle("⚠️ Código Ya Existe");
                    builder.setMessage("El código " + codigoBarras + " ya está registrado.\n¿Continuar de todos modos?");

                    builder.setPositiveButton("SÍ, CONTINUAR", (dialog, which) -> {
                        // Usar las variables finales en la lambda
                        guardarProductoEnBD(
                                finalNombre,
                                finalPrecioVenta,
                                finalPrecioCompra,
                                finalCategoria,
                                finalCodigoBarras,
                                finalStock,
                                finalStockMinimo,
                                finalUnidadMedida
                        );
                    });

                    builder.setNegativeButton("NO, CAMBIAR", (dialog, which) -> {
                        etCodigoBarras.requestFocus();
                        etCodigoBarras.selectAll();
                    });

                    builder.show();
                    return;
                }
            }

            // Guardar directamente si no hay problemas con el código
            guardarProductoEnBD(
                    nombre,
                    precioVenta,
                    precioCompra,
                    categoria,
                    codigoBarras,
                    stock,
                    stockMinimo,
                    unidadMedida
            );

        } catch (Exception e) {
            Log.e(TAG, "💥 ERROR en guardarProducto: " + e.getMessage(), e);
            Toast.makeText(this, "❌ Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void guardarProductoEnBD(String nombre, double precioVenta, double precioCompra,
                                     String categoria, String codigoBarras, int stock,
                                     int stockMinimo, String unidadMedida) {
        try {
            Log.d(TAG, "💾 Guardando producto en BD...");
            Log.d(TAG, "   Nombre: " + nombre);
            Log.d(TAG, "   Precio Venta: " + precioVenta);
            Log.d(TAG, "   Código Barras: " + codigoBarras);

            // Asegurar que el DAO esté inicializado
            if (productoDAO == null) {
                productoDAO = new ProductoDAO(this);
            }

            // Asegurar que la BD esté abierta
            productoDAO.abrir();

            // Llamar al método agregarProducto
            boolean exito = productoDAO.agregarProducto(
                    nombre,
                    precioVenta,
                    precioCompra,
                    categoria,
                    codigoBarras,
                    stock,
                    unidadMedida
            );

            if (exito) {
                Log.d(TAG, "✅ Producto guardado exitosamente en BD");

                // Mostrar mensaje de éxito
                runOnUiThread(() -> {
                    Toast.makeText(AgregarProductoActivity.this,
                            "✅ Producto agregado correctamente",
                            Toast.LENGTH_SHORT).show();

                    // Cerrar la actividad
                    setResult(RESULT_OK);
                    finish();
                });

            } else {
                Log.e(TAG, "❌ Error al guardar producto en BD");

                runOnUiThread(() -> {
                    Toast.makeText(AgregarProductoActivity.this,
                            "❌ Error al guardar el producto. Intenta nuevamente.",
                            Toast.LENGTH_LONG).show();
                });

                // Debug adicional
                verificarBaseDatos();
            }

        } catch (Exception e) {
            Log.e(TAG, "💥 ERROR CRÍTICO guardando en BD: " + e.getMessage(), e);

            runOnUiThread(() -> {
                Toast.makeText(AgregarProductoActivity.this,
                        "❌ Error crítico: " + e.getMessage(),
                        Toast.LENGTH_LONG).show();
            });
        }
    }

    private void limpiarCampos() {
        if (etNombre != null) etNombre.setText("");
        if (etPrecioVenta != null) etPrecioVenta.setText("");
        if (etPrecioCompra != null) etPrecioCompra.setText("");
        if (etCategoria != null) etCategoria.setText("General");
        if (etCodigoBarras != null) etCodigoBarras.setText("");
        if (etStock != null) etStock.setText("0");
        if (etStockMinimo != null) etStockMinimo.setText("5");
        if (etUnidadMedida != null) etUnidadMedida.setText("Unidad");

        if (etNombre != null) {
            etNombre.requestFocus();
        }
    }

    private void verificarBaseDatos() {
        try {
            Log.d(TAG, "🔍 Verificando estado de la base de datos...");

            // Verificar si la tabla existe
            productoDAO.abrir();
            productoDAO.verificarTablaProductos();

            // Listar productos actuales
            productoDAO.listarTodosProductos();

        } catch (Exception e) {
            Log.e(TAG, "❌ Error verificando BD: " + e.getMessage());
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (productoDAO != null) {
            productoDAO.cerrar();
        }
    }
}