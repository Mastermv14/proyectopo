package com.example.punto_de_venta_jv.daos;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;
import com.example.punto_de_venta_jv.DatabaseHelper;
import com.example.punto_de_venta_jv.models.Usuario;

public class UsuarioDAO {
    SQLiteDatabase db;
    private DatabaseHelper helper;

    public UsuarioDAO(Context context) {
        helper = new DatabaseHelper(context);
        db = helper.getWritableDatabase();
    }

    // ✅ MÉTODO PARA VERIFICAR ESTRUCTURA DE LA TABLA
    public void verificarEstructuraTabla() {
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("PRAGMA table_info(Usuario)", null);

            Log.d("UsuarioDAO", "🔍 ===== ESTRUCTURA DE LA TABLA USUARIO =====");

            if (cursor != null && cursor.moveToFirst()) {
                int totalColumnas = 0;
                do {
                    String columnName = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                    String columnType = cursor.getString(cursor.getColumnIndexOrThrow("type"));
                    int notNull = cursor.getInt(cursor.getColumnIndexOrThrow("notnull"));
                    String defaultValue = cursor.getString(cursor.getColumnIndexOrThrow("dflt_value"));
                    int pk = cursor.getInt(cursor.getColumnIndexOrThrow("pk"));

                    Log.d("UsuarioDAO", "   📋 " + columnName +
                            " | Tipo: " + columnType +
                            " | No Nulo: " + notNull +
                            " | Default: " + (defaultValue != null ? defaultValue : "NULL") +
                            " | PK: " + pk);
                    totalColumnas++;

                } while (cursor.moveToNext());

                Log.d("UsuarioDAO", "   ✅ Total de columnas: " + totalColumnas);
            } else {
                Log.d("UsuarioDAO", "   ❌ No se pudo obtener la estructura de la tabla");
            }

        } catch (Exception e) {
            Log.e("UsuarioDAO", "❌ Error verificando estructura: " + e.getMessage());
        } finally {
            if (cursor != null) cursor.close();
        }
    }

    // ✅ MÉTODO PARA LISTAR TODOS LOS USUARIOS (CON DEBUG)
    public void listarTodosUsuarios() {
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT * FROM Usuario ORDER BY Id_usuario", null);

            Log.d("UsuarioDAO", "👥 ===== LISTA COMPLETA DE USUARIOS =====");

            if (cursor != null && cursor.moveToFirst()) {
                int totalUsuarios = 0;
                do {
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow("Id_usuario"));
                    String nombre = cursor.getString(cursor.getColumnIndexOrThrow("nombre"));
                    String usuario = cursor.getString(cursor.getColumnIndexOrThrow("usuario"));
                    String email = cursor.getString(cursor.getColumnIndexOrThrow("email"));
                    String contrasena = "";
                    String rol = cursor.getString(cursor.getColumnIndexOrThrow("rol"));
                    String telefono = cursor.getString(cursor.getColumnIndexOrThrow("telefono"));

                    // Obtener contraseña si existe la columna
                    try {
                        contrasena = cursor.getString(cursor.getColumnIndex("contrasena"));
                    } catch (Exception e) {
                        contrasena = "Columna no encontrada";
                    }

                    Log.d("UsuarioDAO", "   👤 ID: " + id);
                    Log.d("UsuarioDAO", "      📛 Nombre: " + nombre);
                    Log.d("UsuarioDAO", "      🔑 Usuario: " + usuario);
                    Log.d("UsuarioDAO", "      📧 Email: " + email);
                    Log.d("UsuarioDAO", "      🔒 Contraseña: " + contrasena);
                    Log.d("UsuarioDAO", "      🎯 Rol: " + rol);
                    Log.d("UsuarioDAO", "      📞 Teléfono: " + telefono);
                    Log.d("UsuarioDAO", "      " + "─".repeat(50));

                    totalUsuarios++;

                } while (cursor.moveToNext());

                Log.d("UsuarioDAO", "   ✅ Total de usuarios en BD: " + totalUsuarios);

            } else {
                Log.d("UsuarioDAO", "   📭 No hay usuarios registrados en la base de datos");
            }

        } catch (Exception e) {
            Log.e("UsuarioDAO", "❌ Error listando usuarios: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (cursor != null) cursor.close();
        }
    }

    // ✅ MÉTODO PARA VERIFICAR SI LA TABLA EXISTE
    public void verificarExistenciaTabla() {
        Cursor cursor = null;
        try {
            cursor = db.rawQuery(
                    "SELECT name FROM sqlite_master WHERE type='table' AND name='Usuario'",
                    null
            );

            if (cursor != null && cursor.moveToFirst()) {
                Log.d("UsuarioDAO", "✅ La tabla 'Usuario' existe en la base de datos");
            } else {
                Log.d("UsuarioDAO", "❌ La tabla 'Usuario' NO existe en la base de datos");
            }

        } catch (Exception e) {
            Log.e("UsuarioDAO", "❌ Error verificando existencia de tabla: " + e.getMessage());
        } finally {
            if (cursor != null) cursor.close();
        }
    }

    // ✅ MÉTODO PARA CREAR USUARIOS DE PRUEBA SI NO EXISTEN
    public void crearUsuariosDePrueba() {
        try {
            // Verificar si ya existen usuarios
            Cursor cursor = db.rawQuery("SELECT COUNT(*) as total FROM Usuario", null);
            int totalUsuarios = 0;
            if (cursor != null && cursor.moveToFirst()) {
                totalUsuarios = cursor.getInt(cursor.getColumnIndexOrThrow("total"));
            }
            if (cursor != null) cursor.close();

            if (totalUsuarios == 0) {
                Log.d("UsuarioDAO", "📝 Creando usuarios de prueba...");

                // Insertar usuarios de prueba
                String[][] usuarios = {
                        {"Administrador Principal", "admin", "admin123", "administrador", "admin@sistema.com", "555-0001"},
                        {"Juan Pérez - Cajero", "juan", "juan123", "cajero", "juan@empresa.com", "555-0002"},
                        {"Maria García - Inventario", "maria", "maria123", "inventario", "maria@empresa.com", "555-0003"},
                        {"Carlos López - Cajero", "carlos", "carlos123", "cajero", "carlos@empresa.com", "555-0004"}
                };

                for (String[] usuario : usuarios) {
                    ContentValues values = new ContentValues();
                    values.put("nombre", usuario[0]);
                    values.put("usuario", usuario[1]);
                    values.put("contrasena", usuario[2]);
                    values.put("rol", usuario[3]);
                    values.put("email", usuario[4]);
                    values.put("telefono", usuario[5]);

                    long id = db.insert("Usuario", null, values);
                    if (id != -1) {
                        Log.d("UsuarioDAO", "✅ Usuario creado: " + usuario[0] + " (" + usuario[1] + ")");
                    } else {
                        Log.e("UsuarioDAO", "❌ Error creando usuario: " + usuario[0]);
                    }
                }
            } else {
                Log.d("UsuarioDAO", "✅ Ya existen " + totalUsuarios + " usuarios en la BD");
            }

        } catch (Exception e) {
            Log.e("UsuarioDAO", "❌ Error creando usuarios de prueba: " + e.getMessage());
        }
    }

    // ✅ MÉTODO LOGIN MEJORADO CON MÁS DEBUG
    public Usuario login(String usuario, String contrasena) {
        Cursor cursor = null;
        try {
            Log.d("UsuarioDAO", "🔐 Intentando login - Usuario: " + usuario + " - Contraseña: " + contrasena);

            cursor = db.rawQuery(
                    "SELECT * FROM Usuario WHERE usuario=? AND contrasena=?",
                    new String[]{usuario, contrasena}
            );

            if (cursor.moveToFirst()) {
                Usuario user = new Usuario();
                user.setIdUsuario(cursor.getInt(cursor.getColumnIndexOrThrow("Id_usuario")));
                user.setNombre(cursor.getString(cursor.getColumnIndexOrThrow("nombre")));
                user.setUsuario(cursor.getString(cursor.getColumnIndexOrThrow("usuario")));
                user.setRol(cursor.getString(cursor.getColumnIndexOrThrow("rol")));
                user.setEmail(cursor.getString(cursor.getColumnIndexOrThrow("email")));
                user.setTelefono(cursor.getString(cursor.getColumnIndexOrThrow("telefono")));

                Log.d("UsuarioDAO", "✅ Login exitoso - Usuario: " + user.getNombre() + " - Rol: " + user.getRol());
                return user;
            } else {
                Log.d("UsuarioDAO", "❌ Login fallido - Usuario: " + usuario);
                Log.d("UsuarioDAO", "   📊 Resultados encontrados: " + cursor.getCount());
                return null;
            }
        } catch (Exception e) {
            Log.e("UsuarioDAO", "❌ Error en login: " + e.getMessage());
            return null;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }

    // ✅ MÉTODO PARA DIAGNÓSTICO COMPLETO
    public void diagnosticoCompleto() {
        Log.d("UsuarioDAO", "🩺 ===== INICIANDO DIAGNÓSTICO COMPLETO =====");

        // Verificar si la tabla existe
        verificarExistenciaTabla();

        // Verificar estructura de la tabla
        verificarEstructuraTabla();

        // Listar todos los usuarios
        listarTodosUsuarios();

        // Crear usuarios de prueba si no existen
        crearUsuariosDePrueba();

        Log.d("UsuarioDAO", "✅ ===== DIAGNÓSTICO COMPLETADO =====");
    }

    // === MÉTODOS ORIGINALES (MANTENIDOS) ===

    // Obtener todos los usuarios (retorna lista)
    public List<Usuario> obtenerTodosUsuarios() {
        List<Usuario> usuarios = new ArrayList<>();
        Cursor cursor = db.rawQuery("SELECT * FROM Usuario ORDER BY nombre", null);

        while (cursor.moveToNext()) {
            Usuario usuario = new Usuario();
            usuario.setIdUsuario(cursor.getInt(cursor.getColumnIndexOrThrow("Id_usuario")));
            usuario.setNombre(cursor.getString(cursor.getColumnIndexOrThrow("nombre")));
            usuario.setUsuario(cursor.getString(cursor.getColumnIndexOrThrow("usuario")));
            usuario.setRol(cursor.getString(cursor.getColumnIndexOrThrow("rol")));
            usuario.setEmail(cursor.getString(cursor.getColumnIndexOrThrow("email")));
            usuario.setTelefono(cursor.getString(cursor.getColumnIndexOrThrow("telefono")));
            usuarios.add(usuario);
        }
        cursor.close();
        return usuarios;
    }

    // Obtener usuario por ID
    public Usuario obtenerUsuarioPorId(int id) {
        Cursor cursor = db.rawQuery(
                "SELECT * FROM Usuario WHERE Id_usuario=?",
                new String[]{String.valueOf(id)}
        );

        if (cursor.moveToFirst()) {
            Usuario usuario = new Usuario();
            usuario.setIdUsuario(cursor.getInt(cursor.getColumnIndexOrThrow("Id_usuario")));
            usuario.setNombre(cursor.getString(cursor.getColumnIndexOrThrow("nombre")));
            usuario.setUsuario(cursor.getString(cursor.getColumnIndexOrThrow("usuario")));
            usuario.setRol(cursor.getString(cursor.getColumnIndexOrThrow("rol")));
            usuario.setEmail(cursor.getString(cursor.getColumnIndexOrThrow("email")));
            usuario.setTelefono(cursor.getString(cursor.getColumnIndexOrThrow("telefono")));
            cursor.close();
            return usuario;
        }
        cursor.close();
        return null;
    }

    // Agregar nuevo usuario
    public boolean agregarUsuario(String nombre, String usuario, String contrasena, String rol, String email, String telefono) {
        SQLiteDatabase db = null;
        try {
            db = helper.getWritableDatabase();

            ContentValues valores = new ContentValues();
            valores.put("nombre", nombre);
            valores.put("usuario", usuario);
            valores.put("contrasena", contrasena);
            valores.put("rol", rol);
            valores.put("email", email != null ? email : "");
            valores.put("telefono", telefono != null ? telefono : "");

            long resultado = db.insert("Usuario", null, valores);
            Log.d("UsuarioDAO", "✅ Insert result: " + resultado);
            return resultado != -1;

        } catch (Exception e) {
            Log.e("UsuarioDAO", "❌ Error agregando usuario: " + e.getMessage(), e);
            return false;
        } finally {
            if (db != null && db.isOpen()) {
                // No cerrar aquí, se cierra en el método cerrar()
            }
        }
    }

    // Actualizar usuario
    public boolean actualizarUsuario(int id, String nombre, String usuario, String rol, String email, String telefono) {
        try {
            ContentValues valores = new ContentValues();
            valores.put("nombre", nombre);
            valores.put("usuario", usuario);
            valores.put("rol", rol);
            valores.put("email", email);
            valores.put("telefono", telefono);

            int resultado = db.update("Usuario", valores,
                    "Id_usuario=?", new String[]{String.valueOf(id)});
            return resultado > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Cambiar contraseña
    public boolean cambiarContrasena(int id, String nuevaContrasena) {
        try {
            ContentValues valores = new ContentValues();
            valores.put("contrasena", nuevaContrasena);

            int resultado = db.update("Usuario", valores,
                    "Id_usuario=?", new String[]{String.valueOf(id)});
            return resultado > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Eliminar usuario
    public boolean eliminarUsuario(int id) {
        try {
            int resultado = db.delete("Usuario",
                    "Id_usuario=?", new String[]{String.valueOf(id)});
            return resultado > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Verificar si usuario existe
    public boolean existeUsuario(String usuario) {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery(
                    "SELECT * FROM Usuario WHERE usuario=?",
                    new String[]{usuario}
            );
            boolean existe = cursor.getCount() > 0;
            Log.d("UsuarioDAO", "🔍 Usuario '" + usuario + "' existe: " + existe);
            return existe;
        } catch (Exception e) {
            Log.e("UsuarioDAO", "❌ Error verificando usuario: " + e.getMessage(), e);
            return false;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }

    public void cerrar() {
        if (db != null && db.isOpen()) {
            db.close();
        }
    }
}