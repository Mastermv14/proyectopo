package com.example.punto_de_venta_jv;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.punto_de_venta_jv.daos.UsuarioDAO;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import java.util.Arrays;
import java.util.List;

public class Agregar_usuario extends AppCompatActivity {

    private static final String TAG = "AgregarUsuarioActivity";

    private TextInputEditText etNombre, etUsuario, etContrasena, etConfirmarContrasena, etEmail, etTelefono;
    private AutoCompleteTextView actvRol;
    private TextInputLayout tilRol;
    private MaterialButton btnGuardar, btnCancelar;
    private UsuarioDAO usuarioDAO;

    // Lista de roles disponibles
    private final List<String> roles = Arrays.asList("admin", "vendedor", "cajero", "inventario");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agregar_usuario);

        Log.d(TAG, "✅ Inicializando AgregarUsuarioActivity");

        // Inicializar DAO
        usuarioDAO = new UsuarioDAO(this);

        inicializarVistas();
        configurarSpinnerRoles();
        configurarEventos();
    }

    private void inicializarVistas() {
        etNombre = findViewById(R.id.etNombre);
        etUsuario = findViewById(R.id.etUsuario);
        etContrasena = findViewById(R.id.etContrasena);
        etConfirmarContrasena = findViewById(R.id.etConfirmarContrasena);
        etEmail = findViewById(R.id.etEmail);
        etTelefono = findViewById(R.id.etTelefono);
        actvRol = findViewById(R.id.actvRol);
        tilRol = findViewById(R.id.tilRol); // Asegúrate de agregar este ID en tu XML
        btnGuardar = findViewById(R.id.btnGuardar);
        btnCancelar = findViewById(R.id.btnCancelar);

        Log.d(TAG, "✅ Vistas inicializadas");
    }

    private void configurarSpinnerRoles() {
        try {
            Log.d(TAG, "🔧 Configurando spinner de roles");

            // Crear adapter para el AutoCompleteTextView
            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    this,
                    android.R.layout.simple_dropdown_item_1line,
                    roles
            );

            actvRol.setAdapter(adapter);
            actvRol.setThreshold(1); // Mostrar sugerencias desde el primer carácter

            // Hacer que el campo sea clickeable para mostrar opciones
            actvRol.setOnClickListener(v -> {
                actvRol.showDropDown();
            });

            // También mostrar opciones al focus
            actvRol.setOnFocusChangeListener((v, hasFocus) -> {
                if (hasFocus) {
                    actvRol.showDropDown();
                }
            });

            Log.d(TAG, "✅ Spinner de roles configurado correctamente");

        } catch (Exception e) {
            Log.e(TAG, "❌ Error configurando spinner: " + e.getMessage(), e);
        }
    }

    private void configurarEventos() {
        btnGuardar.setOnClickListener(v -> {
            Log.d(TAG, "🎯 Botón Guardar clickeado");
            guardarUsuario();
        });

        btnCancelar.setOnClickListener(v -> {
            Log.d(TAG, "🎯 Botón Cancelar clickeado");
            cancelar();
        });

        Log.d(TAG, "✅ Eventos configurados");
    }

    private void guardarUsuario() {
        Log.d(TAG, "🔄 Validando y guardando usuario...");

        // Obtener valores de los campos
        String nombre = etNombre.getText().toString().trim();
        String usuario = etUsuario.getText().toString().trim();
        String contrasena = etContrasena.getText().toString().trim();
        String confirmarContrasena = etConfirmarContrasena.getText().toString().trim();
        String rol = actvRol.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String telefono = etTelefono.getText().toString().trim();

        Log.d(TAG, "📝 Datos capturados:");
        Log.d(TAG, "Nombre: " + nombre);
        Log.d(TAG, "Usuario: " + usuario);
        Log.d(TAG, "Rol: " + rol);
        Log.d(TAG, "Email: " + email);
        Log.d(TAG, "Teléfono: " + telefono);

        // Validaciones
        if (!validarCampos(nombre, usuario, contrasena, confirmarContrasena, rol, email, telefono)) {
            return;
        }

        // Verificar si el usuario ya existe (en hilo secundario)
        new Thread(() -> {
            try {
                boolean usuarioExiste = usuarioDAO.existeUsuario(usuario);

                runOnUiThread(() -> {
                    if (usuarioExiste) {
                        etUsuario.setError("Este nombre de usuario ya está en uso");
                        etUsuario.requestFocus();
                        return;
                    }

                    // Si no existe, proceder a guardar
                    guardarUsuarioEnBD(nombre, usuario, contrasena, rol, email, telefono);
                });

            } catch (Exception e) {
                Log.e(TAG, "❌ Error verificando usuario: " + e.getMessage(), e);
                runOnUiThread(() ->
                        Toast.makeText(Agregar_usuario.this,
                                "Error verificando usuario: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void guardarUsuarioEnBD(String nombre, String usuario, String contrasena,
                                    String rol, String email, String telefono) {
        Log.d(TAG, "💾 Guardando usuario en BD...");

        new Thread(() -> {
            try {
                boolean exito = usuarioDAO.agregarUsuario(
                        nombre, usuario, contrasena, rol, email, telefono
                );

                runOnUiThread(() -> {
                    if (exito) {
                        Log.d(TAG, "✅ Usuario guardado exitosamente");
                        Toast.makeText(Agregar_usuario.this,
                                "Usuario '" + usuario + "' agregado correctamente", Toast.LENGTH_SHORT).show();

                        // Regresar a la gestión de usuarios
                        Intent intent = new Intent();
                        setResult(RESULT_OK, intent);
                        finish();
                    } else {
                        Log.e(TAG, "❌ Error al guardar usuario en BD");
                        Toast.makeText(Agregar_usuario.this,
                                "Error al guardar usuario en la base de datos", Toast.LENGTH_SHORT).show();
                    }
                });

            } catch (Exception e) {
                Log.e(TAG, "❌ Error guardando usuario: " + e.getMessage(), e);
                runOnUiThread(() ->
                        Toast.makeText(Agregar_usuario.this,
                                "Error de base de datos: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private boolean validarCampos(String nombre, String usuario, String contrasena,
                                  String confirmarContrasena, String rol, String email, String telefono) {
        boolean valido = true;

        // Limpiar errores previos
        etNombre.setError(null);
        etUsuario.setError(null);
        etContrasena.setError(null);
        etConfirmarContrasena.setError(null);
        actvRol.setError(null);
        etEmail.setError(null);
        etTelefono.setError(null);

        // Validar nombre
        if (nombre.isEmpty()) {
            etNombre.setError("El nombre es obligatorio");
            etNombre.requestFocus();
            valido = false;
        } else if (nombre.length() < 2) {
            etNombre.setError("El nombre debe tener al menos 2 caracteres");
            etNombre.requestFocus();
            valido = false;
        }

        // Validar usuario
        if (usuario.isEmpty()) {
            etUsuario.setError("El nombre de usuario es obligatorio");
            etUsuario.requestFocus();
            valido = false;
        } else if (usuario.length() < 3) {
            etUsuario.setError("El usuario debe tener al menos 3 caracteres");
            etUsuario.requestFocus();
            valido = false;
        } else if (!usuario.matches("[a-zA-Z0-9_]+")) {
            etUsuario.setError("Solo se permiten letras, números y guiones bajos");
            etUsuario.requestFocus();
            valido = false;
        }

        // Validar contraseña
        if (contrasena.isEmpty()) {
            etContrasena.setError("La contraseña es obligatoria");
            etContrasena.requestFocus();
            valido = false;
        } else if (contrasena.length() < 4) {
            etContrasena.setError("La contraseña debe tener al menos 4 caracteres");
            etContrasena.requestFocus();
            valido = false;
        }

        // Validar confirmación de contraseña
        if (confirmarContrasena.isEmpty()) {
            etConfirmarContrasena.setError("Confirma la contraseña");
            etConfirmarContrasena.requestFocus();
            valido = false;
        } else if (!contrasena.equals(confirmarContrasena)) {
            etConfirmarContrasena.setError("Las contraseñas no coinciden");
            etConfirmarContrasena.requestFocus();
            valido = false;
        }

        // Validar rol
        if (rol.isEmpty()) {
            actvRol.setError("Selecciona un rol");
            actvRol.requestFocus();
            valido = false;
        } else if (!roles.contains(rol.toLowerCase())) {
            actvRol.setError("Rol no válido. Opciones: " + String.join(", ", roles));
            actvRol.requestFocus();
            valido = false;
        }

        // Validar email (opcional pero con formato si se ingresa)
        if (!email.isEmpty() && !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Formato de email inválido");
            etEmail.requestFocus();
            valido = false;
        }

        // Validar teléfono (opcional pero con formato si se ingresa)
        if (!telefono.isEmpty() && !telefono.matches("\\d{10}")) {
            etTelefono.setError("El teléfono debe tener 10 dígitos");
            etTelefono.requestFocus();
            valido = false;
        }

        return valido;
    }

    private void cancelar() {
        Log.d(TAG, "🔙 Cancelando operación");

        // Verificar si hay datos ingresados
        boolean hayDatos = !etNombre.getText().toString().trim().isEmpty() ||
                !etUsuario.getText().toString().trim().isEmpty() ||
                !etContrasena.getText().toString().trim().isEmpty();

        if (hayDatos) {
            new android.app.AlertDialog.Builder(this)
                    .setTitle("Confirmar cancelación")
                    .setMessage("¿Estás seguro de que deseas cancelar? Los datos no guardados se perderán.")
                    .setPositiveButton("Sí, cancelar", (dialog, which) -> {
                        setResult(RESULT_CANCELED);
                        finish();
                    })
                    .setNegativeButton("Seguir editando", null)
                    .show();
        } else {
            setResult(RESULT_CANCELED);
            finish();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (usuarioDAO != null) {
            usuarioDAO.cerrar();
        }
        Log.d(TAG, "🔚 onDestroy");
    }
}