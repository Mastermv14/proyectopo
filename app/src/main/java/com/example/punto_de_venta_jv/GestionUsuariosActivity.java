package com.example.punto_de_venta_jv;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.punto_de_venta_jv.daos.UsuarioDAO;
import com.example.punto_de_venta_jv.models.Usuario;
import java.util.List;

public class GestionUsuariosActivity extends AppCompatActivity {

    private UsuarioDAO usuarioDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gestion_usuarios);

        usuarioDAO = new UsuarioDAO(this);
        cargarUsuarios();
    }

    private void cargarUsuarios() {
        List<Usuario> usuarios = usuarioDAO.obtenerTodosUsuarios();
        Toast.makeText(this, "Cargados " + usuarios.size() + " usuarios", Toast.LENGTH_SHORT).show();
    }
}