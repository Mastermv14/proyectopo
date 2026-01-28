package com.example.punto_de_venta_jv;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.punto_de_venta_jv.daos.ProductoDAO;
import com.example.punto_de_venta_jv.daos.VentaDAO;
import com.example.punto_de_venta_jv.models.DetalleVenta;
import com.example.punto_de_venta_jv.models.Producto;
import com.example.punto_de_venta_jv.models.Venta;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class FinalizarVentaActivity extends AppCompatActivity {
    private static final int REQUEST_METODO_PAGO = 100;

    private TextView tvTime, tvSubtotal, tvDiscount, tvTotal, tvSummary;
    private Button btnEditCustomer, btnAddDiscount, btnScheduleOrder, btnConfirmSale;
    private LinearLayout containerProductList;

    // Variables para los datos de la venta
    private HashMap<String, String> productosCarrito;
    private double subtotal = 0.0;
    private double iva = 0.0;
    private double totalOriginal = 0.0; // Total original SIN descuento
    private double totalConDescuento = 0.0; // Total CON descuento
    private double descuento = 0.0;
    private int totalItems = 0;

    // Variables para usuario y cliente
    private int idUsuario = 1;
    private int idCliente = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_finalizar_venta);

        // Inicializar vistas
        initViews();

        // Recibir datos del carrito
        recibirDatosCarrito();

        // Configurar listeners
        setupListeners();

        // Mostrar datos en la pantalla
        mostrarDatosVenta();
    }

    private void initViews() {
        // TextViews
        tvTime = findViewById(R.id.tvTime);
        tvSubtotal = findViewById(R.id.tvSubtotal);
        tvDiscount = findViewById(R.id.tvDiscount);
        tvTotal = findViewById(R.id.tvTotal);
        tvSummary = findViewById(R.id.tvSummary);
        containerProductList = findViewById(R.id.containerProductList);

        // Buttons
        btnEditCustomer = findViewById(R.id.btnEditCustomer);
        btnAddDiscount = findViewById(R.id.btnAddDiscount);
        btnScheduleOrder = findViewById(R.id.btnScheduleOrder);
        btnConfirmSale = findViewById(R.id.btnConfirmSale);

        // Establecer hora actual
        tvTime.setText(new SimpleDateFormat("h:mm a", Locale.getDefault()).format(new Date()));
    }

    // Agrega este método faltante dentro de la clase FinalizarVentaActivity

    private void agregarAlCarrito(Producto producto) {if (producto == null) {
        Log.e("FinalizarVenta", "Se intentó agregar un producto nulo al carrito.");
        return;
    }

        String codigoBarras = producto.getCodigoBarras();
        String nombre = producto.getNombre();
        double precio = producto.getPrecioVenta();
        int cantidadActual = 0;

        // 1. Revisar si el producto ya existe en el carrito
        if (productosCarrito.containsKey(codigoBarras)) {
            String valorExistente = productosCarrito.get(codigoBarras);
            if (valorExistente != null) {
                String[] partes = valorExistente.split("\\|");
                try {
                    cantidadActual = Integer.parseInt(partes[0]);
                } catch (NumberFormatException e) {
                    Log.e("FinalizarVenta", "Error al parsear la cantidad para el producto: " + nombre, e);
                }
            }
        }

        // 2. Incrementar la cantidad
        int nuevaCantidad = cantidadActual + 1;

        // 3. Crear el valor actualizado para el HashMap (formato: "cantidad|nombre|precio")
        String nuevoValor = nuevaCantidad + "|" + nombre + "|" + precio;

        // 4. Actualizar el HashMap
        productosCarrito.put(codigoBarras, nuevoValor);

        // 5. Recalcular los totales de la venta
        recalcularTotales();

        // 6. Actualizar la interfaz de usuario para mostrar los cambios
        mostrarListaProductos(); // Actualiza la lista de productos en pantalla
        actualizarResumenFinanciero(); // Actualiza el subtotal, total, etc.

        Log.d("FinalizarVenta", "Producto '" + nombre + "' agregado/actualizado. Nueva cantidad: " + nuevaCantidad);
    }

    // También necesitarás este método para que los totales se actualicen correctamente
    private void recalcularTotales() {
        subtotal = 0.0;
        totalItems = 0;

        // Iterar sobre el carrito actualizado para calcular los nuevos valores
        for (String valor : productosCarrito.values()) {
            String[] partes = valor.split("\\|");
            if (partes.length >= 3) {
                try {
                    int cantidad = Integer.parseInt(partes[0]);
                    double precio = Double.parseDouble(partes[2]);
                    subtotal += cantidad * precio;
                    totalItems += cantidad;
                } catch (NumberFormatException e) {
                    Log.e("FinalizarVenta", "Error al recalcular totales, valor inválido: " + valor, e);
                }
            }
        }

        // El IVA se podría recalcular aquí si es un porcentaje del subtotal.
        // Ejemplo: iva = subtotal * 0.16;

        // Actualizar el total original (sin descuentos)
        totalOriginal = subtotal + iva; // O simplemente subtotal si el IVA no se maneja por separado
    }

    private void recibirDatosCarrito() {
        try {
            Intent intent = getIntent();
            if (intent != null) {
                // Recibir el carrito como HashMap
                productosCarrito = (HashMap<String, String>) intent.getSerializableExtra("productosCarrito");
                subtotal = intent.getDoubleExtra("subtotal", 0.0);
                iva = intent.getDoubleExtra("iva", 0.0);
                totalOriginal = intent.getDoubleExtra("total", 0.0);
                totalConDescuento = totalOriginal; // Inicialmente igual al original

                Log.d("FinalizarVenta", "📦 Datos recibidos:");
                Log.d("FinalizarVenta", "   Productos: " + (productosCarrito != null ? productosCarrito.size() : 0));
                Log.d("FinalizarVenta", "   Subtotal: $" + subtotal);
                Log.d("FinalizarVenta", "   IVA: $" + iva);
                Log.d("FinalizarVenta", "   Total original: $" + totalOriginal);

                // DEBUG: Verificar valores
                if (totalOriginal <= 0) {
                    Log.e("FinalizarVenta", "⚠️ ADVERTENCIA: Total recibido es 0 o negativo: $" + totalOriginal);
                }
            }
        } catch (Exception e) {
            Log.e("FinalizarVenta", "❌ Error recibiendo datos: " + e.getMessage());
            Toast.makeText(this, "Error al cargar datos de la venta", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void mostrarDatosVenta() {
        if (productosCarrito == null || productosCarrito.isEmpty()) {
            Toast.makeText(this, "No hay productos en la venta", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Mostrar lista de productos
        mostrarListaProductos();

        // Mostrar resumen financiero
        actualizarResumenFinanciero();
    }

    // 1. Cuando el escáner detecte un código:
    private void procesarCodigoEscaneado(String codigoBarras) {
        ProductoDAO productoDAO = new ProductoDAO(this);

        // Buscar el producto
        Producto producto = productoDAO.buscarPorCodigoBarras(codigoBarras);

        if (producto != null) {
            // Verificar stock
            if (producto.getStock() > 0) {
                // Agregar al carrito

                agregarAlCarrito(producto);
                Toast.makeText(this, "Producto agregado: " + producto.getNombre(), Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Producto agotado: " + producto.getNombre(), Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Producto no encontrado: " + codigoBarras, Toast.LENGTH_SHORT).show();
        }

        productoDAO.cerrar();
    }

    // 2. Para agregar un nuevo producto con escáner:
    private void agregarNuevoProductoConCodigo() {
        ProductoDAO productoDAO = new ProductoDAO(this);

        // Generar código automático si no se especifica
        String codigoBarras = productoDAO.generarCodigoBarrasUnico();

        // Agregar producto
        boolean exito = productoDAO.agregarProductoConCodigoBarras(
                "Nombre del producto",
                100.00,  // precio venta
                80.00,   // precio compra
                "Categoría",
                codigoBarras, // código generado
                10,      // stock
                "Unidad" // unidad
        );

        if (exito) {
            Toast.makeText(this, "Producto agregado con código: " + codigoBarras, Toast.LENGTH_SHORT).show();
        }

        productoDAO.cerrar();
    }

    private void mostrarListaProductos() {
        // Limpiar el contenedor primero
        containerProductList.removeAllViews();
        totalItems = 0;

        for (Map.Entry<String, String> entry : productosCarrito.entrySet()) {
            String valor = entry.getValue();
            String[] partes = valor.split("\\|");

            if (partes.length >= 3) {
                int cantidad = Integer.parseInt(partes[0]);
                String nombre = partes[1];
                double precio = Double.parseDouble(partes[2]);
                double totalProducto = cantidad * precio;
                totalItems += cantidad;

                // Crear layout para cada producto
                LinearLayout productLayout = new LinearLayout(this);
                productLayout.setLayoutParams(new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                ));
                productLayout.setOrientation(LinearLayout.HORIZONTAL);
                productLayout.setPadding(50, 30, 50, 30);
                productLayout.setGravity(android.view.Gravity.CENTER_VERTICAL);

                // Layout para información del producto
                LinearLayout infoLayout = new LinearLayout(this);
                infoLayout.setLayoutParams(new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                ));
                infoLayout.setOrientation(LinearLayout.VERTICAL);

                // TextView para nombre del producto
                TextView tvProductName = new TextView(this);
                tvProductName.setLayoutParams(new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                ));
                tvProductName.setText(nombre);
                tvProductName.setTextSize(16);
                tvProductName.setTextColor(getResources().getColor(android.R.color.black));

                // TextView para cantidad
                TextView tvQuantity = new TextView(this);
                tvQuantity.setLayoutParams(new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                ));
                tvQuantity.setText(cantidad + " unidades");
                tvQuantity.setTextSize(14);
                tvQuantity.setTextColor(getResources().getColor(android.R.color.darker_gray));

                // TextView para precio
                TextView tvPrice = new TextView(this);
                tvPrice.setLayoutParams(new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                ));
                tvPrice.setText(String.format("$%.2f", totalProducto));
                tvPrice.setTextSize(16);
                tvPrice.setTextColor(getResources().getColor(android.R.color.black));
                tvPrice.setTypeface(null, android.graphics.Typeface.BOLD);

                // Agregar views a los layouts
                infoLayout.addView(tvProductName);
                infoLayout.addView(tvQuantity);
                productLayout.addView(infoLayout);
                productLayout.addView(tvPrice);
                containerProductList.addView(productLayout);

                // Agregar separador si no es el último producto
                if (!esUltimoProducto(entry.getKey())) {
                    View separator = new View(this);
                    separator.setLayoutParams(new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            1
                    ));
                    separator.setBackgroundColor(getResources().getColor(android.R.color.darker_gray));
                    containerProductList.addView(separator);
                }
            }
        }
    }

    private boolean esUltimoProducto(String claveActual) {
        String ultimaClave = null;
        for (String clave : productosCarrito.keySet()) {
            ultimaClave = clave;
        }
        return claveActual.equals(ultimaClave);
    }

    private void actualizarResumenFinanciero() {
        tvSubtotal.setText(String.format("$%.2f", subtotal));
        tvDiscount.setText(String.format("$%.2f", descuento));

        // Calcular total con descuento
        totalConDescuento = totalOriginal - descuento;
        if (totalConDescuento < 0) totalConDescuento = 0;

        // Mostrar en la interfaz
        tvTotal.setText(String.format("$%.2f", totalConDescuento));
        tvSummary.setText(String.format("%d ítems = $%.2f", totalItems, totalConDescuento));

        Log.d("FinalizarVenta", "📊 Resumen actualizado:");
        Log.d("FinalizarVenta", "   Subtotal: $" + subtotal);
        Log.d("FinalizarVenta", "   Descuento: $" + descuento);
        Log.d("FinalizarVenta", "   Total original: $" + totalOriginal);
        Log.d("FinalizarVenta", "   Total con descuento: $" + totalConDescuento);

        // DEBUG: Verificar que los TextViews tengan texto
        Log.d("FinalizarVenta", "   TextView Total: " + tvTotal.getText().toString());
    }

    private void setupListeners() {
        btnEditCustomer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                editCustomer();
            }
        });

        btnAddDiscount.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addDiscount();
            }
        });

        btnScheduleOrder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                scheduleOrder();
            }
        });

        btnConfirmSale.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmSale();
            }
        });
    }

    private void editCustomer() {
        Toast.makeText(this, "Editar información del cliente", Toast.LENGTH_SHORT).show();
    }

    private void addDiscount() {
        Log.d("FinalizarVenta", "💸 Mostrando diálogo de descuento");
        Log.d("FinalizarVenta", "   Total original para descuento: $" + totalOriginal);

        // DEBUG: Verificar que el diálogo se pueda crear
        if (totalOriginal <= 0) {
            Toast.makeText(this, "Error: Total inválido para aplicar descuento", Toast.LENGTH_SHORT).show();
            Log.e("FinalizarVenta", "❌ Total original es 0 o negativo: $" + totalOriginal);
            return;
        }

        DialogoDescuento dialogoDescuento = new DialogoDescuento(
                this,
                totalOriginal, // Pasar el total ORIGINAL para calcular descuento
                new DialogoDescuento.OnDescuentoAplicadoListener() {
                    @Override
                    public void onDescuentoAplicado(double descuento, double nuevoTotal) {
                        Log.d("FinalizarVenta", "✅ Descuento aplicado:");
                        Log.d("FinalizarVenta", "   Cantidad descuento: $" + descuento);
                        Log.d("FinalizarVenta", "   Nuevo total calculado: $" + nuevoTotal);

                        // Actualizar variables
                        FinalizarVentaActivity.this.descuento = descuento;
                        // NO modificar totalOriginal - es fijo
                        // totalConDescuento se calculará en actualizarResumenFinanciero()

                        // Actualizar la UI
                        actualizarResumenFinanciero();

                        Toast.makeText(FinalizarVentaActivity.this,
                                String.format("Descuento aplicado: $%.2f", descuento),
                                Toast.LENGTH_SHORT).show();
                    }
                });

        dialogoDescuento.show();
    }

    private void scheduleOrder() {
        Toast.makeText(this, "Programar pedido para entrega", Toast.LENGTH_SHORT).show();
    }

    private void diagnosticarStock() {
        try {
            Log.d("FinalizarVenta", "🔍 DIAGNÓSTICO DE STOCK:");

            ProductoDAO productoDAO = new ProductoDAO(this);

            for (Map.Entry<String, String> entry : productosCarrito.entrySet()) {
                String clave = entry.getKey();
                String valor = entry.getValue();
                String[] partes = valor.split("\\|");

                if (partes.length >= 3) {
                    int idProducto = Integer.parseInt(clave);
                    int cantidadVendida = Integer.parseInt(partes[0]);
                    String nombreProducto = partes[1];

                    // Obtener stock actual de la BD
                    com.example.punto_de_venta_jv.models.Producto producto = productoDAO.obtenerProductoPorId(idProducto);

                    if (producto != null) {
                        Log.d("FinalizarVenta", "📊 " + nombreProducto +
                                " | Stock en BD: " + producto.getStock() +
                                " | Intentando vender: " + cantidadVendida +
                                " | Diferencia: " + (producto.getStock() - cantidadVendida));
                    } else {
                        Log.e("FinalizarVenta", "❌ Producto no encontrado en BD: " + nombreProducto);
                    }
                }
            }

            productoDAO.cerrar();

        } catch (Exception e) {
            Log.e("FinalizarVenta", "❌ Error en diagnóstico de stock: " + e.getMessage());
        }
    }

    private void confirmSale() {
        try {
            Log.d("FinalizarVenta", "🛒 Confirmando venta...");
            Log.d("FinalizarVenta", "   Total original: $" + totalOriginal);
            Log.d("FinalizarVenta", "   Descuento: $" + descuento);
            Log.d("FinalizarVenta", "   Total con descuento: $" + totalConDescuento);
            Log.d("FinalizarVenta", "   Productos: " + (productosCarrito != null ? productosCarrito.size() : 0));

            // Validar que hay un total válido para pagar
            if (totalConDescuento <= 0) {
                Toast.makeText(this, "Error: El total debe ser mayor a cero", Toast.LENGTH_SHORT).show();
                Log.e("FinalizarVenta", "❌ Total con descuento es 0 o negativo: $" + totalConDescuento);
                return;
            }

            // ✅ PRIMERO HACER DIAGNÓSTICO
            diagnosticarStock();

            // ✅ LUEGO ACTUALIZAR EL STOCK EN LA BASE DE DATOS
            boolean stockActualizado = actualizarStockEnBD();

            if (!stockActualizado) {
                Toast.makeText(this, "Error: No hay suficiente stock para algunos productos",
                        Toast.LENGTH_LONG).show();
                return;
            }

            // ✅ AHORA MOSTRAR PANTALLA DE MÉTODO DE PAGO
            mostrarMetodoPago();

        } catch (Exception e) {
            Log.e("FinalizarVenta", "❌ Error confirmando venta: " + e.getMessage());
            Toast.makeText(this, "Error al finalizar venta", Toast.LENGTH_SHORT).show();
        }
    }

    private void mostrarMetodoPago() {
        Log.d("FinalizarVenta", "💳 Mostrando método de pago");
        Log.d("FinalizarVenta", "   Total a pagar (con descuento): $" + totalConDescuento);
        Log.d("FinalizarVenta", "   Descuento aplicado: $" + descuento);

        // Validar que el total sea válido
        if (totalConDescuento <= 0) {
            Toast.makeText(this, "Error: Total inválido", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(this, MetodoPagoActivity.class);
        intent.putExtra("total", totalConDescuento); // IMPORTANTE: Pasar el total CON descuento
        intent.putExtra("descuento", descuento);

        // DEBUG: Verificar que se envían los datos
        Log.d("FinalizarVenta", "📤 Enviando a MetodoPagoActivity:");
        Log.d("FinalizarVenta", "   total: $" + totalConDescuento);
        Log.d("FinalizarVenta", "   descuento: $" + descuento);

        startActivityForResult(intent, REQUEST_METODO_PAGO);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_METODO_PAGO) {
            if (resultCode == RESULT_OK && data != null) {
                // Obtener datos del método de pago
                String metodoPago = data.getStringExtra("metodo_pago");
                double montoRecibido = data.getDoubleExtra("monto_recibido", 0.0);
                double cambio = data.getDoubleExtra("cambio", 0.0);
                double totalPagado = totalConDescuento; // Usar el total con descuento

                Log.d("FinalizarVenta", "✅ Pago completado:");
                Log.d("FinalizarVenta", "   Método: " + metodoPago);
                Log.d("FinalizarVenta", "   Monto recibido: $" + montoRecibido);
                Log.d("FinalizarVenta", "   Cambio: $" + cambio);
                Log.d("FinalizarVenta", "   Total pagado: $" + totalPagado);

                // ✅ GUARDAR LA VENTA EN BD
                guardarVentaEnBD(metodoPago, montoRecibido, cambio, totalPagado);

            } else if (resultCode == RESULT_CANCELED) {
                Toast.makeText(this, "Pago cancelado", Toast.LENGTH_SHORT).show();
                Log.d("FinalizarVenta", "❌ Pago cancelado por el usuario");
            }
        }
    }

    private void guardarVentaEnBD(String metodoPago, double efectivo, double cambio, double totalPagado) {
        Log.d("FinalizarVenta", "💾 Guardando venta en base de datos...");

        try {
            // Crear objeto Venta
            Venta venta = new Venta();
            venta.setSubtotal(subtotal);
            venta.setIva(iva);
            venta.setTotal(totalPagado);
            venta.setEfectivo(efectivo);
            venta.setCambio(cambio);
            venta.setMetodoPago(metodoPago);
            venta.setIdUsuario(idUsuario);
            venta.setIdCliente(idCliente);

            // Guardar venta usando VentaDAO
            VentaDAO ventaDAO = new VentaDAO(this);
            ventaDAO.abrir(); // Abrir la base de datos
            long idVenta = ventaDAO.insertarVenta(venta);

            if (idVenta != -1) {
                Log.d("FinalizarVenta", "✅ Venta guardada con ID: " + idVenta);

                // Guardar detalles de venta
                guardarDetallesVenta((int) idVenta, ventaDAO);

                // Mostrar resumen al usuario
                mostrarResumenPago(metodoPago, efectivo, cambio, totalPagado);

            } else {
                Log.e("FinalizarVenta", "❌ Error al guardar venta en BD");
                Toast.makeText(this, "Error al guardar venta", Toast.LENGTH_SHORT).show();
            }

            ventaDAO.cerrar(); // Cerrar la base de datos

        } catch (Exception e) {
            Log.e("FinalizarVenta", "❌ Error guardando venta: " + e.getMessage());
            Toast.makeText(this, "Error al guardar venta", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean actualizarStockEnBD() {
        try {
            Log.d("FinalizarVenta", "🔄 Actualizando stock en base de datos...");

            if (productosCarrito == null || productosCarrito.isEmpty()) {
                Log.e("FinalizarVenta", "❌ Carrito vacío - no hay productos para actualizar stock");
                return false;
            }

            ProductoDAO productoDAO = new ProductoDAO(this);
            boolean todosActualizados = true;
            StringBuilder errores = new StringBuilder();

            for (Map.Entry<String, String> entry : productosCarrito.entrySet()) {
                String clave = entry.getKey();
                String valor = entry.getValue();
                String[] partes = valor.split("\\|");

                if (partes.length >= 3) {
                    int idProducto = Integer.parseInt(clave);
                    int cantidadVendida = Integer.parseInt(partes[0]);
                    String nombreProducto = partes[1];

                    Log.d("FinalizarVenta", "📦 Verificando stock - Producto: " + nombreProducto +
                            " | ID: " + idProducto + " | Cantidad: " + cantidadVendida);

                    int stockDisponible = verificarStockDisponible(productoDAO, idProducto);

                    if (stockDisponible == -1) {
                        errores.append("\n• ").append(nombreProducto).append(" - Producto no encontrado");
                        todosActualizados = false;
                        continue;
                    }

                    if (cantidadVendida > stockDisponible) {
                        errores.append("\n• ").append(nombreProducto)
                                .append(" - Stock disponible: ").append(stockDisponible)
                                .append(", Se intentó vender: ").append(cantidadVendida);
                        todosActualizados = false;
                        continue;
                    }

                    boolean actualizado = productoDAO.actualizarStock(idProducto, cantidadVendida);

                    if (!actualizado) {
                        errores.append("\n• ").append(nombreProducto).append(" - Error en base de datos");
                        todosActualizados = false;
                    } else {
                        Log.d("FinalizarVenta", "✅ Stock actualizado para: " + nombreProducto +
                                " - Stock anterior: " + stockDisponible +
                                " - Nuevo stock: " + (stockDisponible - cantidadVendida));
                    }
                }
            }

            productoDAO.cerrar();

            if (!todosActualizados) {
                String mensajeError = "Error de stock:" + errores.toString();
                Log.e("FinalizarVenta", "❌ " + mensajeError);
                Toast.makeText(this, mensajeError, Toast.LENGTH_LONG).show();
            }

            return todosActualizados;

        } catch (Exception e) {
            Log.e("FinalizarVenta", "❌ Error actualizando stock: " + e.getMessage());
            Toast.makeText(this, "Error crítico: " + e.getMessage(), Toast.LENGTH_LONG).show();
            return false;
        }
    }

    private void guardarDetallesVenta(int idVenta, VentaDAO ventaDAO) {
        try {
            List<DetalleVenta> detalles = new ArrayList<>();

            for (Map.Entry<String, String> entry : productosCarrito.entrySet()) {
                String clave = entry.getKey();
                String valor = entry.getValue();
                String[] partes = valor.split("\\|");

                if (partes.length >= 3) {
                    int idProducto = Integer.parseInt(clave);
                    int cantidad = Integer.parseInt(partes[0]);
                    String nombre = partes[1];
                    double precio = Double.parseDouble(partes[2]);

                    DetalleVenta detalle = new DetalleVenta();
                    detalle.setIdVenta(idVenta);
                    detalle.setIdProducto(idProducto);
                    detalle.setCantidad(cantidad);
                    detalle.setPrecioUnitario(precio);
                    detalle.setImporte(cantidad * precio);

                    detalles.add(detalle);
                }
            }

            // Insertar todos los detalles
            boolean detallesGuardados = ventaDAO.insertarDetallesVenta(detalles);

            if (detallesGuardados) {
                Log.d("FinalizarVenta", "✅ Detalles guardados: " + detalles.size() + " productos");
            } else {
                Log.e("FinalizarVenta", "❌ Error al guardar detalles");
            }

        } catch (Exception e) {
            Log.e("FinalizarVenta", "❌ Error guardando detalles: " + e.getMessage());
        }
    }

    private void mostrarResumenPago(String metodoPago, double montoRecibido,
                                    double cambio, double totalPagado) {

        // Crear diálogo de resumen
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("✅ Venta Completada");

        String mensaje = String.format(
                "Venta finalizada exitosamente!\n\n" +
                        "📊 Resumen:\n" +
                        "• Total: $%.2f\n" +
                        "• Método de pago: %s\n" +
                        "• Monto recibido: $%.2f\n" +
                        "• Cambio: $%.2f\n\n" +
                        "🎉 ¡Gracias por su compra!",
                totalPagado,
                obtenerNombreMetodoPago(metodoPago),
                montoRecibido,
                cambio
        );

        builder.setMessage(mensaje);
        builder.setPositiveButton("Aceptar", (dialog, which) -> {
            // Devolver resultado exitoso
            Intent resultIntent = new Intent();
            resultIntent.putExtra("ventaGuardada", true);
            setResult(RESULT_OK, resultIntent);
            finish();
        });

        builder.setCancelable(false);
        builder.show();
    }

    private String obtenerNombreMetodoPago(String metodo) {
        switch (metodo) {
            case "efectivo": return "Efectivo";
            case "debito": return "Tarjeta de Débito";
            case "credito": return "Tarjeta de Crédito";
            case "transferencia": return "Transferencia Bancaria";
            default: return metodo;
        }
    }

    private int verificarStockDisponible(ProductoDAO productoDAO, int idProducto) {
        try {
            // Obtener el producto actual de la base de datos
            com.example.punto_de_venta_jv.models.Producto producto = productoDAO.obtenerProductoPorId(idProducto);
            if (producto != null) {
                return producto.getStock();
            }
            return -1; // Producto no encontrado
        } catch (Exception e) {
            Log.e("FinalizarVenta", "❌ Error verificando stock para producto ID: " + idProducto);
            return -1;
        }
    }

    @SuppressLint("GestureBackNavigation")
    @Override
    public void onBackPressed() {
        Log.d("FinalizarVenta", "⬅️ Botón atrás presionado - Cancelando venta");
        setResult(RESULT_CANCELED);
        super.onBackPressed();
    }
}