package com.example.punto_de_venta_jv.daos;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;
import com.example.punto_de_venta_jv.DatabaseHelper;
import com.example.punto_de_venta_jv.models.DetalleVenta;
import java.util.ArrayList;
import java.util.List;

public class DetalleVentaDAO {
    private SQLiteDatabase db;
    private DatabaseHelper dbHelper;
    private Context context; // ← Agregar contexto

    public DetalleVentaDAO(Context context) {
        this.context = context; // ← Guardar contexto
        dbHelper = new DatabaseHelper(context);
        db = dbHelper.getWritableDatabase();
    }

    // Agregar detalle de venta
    public boolean agregarDetalleVenta(DetalleVenta detalle) {
        try {
            ContentValues valores = new ContentValues();
            valores.put("Id_venta", detalle.getIdVenta());
            valores.put("Id_producto", detalle.getIdProducto());
            valores.put("cantidad", detalle.getCantidad());
            valores.put("precio_unitario", detalle.getPrecioUnitario());
            valores.put("importe", detalle.getImporte());

            long resultado = db.insert("Detalle_Venta", null, valores);

            if (resultado != -1) {
                // Actualizar stock del producto
                actualizarStockProducto(detalle.getIdProducto(), detalle.getCantidad());
                return true;
            }

        } catch (Exception e) {
            Log.e("DetalleVentaDAO", "Error al agregar detalle venta: " + e.getMessage());
        }

        return false;
    }

    // Obtener detalles de una venta
    public List<DetalleVenta> obtenerDetallesVenta(int idVenta) {
        List<DetalleVenta> detalles = new ArrayList<>();

        try {
            String query = "SELECT dv.*, p.nombre as nombre_producto " +
                    "FROM Detalle_Venta dv " +
                    "INNER JOIN Productos p ON dv.Id_producto = p.Id_producto " +
                    "WHERE dv.Id_venta = ?";

            Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(idVenta)});

            while (cursor.moveToNext()) {
                DetalleVenta detalle = new DetalleVenta();
                detalle.setIdDetalle(cursor.getInt(cursor.getColumnIndexOrThrow("Id_detalle")));
                detalle.setIdVenta(cursor.getInt(cursor.getColumnIndexOrThrow("Id_venta")));
                detalle.setIdProducto(cursor.getInt(cursor.getColumnIndexOrThrow("Id_producto")));
                detalle.setNombreProducto(cursor.getString(cursor.getColumnIndexOrThrow("nombre_producto")));
                detalle.setCantidad(cursor.getInt(cursor.getColumnIndexOrThrow("cantidad")));
                detalle.setPrecioUnitario(cursor.getDouble(cursor.getColumnIndexOrThrow("precio_unitario")));
                detalle.setImporte(cursor.getDouble(cursor.getColumnIndexOrThrow("importe")));

                detalles.add(detalle);
            }
            cursor.close();

        } catch (Exception e) {
            Log.e("DetalleVentaDAO", "Error al obtener detalles venta: " + e.getMessage());
        }

        return detalles;
    }

    // Actualizar stock del producto - VERSIÓN CORREGIDA
    private void actualizarStockProducto(int idProducto, int cantidadVendida) {
        try {
            // Obtener stock actual usando el contexto guardado
            ProductoDAO productoDAO = new ProductoDAO(context); // ← Usar contexto guardado
            int stockActual = productoDAO.obtenerProductoPorId(idProducto).getStock();

            // Calcular nuevo stock
            int nuevoStock = stockActual - cantidadVendida;
            if (nuevoStock < 0) nuevoStock = 0;

            // Actualizar stock
            productoDAO.actualizarStock(idProducto, nuevoStock);

            // Cerrar el DAO
            productoDAO.cerrar();

        } catch (Exception e) {
            Log.e("DetalleVentaDAO", "Error al actualizar stock: " + e.getMessage());
        }
    }

    public void cerrar() {
        if (db != null && db.isOpen()) {
            db.close();
        }
    }
}
