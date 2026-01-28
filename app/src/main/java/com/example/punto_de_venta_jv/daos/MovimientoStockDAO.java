package com.example.punto_de_venta_jv.daos;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;
import com.example.punto_de_venta_jv.DatabaseHelper;
import com.example.punto_de_venta_jv.models.MovimientoStock;
import java.util.ArrayList;
import java.util.List;

public class MovimientoStockDAO {
    private DatabaseHelper helper;
    private SQLiteDatabase db;

    public MovimientoStockDAO(Context context) {
        helper = new DatabaseHelper(context);
        db = helper.getWritableDatabase();
    }

    public long agregarMovimientoStock(MovimientoStock movimiento) {
        try {
            ContentValues values = new ContentValues();
            values.put("producto_id", movimiento.getProductoId());
            values.put("tipo_movimiento", movimiento.getTipoMovimiento());
            values.put("cantidad", movimiento.getCantidad());
            values.put("motivo", movimiento.getMotivo());
            values.put("observaciones", movimiento.getObservaciones());
            values.put("stock_anterior", movimiento.getStockAnterior());
            values.put("stock_final", movimiento.getStockFinal());
            values.put("fecha", movimiento.getFecha());
            values.put("usuario", movimiento.getUsuario());

            long id = db.insert("MovimientosStock", null, values);

            if (id != -1) {
                Log.d("MovimientoStockDAO", "✅ Movimiento registrado - ID: " + id);
            } else {
                Log.e("MovimientoStockDAO", "❌ Error al registrar movimiento");
            }

            return id;
        } catch (Exception e) {
            Log.e("MovimientoStockDAO", "❌ Error agregando movimiento: " + e.getMessage());
            return -1;
        }
    }

    public List<MovimientoStock> obtenerMovimientosPorProducto(int productoId) {
        List<MovimientoStock> movimientos = new ArrayList<>();
        Cursor cursor = null;

        try {
            cursor = db.rawQuery(
                    "SELECT * FROM MovimientosStock WHERE producto_id = ? ORDER BY fecha DESC",
                    new String[]{String.valueOf(productoId)}
            );

            while (cursor.moveToNext()) {
                MovimientoStock movimiento = mapearMovimientoDesdeCursor(cursor);
                if (movimiento != null) {
                    movimientos.add(movimiento);
                }
            }

        } catch (Exception e) {
            Log.e("MovimientoStockDAO", "❌ Error obteniendo movimientos: " + e.getMessage());
        } finally {
            if (cursor != null) cursor.close();
        }

        return movimientos;
    }

    private MovimientoStock mapearMovimientoDesdeCursor(Cursor cursor) {
        try {
            MovimientoStock movimiento = new MovimientoStock();
            movimiento.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
            movimiento.setProductoId(cursor.getInt(cursor.getColumnIndexOrThrow("producto_id")));
            movimiento.setTipoMovimiento(cursor.getString(cursor.getColumnIndexOrThrow("tipo_movimiento")));
            movimiento.setCantidad(cursor.getInt(cursor.getColumnIndexOrThrow("cantidad")));
            movimiento.setMotivo(cursor.getString(cursor.getColumnIndexOrThrow("motivo")));
            movimiento.setObservaciones(cursor.getString(cursor.getColumnIndexOrThrow("observaciones")));
            movimiento.setStockAnterior(cursor.getInt(cursor.getColumnIndexOrThrow("stock_anterior")));
            movimiento.setStockFinal(cursor.getInt(cursor.getColumnIndexOrThrow("stock_final")));
            movimiento.setFecha(cursor.getLong(cursor.getColumnIndexOrThrow("fecha")));
            movimiento.setUsuario(String.valueOf(Long.parseLong(cursor.getString(cursor.getColumnIndexOrThrow("usuario")))));

            return movimiento;
        } catch (Exception e) {
            Log.e("MovimientoStockDAO", "❌ Error mapeando movimiento: " + e.getMessage());
            return null;
        }
    }
}