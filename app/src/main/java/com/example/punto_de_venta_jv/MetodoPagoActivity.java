package com.example.punto_de_venta_jv;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class MetodoPagoActivity extends AppCompatActivity {

    private TextView tvTotalPagar, tvDescuentoAplicado, tvCambio;
    private CardView cardEfectivo, cardDebito, cardCredito, cardTransferencia, cardMontoEfectivo;
    private ImageView ivCheckEfectivo, ivCheckDebito, ivCheckCredito, ivCheckTransferencia;
    private EditText etMontoRecibido;
    private Button btnCancelarPago, btnConfirmarPago;

    private double totalAPagar;
    private double descuentoAplicado;
    private String metodoPagoSeleccionado = "";
    private double montoRecibido = 0.0;
    private double cambio = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_metodo_pago);

        // Recibir datos de la venta
        recibirDatosVenta();

        // Inicializar vistas
        initViews();

        // Configurar listeners
        setupListeners();

        // Mostrar datos
        mostrarDatos();
    }

    private void recibirDatosVenta() {
        Intent intent = getIntent();
        if (intent != null) {
            totalAPagar = intent.getDoubleExtra("total", 0.0);
            descuentoAplicado = intent.getDoubleExtra("descuento", 0.0);

            Log.d("MetodoPago", "💰 Datos recibidos:");
            Log.d("MetodoPago", "   Total a pagar: $" + totalAPagar);
            Log.d("MetodoPago", "   Descuento aplicado: $" + descuentoAplicado);

            if (totalAPagar <= 0) {
                Toast.makeText(this, "Error: Total inválido", Toast.LENGTH_SHORT).show();
                finish();
            }
        } else {
            Toast.makeText(this, "Error: No se recibieron datos", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initViews() {
        tvTotalPagar = findViewById(R.id.tvTotalPagar);
        tvDescuentoAplicado = findViewById(R.id.tvDescuentoAplicado);
        tvCambio = findViewById(R.id.tvCambio);

        cardEfectivo = findViewById(R.id.cardEfectivo);
        cardDebito = findViewById(R.id.cardDebito);
        cardCredito = findViewById(R.id.cardCredito);
        cardTransferencia = findViewById(R.id.cardTransferencia);
        cardMontoEfectivo = findViewById(R.id.cardMontoEfectivo);

        ivCheckEfectivo = findViewById(R.id.ivCheckEfectivo);
        ivCheckDebito = findViewById(R.id.ivCheckDebito);
        ivCheckCredito = findViewById(R.id.ivCheckCredito);
        ivCheckTransferencia = findViewById(R.id.ivCheckTransferencia);

        etMontoRecibido = findViewById(R.id.etMontoRecibido);
        btnCancelarPago = findViewById(R.id.btnCancelarPago);
        btnConfirmarPago = findViewById(R.id.btnConfirmarPago);

        // Verificar que las vistas se encontraron
        if (tvTotalPagar == null) {
            Log.e("MetodoPago", "❌ ERROR: tvTotalPagar es NULL!");
        } else {
            Log.d("MetodoPago", "✅ tvTotalPagar encontrado");
        }
    }

    private void mostrarDatos() {
        Log.d("MetodoPago", "📱 Mostrando datos en pantalla");
        Log.d("MetodoPago", "   Total a pagar: $" + totalAPagar);

        if (tvTotalPagar != null) {
            tvTotalPagar.setText(String.format("$%.2f", totalAPagar));
        } else {
            Toast.makeText(this, "Error: No se puede mostrar el total", Toast.LENGTH_SHORT).show();
        }

        if (descuentoAplicado > 0) {
            if (tvDescuentoAplicado != null) {
                tvDescuentoAplicado.setText(String.format("Descuento: $%.2f", descuentoAplicado));
                tvDescuentoAplicado.setVisibility(View.VISIBLE);
            }
        } else {
            if (tvDescuentoAplicado != null) {
                tvDescuentoAplicado.setVisibility(View.GONE);
            }
        }
    }

    private void setupListeners() {
        cardEfectivo.setOnClickListener(v -> {
            seleccionarMetodoPago("efectivo");
            cardMontoEfectivo.setVisibility(View.VISIBLE);
            etMontoRecibido.requestFocus();
        });

        cardDebito.setOnClickListener(v -> {
            seleccionarMetodoPago("debito");
            cardMontoEfectivo.setVisibility(View.GONE);
        });

        cardCredito.setOnClickListener(v -> {
            seleccionarMetodoPago("credito");
            cardMontoEfectivo.setVisibility(View.GONE);
        });

        cardTransferencia.setOnClickListener(v -> {
            seleccionarMetodoPago("transferencia");
            cardMontoEfectivo.setVisibility(View.GONE);
        });

        etMontoRecibido.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                calcularCambio();
            }
        });

        btnCancelarPago.setOnClickListener(v -> {
            Log.d("MetodoPago", "❌ Cancelando pago");
            setResult(RESULT_CANCELED);
            finish();
        });

        btnConfirmarPago.setOnClickListener(v -> {
            confirmarPago();
        });
    }

    private void seleccionarMetodoPago(String metodo) {
        Log.d("MetodoPago", "🔘 Método seleccionado: " + metodo);
        deseleccionarTodosMetodos();
        metodoPagoSeleccionado = metodo;

        switch (metodo) {
            case "efectivo":
                if (ivCheckEfectivo != null) ivCheckEfectivo.setVisibility(View.VISIBLE);
                if (cardEfectivo != null) cardEfectivo.setCardBackgroundColor(0xFFE8F5E8);
                break;
            case "debito":
                if (ivCheckDebito != null) ivCheckDebito.setVisibility(View.VISIBLE);
                if (cardDebito != null) cardDebito.setCardBackgroundColor(0xFFE8F5E8);
                break;
            case "credito":
                if (ivCheckCredito != null) ivCheckCredito.setVisibility(View.VISIBLE);
                if (cardCredito != null) cardCredito.setCardBackgroundColor(0xFFE8F5E8);
                break;
            case "transferencia":
                if (ivCheckTransferencia != null) ivCheckTransferencia.setVisibility(View.VISIBLE);
                if (cardTransferencia != null) cardTransferencia.setCardBackgroundColor(0xFFE8F5E8);
                break;
        }
    }

    private void deseleccionarTodosMetodos() {
        if (ivCheckEfectivo != null) ivCheckEfectivo.setVisibility(View.GONE);
        if (ivCheckDebito != null) ivCheckDebito.setVisibility(View.GONE);
        if (ivCheckCredito != null) ivCheckCredito.setVisibility(View.GONE);
        if (ivCheckTransferencia != null) ivCheckTransferencia.setVisibility(View.GONE);

        int colorBlanco = 0xFFFFFFFF;
        if (cardEfectivo != null) cardEfectivo.setCardBackgroundColor(colorBlanco);
        if (cardDebito != null) cardDebito.setCardBackgroundColor(colorBlanco);
        if (cardCredito != null) cardCredito.setCardBackgroundColor(colorBlanco);
        if (cardTransferencia != null) cardTransferencia.setCardBackgroundColor(colorBlanco);
    }

    private void calcularCambio() {
        try {
            String textoMonto = etMontoRecibido.getText().toString().trim();

            if (!textoMonto.isEmpty()) {
                montoRecibido = Double.parseDouble(textoMonto);

                if (montoRecibido >= totalAPagar) {
                    cambio = montoRecibido - totalAPagar;
                    if (tvCambio != null) {
                        tvCambio.setText(String.format("Cambio: $%.2f", cambio));
                        tvCambio.setTextColor(0xFF4CAF50);
                        tvCambio.setVisibility(View.VISIBLE);
                    }
                } else {
                    cambio = 0.0;
                    if (tvCambio != null) {
                        tvCambio.setText("Monto insuficiente");
                        tvCambio.setTextColor(0xFFE53935);
                        tvCambio.setVisibility(View.VISIBLE);
                    }
                }
            } else {
                cambio = 0.0;
                if (tvCambio != null) {
                    tvCambio.setVisibility(View.GONE);
                }
            }
        } catch (NumberFormatException e) {
            cambio = 0.0;
            if (tvCambio != null) {
                tvCambio.setVisibility(View.GONE);
            }
        }
    }

    private void confirmarPago() {
        if (metodoPagoSeleccionado.isEmpty()) {
            Toast.makeText(this, "Seleccione un método de pago", Toast.LENGTH_SHORT).show();
            return;
        }

        if (metodoPagoSeleccionado.equals("efectivo")) {
            String textoMonto = etMontoRecibido.getText().toString().trim();
            if (textoMonto.isEmpty()) {
                Toast.makeText(this, "Ingrese el monto recibido", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                montoRecibido = Double.parseDouble(textoMonto);
                if (montoRecibido < totalAPagar) {
                    Toast.makeText(this, "Monto insuficiente", Toast.LENGTH_SHORT).show();
                    return;
                }
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Ingrese un monto válido", Toast.LENGTH_SHORT).show();
                return;
            }
        } else {
            montoRecibido = totalAPagar;
        }

        Log.d("MetodoPago", "✅ Confirmando pago:");
        Log.d("MetodoPago", "   Método: " + metodoPagoSeleccionado);
        Log.d("MetodoPago", "   Total: $" + totalAPagar);
        Log.d("MetodoPago", "   Monto recibido: $" + montoRecibido);
        Log.d("MetodoPago", "   Cambio: $" + cambio);

        Intent resultIntent = new Intent();
        resultIntent.putExtra("metodo_pago", metodoPagoSeleccionado);
        resultIntent.putExtra("monto_recibido", montoRecibido);
        resultIntent.putExtra("cambio", cambio);
        resultIntent.putExtra("total_pagado", totalAPagar);

        setResult(RESULT_OK, resultIntent);
        finish();
    }
}