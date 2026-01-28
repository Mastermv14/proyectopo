package com.example.punto_de_venta_jv;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "tienda_abarrotes.db";
    private static final int DATABASE_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {



        // Tabla Usuario
        db.execSQL("CREATE TABLE Usuario (" +
                "Id_usuario INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nombre TEXT NOT NULL, " +
                "usuario TEXT UNIQUE NOT NULL, " +
                "contrasena TEXT NOT NULL, " +
                "email TEXT," +
                "telefono TEXT," +
                "rol TEXT NOT NULL" +
                ");");

        // Tabla Categorias
        db.execSQL("CREATE TABLE Categorias (" +
                "Id_categoria INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nombre TEXT NOT NULL, " +
                "descripcion TEXT" +
                ");");

        // Tabla Productos
        db.execSQL("CREATE TABLE Productos (" +
                "Id_producto INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nombre TEXT NOT NULL, " +
                "precio_venta REAL NOT NULL, " +
                "precio_compra REAL," +
                "categoria TEXT," +
                "codigo_barras TEXT UNIQUE," +
                "stock INTEGER DEFAULT 0," +
                "stock_minimo INTEGER DEFAULT 5," +
                "unidad_medida TEXT," +
                "estatus TEXT DEFAULT 'activo'" +
                ");");

        // Tabla Clientes
        db.execSQL("CREATE TABLE Clientes (" +
                "Id_cliente INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nombre TEXT NOT NULL, " +
                "telefono TEXT," +
                "email TEXT," +
                "direccion TEXT," +
                "tipo TEXT DEFAULT 'general'" +
                ");");

        // Tabla Ventas
        db.execSQL("CREATE TABLE Ventas (" +
                "Id_venta INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "Id_usuario INTEGER, " +
                "Id_cliente INTEGER DEFAULT 1," +
                "folio TEXT UNIQUE," +
                "subtotal REAL NOT NULL," +
                "iva REAL DEFAULT 0," +
                "total REAL NOT NULL," +
                "efectivo REAL," +
                "cambio REAL," +
                "metodo_pago TEXT DEFAULT 'efectivo'," +
                "fecha TEXT," +
                "FOREIGN KEY(Id_usuario) REFERENCES Usuario(Id_usuario)," +
                "FOREIGN KEY(Id_cliente) REFERENCES Clientes(Id_cliente)" +
                ");");

        // Tabla Detalle_Venta
        db.execSQL("CREATE TABLE Detalle_Venta (" +
                "Id_detalle INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "Id_venta INTEGER, " +
                "Id_producto INTEGER, " +
                "cantidad INTEGER NOT NULL, " +
                "precio_unitario REAL NOT NULL, " +
                "importe REAL NOT NULL, " +
                "FOREIGN KEY(Id_venta) REFERENCES Ventas(Id_venta), " +
                "FOREIGN KEY(Id_producto) REFERENCES Productos(Id_producto)" +
                ");");
        // En tu DatabaseHelper, agrega esta línea en onCreate():
        db.execSQL("CREATE TABLE IF NOT EXISTS MovimientosStock (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "producto_id INTEGER," +
                "tipo_movimiento TEXT," +
                "cantidad INTEGER," +
                "motivo TEXT," +
                "observaciones TEXT," +
                "stock_anterior INTEGER," +
                "stock_final INTEGER," +
                "fecha INTEGER," +
                "usuario TEXT," +
                "FOREIGN KEY (producto_id) REFERENCES Productos(Id_producto))");

        // Tabla Inventario_Movimiento
        db.execSQL("CREATE TABLE Inventario_Movimiento (" +
                "Id_movimiento INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "Id_producto INTEGER, " +
                "tipo TEXT, " +
                "cantidad INTEGER, " +
                "fecha TEXT, " +
                "FOREIGN KEY(Id_producto) REFERENCES Productos(Id_producto)" +
                ");");

        // Insertar datos iniciales
        insertarDatosIniciales(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS Inventario_Movimiento");
        db.execSQL("DROP TABLE IF EXISTS Detalle_Venta");
        db.execSQL("DROP TABLE IF EXISTS Ventas");
        db.execSQL("DROP TABLE IF EXISTS Clientes");
        db.execSQL("DROP TABLE IF EXISTS Productos");
        db.execSQL("DROP TABLE IF EXISTS Categorias");
        db.execSQL("DROP TABLE IF EXISTS Usuario");
        onCreate(db);
    }

    private void insertarDatosIniciales(SQLiteDatabase db) {
        // Usuarios iniciales
        db.execSQL("INSERT INTO Usuario (nombre, usuario, contrasena, rol) VALUES " +
                "('Administrador', 'admin', '1234', 'administrador'), " +
                "('Carlos Cajero', 'cajero1', '1234', 'cajero');");

        // Cliente general
        db.execSQL("INSERT INTO Clientes (nombre, tipo) VALUES ('Cliente General', 'general');");

        // Productos de abarrotes
        try {
            db.execSQL("INSERT INTO Productos (nombre, precio_venta, precio_compra, categoria, codigo_barras, stock, unidad_medida) VALUES " +
                    "('Arroz 1kg', 25.00, 18.00, 'Granos', '7501001234001', 50, 'kg'), " +
                    "('Frijol 1kg', 30.00, 22.00, 'Granos', '7501001234002', 40, 'kg'), " +
                    "('Aceite 1lt', 35.00, 28.00, 'Aceites', '7501001234003', 30, 'lt'), " +
                    "('Azúcar 1kg', 20.00, 15.00, 'Endulzantes', '7501001234004', 60, 'kg'), " +
                    "('Sal 1kg', 12.00, 8.00, 'Condimentos', '7501001234005', 45, 'kg'), " +
                    "('Harina 1kg', 18.00, 12.00, 'Harinas', '7501001234006', 35, 'kg'), " +
                    "('Atún enlatado', 18.00, 12.00, 'Enlatados', '7501001234007', 25, 'pza'), " +
                    "('Sardinas enlatadas', 15.00, 10.00, 'Enlatados', '7501001234008', 30, 'pza'), " +
                    "('Leche 1lt', 22.00, 16.00, 'Lácteos', '7501001234009', 40, 'lt'), " +
                    "('Huevo 30pzas', 75.00, 60.00, 'Lácteos', '7501001234010', 20, 'carton');");

            Log.d("DatabaseHelper", "Datos iniciales insertados correctamente");
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error al insertar datos: " + e.getMessage());
        }
    }
}
