package com.example.punto_de_venta_jv;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.punto_de_venta_jv.UsuarioAdapter;
import com.example.punto_de_venta_jv.daos.UsuarioDAO;
import com.example.punto_de_venta_jv.models.Usuario;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;

public class gestion_usuario extends AppCompatActivity implements UsuarioAdapter.OnUsuarioClickListener {

    private static final String TAG = "GestionUsuarioActivity";

    private RecyclerView recyclerViewUsuarios;
    private LinearLayout layoutEmpty;
    private FloatingActionButton fabAgregarUsuario;
    private MaterialButton btnAgregarDesdeEmpty;
    private UsuarioAdapter adapter;
    private UsuarioDAO usuarioDAO;
    private List<Usuario> listaUsuarios = new ArrayList<>();
    private Toolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gestion_usuario);

        Log.d(TAG, "✅ onCreate - Inicializando Gestión de Usuarios");

        // Configurar Toolbar
        configurarToolbar();

        // Inicializar DAO
        usuarioDAO = new UsuarioDAO(this);

        inicializarVistas();
        configurarEventos();
        cargarUsuarios();
    }

    private void configurarToolbar() {
        toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setTitle("Gestión de Usuarios");
                Log.d(TAG, "✅ Toolbar configurada como ActionBar");
            }
        } else {
            Log.e(TAG, "❌ Toolbar no encontrada");
        }
    }

    // Manejar el botón de retroceso del Toolbar
    @Override
    public boolean onSupportNavigateUp() {
        Log.d(TAG, "🔙 Botón retroceso presionado");
        onBackPressed();
        return true;
    }

    private void inicializarVistas() {
        Log.d(TAG, "🔧 Inicializando vistas...");

        recyclerViewUsuarios = findViewById(R.id.recyclerViewUsuarios);
        layoutEmpty = findViewById(R.id.layoutEmpty);
        fabAgregarUsuario = findViewById(R.id.fabAgregarUsuario);
        btnAgregarDesdeEmpty = findViewById(R.id.btnAgregarDesdeEmpty);

        // Verificar vistas
        Log.d(TAG, "recyclerViewUsuarios: " + (recyclerViewUsuarios != null ? "✓" : "✗"));
        Log.d(TAG, "layoutEmpty: " + (layoutEmpty != null ? "✓" : "✗"));
        Log.d(TAG, "fabAgregarUsuario: " + (fabAgregarUsuario != null ? "✓" : "✗"));
        Log.d(TAG, "btnAgregarDesdeEmpty: " + (btnAgregarDesdeEmpty != null ? "✓" : "✗"));

        // Configurar RecyclerView
        if (recyclerViewUsuarios != null) {
            recyclerViewUsuarios.setLayoutManager(new LinearLayoutManager(this));
            Log.d(TAG, "✅ RecyclerView configurado");
        }

        Log.d(TAG, "✅ Vistas inicializadas");
    }

    private void configurarEventos() {
        Log.d(TAG, "🔧 Configurando eventos...");

        // FAB para agregar usuario
        if (fabAgregarUsuario != null) {
            fabAgregarUsuario.setOnClickListener(v -> {
                Log.d(TAG, "🎯 FAB Agregar Usuario clickeado");
                abrirAgregarUsuario();
            });
        }

        // Botón en estado vacío
        if (btnAgregarDesdeEmpty != null) {
            btnAgregarDesdeEmpty.setOnClickListener(v -> {
                Log.d(TAG, "🎯 Botón Agregar desde empty clickeado");
                abrirAgregarUsuario();
            });
        }

        Log.d(TAG, "✅ Eventos configurados");
    }

    private void abrirAgregarUsuario() {
        Log.d(TAG, "➕ Abriendo actividad para agregar usuario");

        try {
            Intent intent = new Intent(gestion_usuario.this, Agregar_usuario.class);
            startActivityForResult(intent, 1);
        } catch (Exception e) {
            Log.e(TAG, "❌ Error abriendo AgregarUsuarioActivity: " + e.getMessage());
            Toast.makeText(this, "Error al abrir formulario", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 1 && resultCode == RESULT_OK) { // Agregar usuario
            Log.d(TAG, "✅ Usuario agregado - Recargando lista");
            Toast.makeText(this, "Usuario agregado correctamente", Toast.LENGTH_SHORT).show();
            cargarUsuarios();
        } else if (requestCode == 2 && resultCode == RESULT_OK) { // Editar usuario
            Log.d(TAG, "✅ Usuario editado - Recargando lista");
            Toast.makeText(this, "Usuario actualizado correctamente", Toast.LENGTH_SHORT).show();
            cargarUsuarios();
        }
    }

    private void cargarUsuarios() {
        Log.d(TAG, "🔄 Cargando usuarios desde BD...");

        // Mostrar loading temporal
        if (layoutEmpty != null) layoutEmpty.setVisibility(View.GONE);
        if (recyclerViewUsuarios != null) recyclerViewUsuarios.setVisibility(View.VISIBLE);

        new Thread(() -> {
            try {
                List<Usuario> usuarios = usuarioDAO.obtenerTodosUsuarios();
                Log.d(TAG, "📊 BD retornó: " + (usuarios != null ? usuarios.size() : "null") + " usuarios");

                runOnUiThread(() -> {
                    if (usuarios == null || usuarios.isEmpty()) {
                        Log.d(TAG, "📭 No hay usuarios, mostrando estado vacío");
                        mostrarEstadoVacio();
                    } else {
                        Log.d(TAG, "📋 Mostrando " + usuarios.size() + " usuarios");
                        mostrarListaUsuarios(usuarios);
                    }
                });

            } catch (Exception e) {
                Log.e(TAG, "❌ Error cargando usuarios: " + e.getMessage(), e);
                runOnUiThread(() -> {
                    Toast.makeText(gestion_usuario.this, "Error cargando usuarios: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    mostrarEstadoVacio();
                });
            }
        }).start();
    }

    private void mostrarEstadoVacio() {
        Log.d(TAG, "📭 Mostrando estado vacío");
        if (recyclerViewUsuarios != null) {
            recyclerViewUsuarios.setVisibility(View.GONE);
        }
        if (layoutEmpty != null) {
            layoutEmpty.setVisibility(View.VISIBLE);
        }
    }

    private void mostrarListaUsuarios(List<Usuario> usuarios) {
        Log.d(TAG, "📋 Mostrando lista con " + usuarios.size() + " usuarios");

        if (layoutEmpty != null) {
            layoutEmpty.setVisibility(View.GONE);
        }

        if (recyclerViewUsuarios != null) {
            recyclerViewUsuarios.setVisibility(View.VISIBLE);

            this.listaUsuarios = usuarios;

            if (adapter == null) {
                adapter = new UsuarioAdapter(listaUsuarios, this);
                recyclerViewUsuarios.setAdapter(adapter);
                Log.d(TAG, "✅ Nuevo adaptador creado y asignado");
            } else {
                adapter.actualizarLista(usuarios);
                Log.d(TAG, "✅ Adaptador actualizado");
            }
        } else {
            Log.e(TAG, "❌ RecyclerView es null!");
        }
    }


    @Override
    public void onEditarClick(Usuario usuario) {
        Log.d(TAG, "✏️ Editando usuario: " + usuario.getNombre());

        Intent intent = new Intent(gestion_usuario.this, EditarUsuarioActivity.class);
        intent.putExtra("USUARIO_ID", usuario.getIdUsuario());
        startActivityForResult(intent, 2); // Código diferente para edición
    }

    @Override
    public void onEliminarClick(Usuario usuario) {
        Log.d(TAG, "🗑️ Eliminando usuario: " + usuario.getNombre());

        new AlertDialog.Builder(this)
                .setTitle("Eliminar Usuario")
                .setMessage("¿Estás seguro de eliminar a " + usuario.getNombre() + "?\n\nEsta acción no se puede deshacer.")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    eliminarUsuario(usuario);
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void eliminarUsuario(Usuario usuario) {
        Log.d(TAG, "🚮 Ejecutando eliminación: " + usuario.getNombre());

        new Thread(() -> {
            try {
                boolean exito = usuarioDAO.eliminarUsuario(usuario.getIdUsuario());

                runOnUiThread(() -> {
                    if (exito) {
                        Log.d(TAG, "✅ Usuario eliminado correctamente");
                        Toast.makeText(this, "Usuario " + usuario.getNombre() + " eliminado", Toast.LENGTH_SHORT).show();
                        cargarUsuarios(); // Recargar lista
                    } else {
                        Log.e(TAG, "❌ Error al eliminar usuario");
                        Toast.makeText(this, "Error al eliminar usuario", Toast.LENGTH_SHORT).show();
                    }
                });

            } catch (Exception e) {
                Log.e(TAG, "❌ Error eliminando usuario: " + e.getMessage(), e);
                runOnUiThread(() ->
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "🔄 onResume - Recargando datos si es necesario");
        // No recargamos automáticamente para mejor performance
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (usuarioDAO != null) {
            usuarioDAO.cerrar();
        }
        Log.d(TAG, "🔚 onDestroy - Actividad finalizada");
    }
}