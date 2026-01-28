package com.example.punto_de_venta_jv.daos;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;
import com.example.punto_de_venta_jv.DatabaseHelper;
import com.example.punto_de_venta_jv.ProductoVendido;
import com.example.punto_de_venta_jv.models.Producto;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAO {
    private DatabaseHelper helper;
    private SQLiteDatabase db;


    public ProductoDAO(Context context) {
        helper = new DatabaseHelper(context);
        db = helper.getWritableDatabase();
    }

    // ✅ MÉTODO PRINCIPAL OBTENER TODOS LOS PRODUCTOS - COMPLETAMENTE REVISADO
    @SuppressLint("Range")
    public Producto buscarPorCodigoBarras(String codigoBarras) {
        Cursor cursor = null;
        Producto producto = null;

        try {
            Log.d("ProductoDAO", "🔍 Buscando producto por código de barras: " + codigoBarras);

            String query = "SELECT * FROM Productos WHERE codigo_barras = ? AND estatus = 'activo' LIMIT 1";
            cursor = db.rawQuery(query, new String[]{codigoBarras});

            if (cursor != null && cursor.moveToFirst()) {
                producto = mapearProductoDesdeCursor(cursor);
                Log.d("ProductoDAO", "✅ Producto encontrado: " + producto.getNombre() +
                        " | Precio: $" + producto.getPrecioVenta() +
                        " | Stock: " + producto.getStock());
            } else {
                Log.d("ProductoDAO", "⚠️ Producto no encontrado con código: " + codigoBarras);
            }

        } catch (Exception e) {
            Log.e("ProductoDAO", "❌ Error buscando por código de barras: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        return producto;
    }




        // ✅ MÉTODO 'abrir()' QUE NECESITAS AÑADIR
        public void abrir() {
            // Si la base de datos está cerrada o no existe, la vuelve a abrir.
            if (db == null || !db.isOpen()) {
                try {
                    db = helper.getWritableDatabase();
                    Log.d("ProductoDAO", "✅ Base de datos abierta.");
                } catch (Exception e) {
                    Log.e("ProductoDAO", "❌ Error al abrir la base de datos: " + e.getMessage());
                }
            }
        }


    // ✅ MÉTODO PARA VERIFICAR PRODUCTOS SIN FILTRO
    @SuppressLint("Range")
    private void verificarProductosDirectamente() {
        Cursor cursor = null;
        try {
            Log.d("ProductoDAO", "🔍 Verificando TODOS los productos sin filtro...");

            cursor = db.rawQuery("SELECT * FROM " + "Productos", null);

            if (cursor != null && cursor.moveToFirst()) {
                int total = cursor.getCount();
                Log.d("ProductoDAO", "📊 Total registros en tabla: " + total);

                do {
                    @SuppressLint("Range") int id = cursor.getInt(cursor.getColumnIndex("Id_producto"));
                    @SuppressLint("Range") String nombre = cursor.getString(cursor.getColumnIndex("nombre"));
                    @SuppressLint("Range") String estatus = "activo";
                    try {
                        estatus = cursor.getString(cursor.getColumnIndex("estatus"));
                    } catch (Exception e) {
                        // Si no existe la columna
                    }

                    Log.d("ProductoDAO", "   🏷️ ID: " + id +
                            " | Nombre: '" + nombre + "'" +
                            " | Estatus: '" + estatus + "'");
                } while (cursor.moveToNext());
            } else {
                Log.d("ProductoDAO", "   📭 Tabla COMPLETAMENTE VACÍA");
            }

        } catch (Exception e) {
            Log.e("ProductoDAO", "❌ Error verificando: " + e.getMessage());
        } finally {
            if (cursor != null) cursor.close();
        }
    }


    // ✅ MÉTODO DE MAPEO MEJORADO
    @SuppressLint("Range")
    private Producto mapearProductoDesdeCursor(Cursor cursor) {
        try {
            Producto producto = new Producto();

            // Mapear columnas principales
            producto.setIdProducto(cursor.getInt(cursor.getColumnIndex("Id_producto")));
            producto.setNombre(cursor.getString(cursor.getColumnIndex("nombre")));

            // Precios
            try {
                producto.setPrecioVenta(cursor.getDouble(cursor.getColumnIndex("precio_venta")));
                producto.setPrecio(cursor.getDouble(cursor.getColumnIndex("precio_venta")));
            } catch (Exception e) {
                producto.setPrecioVenta(0);
                producto.setPrecio(0);
            }

            // ✅ CORRECCIÓN CRÍTICA: Manejo seguro de stock_minimo
            try {
                // Verificar si existe la columna
                int columnIndex = cursor.getColumnIndex("stock_minimo");
                if (columnIndex != -1) {
                    producto.setStockMinimo(cursor.getInt(columnIndex));
                } else {
                    // Si no existe, usar valor por defecto
                    producto.setStockMinimo(5);
                }
            } catch (Exception e) {
                producto.setStockMinimo(5);
            }

            // Stock
            try {
                producto.setStock(cursor.getInt(cursor.getColumnIndex("stock")));
            } catch (Exception e) {
                producto.setStock(0);
            }

            // Campos opcionales
            try {
                producto.setCategoria(cursor.getString(cursor.getColumnIndex("categoria")));
            } catch (Exception e) {
                producto.setCategoria("General");
            }

            try {
                producto.setCodigoBarras(cursor.getString(cursor.getColumnIndex("codigo_barras")));
            } catch (Exception e) {
                producto.setCodigoBarras("");
            }

            try {
                producto.setUnidadMedida(cursor.getString(cursor.getColumnIndex("unidad_medida")));
            } catch (Exception e) {
                producto.setUnidadMedida("Unidad");
            }

            try {
                producto.setEstatus(cursor.getString(cursor.getColumnIndex("estatus")));
            } catch (Exception e) {
                producto.setEstatus("activo");
            }

            return producto;

        } catch (Exception e) {
            Log.e("ProductoDAO", "❌ Error crítico mapeando producto: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    // ✅ MÉTODO ALTERNATIVO SIMPLIFICADO
    @SuppressLint("Range")
    private List<Producto> obtenerProductosAlternativo() {
        List<Producto> productos = new ArrayList<>();
        Cursor cursor = null;

        try {
            Log.d("ProductoDAO", "🔄 Intentando método alternativo...");

            // Query muy simple para diagnosticar
            cursor = db.rawQuery("SELECT Id_producto, nombre, precio_venta, stock FROM " + "Productos", null);

            if (cursor != null && cursor.moveToFirst()) {
                int count = 0;
                do {
                    count++;
                    Producto producto = new Producto();
                    producto.setIdProducto(cursor.getInt(cursor.getColumnIndex("Id_producto")));
                    producto.setNombre(cursor.getString(cursor.getColumnIndex("nombre")));

                    try {
                        producto.setPrecioVenta(cursor.getDouble(cursor.getColumnIndex("precio_venta")));
                    } catch (Exception e) {
                        producto.setPrecioVenta(0);
                    }

                    producto.setStock(cursor.getInt(cursor.getColumnIndex("stock")));
                    producto.setEstatus("activo");

                    productos.add(producto);
                    Log.d("ProductoDAO", "🔄 [" + count + "] " + producto.getNombre());

                } while (cursor.moveToNext());
            }

        } catch (Exception e) {
            Log.e("ProductoDAO", "❌ Error en método alternativo: " + e.getMessage());
        } finally {
            if (cursor != null) cursor.close();
        }

        return productos;
    }


    // ✅ MÉTODO PARA OBTENER PRODUCTOS BAJO STOCK Y AGOTADOS
    public List<Producto> obtenerProductosBajoStockYAgotados() {
        List<Producto> productos = new ArrayList<>();
        Cursor cursor = null;

        try {
            Log.d("ProductoDAO", "🔍 Buscando productos bajo stock y agotados...");

            String query = "SELECT * FROM " + "Productos" + " " +
                    "WHERE (stock <= stock_minimo OR stock = 0) " +
                    "AND estatus = 'activo' " +
                    "ORDER BY stock ASC, nombre ASC"; // Ordenar por stock de menor a mayor

            cursor = db.rawQuery(query, null);

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    Producto producto = mapearProductoDesdeCursor(cursor);
                    if (producto != null) {
                        productos.add(producto);
                        Log.d("ProductoDAO", "📦 " + producto.getNombre() +
                                " | Stock: " + producto.getStock() +
                                " | Stock Mínimo: " + producto.getStockMinimo());
                    }
                } while (cursor.moveToNext());
            }

            Log.d("ProductoDAO", "✅ Productos bajo stock encontrados: " + productos.size());

        } catch (Exception e) {
            Log.e("ProductoDAO", "❌ Error obteniendo productos bajo stock: " + e.getMessage());
        } finally {
            if (cursor != null) cursor.close();
        }

        return productos;
    }

    // ✅ MÉTODO PARA OBTENER PRODUCTOS POR ESTADO DE STOCK
    public List<Producto> obtenerProductosPorEstadoStock(String estado) {
        List<Producto> productos = new ArrayList<>();
        Cursor cursor = null;

        try {
            String query;

            switch (estado.toLowerCase()) {
                case "agotados":
                    query = "SELECT * FROM " + "Productos" + " " +
                            "WHERE stock = 0 AND estatus = 'activo' " +
                            "ORDER BY nombre ASC";
                    break;

                case "bajo_stock":
                    query = "SELECT * FROM " + "Productos" + " " +
                            "WHERE stock > 0 AND stock <= stock_minimo AND estatus = 'activo' " +
                            "ORDER BY stock ASC, nombre ASC";
                    break;

                case "normal":
                    query = "SELECT * FROM " + "Productos" + " " +
                            "WHERE stock > stock_minimo AND estatus = 'activo' " +
                            "ORDER BY nombre ASC";
                    break;

                default:
                    return productos;
            }

            cursor = db.rawQuery(query, null);

            while (cursor.moveToNext()) {
                Producto producto = mapearProductoDesdeCursor(cursor);
                if (producto != null) {
                    productos.add(producto);
                }
            }

        } catch (Exception e) {
            Log.e("ProductoDAO", "Error obteniendo productos por estado: " + e.getMessage());
        } finally {
            if (cursor != null) cursor.close();
        }

        return productos;
    }



    // ✅ MÉTODO PARA OBTENER PRODUCTOS QUE NECESITAN SURTIR
// Método más simple y seguro
    public List<Producto> obtenerProductosNecesitanSurtir() {
        List<Producto> productos = new ArrayList<>();
        Cursor cursor = null;

        try {
            Log.d("ProductoDAO", "🔄 Buscando productos que necesitan surtir...");

            // Query simplificada - sin la columna calculada
            String query = "SELECT * FROM " + "Productos" + " " +
                    "WHERE estatus = 'activo' " +
                    "AND (stock = 0 OR stock <= stock_minimo) " +
                    "ORDER BY " +
                    "CASE WHEN stock = 0 THEN 0 ELSE 1 END, " + // Agotados primero
                    "stock ASC, " +  // Luego por stock
                    "nombre ASC";    // Finalmente por nombre

            cursor = db.rawQuery(query, null);

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    Producto producto = mapearProductoDesdeCursor(cursor);
                    if (producto != null) {
                        productos.add(producto);
                    }
                } while (cursor.moveToNext());
            }

            Log.d("ProductoDAO", "✅ Productos para surtir encontrados: " + productos.size());

        } catch (Exception e) {
            Log.e("ProductoDAO", "❌ Error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (cursor != null) cursor.close();
        }

        return productos;
    }
    private boolean tablaExiste(String tablaNombre) {
        Cursor cursor = null;
        try {
            cursor = db.rawQuery(
                    "SELECT name FROM sqlite_master WHERE type='table' AND name=?",
                    new String[]{tablaNombre}
            );
            return cursor != null && cursor.getCount() > 0;
        } finally {
            if (cursor != null) cursor.close();
        }
    }

    // ✅ MÉTODO PARA CREAR PRODUCTO DE PRUEBA (si no hay)
    public void crearProductoPruebaSiNecesario() {
        try {
            // Verificar si hay productos
            Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + "Productos", null);
            boolean tieneProductos = false;
            if (cursor != null && cursor.moveToFirst()) {
                tieneProductos = cursor.getInt(0) > 0;
            }
            if (cursor != null) cursor.close();

            if (!tieneProductos) {
                Log.d("ProductoDAO", "➕ Creando producto de prueba...");

                ContentValues values = new ContentValues();
                values.put("nombre", "PRODUCTO DE PRUEBA");
                values.put("precio_venta", 100.00);
                values.put("precio_compra", 80.00);
                values.put("categoria", "Prueba");
                values.put("stock", 10);
                values.put("estatus", "activo");
                values.put("codigo_barras", "TEST123");

                long id = db.insert("Productos", null, values);

                if (id != -1) {
                    Log.d("ProductoDAO", "✅ Producto de prueba creado con ID: " + id);
                } else {
                    Log.e("ProductoDAO", "❌ Error creando producto de prueba");
                }
            }
        } catch (Exception e) {
            Log.e("ProductoDAO", "❌ Error en crearProductoPrueba: " + e.getMessage());
        }
    }

    // ✅ MÉTODOS DE BÚSQUEDA CORREGIDOS
    public Producto obtenerProductoPorCodigo(String codigo) {
        Cursor cursor = null;
        try {
            Log.d("ProductoDAO", "🔍 BUSCANDO POR CÓDIGO: '" + codigo + "'");

            cursor = db.rawQuery(
                    "SELECT * FROM " + "Productos" + " WHERE codigo_barras = ? OR codigo = ?",
                    new String[]{codigo, codigo}
            );

            if (cursor != null && cursor.moveToFirst()) {
                Log.d("ProductoDAO", "✅ Producto encontrado por código: " + codigo);
                return mapearProductoDesdeCursor(cursor);
            } else {
                Log.d("ProductoDAO", "❌ No se encontró producto con código: " + codigo);
                return null;
            }

        } catch (Exception e) {
            Log.e("ProductoDAO", "❌ Error buscando por código: " + e.getMessage());
            return null;
        } finally {
            if (cursor != null) cursor.close();
        }
    }
    // ✅ MÉTODO PARA BUSCAR POR CÓDIGO (alternativo - busca en múltiples campos)
    // ✅ MÉTODO PARA BUSCAR POR CÓDIGO (alternativo - busca en múltiples campos)
    @SuppressLint("Range")
    public Producto buscarPorCodigo(String codigo) {
        Cursor cursor = null;
        Producto producto = null;

        try {
            Log.d("ProductoDAO", "🔍 Buscando producto por código: " + codigo);

            // Buscar en codigo_barras o si el ID coincide (convertido a texto)
            String query = "SELECT * FROM Productos WHERE " +
                    "(codigo_barras = ? OR " +
                    "CAST(Id_producto AS TEXT) = ?) " +
                    "AND estatus = 'activo' LIMIT 1";
            cursor = db.rawQuery(query, new String[]{codigo, codigo});

            if (cursor != null && cursor.moveToFirst()) {
                producto = mapearProductoDesdeCursor(cursor);
                Log.d("ProductoDAO", "✅ Producto encontrado: " + producto.getNombre());
            } else {
                Log.d("ProductoDAO", "⚠️ No se encontró producto con código: " + codigo);
            }

        } catch (Exception e) {
            Log.e("ProductoDAO", "❌ Error buscando por código: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        return producto;
    }

    // ✅ MÉTODO PARA BÚSQUEDA RÁPIDA (usado por el escáner)
    @SuppressLint("Range")
    public Producto buscarProductoRapido(String codigo) {
        Cursor cursor = null;
        Producto producto = null;

        try {
            Log.d("ProductoDAO", "⚡ Búsqueda rápida para código: " + codigo);

            // Primero intentar por código de barras exacto
            String query = "SELECT * FROM Productos WHERE " +
                    "codigo_barras = ? " +
                    "AND estatus = 'activo' LIMIT 1";
            cursor = db.rawQuery(query, new String[]{codigo});

            if (cursor != null && cursor.moveToFirst()) {
                producto = mapearProductoDesdeCursor(cursor);
                Log.d("ProductoDAO", "✅ Encontrado por código de barras: " + producto.getNombre());
                return producto;
            }
            if (cursor != null) {
                cursor.close();
            }

            // Si no se encontró, intentar buscar por ID
            try {
                int id = Integer.parseInt(codigo);
                producto = obtenerProductoPorId(id);
                if (producto != null) {
                    Log.d("ProductoDAO", "✅ Encontrado por ID: " + producto.getNombre());
                    return producto;
                }
            } catch (NumberFormatException e) {
                // No es un número, continuar
            }

            // Si aún no se encuentra, buscar en el nombre
            query = "SELECT * FROM Productos WHERE " +
                    "nombre LIKE ? " +
                    "AND estatus = 'activo' " +
                    "ORDER BY LENGTH(nombre) ASC LIMIT 1";
            cursor = db.rawQuery(query, new String[]{"%" + codigo + "%"});

            if (cursor != null && cursor.moveToFirst()) {
                producto = mapearProductoDesdeCursor(cursor);
                Log.d("ProductoDAO", "✅ Encontrado por nombre: " + producto.getNombre());
            }

        } catch (Exception e) {
            Log.e("ProductoDAO", "❌ Error en búsqueda rápida: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        return producto;
    }
    // ✅ MÉTODO PARA VERIFICAR SI UN CÓDIGO DE BARRAS YA EXISTE
    public boolean existeCodigoBarras(String codigoBarras) {
        Cursor cursor = null;

        try {
            String query = "SELECT COUNT(*) as count FROM Productos WHERE codigo_barras = ?";
            cursor = db.rawQuery(query, new String[]{codigoBarras});

            if (cursor != null && cursor.moveToFirst()) {
                int count = cursor.getInt(cursor.getColumnIndex("count"));
                Log.d("ProductoDAO", "🔍 Código de barras '" + codigoBarras + "' existe: " + (count > 0));
                return count > 0;
            }

        } catch (Exception e) {
            Log.e("ProductoDAO", "❌ Error verificando código de barras: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        return false;
    }




    public Producto buscarPorNombre(String nombre) {
        Cursor cursor = null;
        try {
            Log.d("ProductoDAO", "🔍 BUSCANDO POR NOMBRE: '" + nombre + "'");

            cursor = db.rawQuery(
                    "SELECT * FROM " + "Productos" + " WHERE nombre LIKE ?",
                    new String[]{"%" + nombre + "%"}
            );

            if (cursor != null && cursor.moveToFirst()) {
                Log.d("ProductoDAO", "✅ Producto encontrado por nombre: " + nombre);
                return mapearProductoDesdeCursor(cursor);
            } else {
                Log.d("ProductoDAO", "❌ No se encontró producto con nombre: " + nombre);
                return null;
            }

        } catch (Exception e) {
            Log.e("ProductoDAO", "❌ Error buscando por nombre: " + e.getMessage());
            return null;
        } finally {
            if (cursor != null) cursor.close();
        }
    }

    // ✅ MÉTODO PARA OBTENER PRODUCTO POR ID (ya existe, solo asegurar que esté bien)
    @SuppressLint("Range")
    public Producto obtenerProductoPorId(int id) {
        Cursor cursor = null;
        Producto producto = null;

        try {
            Log.d("ProductoDAO", "🔍 Buscando producto por ID: " + id);

            cursor = db.rawQuery(
                    "SELECT * FROM Productos WHERE Id_producto = ?",
                    new String[]{String.valueOf(id)}
            );

            if (cursor != null && cursor.moveToFirst()) {
                producto = mapearProductoDesdeCursor(cursor);
                Log.d("ProductoDAO", "✅ Producto encontrado por ID: " + id + " - " + producto.getNombre());
            } else {
                Log.d("ProductoDAO", "❌ No se encontró producto con ID: " + id);
            }

        } catch (Exception e) {
            Log.e("ProductoDAO", "❌ Error buscando por ID: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        return producto;
    }

    // ✅ MÉTODOS DE DEBUGGING ACTUALIZADOS
    public void verificarEstructuraTabla() {
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("PRAGMA table_info(" + "Productos" + ")", null);

            Log.d("ProductoDAO", "🏗️ ESTRUCTURA DE LA TABLA " + "Productos" + ":");
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    String columnName = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                    String columnType = cursor.getString(cursor.getColumnIndexOrThrow("type"));
                    Log.d("ProductoDAO", "   📋 " + columnName + " | " + columnType);
                } while (cursor.moveToNext());
            }

        } catch (Exception e) {
            Log.e("ProductoDAO", "❌ Error verificando estructura: " + e.getMessage());
        } finally {
            if (cursor != null) cursor.close();
        }
    }

    public void listarTodosProductos() {
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT Id_producto, nombre, codigo_barras, precio_venta, stock FROM " + "Productos", null);

            Log.d("ProductoDAO", "📋 LISTA DE PRODUCTOS EN BD:");
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow("Id_producto"));
                    String nombre = cursor.getString(cursor.getColumnIndexOrThrow("nombre"));
                    @SuppressLint("Range") String codigoBarras = cursor.getString(cursor.getColumnIndex("codigo_barras"));
                    double precio = cursor.getDouble(cursor.getColumnIndexOrThrow("precio_venta"));
                    int stock = cursor.getInt(cursor.getColumnIndexOrThrow("stock"));

                    Log.d("ProductoDAO", "   🏷️ ID: " + id +
                            " | Nombre: '" + nombre + "'" +
                            " | Código Barras: '" + (codigoBarras != null ? codigoBarras : "NULL") + "'" +
                            " | Precio: $" + precio +
                            " | Stock: " + stock);
                } while (cursor.moveToNext());
            } else {
                Log.d("ProductoDAO", "   📭 No hay productos en la BD");
            }

        } catch (Exception e) {
            Log.e("ProductoDAO", "❌ Error listando productos: " + e.getMessage());
        } finally {
            if (cursor != null) cursor.close();
        }
    }

    public void verificarTablaProductos() {
        Cursor cursor = null;
        try {
            Log.d("ProductoDAO", "🔍 VERIFICANDO TABLA " + "Productos" + "...");

            cursor = db.rawQuery(
                    "SELECT name FROM sqlite_master WHERE type='table' AND name=?",
                    new String[]{"Productos"}
            );

            if (cursor != null && cursor.moveToFirst()) {
                String tableName = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                Log.d("ProductoDAO", "✅ Tabla encontrada: " + tableName);

                // Contar registros
                cursor.close();
                cursor = db.rawQuery("SELECT COUNT(*) as total FROM " + tableName, null);
                if (cursor != null && cursor.moveToFirst()) {
                    int total = cursor.getInt(cursor.getColumnIndexOrThrow("total"));
                    Log.d("ProductoDAO", "📊 Total de registros: " + total);
                }

                // Mostrar primeros registros
                cursor.close();
                cursor = db.rawQuery("SELECT Id_producto, nombre, precio_venta, stock FROM " + tableName + " LIMIT 5", null);
                if (cursor != null && cursor.moveToFirst()) {
                    Log.d("ProductoDAO", "📋 PRIMEROS 5 PRODUCTOS:");
                    do {
                        int id = cursor.getInt(cursor.getColumnIndexOrThrow("Id_producto"));
                        String nombre = cursor.getString(cursor.getColumnIndexOrThrow("nombre"));
                        double precio = cursor.getDouble(cursor.getColumnIndexOrThrow("precio_venta"));
                        int stock = cursor.getInt(cursor.getColumnIndexOrThrow("stock"));

                        Log.d("ProductoDAO", "   🏷️ ID: " + id + " | Nombre: '" + nombre +
                                "' | Precio: $" + precio + " | Stock: " + stock);
                    } while (cursor.moveToNext());
                }
            } else {
                Log.e("ProductoDAO", "❌ NO SE ENCUENTRA LA TABLA '" + "Productos" + "'");
            }

        } catch (Exception e) {
            Log.e("ProductoDAO", "❌ Error verificando tabla: " + e.getMessage());
        } finally {
            if (cursor != null) cursor.close();
        }
    }

    // ✅ MÉTODOS CRUD ACTUALIZADOS
    // EN ProductoDAO.java - MÉTODO actualizarProducto CORREGIDO:
    public boolean actualizarProducto(int id, String nombre, double precioVenta, double precioCompra,
                                      String categoria, String codigoBarras, int stock, int stockMinimo,
                                      String unidadMedida) {
        try {
            Log.d("ProductoDAO", "🔄 Intentando actualizar producto ID: " + id);

            ContentValues valores = new ContentValues();
            valores.put("nombre", nombre);
            valores.put("precio_venta", precioVenta);
            valores.put("precio_compra", precioCompra);
            valores.put("categoria", categoria);
            valores.put("codigo_barras", codigoBarras);
            valores.put("stock", stock);
            valores.put("stock_minimo", stockMinimo);
            valores.put("unidad_medida", unidadMedida);

            // ✅ CORRECCIÓN: Usar EXACTAMENTE el mismo nombre de columna que en la tabla
            // En tu tabla dice: "Id_producto" (con 'I' mayúscula)
            String whereClause = "Id_producto = ?";
            String[] whereArgs = new String[]{String.valueOf(id)};

            Log.d("ProductoDAO", "🔍 WHERE: " + whereClause + " | Args: " + whereArgs[0]);

            int resultado = db.update("Productos", valores, whereClause, whereArgs);

            Log.d("ProductoDAO", "📊 Filas afectadas: " + resultado);
            return resultado > 0;

        } catch (Exception e) {
            Log.e("ProductoDAO", "❌ Error al actualizar producto: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // En ProductoDAO.java - agregar este método de prueba
    public boolean pruebaActualizacionDirecta(int id) {
        try {
            Log.d("ProductoDAO", "🧪 PRUEBA DE ACTUALIZACIÓN DIRECTA - ID: " + id);

            ContentValues valores = new ContentValues();
            valores.put("nombre", "PRODUCTO DE PRUEBA ACTUALIZADO");
            valores.put("precio_venta", 999.99);

            // Intentar diferentes nombres de columna
            String[] posiblesColumnas = {"Id_producto", "id_producto", "ID_producto", "id"};

            for (String columna : posiblesColumnas) {
                int resultado = db.update("Productos", valores,
                        columna + " = ?", new String[]{String.valueOf(id)});
                Log.d("ProductoDAO", "   🔍 Probando columna '" + columna + "': " + resultado + " filas afectadas");
                if (resultado > 0) {
                    Log.d("ProductoDAO", "   ✅ ¡COLUMNA CORRECTA!: '" + columna + "'");
                    return true;
                }
            }

            return false;

        } catch (Exception e) {
            Log.e("ProductoDAO", "❌ Error en prueba: " + e.getMessage());
            return false;
        }
    }

    public boolean desactivarProducto(int id) {
        try {
            ContentValues valores = new ContentValues();
            valores.put("estatus", "inactivo");

            int resultado = db.update("Productos", valores,
                    "Id_producto=?", new String[]{String.valueOf(id)});
            return resultado > 0;
        } catch (Exception e) {
            Log.e("ProductoDAO", "Error al desactivar producto: " + e.getMessage());
            return false;
        }
    }
    // ✅ MÉTODO PARA AGREGAR PRODUCTO CON CÓDIGO DE BARRAS
    public boolean agregarProductoConCodigoBarras(String nombre, double precioVenta, double precioCompra,
                                                  String categoria, String codigoBarras, int stock,
                                                  String unidadMedida) {

        try {
            Log.d("ProductoDAO", "➕ Agregando producto con código de barras: " + codigoBarras);

            // Verificar si el código de barras ya existe
            if (codigoBarras != null && !codigoBarras.trim().isEmpty()) {
                if (existeCodigoBarras(codigoBarras)) {
                    Log.e("ProductoDAO", "❌ Ya existe un producto con código de barras: " + codigoBarras);
                    return false;
                }
            }

            ContentValues valores = new ContentValues();
            valores.put("nombre", nombre);
            valores.put("precio_venta", precioVenta);
            valores.put("precio_compra", precioCompra);
            valores.put("categoria", categoria != null && !categoria.isEmpty() ? categoria : "General");
            valores.put("codigo_barras", codigoBarras != null ? codigoBarras : "");
            valores.put("stock", stock);
            valores.put("stock_minimo", 5);
            valores.put("unidad_medida", unidadMedida != null && !unidadMedida.isEmpty() ? unidadMedida : "Unidad");
            valores.put("estatus", "activo");

            long resultado = db.insert("Productos", null, valores);

            if (resultado != -1) {
                Log.d("ProductoDAO", "✅ Producto agregado correctamente - ID: " + resultado);
                return true;
            } else {
                Log.e("ProductoDAO", "❌ Error al agregar producto");
                return false;
            }

        } catch (Exception e) {
            Log.e("ProductoDAO", "❌ Error agregando producto: " + e.getMessage());
            return false;
        }
    }

    // ✅ MÉTODO PARA ACTUALIZAR CÓDIGO DE BARRAS DE UN PRODUCTO
    public boolean actualizarCodigoBarras(int idProducto, String nuevoCodigoBarras) {
        try {
            Log.d("ProductoDAO", "🔄 Actualizando código de barras - Producto ID: " + idProducto);

            // Verificar si el nuevo código ya existe en otro producto
            if (nuevoCodigoBarras != null && !nuevoCodigoBarras.trim().isEmpty()) {
                String query = "SELECT COUNT(*) as count FROM Productos WHERE codigo_barras = ? AND Id_producto != ?";
                Cursor cursor = db.rawQuery(query, new String[]{nuevoCodigoBarras, String.valueOf(idProducto)});

                if (cursor != null && cursor.moveToFirst()) {
                    int count = cursor.getInt(cursor.getColumnIndex("count"));
                    cursor.close();

                    if (count > 0) {
                        Log.e("ProductoDAO", "❌ El código de barras ya existe en otro producto");
                        return false;
                    }
                }
                if (cursor != null) {
                    cursor.close();
                }
            }

            ContentValues values = new ContentValues();
            values.put("codigo_barras", nuevoCodigoBarras);

            int filasAfectadas = db.update("Productos", values, "Id_producto = ?",
                    new String[]{String.valueOf(idProducto)});

            if (filasAfectadas > 0) {
                Log.d("ProductoDAO", "✅ Código de barras actualizado para producto ID: " + idProducto);
                return true;
            } else {
                Log.e("ProductoDAO", "❌ No se pudo actualizar el código de barras");
                return false;
            }

        } catch (Exception e) {
            Log.e("ProductoDAO", "❌ Error actualizando código de barras: " + e.getMessage());
            return false;
        }
    }

    // ✅ MÉTODO PARA GENERAR UN CÓDIGO DE BARRAS ÚNICO
    public String generarCodigoBarrasUnico() {
        try {
            // Obtener el último ID de producto
            Cursor cursor = db.rawQuery("SELECT MAX(Id_producto) as max_id FROM Productos", null);
            int maxId = 1;

            if (cursor != null && cursor.moveToFirst()) {
                maxId = cursor.getInt(cursor.getColumnIndex("max_id")) + 1;
            }
            if (cursor != null) {
                cursor.close();
            }

            // Generar código de barras basado en el ID
            String codigoBase = "750100";
            String codigoSecuencia = String.format("%06d", maxId);

            // Calcular dígito verificador (simplificado)
            String codigoSinVerificador = codigoBase + codigoSecuencia;
            int suma = 0;
            for (int i = 0; i < codigoSinVerificador.length(); i++) {
                int digito = Character.getNumericValue(codigoSinVerificador.charAt(i));
                suma += (i % 2 == 0) ? digito * 1 : digito * 3;
            }
            int digitoVerificador = (10 - (suma % 10)) % 10;

            String codigoBarras = codigoSinVerificador + digitoVerificador;

            Log.d("ProductoDAO", "🔢 Código de barras generado: " + codigoBarras);
            return codigoBarras;

        } catch (Exception e) {
            Log.e("ProductoDAO", "❌ Error generando código de barras: " + e.getMessage());
            return "750100" + System.currentTimeMillis() % 1000000;
        }
    }

    // ✅ MÉTODO PARA BUSCAR PRODUCTOS SIN CÓDIGO DE BARRAS
    public List<Producto> obtenerProductosSinCodigoBarras() {
        List<Producto> productos = new ArrayList<>();
        Cursor cursor = null;

        try {
            Log.d("ProductoDAO", "🔍 Buscando productos sin código de barras");

            String query = "SELECT * FROM Productos WHERE " +
                    "(codigo_barras IS NULL OR codigo_barras = '' OR codigo_barras = '0') " +
                    "AND estatus = 'activo' " +
                    "ORDER BY nombre ASC";

            cursor = db.rawQuery(query, null);

            while (cursor.moveToNext()) {
                Producto producto = mapearProductoDesdeCursor(cursor);
                if (producto != null) {
                    productos.add(producto);
                }
            }

            Log.d("ProductoDAO", "✅ Productos sin código de barras encontrados: " + productos.size());

        } catch (Exception e) {
            Log.e("ProductoDAO", "❌ Error buscando productos sin código de barras: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        return productos;
    }

    // REEMPLAZA EL MÉTODO agregarProducto() EN TU ProductoDAO.java con este:

    public boolean agregarProducto(String nombre, double precioVenta, double precioCompra,
                                   String categoria, String codigoBarras, int stock,
                                   String unidadMedida) {
        SQLiteDatabase db = null;
        try {
            db = helper.getWritableDatabase();

            ContentValues valores = new ContentValues();
            valores.put("nombre", nombre);
            valores.put("precio_venta", precioVenta);
            valores.put("precio_compra", precioCompra);
            valores.put("categoria", categoria);
            valores.put("codigo_barras", codigoBarras);
            valores.put("stock", stock);
            valores.put("stock_minimo", 5);
            valores.put("unidad_medida", unidadMedida);
            valores.put("estatus", "activo");

            long resultado = db.insert("Productos", null, valores);

            Log.d("ProductoDAO", "Insert result: " + resultado);
            return resultado != -1;

        } catch (Exception e) {
            Log.e("ProductoDAO", "Error agregando producto: " + e.getMessage());
            return false;
        }
    }


   /* @SuppressLint("Range")
    public boolean agregarProducto(String nombre, double precioVenta, double precioCompra,
                                   String categoria, String codigoBarras, int stock,
                                   String unidadMedida) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues valores = new ContentValues();

        try {
            Log.d("ProductoDAO", "➕ INTENTANDO AGREGAR PRODUCTO:");
            Log.d("ProductoDAO", "   Nombre: " + nombre);
            Log.d("ProductoDAO", "   Precio Venta: " + precioVenta);
            Log.d("ProductoDAO", "   Categoría: " + categoria);
            Log.d("ProductoDAO", "   Stock: " + stock);

            // Verificar si ya existe un producto con el mismo código
            if (codigoBarras != null && !codigoBarras.isEmpty()) {
                Cursor cursor = db.rawQuery(
                        "SELECT * FROM Productos WHERE codigo_barras = ?",
                        new String[]{codigoBarras}
                );
                if (cursor != null && cursor.getCount() > 0) {
                    Log.e("ProductoDAO", "❌ Ya existe un producto con código: " + codigoBarras);
                    cursor.close();
                    return false;
                }
                if (cursor != null) cursor.close();
            }

            // Preparar valores
            valores.put("nombre", nombre);
            valores.put("precio_venta", precioVenta);
            valores.put("precio_compra", precioCompra);
            valores.put("categoria", categoria != null && !categoria.isEmpty() ? categoria : "General");
            valores.put("codigo_barras", codigoBarras != null ? codigoBarras : "");
            valores.put("stock", stock);
            valores.put("stock_minimo", 5); // Valor por defecto
            valores.put("unidad_medida", unidadMedida != null && !unidadMedida.isEmpty() ? unidadMedida : "Unidad");
            valores.put("estatus", "activo");

            // Insertar en la base de datos
            long resultado = db.insert("Productos", null, valores);

            if (resultado != -1) {
                Log.d("ProductoDAO", "✅ PRODUCTO AGREGADO CORRECTAMENTE - ID: " + resultado);

                // Verificar que realmente se insertó
                Cursor cursor = db.rawQuery(
                        "SELECT * FROM Productos WHERE Id_producto = ?",
                        new String[]{String.valueOf(resultado)}
                );

                if (cursor != null && cursor.moveToFirst()) {
                    String nombreInsertado = cursor.getString(cursor.getColumnIndex("nombre"));
                    Log.d("ProductoDAO", "✅ CONFIRMADO: Producto '" + nombreInsertado + "' insertado correctamente");
                    cursor.close();
                }

                return true;
            } else {
                Log.e("ProductoDAO", "❌ ERROR AL AGREGAR PRODUCTO - insert() retornó -1");

                // Verificar el error específico
                try {
                    Cursor cursor = db.rawQuery("SELECT last_insert_rowid()", null);
                    if (cursor != null && cursor.moveToFirst()) {
                        long lastId = cursor.getLong(0);
                        Log.d("ProductoDAO", "Último ID insertado: " + lastId);
                        cursor.close();
                    }
                } catch (Exception e) {
                    Log.e("ProductoDAO", "Error verificando último ID: " + e.getMessage());
                }

                return false;
            }

        } catch (Exception e) {
            Log.e("ProductoDAO", "💥 ERROR CRÍTICO al agregar producto: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }*/
    // ✅ MÉTODO PARA ACTUALIZAR STOCK
    public boolean actualizarStock(int idProducto, int cantidadVendida) {
        try {
            Log.d("ProductoDAO", "🔄 Actualizando stock - Producto ID: " + idProducto +
                    " - Cantidad vendida: " + cantidadVendida);

            // Obtener stock actual
            Producto producto = obtenerProductoPorId(idProducto);
            if (producto == null) {
                Log.e("ProductoDAO", "❌ Producto no encontrado - ID: " + idProducto);
                return false;
            }

            int stockActual = producto.getStock();
            int nuevoStock = stockActual - cantidadVendida;

            // Validar stock suficiente
            if (nuevoStock < 0) {
                Log.e("ProductoDAO", "❌ Stock insuficiente - Producto: " + producto.getNombre() +
                        " - Stock actual: " + stockActual + " - Intentando vender: " + cantidadVendida);
                return false;
            }

            // Actualizar en base de datos
            ContentValues values = new ContentValues();
            values.put("stock", nuevoStock);

            int filasAfectadas = db.update("Productos", values, "Id_producto = ?",
                    new String[]{String.valueOf(idProducto)});

            if (filasAfectadas > 0) {
                Log.d("ProductoDAO", "✅ Stock actualizado - " + producto.getNombre() +
                        " - Stock anterior: " + stockActual + " - Nuevo stock: " + nuevoStock);
                return true;
            } else {
                Log.e("ProductoDAO", "❌ No se pudo actualizar el stock - Producto ID: " + idProducto);
                return false;
            }

        } catch (Exception e) {
            Log.e("ProductoDAO", "❌ Error actualizando stock: " + e.getMessage());
            return false;
        }
    }

    // ✅ MÉTODO ALTERNATIVO - ACTUALIZAR STOCK DIRECTAMENTE
    public boolean actualizarStockDirecto(int idProducto, int nuevoStock) {
        try {
            ContentValues values = new ContentValues();
            values.put("stock", nuevoStock);

            int filasAfectadas = db.update("Productos", values, "Id_producto = ?",
                    new String[]{String.valueOf(idProducto)});

            boolean exito = (filasAfectadas > 0);

            if (exito) {
                Log.d("ProductoDAO", "✅ Stock actualizado directamente - ID: " + idProducto + " - Nuevo stock: " + nuevoStock);
            } else {
                Log.e("ProductoDAO", "❌ No se pudo actualizar stock directamente - ID: " + idProducto);
            }

            return exito;

        } catch (Exception e) {
            Log.e("ProductoDAO", "❌ Error actualizando stock directamente: " + e.getMessage());
            return false;
        }
    }

    // ✅ MÉTODOS DE BÚSQUEDA Y FILTRADO
    public List<Producto> obtenerProductosPorCategoria(String categoria) {
        List<Producto> productos = new ArrayList<>();
        Cursor cursor = null;

        try {
            cursor = db.rawQuery(
                    "SELECT * FROM " + "Productos" + " WHERE categoria=? AND estatus='activo' ORDER BY nombre",
                    new String[]{categoria}
            );

            while (cursor.moveToNext()) {
                Producto producto = mapearProductoDesdeCursor(cursor);
                if (producto != null) {
                    productos.add(producto);
                }
            }

        } catch (Exception e) {
            Log.e("ProductoDAO", "Error en obtenerProductosPorCategoria: " + e.getMessage());
        } finally {
            if (cursor != null) cursor.close();
        }

        return productos;
    }

    public List<Producto> buscarProductos(String query) {
        List<Producto> productos = new ArrayList<>();
        Cursor cursor = null;

        try {
            Log.d("ProductoDAO", "🔍 Buscando productos con query: " + query);

            String sql = "SELECT * FROM Productos WHERE " +
                    "(nombre LIKE ? OR " +
                    "codigo_barras LIKE ? OR " +
                    "categoria LIKE ?) " +
                    "AND (estatus = 'activo' OR estatus IS NULL) " +
                    "ORDER BY nombre " +
                    "LIMIT 20";

            String likeQuery = "%" + query + "%";
            String[] selectionArgs = {likeQuery, likeQuery, likeQuery};

            cursor = db.rawQuery(sql, selectionArgs);

            while (cursor.moveToNext()) {
                Producto producto = mapearProductoDesdeCursor(cursor);
                if (producto != null) {
                    productos.add(producto);
                }
            }

            Log.d("ProductoDAO", "✅ Productos encontrados: " + productos.size() + " para query: " + query);

        } catch (Exception e) {
            Log.e("ProductoDAO", "❌ Error buscando productos: " + e.getMessage());
        } finally {
            if (cursor != null) cursor.close();
        }

        return productos;
    }

    // ✅ MÉTODO PARA OBTENER PRODUCTOS MÁS VENDIDOS
    public List<ProductoVendido> obtenerProductosMasVendidosPeriodo(String fechaInicio, String fechaFin) {
        List<ProductoVendido> productos = new ArrayList<>();
        Cursor cursor = null;

        try {
            String query = "SELECT " +
                    "p.Id_producto, " +
                    "p.nombre, " +
                    "p.precio_venta, " +
                    "SUM(dv.cantidad) as total_vendido, " +
                    "SUM(dv.importe) as total_ingresos " +
                    "FROM Detalle_Venta dv " +
                    "INNER JOIN Productos p ON dv.Id_producto = p.Id_producto " +
                    "INNER JOIN Ventas v ON dv.Id_venta = v.Id_venta " +
                    "WHERE date(v.fecha) BETWEEN date(?) AND date(?) " +
                    "GROUP BY p.Id_producto, p.nombre, p.precio_venta " +
                    "ORDER BY total_vendido DESC " +
                    "LIMIT 5";

            cursor = db.rawQuery(query, new String[]{fechaInicio, fechaFin});

            while (cursor.moveToNext()) {
                String nombre = cursor.getString(cursor.getColumnIndexOrThrow("nombre"));
                int cantidadVendida = cursor.getInt(cursor.getColumnIndexOrThrow("total_vendido"));
                double totalVendido = cursor.getDouble(cursor.getColumnIndexOrThrow("total_ingresos"));

                productos.add(new ProductoVendido(nombre, cantidadVendida, totalVendido));
            }

            Log.d("ProductoDAO", "✅ Productos más vendidos encontrados: " + productos.size());

        } catch (Exception e) {
            Log.e("ProductoDAO", "❌ Error obteniendo productos más vendidos: " + e.getMessage());
        } finally {
            if (cursor != null) cursor.close();
        }

        return productos;
    }

    // En ProductoDAO.java - AGREGAR o MODIFICAR este método:
    public List<Producto> obtenerProductosNecesitanSurtirOrdenados() {
        List<Producto> productos = new ArrayList<>();
        Cursor cursor = null;

        try {
            Log.d("ProductoDAO", "🔄 Buscando productos que necesitan surtir (ORDENADOS)...");

            // ✅ ORDENAR: Primero agotados (stock = 0), luego por stock de MENOR a MAYOR
            String query = "SELECT * FROM " + "Productos" + " " +
                    "WHERE estatus = 'activo' " +
                    "AND (stock = 0 OR stock <= stock_minimo) " +
                    "ORDER BY " +
                    "CASE WHEN stock = 0 THEN 0 ELSE 1 END, " + // Agotados primero
                    "stock ASC, " +  // Luego stock de menor a mayor
                    "(stock_minimo - stock) DESC, " + // Los que más faltan para mínimo
                    "nombre ASC";    // Finalmente por nombre

            cursor = db.rawQuery(query, null);

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    Producto producto = mapearProductoDesdeCursor(cursor);
                    if (producto != null) {
                        productos.add(producto);

                        // Debug
                        Log.d("ProductoDAO", "📊 " + producto.getNombre() +
                                " | Stock: " + producto.getStock() +
                                " | Mínimo: " + producto.getStockMinimo() +
                                " | Falta: " + (producto.getStockMinimo() - producto.getStock()));
                    }
                } while (cursor.moveToNext());
            }

            Log.d("ProductoDAO", "✅ Productos ordenados para surtir: " + productos.size());

        } catch (Exception e) {
            Log.e("ProductoDAO", "❌ Error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (cursor != null) cursor.close();
        }

        return productos;
    }



    // ✅ MÉTODO PRINCIPAL OBTENER TODOS LOS PRODUCTOS - AÑADIDO
    @SuppressLint("Range")
    public List<Producto> obtenerTodosProductos() {
        List<Producto> productos = new ArrayList<>();
        Cursor cursor = null;

        try {
            Log.d("ProductoDAO", "🔍 Obteniendo todos los productos...");

            String query = "SELECT * FROM Productos WHERE estatus = 'activo' OR estatus IS NULL ORDER BY nombre ASC";
            cursor = db.rawQuery(query, null);

            if (cursor != null) {
                Log.d("ProductoDAO", "📊 Cursor recibido, filas: " + cursor.getCount());

                if (cursor.moveToFirst()) {
                    int count = 0;
                    do {
                        count++;
                        try {
                            Producto producto = mapearProductoDesdeCursor(cursor);
                            if (producto != null) {
                                productos.add(producto);
                                Log.d("ProductoDAO", "✅ [" + count + "] " + producto.getNombre() +
                                        " | Precio: $" + producto.getPrecioVenta() +
                                        " | Stock: " + producto.getStock());
                            }
                        } catch (Exception e) {
                            Log.e("ProductoDAO", "❌ Error mapeando fila " + count + ": " + e.getMessage());
                        }

                    } while (cursor.moveToNext());
                }

                Log.d("ProductoDAO", "🎯 Total productos obtenidos: " + productos.size());
            }

        } catch (Exception e) {
            Log.e("ProductoDAO", "❌ Error obteniendo todos los productos: " + e.getMessage());
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }

        return productos;
    }


    // ✅ MÉTODO PARA OBTENER PRODUCTOS BAJO STOCK
    public List<Producto> obtenerProductosBajoStock() {
        List<Producto> productos = new ArrayList<>();
        Cursor cursor = null;

        try {
            cursor = db.rawQuery(
                    "SELECT * FROM " + "Productos" + " WHERE stock <= stock_minimo AND estatus='activo' ORDER BY stock ASC",
                    null
            );

            while (cursor.moveToNext()) {
                Producto producto = mapearProductoDesdeCursor(cursor);
                if (producto != null) {
                    productos.add(producto);
                }
            }

            Log.d("ProductoDAO", "✅ Productos bajo stock encontrados: " + productos.size());

        } catch (Exception e) {
            Log.e("ProductoDAO", "❌ Error obteniendo productos bajo stock: " + e.getMessage());
        } finally {
            if (cursor != null) cursor.close();
        }

        return productos;
    }

    public void cerrar() {
        if (db != null && db.isOpen()) {
            db.close();
        }
    }
}