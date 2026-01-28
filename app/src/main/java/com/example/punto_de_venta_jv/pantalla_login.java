package com.example.punto_de_venta_jv;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.punto_de_venta_jv.daos.UsuarioDAO;
import com.example.punto_de_venta_jv.models.Usuario;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class pantalla_login extends AppCompatActivity {

    private static final String TAG = "LoginActivity";

    private TextInputEditText etUsuario, etPassword;
    private MaterialButton btnLogin;
    private TextView tvOlvidePassword;
    private UsuarioDAO usuarioDAO;

    // SharedPreferences keys
    private static final String PREFS_NAME = "LoginPrefs";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_pantalla_login);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Log.d(TAG, "🔐 Iniciando pantalla de login");

        // Verificar si ya está logueado
        if (estaLogueado()) {
            Log.d(TAG, "✅ Usuario ya logueado, redirigiendo...");
            redirigirSegunRol();
            return;
        }

        inicializarVistas();
        configurarEventos();

        usuarioDAO = new UsuarioDAO(this);

        // DEBUG: Diagnóstico completo
        debugInformacionUsuarios();
    }

    private void inicializarVistas() {
        etUsuario = findViewById(R.id.etUsuario);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvOlvidePassword = findViewById(R.id.tvOlvidePassword);

        // Cargar usuario guardado si existe
        cargarUsuarioGuardado();
    }

    private void configurarEventos() {
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                realizarLogin();
            }
        });

        tvOlvidePassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                olvidePassword();
            }
        });

        // Enter key listener para el password
        etPassword.setOnEditorActionListener((v, actionId, event) -> {
            realizarLogin();
            return true;
        });
    }

    private void realizarLogin() {
        String usuario = etUsuario.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        Log.d(TAG, "🎯 Intentando login - Usuario: " + usuario);

        if (validarCampos(usuario, password)) {
            // Mostrar progreso
            btnLogin.setEnabled(false);
            btnLogin.setText("Verificando...");

            // Ejecutar en hilo separado
            new Thread(() -> {
                try {
                    Usuario usuarioObj = usuarioDAO.login(usuario, password);

                    runOnUiThread(() -> {
                        if (usuarioObj != null) {
                            Log.d(TAG, "✅ Login exitoso - Usuario: " + usuarioObj.getNombre() + " - Rol: " + usuarioObj.getRol());
                            guardarSesion(usuarioObj, usuario);
                            redirigirSegunRol(usuarioObj);
                            mostrarMensaje("Bienvenido " + usuarioObj.getNombre());
                        } else {
                            Log.d(TAG, "❌ Login fallido - Usuario: " + usuario);
                            mostrarMensaje("Usuario o contraseña incorrectos");
                            btnLogin.setEnabled(true);
                            btnLogin.setText("Iniciar Sesión");
                        }
                    });

                } catch (Exception e) {
                    Log.e(TAG, "❌ Error en login: " + e.getMessage());
                    runOnUiThread(() -> {
                        mostrarMensaje("Error en el sistema");
                        btnLogin.setEnabled(true);
                        btnLogin.setText("Iniciar Sesión");
                    });
                }
            }).start();
        }
    }

    private boolean validarCampos(String usuario, String password) {
        if (usuario.isEmpty()) {
            etUsuario.setError("Ingrese su usuario");
            etUsuario.requestFocus();
            return false;
        }

        if (password.isEmpty()) {
            etPassword.setError("Ingrese su contraseña");
            etPassword.requestFocus();
            return false;
        }

        if (password.length() < 4) {
            etPassword.setError("La contraseña debe tener al menos 4 caracteres");
            etPassword.requestFocus();
            return false;
        }

        return true;
    }

    private void olvidePassword() {
        String usuario = etUsuario.getText().toString().trim();

        if (usuario.isEmpty()) {
            mostrarMensaje("Ingrese su usuario para recuperar contraseña");
            return;
        }

        mostrarMensaje("Función de recuperación en desarrollo");
    }

    private void guardarSesion(Usuario usuario, String username) {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putString(KEY_USERNAME, username);
        editor.putInt("userId", usuario.getIdUsuario());
        editor.putString("userName", usuario.getNombre());
        editor.putString("userRole", usuario.getRol());
        editor.putString("userEmail", usuario.getEmail());

        editor.apply();

        Log.d(TAG, "💾 Sesión guardada - Usuario: " + usuario.getNombre() + " - Rol: " + usuario.getRol());
    }

    private boolean estaLogueado() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    private void cargarUsuarioGuardado() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String savedUsername = prefs.getString(KEY_USERNAME, "");

        if (!savedUsername.isEmpty()) {
            etUsuario.setText(savedUsername);
            etPassword.requestFocus();
        }
    }

    private void redirigirSegunRol() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String rol = prefs.getString("userRole", "");
        redirigirSegunRol(rol);
    }

    private void redirigirSegunRol(Usuario usuario) {
        redirigirSegunRol(usuario.getRol());
    }

    private void redirigirSegunRol(String rol) {
        Intent intent;

        Log.d(TAG, "🔄 Redirigiendo según rol: " + rol);

        switch (rol.toLowerCase()) {
            case "administrador":
                intent = new Intent(this, admin.class);
                break;
            case "cajero":
                intent = new Intent(this, CajeroActivity.class);
                break;
            case "inventario":
                intent = new Intent(this, InventarioActivity.class);
                break;
            default:
                Log.w(TAG, "⚠️ Rol no reconocido: " + rol + ", redirigiendo a Cajero");
                intent = new Intent(this, CajeroActivity.class);
                break;
        }

        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();

        Log.d(TAG, "✅ Redirección completada - Rol: " + rol);
    }

    private void mostrarMensaje(String mensaje) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show();
    }

    // ✅ MÉTODO DEBUG PARA VER INFORMACIÓN DE USUARIOS
    // ✅ MÉTODO DEBUG MEJORADO PARA VER INFORMACIÓN DE USUARIOS
    // ✅ MÉTODO DEBUG SIMPLIFICADO
    private void debugInformacionUsuarios() {
        new Thread(() -> {
            try {
                // Esperar un poco para que la BD esté lista
                Thread.sleep(1000);

                // Ejecutar diagnóstico completo
                usuarioDAO.diagnosticoCompleto();

            } catch (Exception e) {
                Log.e(TAG, "❌ Error en diagnóstico: " + e.getMessage());
            }
        }).start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (usuarioDAO != null) {
            usuarioDAO.cerrar();
        }
    }
}