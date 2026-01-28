package com.example.punto_de_venta_jv.daos;




import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.example.punto_de_venta_jv.EstadisticasAdicionales;
import com.example.punto_de_venta_jv.ProductoVendido;
import com.example.punto_de_venta_jv.VentaPorMetodoPago;
import com.example.punto_de_venta_jv.models.ReporteVentas;
import com.example.punto_de_venta_jv.DatabaseHelper;
import com.example.punto_de_venta_jv.models.VentaPorDia;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ReporteDAO {
    private SQLiteDatabase db;
    private DatabaseHelper helper;

    public ReporteDAO(Context context) {
        helper = new DatabaseHelper(context);
    }

    // Método para abrir la base de datos
    private void abrir() {
        db = helper.getReadableDatabase();
    }

    // Método para cerrar la base de datos
    private void cerrar() {
        if (db != null && db.isOpen()) {
            db.close();
        }
    }

    // Reporte de ventas del día
    public ReporteVentas obtenerVentasDelDia() {
        ReporteVentas reporte = new ReporteVentas();

        try {
            String fechaHoy = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

            // Consulta para ventas del día
            String query = "SELECT COUNT(*) as total_ventas, COALESCE(SUM(total), 0) as total_ingresos " +
                    "FROM Ventas WHERE date(fecha) = date(?)";

            Cursor cursor = db.rawQuery(query, new String[]{fechaHoy});

            if (cursor.moveToFirst()) {
                int totalVentas = cursor.getInt(0);
                double totalIngresos = cursor.getDouble(1);

                reporte.setTotalVentas(totalVentas);
                reporte.setTotalIngresos(totalIngresos);
            }

            cursor.close();

        } catch (Exception e) {
            Log.e("ReporteDAO", "Error al obtener ventas del día: " + e.getMessage());
        }

        return reporte;
    }

    // Reporte de ventas de la semana
    public ReporteVentas obtenerVentasDeLaSemana() {
        ReporteVentas reporte = new ReporteVentas();
        abrir();

        try {
            Cursor cursor = db.rawQuery(
                    "SELECT COUNT(*) as total_ventas, " +
                            "COALESCE(SUM(total), 0) as total_ingresos, " +
                            "COALESCE(AVG(total), 0) as promedio_venta " +
                            "FROM Ventas WHERE strftime('%Y-%W', fecha) = strftime('%Y-%W', 'now')",
                    null
            );

            if (cursor.moveToFirst()) {
                reporte.setTotalVentas(cursor.getInt(cursor.getColumnIndexOrThrow("total_ventas")));
                reporte.setTotalIngresos(cursor.getDouble(cursor.getColumnIndexOrThrow("total_ingresos")));
                reporte.setPromedioVenta(cursor.getDouble(cursor.getColumnIndexOrThrow("promedio_venta")));
            }
            cursor.close();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            cerrar();
        }

        return reporte;
    }

    // Reporte de ventas del mes
    public ReporteVentas obtenerVentasDelMes() {
        ReporteVentas reporte = new ReporteVentas();
        abrir();

        try {
            Cursor cursor = db.rawQuery(
                    "SELECT COUNT(*) as total_ventas, " +
                            "COALESCE(SUM(total), 0) as total_ingresos, " +
                            "COALESCE(AVG(total), 0) as promedio_venta " +
                            "FROM Ventas WHERE strftime('%Y-%m', fecha) = strftime('%Y-%m', 'now')",
                    null
            );

            if (cursor.moveToFirst()) {
                reporte.setTotalVentas(cursor.getInt(cursor.getColumnIndexOrThrow("total_ventas")));
                reporte.setTotalIngresos(cursor.getDouble(cursor.getColumnIndexOrThrow("total_ingresos")));
                reporte.setPromedioVenta(cursor.getDouble(cursor.getColumnIndexOrThrow("promedio_venta")));
            }
            cursor.close();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            cerrar();
        }

        return reporte;
    }

    // Productos más vendidos del mes
    public List<ProductoVendido> obtenerProductosMasVendidos() {
        List<ProductoVendido> productos = new ArrayList<>();
        abrir();

        try {
            Cursor cursor = db.rawQuery(
                    "SELECT p.nombre, " +
                            "COALESCE(SUM(dv.cantidad), 0) as total_vendido, " +
                            "COALESCE(SUM(dv.importe), 0) as total_ingresos " +
                            "FROM Detalle_Venta dv " +
                            "JOIN Productos p ON dv.Id_producto = p.Id_producto " +
                            "JOIN Ventas v ON dv.Id_venta = v.Id_venta " +
                            "WHERE strftime('%Y-%m', v.fecha) = strftime('%Y-%m', 'now') " +
                            "GROUP BY p.Id_producto, p.nombre " +
                            "ORDER BY total_vendido DESC " +
                            "LIMIT 10",
                    null
            );

            while (cursor.moveToNext()) {
                ProductoVendido producto = new ProductoVendido();
                producto.setNombre(cursor.getString(cursor.getColumnIndexOrThrow("nombre")));
                producto.setCantidadVendida(cursor.getInt(cursor.getColumnIndexOrThrow("total_vendido")));
                producto.setTotalIngresos(cursor.getDouble(cursor.getColumnIndexOrThrow("total_ingresos")));
                productos.add(producto);
            }
            cursor.close();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            cerrar();
        }

        return productos;
    }

    // Agrega estos métodos a tu ReporteDAO existente:

    // ✅ REPORTES POR PERIODO
    public ReporteVentas obtenerReportePeriodo(String fechaInicio, String fechaFin) {
        ReporteVentas reporte = new ReporteVentas();
        abrir();

        try {
            String query = "SELECT " +
                    "COUNT(*) as total_ventas, " +
                    "COALESCE(SUM(total), 0) as total_ingresos, " +
                    "COALESCE(AVG(total), 0) as promedio_venta " +
                    "FROM Ventas " +
                    "WHERE date(fecha) BETWEEN date(?) AND date(?)";

            Cursor cursor = db.rawQuery(query, new String[]{fechaInicio, fechaFin});

            if (cursor.moveToFirst()) {
                reporte.setTotalVentas(cursor.getInt(0));
                reporte.setTotalIngresos(cursor.getDouble(1));
                reporte.setPromedioVenta(cursor.getDouble(2));
            }
            cursor.close();

        } catch (Exception e) {
            Log.e("ReporteDAO", "❌ Error obteniendo reporte del período: " + e.getMessage());
        } finally {
            cerrar();
        }

        return reporte;
    }

    // ✅ PRODUCTOS MÁS VENDIDOS POR PERIODO
    public List<ProductoVendido> obtenerProductosMasVendidosPeriodo(String fechaInicio, String fechaFin) {
        List<ProductoVendido> productos = new ArrayList<>();
        abrir();

        try {
            String query = "SELECT p.nombre, " +
                    "COALESCE(SUM(dv.cantidad), 0) as total_vendido, " +
                    "COALESCE(SUM(dv.importe), 0) as total_ingresos " +
                    "FROM Detalle_Venta dv " +
                    "JOIN Productos p ON dv.Id_producto = p.Id_producto " +
                    "JOIN Ventas v ON dv.Id_venta = v.Id_venta " +
                    "WHERE date(v.fecha) BETWEEN date(?) AND date(?) " +
                    "GROUP BY p.Id_producto, p.nombre " +
                    "ORDER BY total_vendido DESC " +
                    "LIMIT 5";

            Cursor cursor = db.rawQuery(query, new String[]{fechaInicio, fechaFin});

            while (cursor.moveToNext()) {
                ProductoVendido producto = new ProductoVendido();
                producto.setNombre(cursor.getString(cursor.getColumnIndexOrThrow("nombre")));
                producto.setCantidadVendida(cursor.getInt(cursor.getColumnIndexOrThrow("total_vendido")));
                producto.setTotalIngresos(cursor.getDouble(cursor.getColumnIndexOrThrow("total_ingresos")));
                productos.add(producto);
            }
            cursor.close();

        } catch (Exception e) {
            Log.e("ReporteDAO", "❌ Error obteniendo productos más vendidos: " + e.getMessage());
        } finally {
            cerrar();
        }

        return productos;
    }

    // ✅ VENTAS POR MÉTODO DE PAGO POR PERIODO
    public List<VentaPorMetodoPago> obtenerVentasPorMetodoPagoPeriodo(String fechaInicio, String fechaFin) {
        List<VentaPorMetodoPago> ventas = new ArrayList<>();
        abrir();

        try {
            String query = "SELECT metodo_pago, " +
                    "COUNT(*) as cantidad, " +
                    "COALESCE(SUM(total), 0) as total " +
                    "FROM Ventas " +
                    "WHERE date(fecha) BETWEEN date(?) AND date(?) " +
                    "GROUP BY metodo_pago";

            Cursor cursor = db.rawQuery(query, new String[]{fechaInicio, fechaFin});

            while (cursor.moveToNext()) {
                VentaPorMetodoPago venta = new VentaPorMetodoPago();
                venta.setMetodoPago(cursor.getString(cursor.getColumnIndexOrThrow("metodo_pago")));
                venta.setCantidad(cursor.getInt(cursor.getColumnIndexOrThrow("cantidad")));
                venta.setTotal(cursor.getDouble(cursor.getColumnIndexOrThrow("total")));
                ventas.add(venta);
            }
            cursor.close();

        } catch (Exception e) {
            Log.e("ReporteDAO", "❌ Error obteniendo ventas por método de pago: " + e.getMessage());
        } finally {
            cerrar();
        }

        return ventas;
    }

    // ✅ VENTAS POR DÍA EN EL PERIODO
    public List<VentaPorDia> obtenerVentasPorDiaPeriodo(String fechaInicio, String fechaFin) {
        List<VentaPorDia> ventasPorDia = new ArrayList<>();
        abrir();

        try {
            String query = "SELECT " +
                    "date(fecha) as dia, " +
                    "COUNT(*) as total_ventas, " +
                    "COALESCE(SUM(total), 0) as total_ingresos " +
                    "FROM Ventas " +
                    "WHERE date(fecha) BETWEEN date(?) AND date(?) " +
                    "GROUP BY date(fecha) " +
                    "ORDER BY dia ASC";

            Cursor cursor = db.rawQuery(query, new String[]{fechaInicio, fechaFin});

            while (cursor.moveToNext()) {
                VentaPorDia ventaDia = new VentaPorDia();
                ventaDia.setDia(cursor.getString(cursor.getColumnIndexOrThrow("dia")));
                ventaDia.setTotalVentas(cursor.getInt(cursor.getColumnIndexOrThrow("total_ventas")));
                ventaDia.setTotalIngresos(cursor.getDouble(cursor.getColumnIndexOrThrow("total_ingresos")));
                ventasPorDia.add(ventaDia);
            }
            cursor.close();

        } catch (Exception e) {
            Log.e("ReporteDAO", "❌ Error obteniendo ventas por día: " + e.getMessage());
        } finally {
            cerrar();
        }

        return ventasPorDia;
    }

    // ✅ ESTADÍSTICAS ADICIONALES
    public EstadisticasAdicionales obtenerEstadisticasAdicionales(String fechaInicio, String fechaFin) {
        EstadisticasAdicionales estadisticas = new EstadisticasAdicionales();
        abrir();

        try {
            // Hora pico
            String queryHoraPico = "SELECT " +
                    "strftime('%H:00', fecha) as hora, " +
                    "COUNT(*) as total_ventas " +
                    "FROM Ventas " +
                    "WHERE date(fecha) BETWEEN date(?) AND date(?) " +
                    "GROUP BY strftime('%H', fecha) " +
                    "ORDER BY total_ventas DESC " +
                    "LIMIT 1";

            Cursor cursorHora = db.rawQuery(queryHoraPico, new String[]{fechaInicio, fechaFin});
            if (cursorHora.moveToFirst()) {
                estadisticas.setHoraPico(cursorHora.getString(cursorHora.getColumnIndexOrThrow("hora")));
            }
            cursorHora.close();

            // Venta más alta
            String queryVentaAlta = "SELECT MAX(total) as venta_mas_alta FROM Ventas " +
                    "WHERE date(fecha) BETWEEN date(?) AND date(?)";

            Cursor cursorVenta = db.rawQuery(queryVentaAlta, new String[]{fechaInicio, fechaFin});
            if (cursorVenta.moveToFirst()) {
                estadisticas.setVentaMasAlta(cursorVenta.getDouble(cursorVenta.getColumnIndexOrThrow("venta_mas_alta")));
            }
            cursorVenta.close();

        } catch (Exception e) {
            Log.e("ReporteDAO", "❌ Error obteniendo estadísticas adicionales: " + e.getMessage());
        } finally {
            cerrar();
        }

        return estadisticas;
    }

    // Ventas por método de pago del mes
    public List<VentaPorMetodoPago> obtenerVentasPorMetodoPago() {
        List<VentaPorMetodoPago> ventas = new ArrayList<>();
        abrir();

        try {
            Cursor cursor = db.rawQuery(
                    "SELECT metodo_pago, " +
                            "COUNT(*) as cantidad, " +
                            "COALESCE(SUM(total), 0) as total " +
                            "FROM Ventas " +
                            "WHERE strftime('%Y-%m', fecha) = strftime('%Y-%m', 'now') " +
                            "GROUP BY metodo_pago",
                    null
            );

            while (cursor.moveToNext()) {
                VentaPorMetodoPago venta = new VentaPorMetodoPago();
                venta.setMetodoPago(cursor.getString(cursor.getColumnIndexOrThrow("metodo_pago")));
                venta.setCantidad(cursor.getInt(cursor.getColumnIndexOrThrow("cantidad")));
                venta.setTotal(cursor.getDouble(cursor.getColumnIndexOrThrow("total")));
                ventas.add(venta);
            }
            cursor.close();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            cerrar();
        }

        return ventas;
    }
}