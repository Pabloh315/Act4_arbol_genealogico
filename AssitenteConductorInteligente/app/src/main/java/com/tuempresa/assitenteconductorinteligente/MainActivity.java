package com.tuempresa.assitenteconductorinteligente;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;

import com.tuempresa.assitenteconductorinteligente.R;
import com.tuempresa.assitenteconductorinteligente.sys.DriveForegroundService;
import com.tuempresa.assitenteconductorinteligente.sys.JobSchedulerUtil;

/**
 * Pantalla principal del Asistente de Conducción Inteligente
 * Muestra la cámara, el estado actual y controla el servicio.
 */
public class MainActivity extends AppCompatActivity {

    private Button btnToggle;
    private TextView tvStatus, tvDetails;
    private PreviewView previewView;
    private boolean running = false;

    // Variable estática para que el servicio acceda al preview
    public static PreviewView previewStatic;

    private final ActivityResultLauncher<String> cameraPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    startDriveService();
                } else {
                    Toast.makeText(this, "Permiso de cámara denegado", Toast.LENGTH_SHORT).show();
                    tvStatus.setText("Estado: Permiso denegado");
                }
            });

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnToggle = findViewById(R.id.btnToggle);
        tvStatus = findViewById(R.id.tvStatus);
        tvDetails = findViewById(R.id.tvDetails);
        previewView = findViewById(R.id.previewView);

        // Guardar referencia global del preview
        previewStatic = previewView;

        btnToggle.setOnClickListener(v -> {
            if (!running) {
                ensureCameraPermissionAndStart();
            } else {
                stopDriveService();
            }
        });

        // Programa JobScheduler (cada 12h)
        JobSchedulerUtil.scheduleSyncJob(this);
    }

    private void ensureCameraPermissionAndStart() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            startDriveService();
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void startDriveService() {
        Context ctx = getApplicationContext();
        Intent it = new Intent(ctx, DriveForegroundService.class);
        ContextCompat.startForegroundService(ctx, it);

        running = true;
        tvStatus.setText("Estado: Monitoreando…");
        tvDetails.setText("Cámara activa. Analizando rostro y sensores…");
        btnToggle.setText("Detener Conducción");

        Toast.makeText(this, "Asistente activado", Toast.LENGTH_SHORT).show();
    }

    private void stopDriveService() {
        Intent it = new Intent(this, DriveForegroundService.class);
        stopService(it);

        running = false;
        tvStatus.setText("Estado: Inactivo");
        tvDetails.setText("Asistente detenido");
        btnToggle.setText("Iniciar Conducción");

        Toast.makeText(this, "Asistente detenido", Toast.LENGTH_SHORT).show();
    }

    public static PreviewView getPreviewStatic() {
        return previewStatic;
    }
}
