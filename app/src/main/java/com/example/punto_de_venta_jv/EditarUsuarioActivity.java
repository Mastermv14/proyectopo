package com.example.punto_de_venta_jv;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.punto_de_venta_jv.daos.UsuarioDAO;
import com.example.punto_de_venta_jv.models.Usuario;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import java.util.Arrays;
import java.util.List;

public class EditarUsuarioActivity extends AppCompatActivity {

    private static final String TAG = "EditarUsuarioActivity";

    private TextView tvUserId;
    private TextInputEditText etNombre, etUsuario, etEmail, etTelefono;
    private AutoCompleteTextView actvRol;
    private TextInputLayout tilRol;
    private MaterialButton btnGuardar, btnCancelar, btnCambiarContrasena;
    private UsuarioDAO usuarioDAO;
    private Usuario usuarioActual;

    // Lista de roles disponibles
    private final List<String> roles = Arrays.asList("admin", "vendedor", "cajero", "inventario");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editar_usuario);

        Log.d(TAG, "✅ Inicializando EditarUsuarioActivity");

        // Inicializar DAO
        usuarioDAO = new UsuarioDAO(this);

        // Obtener datos del usuario a editar
        obtenerDatosUsuario();

        inicializarVistas();
        configurarSpinnerRoles();
        cargarDatosUsuario();
        configurarEventos();
    }

    private void obtenerDatosUsuario() {
        try {
            Intent intent = getIntent();
            if (intent != null && intent.hasExtra("USUARIO_ID")) {
                int usuarioId = intent.getIntExtra("USUARIO_ID", -1);
                Log.d(TAG, "🔍 Obteniendo datos del usuario ID: " + usuarioId);

                if (usuarioId != -1) {
                    usuarioActual = usuarioDAO.obtenerUsuarioPorId(usuarioId);
                    if (usuarioActual != null) {
                        Log.d(TAG, "✅ Usuario encontrado: " + usuarioActual.getNombre());
                    } else {
                        Log.e(TAG, "❌ Usuario no encontrado");
                        Toast.makeText(this, "Error: Usuario no encontrado", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                }
            } else {
                Log.e(TAG, "❌ No se recibió USUARIO_ID");
                Toast.makeText(this, "Error: No se especificó usuario", Toast.LENGTH_SHORT).show();
                finish();
            }
        } catch (Exception e) {
            Log.e(TAG, "❌ Error obteniendo datos usuario: " + e.getMessage(), e);
            Toast.makeText(this, "Error cargando datos", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void inicializarVistas() {
        tvUserId = findViewById(R.id.tvUserId);
        etNombre = findViewById(R.id.etNombre);
        etUsuario = findViewById(R.id.etUsuario);
        etEmail = findViewById(R.id.etEmail);
        etTelefono = findViewById(R.id.etTelefono);
        actvRol = findViewById(R.id.actvRol);
        tilRol = findViewById(R.id.tilRol);
        btnGuardar = findViewById(R.id.btnGuardar);
        btnCancelar = findViewById(R.id.btnCancelar);
        btnCambiarContrasena = findViewById(R.id.btnCambiarContrasena);

        Log.d(TAG, "✅ Vistas inicializadas");
    }

    private void configurarSpinnerRoles() {
        try {
            Log.d(TAG, "🔧 Configurando spinner de roles");

            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    this,
                    android.R.layout.simple_dropdown_item_1line,
                    roles
            );

            actvRol.setAdapter(adapter);
            actvRol.setThreshold(1);

            actvRol.setOnClickListener(v -> actvRol.showDropDown());
            actvRol.setOnFocusChangeListener((v, hasFocus) -> {
                if (hasFocus) actvRol.showDropDown();
            });

            Log.d(TAG, "✅ Spinner de roles configurado");

        } catch (Exception e) {
            Log.e(TAG, "❌ Error configurando spinner: " + e.getMessage(), e);
        }
    }

    private void cargarDatosUsuario() {
        if (usuarioActual != null) {
            Log.d(TAG, "📝 Cargando datos en formulario:");
            Log.d(TAG, "Nombre: " + usuarioActual.getNombre());
            Log.d(TAG, "Usuario: " + usuarioActual.getUsuario());
            Log.d(TAG, "Rol: " + usuarioActual.getRol());
            Log.d(TAG, "Email: " + usuarioActual.getEmail());
            Log.d(TAG, "Teléfono: " + usuarioActual.getTelefono());

            etNombre.setText(usuarioActual.getNombre());
            etUsuario.setText(usuarioActual.getUsuario());
            actvRol.setText(usuarioActual.getRol(), false);
            etEmail.setText(usuarioActual.getEmail() != null ? usuarioActual.getEmail() : "");
            etTelefono.setText(usuarioActual.getTelefono() != null ? usuarioActual.getTelefono() : "");

            Log.d(TAG, "✅ Datos cargados en formulario");
        }
    }

    private void configurarEventos() {
        btnGuardar.setOnClickListener(v -> {
            Log.d(TAG, "🎯 Botón Guardar clickeado");
            guardarCambios();
        });

        btnCancelar.setOnClickListener(v -> {
            Log.d(TAG, "🎯 Botón Cancelar clickeado");
            cancelar();
        });

        btnCambiarContrasena.setOnClickListener(v -> {
            Log.d(TAG, "🎯 Botón Cambiar Contraseña clickeado");
            mostrarDialogoCambiarContrasena();
        });

        Log.d(TAG, "✅ Eventos configurados");
    }

    private void guardarCambios() {
        Log.d(TAG, "🔄 Guardando cambios...");

        // Obtener valores de los campos
        String nombre = etNombre.getText().toString().trim();
        String usuario = etUsuario.getText().toString().trim();
        String rol = actvRol.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String telefono = etTelefono.getText().toString().trim();

        Log.d(TAG, "📝 Nuevos datos:");
        Log.d(TAG, "Nombre: " + nombre);
        Log.d(TAG, "Usuario: " + usuario);
        Log.d(TAG, "Rol: " + rol);
        Log.d(TAG, "Email: " + email);
        Log.d(TAG, "Teléfono: " + telefono);

        // Validaciones
        if (!validarCampos(nombre, usuario, rol, email, telefono)) {
            return;
        }

        // Verificar si el nombre de usuario ya existe (solo si cambió)
        if (!usuario.equals(usuarioActual.getUsuario())) {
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
                        guardarCambiosEnBD(nombre, usuario, rol, email, telefono);
                    });

                } catch (Exception e) {
                    Log.e(TAG, "❌ Error verificando usuario: " + e.getMessage(), e);
                    runOnUiThread(() ->
                            Toast.makeText(this, "Error verificando usuario", Toast.LENGTH_SHORT).show());
                }
            }).start();
        } else {
            // El usuario no cambió, guardar directamente
            guardarCambiosEnBD(nombre, usuario, rol, email, telefono);
        }
    }

    private void guardarCambiosEnBD(String nombre, String usuario, String rol, String email, String telefono) {
        Log.d(TAG, "💾 Guardando cambios en BD...");

        new Thread(() -> {
            try {
                boolean exito = usuarioDAO.actualizarUsuario(
                        usuarioActual.getIdUsuario(), nombre, usuario, rol, email, telefono
                );

                runOnUiThread(() -> {
                    if (exito) {
                        Log.d(TAG, "✅ Cambios guardados exitosamente");
                        Toast.makeText(EditarUsuarioActivity.this,
                                "Usuario '" + usuario + "' actualizado correctamente", Toast.LENGTH_SHORT).show();

                        // Regresar a la gestión de usuarios
                        Intent intent = new Intent();
                        setResult(RESULT_OK, intent);
                        finish();
                    } else {
                        Log.e(TAG, "❌ Error al guardar cambios en BD");
                        Toast.makeText(EditarUsuarioActivity.this,
                                "Error al guardar cambios en la base de datos", Toast.LENGTH_SHORT).show();
                    }
                });

            } catch (Exception e) {
                Log.e(TAG, "❌ Error guardando cambios: " + e.getMessage(), e);
                runOnUiThread(() ->
                        Toast.makeText(EditarUsuarioActivity.this,
                                "Error de base de datos: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private boolean validarCampos(String nombre, String usuario, String rol, String email, String telefono) {
        boolean valido = true;

        // Limpiar errores previos
        etNombre.setError(null);
        etUsuario.setError(null);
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

    private void mostrarDialogoCambiarContrasena() {
        Log.d(TAG, "🔐 Mostrando diálogo para cambiar contraseña");

        // Crear un diálogo personalizado para cambiar contraseña
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Cambiar Contraseña");

        // Vista personalizada para el diálogo
        View view = getLayoutInflater().inflate(R.layout.dialogo_cambiar_contrasena, null);
        builder.setView(view);

        final TextInputEditText etNuevaContrasena = view.findViewById(R.id.etNuevaContrasena);
        final TextInputEditText etConfirmarContrasena = view.findViewById(R.id.etConfirmarContrasena);

        builder.setPositiveButton("Cambiar", (dialog, which) -> {
            String nuevaContrasena = etNuevaContrasena.getText().toString().trim();
            String confirmarContrasena = etConfirmarContrasena.getText().toString().trim();

            if (validarContrasenas(nuevaContrasena, confirmarContrasena)) {
                cambiarContrasena(nuevaContrasena);
            }
        });

        builder.setNegativeButton("Cancelar", null);

        builder.show();
    }

    private boolean validarContrasenas(String nuevaContrasena, String confirmarContrasena) {
        if (nuevaContrasena.isEmpty()) {
            Toast.makeText(this, "La nueva contraseña es obligatoria", Toast.LENGTH_SHORT).show();
            return false;
        } else if (nuevaContrasena.length() < 4) {
            Toast.makeText(this, "La contraseña debe tener al menos 4 caracteres", Toast.LENGTH_SHORT).show();
            return false;
        } else if (!nuevaContrasena.equals(confirmarContrasena)) {
            Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void cambiarContrasena(String nuevaContrasena) {
        Log.d(TAG, "🔄 Cambiando contraseña...");

        new Thread(() -> {
            try {
                boolean exito = usuarioDAO.cambiarContrasena(usuarioActual.getIdUsuario(), nuevaContrasena);

                runOnUiThread(() -> {
                    if (exito) {
                        Log.d(TAG, "✅ Contraseña cambiada exitosamente");
                        Toast.makeText(EditarUsuarioActivity.this,
                                "Contraseña cambiada correctamente", Toast.LENGTH_SHORT).show();
                    } else {
                        Log.e(TAG, "❌ Error al cambiar contraseña");
                        Toast.makeText(EditarUsuarioActivity.this,
                                "Error al cambiar contraseña", Toast.LENGTH_SHORT).show();
                    }
                });

            } catch (Exception e) {
                Log.e(TAG, "❌ Error cambiando contraseña: " + e.getMessage(), e);
                runOnUiThread(() ->
                        Toast.makeText(EditarUsuarioActivity.this,
                                "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void cancelar() {
        Log.d(TAG, "🔙 Cancelando edición");

        // Verificar si hay cambios
        boolean hayCambios = !etNombre.getText().toString().trim().equals(usuarioActual.getNombre()) ||
                !etUsuario.getText().toString().trim().equals(usuarioActual.getUsuario()) ||
                !actvRol.getText().toString().trim().equals(usuarioActual.getRol()) ||
                !etEmail.getText().toString().trim().equals(usuarioActual.getEmail() != null ? usuarioActual.getEmail() : "") ||
                !etTelefono.getText().toString().trim().equals(usuarioActual.getTelefono() != null ? usuarioActual.getTelefono() : "");

        if (hayCambios) {
            new android.app.AlertDialog.Builder(this)
                    .setTitle("Confirmar cancelación")
                    .setMessage("¿Estás seguro de que deseas cancelar? Los cambios no guardados se perderán.")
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