package com.example.punto_de_venta_jv;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;

public class ScanBarcodeActivity extends AppCompatActivity {

    private static final String TAG = "ScanBarcodeActivity";
    private static final int CAMERA_PERMISSION_REQUEST = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Verificar permiso de cámara
        if (checkCameraPermission()) {
            iniciarEscaneo();
        } else {
            solicitarPermisoCamara();
        }
    }

    // ✅ Verificar si ya tenemos permiso
    private boolean checkCameraPermission() {
        return ContextCompat.checkSelfPermission(this,
                Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED;
    }

    // ✅ Solicitar permiso de cámara
    private void solicitarPermisoCamara() {
        ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.CAMERA},
                CAMERA_PERMISSION_REQUEST);
    }

    // ✅ Manejar respuesta de permisos
    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String[] permissions,
                                           int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == CAMERA_PERMISSION_REQUEST) {
            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permiso concedido, iniciar escaneo
                iniciarEscaneo();
            } else {
                // Permiso denegado
                Toast.makeText(this,
                        "Se necesita permiso de cámara para escanear",
                        Toast.LENGTH_LONG).show();
                finish();
            }
        }
    }

    // ✅ Iniciar escáner de código de barras
    private void iniciarEscaneo() {
        try {
            IntentIntegrator integrator = new IntentIntegrator(this);
            integrator.setCaptureActivity(CustomScannerActivity.class); // Activity personalizada
            integrator.setDesiredBarcodeFormats(IntentIntegrator.ALL_CODE_TYPES); // Todos los formatos
            integrator.setPrompt("Escanea un código de barras"); // Mensaje para el usuario
            integrator.setCameraId(0); // Usar cámara trasera
            integrator.setBeepEnabled(true); // Sonido al escanear
            integrator.setBarcodeImageEnabled(false); // No guardar imagen
            integrator.setOrientationLocked(true); // Bloquear orientación
            integrator.initiateScan(); // Iniciar escaneo

        } catch (Exception e) {
            Toast.makeText(this,
                    "Error al iniciar escáner: " + e.getMessage(),
                    Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    // ✅ Manejar resultado del escaneo
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);

        if (result != null) {
            if (result.getContents() == null) {
                // Usuario canceló
                Toast.makeText(this, "Escaneo cancelado", Toast.LENGTH_SHORT).show();
            } else {
                // Éxito en el escaneo
                String codigoBarras = result.getContents();
                String formato = result.getFormatName();

                Log.d(TAG, "✅ Código escaneado: " + codigoBarras + " | Formato: " + formato);

                // Devolver resultado a CajeroActivity
                Intent resultIntent = new Intent();
                resultIntent.putExtra("CODIGO_BARRAS", codigoBarras);
                setResult(RESULT_OK, resultIntent);
            }
        } else {
            super.onActivityResult(requestCode, resultCode, data);
        }

        finish();
    }
}