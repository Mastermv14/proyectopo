package com.example.punto_de_venta_jv;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;

public class CustomScannerActivity extends AppCompatActivity {

    private static final String TAG = "ScannerActivity";
    private static final int CAMERA_PERMISSION_REQUEST = 1001;

    private Button btnManual;
    private ImageButton btnClose;
    private TextView tvInstructions;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scanner);

        Log.d(TAG, "🚀 Iniciando CustomScannerActivity");

        inicializarVistas();

        if (!checkCameraPermission()) {
            solicitarPermisoCamara();
        } else {
            iniciarEscaneoZXing();
        }
    }

    private void inicializarVistas() {
        btnClose = findViewById(R.id.btnClose);
        btnManual = findViewById(R.id.btnManual);
        tvInstructions = findViewById(R.id.tvInstructions);

        if (btnClose != null) {
            btnClose.setOnClickListener(v -> cancelarEscaneo());
        }

        if (btnManual != null) {
            btnManual.setOnClickListener(v -> mostrarDialogoManual());
        }
    }

    private boolean checkCameraPermission() {
        return ContextCompat.checkSelfPermission(this,
                Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED;
    }

    private void solicitarPermisoCamara() {
        ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.CAMERA},
                CAMERA_PERMISSION_REQUEST);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == CAMERA_PERMISSION_REQUEST) {
            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                iniciarEscaneoZXing();
            } else {
                Toast.makeText(this,
                        "Se necesita permiso de cámara para escanear",
                        Toast.LENGTH_LONG).show();
                cancelarEscaneo();
            }
        }
    }

    private void iniciarEscaneoZXing() {
        try {
            IntentIntegrator integrator = new IntentIntegrator(this);
            integrator.setPrompt("Escanea un código de barras");
            integrator.setBeepEnabled(true);
            integrator.setOrientationLocked(true);
            integrator.setDesiredBarcodeFormats(IntentIntegrator.ALL_CODE_TYPES);
            integrator.setCameraId(0);
            integrator.setBarcodeImageEnabled(false);
            integrator.initiateScan();

        } catch (Exception e) {
            Log.e(TAG, "❌ Error iniciando escáner: " + e.getMessage());
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            mostrarDialogoManual();
        }
    }

    private void mostrarDialogoManual() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Ingresar Código Manualmente");
        builder.setMessage("Escribe el código de barras:");

        final EditText input = new EditText(this);
        input.setHint("Ej: 750100123456");
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_CLASS_TEXT);
        input.setSingleLine(true);
        builder.setView(input);

        builder.setPositiveButton("BUSCAR", (dialog, which) -> {
            String codigo = input.getText().toString().trim();
            if (!codigo.isEmpty() && codigo.length() >= 3) {
                devolverResultado(codigo);
            } else {
                Toast.makeText(this, "Ingresa un código válido", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("CANCELAR", (dialog, which) -> dialog.dismiss());

        builder.show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        if (result != null) {
            if (result.getContents() != null) {
                String codigo = result.getContents();
                Log.d(TAG, "✅ Código escaneado: " + codigo);
                devolverResultado(codigo);
            } else {
                Log.d(TAG, "❌ Escaneo cancelado");
                cancelarEscaneo();
            }
        }
    }

    private void devolverResultado(String codigo) {
        Intent resultIntent = new Intent();
        resultIntent.putExtra("CODIGO_BARRAS", codigo);
        setResult(RESULT_OK, resultIntent);
        finish();
    }

    private void cancelarEscaneo() {
        setResult(RESULT_CANCELED);
        finish();
    }
}