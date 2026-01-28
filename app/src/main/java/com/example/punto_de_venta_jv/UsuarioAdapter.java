package com.example.punto_de_venta_jv;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.punto_de_venta_jv.R;
import com.example.punto_de_venta_jv.models.Usuario;
import java.util.List;

public class UsuarioAdapter extends RecyclerView.Adapter<UsuarioAdapter.UsuarioViewHolder> {

    private static final String TAG = "UsuarioAdapter";
    private List<Usuario> usuarios;
    private OnUsuarioClickListener listener;

    public interface OnUsuarioClickListener {
        void onEditarClick(Usuario usuario);
        void onEliminarClick(Usuario usuario);
    }

    public UsuarioAdapter(List<Usuario> usuarios, OnUsuarioClickListener listener) {
        this.usuarios = usuarios;
        this.listener = listener;
        Log.d(TAG, "🔧 Adaptador creado con " + (usuarios != null ? usuarios.size() : "0") + " usuarios");
    }

    @NonNull
    @Override
    public UsuarioViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        Log.d(TAG, "🔧 onCreateViewHolder llamado");
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_usuario, parent, false);
        return new UsuarioViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UsuarioViewHolder holder, int position) {
        if (usuarios != null && position < usuarios.size()) {
            Usuario usuario = usuarios.get(position);
            Log.d(TAG, "🔧 onBindViewHolder posición " + position + ": " + usuario.getNombre());
            holder.bind(usuario, listener);
        } else {
            Log.e(TAG, "❌ Error en onBindViewHolder - posición inválida: " + position);
        }
    }

    @Override
    public int getItemCount() {
        int count = usuarios != null ? usuarios.size() : 0;
        Log.d(TAG, "🔧 getItemCount: " + count);
        return count;
    }

    public void actualizarLista(List<Usuario> nuevosUsuarios) {
        this.usuarios = nuevosUsuarios;
        Log.d(TAG, "🔄 Lista actualizada con " + (nuevosUsuarios != null ? nuevosUsuarios.size() : "0") + " usuarios");
        notifyDataSetChanged();
    }

    static class UsuarioViewHolder extends RecyclerView.ViewHolder {
        private TextView tvNombre, tvUsuario, tvRol, tvEmail, tvTelefono;
        private ImageButton btnEditar, btnEliminar;

        public UsuarioViewHolder(@NonNull View itemView) {
            super(itemView);
            Log.d(TAG, "🔧 ViewHolder creado");

            // Buscar vistas
            tvNombre = itemView.findViewById(R.id.tvNombre);
            tvUsuario = itemView.findViewById(R.id.tvUsuario);
            tvRol = itemView.findViewById(R.id.tvRol);
            tvEmail = itemView.findViewById(R.id.tvEmail);
            tvTelefono = itemView.findViewById(R.id.tvTelefono);
            btnEditar = itemView.findViewById(R.id.btnEditar);
            btnEliminar = itemView.findViewById(R.id.btnEliminar);

            // Verificar que todas las vistas se encontraron
            Log.d(TAG, "tvNombre: " + (tvNombre != null ? "OK" : "NULL"));
            Log.d(TAG, "tvUsuario: " + (tvUsuario != null ? "OK" : "NULL"));
            Log.d(TAG, "tvRol: " + (tvRol != null ? "OK" : "NULL"));
            Log.d(TAG, "tvEmail: " + (tvEmail != null ? "OK" : "NULL"));
            Log.d(TAG, "tvTelefono: " + (tvTelefono != null ? "OK" : "NULL"));
            Log.d(TAG, "btnEditar: " + (btnEditar != null ? "OK" : "NULL"));
            Log.d(TAG, "btnEliminar: " + (btnEliminar != null ? "OK" : "NULL"));
        }

        public void bind(Usuario usuario, OnUsuarioClickListener listener) {
            Log.d(TAG, "🔧 Bind usuario: " + usuario.getNombre());

            try {
                if (tvNombre != null) tvNombre.setText(usuario.getNombre());
                if (tvUsuario != null) tvUsuario.setText(usuario.getUsuario());
                if (tvRol != null) tvRol.setText(usuario.getRol());
                if (tvEmail != null) tvEmail.setText(usuario.getEmail() != null ? usuario.getEmail() : "N/A");
                if (tvTelefono != null) tvTelefono.setText(usuario.getTelefono() != null ? usuario.getTelefono() : "N/A");

                // Personalizar color del rol
                if (tvRol != null) {
                    int colorRes;
                    if (usuario.getRol().equalsIgnoreCase("admin")) {
                        colorRes = R.color.primary_color;
                    } else if (usuario.getRol().equalsIgnoreCase("vendedor")) {
                        colorRes = R.color.green;
                    } else {
                        colorRes = R.color.gray;
                    }
                    tvRol.setBackgroundColor(itemView.getContext().getColor(colorRes));
                }

                if (btnEditar != null) {
                    btnEditar.setOnClickListener(v -> {
                        Log.d(TAG, "✏️ Botón editar clickeado para: " + usuario.getNombre());
                        listener.onEditarClick(usuario);
                    });
                }

                if (btnEliminar != null) {
                    btnEliminar.setOnClickListener(v -> {
                        Log.d(TAG, "🗑️ Botón eliminar clickeado para: " + usuario.getNombre());
                        listener.onEliminarClick(usuario);
                    });
                }

                Log.d(TAG, "✅ Usuario bind correctamente: " + usuario.getNombre());

            } catch (Exception e) {
                Log.e(TAG, "❌ Error en bind: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
}