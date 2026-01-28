package com.example.punto_de_venta_jv.daos;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;
import com.example.punto_de_venta_jv.DatabaseHelper;
import com.example.punto_de_venta_jv.EstadisticasAdicionales;
import com.example.punto_de_venta_jv.models.DetalleVenta;
import com.example.punto_de_venta_jv.models.Venta;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class VentaDAO {
    private SQLiteDatabase db;
    private DatabaseHelper dbHelper;

    public VentaDAO(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    public void abrir() {
        db = dbHelper.getWritableDatabase();
    }

    public void cerrar() {
        if (db != null && db.isOpen()) {
            db.close();
        }
    }

    // ✅ MÉTODOS AUXILIARES (SOLO UNA VEZ)
    private String generarFolio() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss", Locale.getDefault());
        return "VTA-" + sdf.format(new Date());
    }

    private String getFechaActual() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        return sdf.format(new Date());
    }

    // ✅ INSERTAR VENTA
    public long insertarVenta(Venta venta) {
        abrir();
        try {
            String folio = generarFolio(); // Usa el método una sola vez

            ContentValues values = new ContentValues();
            values.put("Id_usuario", venta.getIdUsuario());
            values.put("Id_cliente", venta.getIdCliente());
            values.put("folio", folio);
            values.put("subtotal", venta.getSubtotal());
            values.put("iva", venta.getIva());
            values.put("total", venta.getTotal());
            values.put("efectivo", venta.getEfectivo());
            values.put("cambio", venta.getCambio());
            values.put("metodo_pago", venta.getMetodoPago());
            values.put("fecha", getFechaActual());

            long idVenta = db.insert("Ventas", null, values);

            if (idVenta != -1) {
                venta.setIdVenta((int) idVenta);
                venta.setFolio(folio);
                Log.d("VentaDAO", "✅ Venta guardada - Folio: " + folio + " - Total: $" + venta.getTotal());
            }

            return idVenta;

        } catch (Exception e) {
            Log.e("VentaDAO", "❌ Error insertando venta: " + e.getMessage());
            return -1;
        } finally {
            cerrar();
        }
    }

    // ... (el resto de tus métodos permanecen igual)
    // Crear nueva venta
    public long crearVenta(Venta venta) {
        try {
            ContentValues valores = new ContentValues();
            valores.put("Id_usuario", venta.getIdUsuario());
            valores.put("Id_cliente", venta.getIdCliente());
            valores.put("folio", generarFolio()); // Usa el mismo método
            valores.put("subtotal", venta.getSubtotal());
            valores.put("iva", venta.getIva());
            valores.put("total", venta.getTotal());
            valores.put("efectivo", venta.getEfectivo());
            valores.put("cambio", venta.getCambio());
            valores.put("metodo_pago", venta.getMetodoPago());
            valores.put("fecha", getFechaActual()); // Usa el mismo método

            long idVenta = db.insert("Ventas", null, valores);
            Log.d("VentaDAO", "✅ Venta creada con ID: " + idVenta);
            return idVenta;

        } catch (Exception e) {
            Log.e("VentaDAO", "❌ Error al crear venta: " + e.getMessage());
            return -1;
        }
    }

    // ... (todos los demás métodos de tu clase)

    // ELIMINA ESTAS DEFINICIONES DUPLICADAS:
    // ❌ ELIMINAR ESTO:
    // private String generarFolio() {
    //     SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss", Locale.getDefault());
    //     return "VTA-" + sdf.format(new Date());
    // }
    //
    // private String getFechaActual() {
    //     SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
    //     return sdf.format(new Date());
    // }

    // ✅ OBTENER HISTORIAL COMPLETO DE VENTAS
    public List<Venta> obtenerHistorialVentas() {
        List<Venta> ventas = new ArrayList<>();
        abrir();
        Cursor cursor = null;

        try {
            String query = "SELECT " +
                    "v.Id_venta, " +
                    "v.folio, " +
                    "v.subtotal, " +
                    "v.iva, " +
                    "v.total, " +
                    "v.efectivo, " +
                    "v.cambio, " +
                    "v.metodo_pago, " +
                    "v.fecha, " +
                    "v.Id_usuario, " +
                    "v.Id_cliente, " +
                    "u.nombre as nombre_usuario, " +
                    "c.nombre as nombre_cliente, " +
                    "(SELECT COUNT(*) FROM Detalle_Venta dv WHERE dv.Id_venta = v.Id_venta) as total_productos " +
                    "FROM Ventas v " +
                    "LEFT JOIN Usuario u ON v.Id_usuario = u.Id_usuario " +
                    "LEFT JOIN Clientes c ON v.Id_cliente = c.Id_cliente " +
                    "ORDER BY v.fecha DESC, v.Id_venta DESC";

            cursor = db.rawQuery(query, null);

            while (cursor.moveToNext()) {
                Venta venta = new Venta();

                // Información básica de la venta
                venta.setIdVenta(cursor.getInt(cursor.getColumnIndexOrThrow("Id_venta")));
                venta.setFolio(cursor.getString(cursor.getColumnIndexOrThrow("folio")));
                venta.setSubtotal(cursor.getDouble(cursor.getColumnIndexOrThrow("subtotal")));
                venta.setIva(cursor.getDouble(cursor.getColumnIndexOrThrow("iva")));
                venta.setTotal(cursor.getDouble(cursor.getColumnIndexOrThrow("total")));
                venta.setEfectivo(cursor.getDouble(cursor.getColumnIndexOrThrow("efectivo")));
                venta.setCambio(cursor.getDouble(cursor.getColumnIndexOrThrow("cambio")));
                venta.setMetodoPago(cursor.getString(cursor.getColumnIndexOrThrow("metodo_pago")));
                venta.setFecha(cursor.getString(cursor.getColumnIndexOrThrow("fecha")));
                venta.setIdUsuario(cursor.getInt(cursor.getColumnIndexOrThrow("Id_usuario")));
                venta.setIdCliente(cursor.getInt(cursor.getColumnIndexOrThrow("Id_cliente")));

                // Información de relaciones
                venta.setNombreUsuario(cursor.getString(cursor.getColumnIndexOrThrow("nombre_usuario")));
                venta.setNombreCliente(cursor.getString(cursor.getColumnIndexOrThrow("nombre_cliente")));
                venta.setTotalProductos(cursor.getInt(cursor.getColumnIndexOrThrow("total_productos")));

                // Si el nombre de usuario es null, asignar un valor por defecto
                if (venta.getNombreUsuario() == null) {
                    venta.setNombreUsuario("Usuario no disponible");
                }

                // Si el nombre del cliente es null, asignar un valor por defecto
                if (venta.getNombreCliente() == null) {
                    venta.setNombreCliente("Cliente general");
                }

                ventas.add(venta);
            }

            Log.d("VentaDAO", "✅ Obtenidas " + ventas.size() + " ventas del historial");

        } catch (Exception e) {
            Log.e("VentaDAO", "❌ Error obteniendo historial de ventas: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            cerrar();
        }

        return ventas;
    }
    // ✅ MÉTODO DE BÚSQUEDA DE VENTAS
    public List<Venta> buscarVentas(String query) {
        List<Venta> ventas = new ArrayList<>();
        abrir();
        Cursor cursor = null;

        try {
            Log.d("VentaDAO", "🔍 Buscando ventas con query: " + query);

            String sql = "SELECT " +
                    "v.Id_venta, " +
                    "v.folio, " +
                    "v.subtotal, " +
                    "v.iva, " +
                    "v.total, " +
                    "v.efectivo, " +
                    "v.cambio, " +
                    "v.metodo_pago, " +
                    "v.fecha, " +
                    "v.Id_usuario, " +
                    "v.Id_cliente, " +
                    "u.nombre as nombre_usuario, " +
                    "c.nombre as nombre_cliente, " +
                    "(SELECT COUNT(*) FROM Detalle_Venta dv WHERE dv.Id_venta = v.Id_venta) as total_productos " +
                    "FROM Ventas v " +
                    "LEFT JOIN Usuario u ON v.Id_usuario = u.Id_usuario " +
                    "LEFT JOIN Clientes c ON v.Id_cliente = c.Id_cliente " +
                    "WHERE v.folio LIKE ? OR " +
                    "v.metodo_pago LIKE ? OR " +
                    "CAST(v.Id_venta AS TEXT) LIKE ? OR " +
                    "u.nombre LIKE ? OR " +
                    "c.nombre LIKE ? " +
                    "ORDER BY v.fecha DESC, v.Id_venta DESC " +
                    "LIMIT 15";

            String likeQuery = "%" + query + "%";
            String[] selectionArgs = {likeQuery, likeQuery, likeQuery, likeQuery, likeQuery};

            cursor = db.rawQuery(sql, selectionArgs);

            while (cursor.moveToNext()) {
                Venta venta = new Venta();

                venta.setIdVenta(cursor.getInt(cursor.getColumnIndexOrThrow("Id_venta")));
                venta.setFolio(cursor.getString(cursor.getColumnIndexOrThrow("folio")));
                venta.setSubtotal(cursor.getDouble(cursor.getColumnIndexOrThrow("subtotal")));
                venta.setIva(cursor.getDouble(cursor.getColumnIndexOrThrow("iva")));
                venta.setTotal(cursor.getDouble(cursor.getColumnIndexOrThrow("total")));
                venta.setEfectivo(cursor.getDouble(cursor.getColumnIndexOrThrow("efectivo")));
                venta.setCambio(cursor.getDouble(cursor.getColumnIndexOrThrow("cambio")));
                venta.setMetodoPago(cursor.getString(cursor.getColumnIndexOrThrow("metodo_pago")));
                venta.setFecha(cursor.getString(cursor.getColumnIndexOrThrow("fecha")));
                venta.setIdUsuario(cursor.getInt(cursor.getColumnIndexOrThrow("Id_usuario")));
                venta.setIdCliente(cursor.getInt(cursor.getColumnIndexOrThrow("Id_cliente")));
                venta.setNombreUsuario(cursor.getString(cursor.getColumnIndexOrThrow("nombre_usuario")));
                venta.setNombreCliente(cursor.getString(cursor.getColumnIndexOrThrow("nombre_cliente")));
                venta.setTotalProductos(cursor.getInt(cursor.getColumnIndexOrThrow("total_productos")));

                // Valores por defecto
                if (venta.getNombreUsuario() == null) {
                    venta.setNombreUsuario("Usuario no disponible");
                }
                if (venta.getNombreCliente() == null) {
                    venta.setNombreCliente("Cliente general");
                }

                ventas.add(venta);
            }

            Log.d("VentaDAO", "✅ Ventas encontradas: " + ventas.size() + " para query: " + query);

        } catch (Exception e) {
            Log.e("VentaDAO", "❌ Error buscando ventas: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            cerrar();
        }

        return ventas;
    }

    // ✅ MÉTODO PARA OBTENER ESTADÍSTICAS ADICIONALES
    public EstadisticasAdicionales obtenerEstadisticasAdicionales(String fechaInicio, String fechaFin) {
        abrir();
        Cursor cursor = null;

        try {
            // Obtener hora pico (hora con más ventas)
            String queryHoraPico = "SELECT strftime('%H:00', fecha) as hora, COUNT(*) as cantidad " +
                    "FROM Ventas " +
                    "WHERE date(fecha) BETWEEN date(?) AND date(?) " +
                    "GROUP BY strftime('%H', fecha) " +
                    "ORDER BY cantidad DESC " +
                    "LIMIT 1";

            cursor = db.rawQuery(queryHoraPico, new String[]{fechaInicio, fechaFin});
            String horaPico = "14:00"; // Valor por defecto
            if (cursor != null && cursor.moveToFirst()) {
                horaPico = cursor.getString(cursor.getColumnIndexOrThrow("hora"));
            }
            if (cursor != null) cursor.close();

            // Obtener venta más alta
            String queryVentaAlta = "SELECT MAX(total) as venta_mas_alta FROM Ventas " +
                    "WHERE date(fecha) BETWEEN date(?) AND date(?)";

            cursor = db.rawQuery(queryVentaAlta, new String[]{fechaInicio, fechaFin});
            double ventaMasAlta = 0;
            if (cursor != null && cursor.moveToFirst()) {
                ventaMasAlta = cursor.getDouble(cursor.getColumnIndexOrThrow("venta_mas_alta"));
            }

            return new EstadisticasAdicionales(horaPico, ventaMasAlta);

        } catch (Exception e) {
            Log.e("VentaDAO", "❌ Error obteniendo estadísticas: " + e.getMessage());
            return new EstadisticasAdicionales("14:00", 0);
        } finally {
            if (cursor != null) cursor.close();
            cerrar();
        }
    }

    // ✅ OBTENER HISTORIAL DE VENTAS CON FILTRO POR FECHA
    public List<Venta> obtenerHistorialVentas(String fechaInicio, String fechaFin) {
        List<Venta> ventas = new ArrayList<>();
        abrir();
        Cursor cursor = null;

        try {
            String query = "SELECT " +
                    "v.Id_venta, " +
                    "v.folio, " +
                    "v.subtotal, " +
                    "v.iva, " +
                    "v.total, " +
                    "v.efectivo, " +
                    "v.cambio, " +
                    "v.metodo_pago, " +
                    "v.fecha, " +
                    "v.Id_usuario, " +
                    "v.Id_cliente, " +
                    "u.nombre as nombre_usuario, " +
                    "c.nombre as nombre_cliente, " +
                    "(SELECT COUNT(*) FROM Detalle_Venta dv WHERE dv.Id_venta = v.Id_venta) as total_productos " +
                    "FROM Ventas v " +
                    "LEFT JOIN Usuario u ON v.Id_usuario = u.Id_usuario " +
                    "LEFT JOIN Clientes c ON v.Id_cliente = c.Id_cliente " +
                    "WHERE date(v.fecha) BETWEEN date(?) AND date(?) " +
                    "ORDER BY v.fecha DESC, v.Id_venta DESC";

            cursor = db.rawQuery(query, new String[]{fechaInicio, fechaFin});

            while (cursor.moveToNext()) {
                Venta venta = new Venta();

                venta.setIdVenta(cursor.getInt(cursor.getColumnIndexOrThrow("Id_venta")));
                venta.setFolio(cursor.getString(cursor.getColumnIndexOrThrow("folio")));
                venta.setSubtotal(cursor.getDouble(cursor.getColumnIndexOrThrow("subtotal")));
                venta.setIva(cursor.getDouble(cursor.getColumnIndexOrThrow("iva")));
                venta.setTotal(cursor.getDouble(cursor.getColumnIndexOrThrow("total")));
                venta.setEfectivo(cursor.getDouble(cursor.getColumnIndexOrThrow("efectivo")));
                venta.setCambio(cursor.getDouble(cursor.getColumnIndexOrThrow("cambio")));
                venta.setMetodoPago(cursor.getString(cursor.getColumnIndexOrThrow("metodo_pago")));
                venta.setFecha(cursor.getString(cursor.getColumnIndexOrThrow("fecha")));
                venta.setIdUsuario(cursor.getInt(cursor.getColumnIndexOrThrow("Id_usuario")));
                venta.setIdCliente(cursor.getInt(cursor.getColumnIndexOrThrow("Id_cliente")));
                venta.setNombreUsuario(cursor.getString(cursor.getColumnIndexOrThrow("nombre_usuario")));
                venta.setNombreCliente(cursor.getString(cursor.getColumnIndexOrThrow("nombre_cliente")));
                venta.setTotalProductos(cursor.getInt(cursor.getColumnIndexOrThrow("total_productos")));

                // Valores por defecto
                if (venta.getNombreUsuario() == null) {
                    venta.setNombreUsuario("Usuario no disponible");
                }
                if (venta.getNombreCliente() == null) {
                    venta.setNombreCliente("Cliente general");
                }

                ventas.add(venta);
            }

            Log.d("VentaDAO", "✅ Obtenidas " + ventas.size() + " ventas del historial entre " + fechaInicio + " y " + fechaFin);

        } catch (Exception e) {
            Log.e("VentaDAO", "❌ Error obteniendo historial de ventas por fecha: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            cerrar();
        }

        return ventas;
    }

    // ✅ OBTENER HISTORIAL DE VENTAS CON FILTRO POR MÉTODO DE PAGO
    public List<Venta> obtenerHistorialVentas(String metodoPago) {
        List<Venta> ventas = new ArrayList<>();
        abrir();
        Cursor cursor = null;

        try {
            String query = "SELECT " +
                    "v.Id_venta, " +
                    "v.folio, " +
                    "v.subtotal, " +
                    "v.iva, " +
                    "v.total, " +
                    "v.efectivo, " +
                    "v.cambio, " +
                    "v.metodo_pago, " +
                    "v.fecha, " +
                    "v.Id_usuario, " +
                    "v.Id_cliente, " +
                    "u.nombre as nombre_usuario, " +
                    "c.nombre as nombre_cliente, " +
                    "(SELECT COUNT(*) FROM Detalle_Venta dv WHERE dv.Id_venta = v.Id_venta) as total_productos " +
                    "FROM Ventas v " +
                    "LEFT JOIN Usuario u ON v.Id_usuario = u.Id_usuario " +
                    "LEFT JOIN Clientes c ON v.Id_cliente = c.Id_cliente " +
                    "WHERE v.metodo_pago = ? " +
                    "ORDER BY v.fecha DESC, v.Id_venta DESC";

            cursor = db.rawQuery(query, new String[]{metodoPago});

            while (cursor.moveToNext()) {
                Venta venta = new Venta();

                venta.setIdVenta(cursor.getInt(cursor.getColumnIndexOrThrow("Id_venta")));
                venta.setFolio(cursor.getString(cursor.getColumnIndexOrThrow("folio")));
                venta.setSubtotal(cursor.getDouble(cursor.getColumnIndexOrThrow("subtotal")));
                venta.setIva(cursor.getDouble(cursor.getColumnIndexOrThrow("iva")));
                venta.setTotal(cursor.getDouble(cursor.getColumnIndexOrThrow("total")));
                venta.setEfectivo(cursor.getDouble(cursor.getColumnIndexOrThrow("efectivo")));
                venta.setCambio(cursor.getDouble(cursor.getColumnIndexOrThrow("cambio")));
                venta.setMetodoPago(cursor.getString(cursor.getColumnIndexOrThrow("metodo_pago")));
                venta.setFecha(cursor.getString(cursor.getColumnIndexOrThrow("fecha")));
                venta.setIdUsuario(cursor.getInt(cursor.getColumnIndexOrThrow("Id_usuario")));
                venta.setIdCliente(cursor.getInt(cursor.getColumnIndexOrThrow("Id_cliente")));
                venta.setNombreUsuario(cursor.getString(cursor.getColumnIndexOrThrow("nombre_usuario")));
                venta.setNombreCliente(cursor.getString(cursor.getColumnIndexOrThrow("nombre_cliente")));
                venta.setTotalProductos(cursor.getInt(cursor.getColumnIndexOrThrow("total_productos")));

                // Valores por defecto
                if (venta.getNombreUsuario() == null) {
                    venta.setNombreUsuario("Usuario no disponible");
                }
                if (venta.getNombreCliente() == null) {
                    venta.setNombreCliente("Cliente general");
                }

                ventas.add(venta);
            }

            Log.d("VentaDAO", "✅ Obtenidas " + ventas.size() + " ventas con método de pago: " + metodoPago);

        } catch (Exception e) {
            Log.e("VentaDAO", "❌ Error obteniendo historial de ventas por método de pago: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            cerrar();
        }

        return ventas;
    }

    // ✅ INSERTAR DETALLE DE VENTA
    public long insertarDetalleVenta(DetalleVenta detalle) {
        abrir();

        try {
            // Validar datos antes de insertar
            if (detalle.getIdVenta() <= 0) {
                Log.e("VentaDAO", "❌ ID de venta inválido: " + detalle.getIdVenta());
                return -1;
            }

            if (detalle.getIdProducto() <= 0) {
                Log.e("VentaDAO", "❌ ID de producto inválido: " + detalle.getIdProducto());
                return -1;
            }

            if (detalle.getCantidad() <= 0) {
                Log.e("VentaDAO", "❌ Cantidad inválida: " + detalle.getCantidad());
                return -1;
            }

            if (detalle.getPrecioUnitario() <= 0) {
                Log.e("VentaDAO", "❌ Precio unitario inválido: " + detalle.getPrecioUnitario());
                return -1;
            }

            // Calcular importe si no está establecido
            double importe = detalle.getImporte();
            if (importe <= 0) {
                importe = detalle.getCantidad() * detalle.getPrecioUnitario();
                detalle.setImporte(importe);
            }

            ContentValues values = new ContentValues();
            values.put("Id_venta", detalle.getIdVenta());
            values.put("Id_producto", detalle.getIdProducto());
            values.put("cantidad", detalle.getCantidad());
            values.put("precio_unitario", detalle.getPrecioUnitario());
            values.put("importe", importe);

            long idDetalle = db.insert("Detalle_Venta", null, values);

            if (idDetalle != -1) {
                detalle.setIdDetalle((int) idDetalle);
                Log.d("VentaDAO", "✅ Detalle guardado - ID: " + idDetalle +
                        " - Venta ID: " + detalle.getIdVenta() +
                        " - Producto: " + detalle.getIdProducto() +
                        " - Cantidad: " + detalle.getCantidad() +
                        " - Importe: $" + importe);
            } else {
                Log.e("VentaDAO", "❌ Error al insertar detalle en la base de datos");
            }

            return idDetalle;

        } catch (Exception e) {
            Log.e("VentaDAO", "❌ Error insertando detalle de venta: " + e.getMessage());
            e.printStackTrace();
            return -1;
        } finally {
            cerrar();
        }
    }

    // ✅ INSERTAR MÚLTIPLES DETALLES DE VENTA (PARA UNA VENTA COMPLETA)
    public boolean insertarDetallesVenta(List<DetalleVenta> detalles) {
        abrir();

        try {
            db.beginTransaction();

            for (DetalleVenta detalle : detalles) {
                ContentValues values = new ContentValues();
                values.put("Id_venta", detalle.getIdVenta());
                values.put("Id_producto", detalle.getIdProducto());
                values.put("cantidad", detalle.getCantidad());
                values.put("precio_unitario", detalle.getPrecioUnitario());
                values.put("importe", detalle.getImporte());

                long resultado = db.insert("Detalle_Venta", null, values);

                if (resultado == -1) {
                    db.endTransaction();
                    Log.e("VentaDAO", "❌ Error insertando múltiples detalles de venta");
                    return false;
                }
            }

            db.setTransactionSuccessful();
            Log.d("VentaDAO", "✅ " + detalles.size() + " detalles de venta insertados correctamente");
            return true;

        } catch (Exception e) {
            Log.e("VentaDAO", "❌ Error en transacción de detalles de venta: " + e.getMessage());
            return false;
        } finally {
            db.endTransaction();
            cerrar();
        }
    }

    // ✅ OBTENER DETALLES DE UNA VENTA ESPECÍFICA
    // ✅ OBTENER DETALLES DE UNA VENTA ESPECÍFICA (ADAPTADO)
    public List<DetalleVenta> obtenerDetallesVenta(int idVenta) {
        List<DetalleVenta> detalles = new ArrayList<>();
        abrir();
        Cursor cursor = null;

        try {
            String query = "SELECT " +
                    "dv.Id_detalle, " +
                    "dv.Id_venta, " +
                    "dv.Id_producto, " +
                    "dv.cantidad, " +
                    "dv.precio_unitario, " +
                    "dv.importe, " +
                    "p.nombre as nombre_producto " +
                    "FROM Detalle_Venta dv " +
                    "INNER JOIN Productos p ON dv.Id_producto = p.Id_producto " +
                    "WHERE dv.Id_venta = ? " +
                    "ORDER BY dv.Id_detalle ASC";

            cursor = db.rawQuery(query, new String[]{String.valueOf(idVenta)});

            while (cursor.moveToNext()) {
                DetalleVenta detalle = new DetalleVenta();
                detalle.setIdDetalle(cursor.getInt(cursor.getColumnIndexOrThrow("Id_detalle")));
                detalle.setIdVenta(cursor.getInt(cursor.getColumnIndexOrThrow("Id_venta")));
                detalle.setIdProducto(cursor.getInt(cursor.getColumnIndexOrThrow("Id_producto")));
                detalle.setCantidad(cursor.getInt(cursor.getColumnIndexOrThrow("cantidad")));
                detalle.setPrecioUnitario(cursor.getDouble(cursor.getColumnIndexOrThrow("precio_unitario")));
                detalle.setImporte(cursor.getDouble(cursor.getColumnIndexOrThrow("importe")));
                detalle.setNombreProducto(cursor.getString(cursor.getColumnIndexOrThrow("nombre_producto")));

                detalles.add(detalle);
            }

            Log.d("VentaDAO", "✅ Obtenidos " + detalles.size() + " detalles para venta ID: " + idVenta);

        } catch (Exception e) {
            Log.e("VentaDAO", "❌ Error obteniendo detalles de venta: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            cerrar();
        }

        return detalles;
    }

    // ✅ ELIMINAR DETALLE DE VENTA
    public boolean eliminarDetalleVenta(int idDetalle) {
        abrir();

        try {
            int filasAfectadas = db.delete("Detalle_Venta", "Id_detalle = ?",
                    new String[]{String.valueOf(idDetalle)});

            boolean exito = (filasAfectadas > 0);

            if (exito) {
                Log.d("VentaDAO", "✅ Detalle eliminado - ID: " + idDetalle);
            } else {
                Log.e("VentaDAO", "❌ No se pudo eliminar el detalle - ID: " + idDetalle);
            }

            return exito;

        } catch (Exception e) {
            Log.e("VentaDAO", "❌ Error eliminando detalle de venta: " + e.getMessage());
            return false;
        } finally {
            cerrar();
        }
    }

    // ✅ ACTUALIZAR DETALLE DE VENTA
    public boolean actualizarDetalleVenta(DetalleVenta detalle) {
        abrir();

        try {
            ContentValues values = new ContentValues();
            values.put("cantidad", detalle.getCantidad());
            values.put("precio_unitario", detalle.getPrecioUnitario());
            values.put("importe", detalle.getImporte());

            int filasAfectadas = db.update("Detalle_Venta", values, "Id_detalle = ?",
                    new String[]{String.valueOf(detalle.getIdDetalle())});

            boolean exito = (filasAfectadas > 0);

            if (exito) {
                Log.d("VentaDAO", "✅ Detalle actualizado - ID: " + detalle.getIdDetalle());
            } else {
                Log.e("VentaDAO", "❌ No se pudo actualizar el detalle - ID: " + detalle.getIdDetalle());
            }

            return exito;

        } catch (Exception e) {
            Log.e("VentaDAO", "❌ Error actualizando detalle de venta: " + e.getMessage());
            return false;
        } finally {
            cerrar();
        }
    }
    public boolean eliminarVenta(int idVenta) {
        abrir();
        try {
            // Primero eliminar detalles
            db.delete("Detalle_Venta", "Id_venta = ?", new String[]{String.valueOf(idVenta)});

            // Luego eliminar venta
            int filasAfectadas = db.delete("Ventas", "Id_venta = ?", new String[]{String.valueOf(idVenta)});

            return filasAfectadas > 0;
        } catch (Exception e) {
            Log.e("VentaDAO", "❌ Error eliminando venta: " + e.getMessage());
            return false;
        } finally {
            cerrar();
        }
    }

}


