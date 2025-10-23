package com.tuempresa.assitenteconductorinteligente.ml;

import android.content.Context;
import android.media.Image;
import android.util.Log;

import androidx.annotation.OptIn;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ExperimentalGetImage;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.LifecycleOwner;

import com.google.common.util.concurrent.ListenableFuture;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.face.Face;
import com.google.mlkit.vision.face.FaceDetection;
import com.google.mlkit.vision.face.FaceDetector;
import com.google.mlkit.vision.face.FaceDetectorOptions;

import java.util.List;
import java.util.concurrent.ExecutionException;

/**
 * Analizador facial con ML Kit + CameraX.
 * Muestra la cámara frontal en pantalla (PreviewView)
 * y analiza si el conductor presenta somnolencia.
 */
public class FaceAnalyzer {

    private static volatile double lastEyesOpenProb = 1.0;
    private static ProcessCameraProvider cameraProvider;
    private static FaceDetector detector;

    /**
     * Inicia la detección de rostro y muestra la cámara en pantalla.
     *
     * @param ctx             contexto de la app
     * @param lifecycleOwner  dueño del ciclo de vida (Activity o Service con Lifecycle)
     * @param previewView     vista donde se mostrará la cámara
     */
    public static void start(Context ctx, LifecycleOwner lifecycleOwner, PreviewView previewView) {
        Log.d("SmartDrive", "Inicializando FaceAnalyzer con vista de cámara...");

        // Configurar ML Kit para detección de rostro rápida
        FaceDetectorOptions options = new FaceDetectorOptions.Builder()
                .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
                .enableTracking()
                .build();

        detector = FaceDetection.getClient(options);

        ListenableFuture<ProcessCameraProvider> providerFuture = ProcessCameraProvider.getInstance(ctx);
        providerFuture.addListener(() -> {
            try {
                cameraProvider = providerFuture.get();
                bindAnalysisWithPreview(ctx, lifecycleOwner, previewView);
            } catch (ExecutionException | InterruptedException e) {
                e.printStackTrace();
            }
        }, ContextCompat.getMainExecutor(ctx));
    }

    /**
     * Vincula la cámara con la vista de previsualización y el analizador facial.
     */
    private static void bindAnalysisWithPreview(Context ctx, LifecycleOwner owner, PreviewView previewView) {
        Log.d("SmartDrive", "Configurando CameraX y análisis de rostros...");

        // Flujo de análisis (solo se queda con el último frame disponible)
        ImageAnalysis analysis = new ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build();

        analysis.setAnalyzer(ContextCompat.getMainExecutor(ctx), new ImageAnalysis.Analyzer() {
            @OptIn(markerClass = ExperimentalGetImage.class)
            @Override
            public void analyze(ImageProxy imageProxy) {
                Image mediaImage = imageProxy.getImage();
                if (mediaImage != null) {
                    InputImage img = InputImage.fromMediaImage(mediaImage, imageProxy.getImageInfo().getRotationDegrees());
                    detector.process(img)
                            .addOnSuccessListener(FaceAnalyzer::onFaces)
                            .addOnFailureListener(Throwable::printStackTrace)
                            .addOnCompleteListener(task -> imageProxy.close());
                } else {
                    imageProxy.close();
                }
            }
        });

        // Crear la vista previa de cámara para mostrar en pantalla
        Preview preview = new Preview.Builder().build();
        CameraSelector selector = CameraSelector.DEFAULT_FRONT_CAMERA;

        // Conectar la cámara al PreviewView
        preview.setSurfaceProvider(previewView.getSurfaceProvider());

        // Vincular la cámara con el análisis
        if (cameraProvider != null) {
            cameraProvider.unbindAll();
            cameraProvider.bindToLifecycle(owner, selector, preview, analysis);
            Log.d("SmartDrive", "Cámara frontal iniciada y vinculada a PreviewView.");
        }
    }

    /**
     * Procesa los resultados detectados por ML Kit y calcula el promedio de ojos abiertos.
     */
    private static void onFaces(List<Face> faces) {
        if (faces == null || faces.isEmpty()) {
            // Si no hay rostro, asumimos que los ojos están abiertos para evitar falsos positivos
            lastEyesOpenProb = 1.0;
            return;
        }

        Face face = faces.get(0);
        Float leftProb = face.getLeftEyeOpenProbability();
        Float rightProb = face.getRightEyeOpenProbability();

        double left = leftProb != null ? leftProb : 1.0;
        double right = rightProb != null ? rightProb : 1.0;

        lastEyesOpenProb = (left + right) / 2.0;

        Log.d("SmartDrive", "Probabilidad de ojos abiertos: " + lastEyesOpenProb);
    }

    /**
     * Indica si el conductor parece somnoliento (umbral < 0.35)
     */
    public static boolean isDrowsy() {
        return lastEyesOpenProb < 0.35;
    }

    /**
     * Detiene el análisis y libera la cámara.
     */
    public static void stop() {
        if (cameraProvider != null) {
            cameraProvider.unbindAll();
            cameraProvider = null;
        }
        if (detector != null) {
            detector.close();
            detector = null;
        }
        Log.d("SmartDrive", "FaceAnalyzer detenido y recursos liberados.");
    }
}
