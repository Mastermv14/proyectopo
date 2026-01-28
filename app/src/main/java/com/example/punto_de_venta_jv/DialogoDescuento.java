package com.example.punto_de_venta_jv;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public class DialogoDescuento extends Dialog {

    private double totalActual;
    private double descuentoAplicado = 0.0;
    private OnDescuentoAplicadoListener listener;
    private EditText etDescuento;
    private TextView tvTotalConDescuento;

    public interface OnDescuentoAplicadoListener {
        void onDescuentoAplicado(double descuento, double nuevoTotal);
    }

    public DialogoDescuento(Context context, double totalActual, OnDescuentoAplicadoListener listener) {
        super(context);
        this.totalActual = totalActual;
        this.listener = listener;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.activity_dialogo_descuento);

        etDescuento = findViewById(R.id.etDescuento);
        tvTotalConDescuento = findViewById(R.id.tvTotalConDescuento);
        Button btnCancelar = findViewById(R.id.btnCancelarDescuento);
        Button btnAplicar = findViewById(R.id.btnAplicarDescuento);

        // Configurar listener para el campo de descuento
        etDescuento.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                actualizarTotalConDescuento();
            }
        });

        // Configurar botones
        btnCancelar.setOnClickListener(v -> {
            dismiss();
        });

        btnAplicar.setOnClickListener(v -> {
            aplicarDescuento();
        });

        // Mostrar total inicial
        actualizarTotalConDescuento();
    }

    private void actualizarTotalConDescuento() {
        try {
            String textoDescuento = etDescuento.getText().toString().trim();

            if (textoDescuento.isEmpty()) {
                descuentoAplicado = 0.0;
            } else {
                descuentoAplicado = Double.parseDouble(textoDescuento);
            }

            // Validar que el descuento no sea mayor al total
            if (descuentoAplicado > totalActual) {
                descuentoAplicado = totalActual;
                etDescuento.setText(String.format("%.2f", descuentoAplicado));
            }

            double nuevoTotal = totalActual - descuentoAplicado;
            if (nuevoTotal < 0) {
                nuevoTotal = 0;
            }

            tvTotalConDescuento.setText(String.format("Total con descuento: $%.2f", nuevoTotal));

        } catch (NumberFormatException e) {
            descuentoAplicado = 0.0;
            tvTotalConDescuento.setText(String.format("Total con descuento: $%.2f", totalActual));
        }
    }

    private void aplicarDescuento() {
        try {
            String textoDescuento = etDescuento.getText().toString().trim();

            if (textoDescuento.isEmpty()) {
                descuentoAplicado = 0.0;
            } else {
                descuentoAplicado = Double.parseDouble(textoDescuento);
            }

            if (descuentoAplicado < 0) {
                Toast.makeText(getContext(), "El descuento no puede ser negativo", Toast.LENGTH_SHORT).show();
                return;
            }

            if (descuentoAplicado > totalActual) {
                Toast.makeText(getContext(), "El descuento no puede ser mayor al total", Toast.LENGTH_SHORT).show();
                return;
            }

            double nuevoTotal = totalActual - descuentoAplicado;

            if (listener != null) {
                listener.onDescuentoAplicado(descuentoAplicado, nuevoTotal);
            }

            dismiss();

        } catch (NumberFormatException e) {
            Toast.makeText(getContext(), "Ingrese un valor válido", Toast.LENGTH_SHORT).show();
        }
    }
}