package com.alef.asistemnb;

import android.Manifest;
import android.content.pm.PackageManager;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.alef.asistemnb.database.DatabaseHelper;
import com.alef.asistemnb.model.Asistencia;
import com.alef.asistemnb.model.Curso;
import com.alef.asistemnb.model.Estudiante;
import com.google.zxing.ResultPoint;
import com.journeyapps.barcodescanner.BarcodeCallback;
import com.journeyapps.barcodescanner.BarcodeResult;
import com.journeyapps.barcodescanner.DecoratedBarcodeView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Actividad para la lectura y escaneo de códigos QR de estudiantes.
 * Permite registrar de forma automática la asistencia al escanear el DNI o código del estudiante.
 */
public class LectorQRActivity extends AppCompatActivity {

    private static final int CAMERA_PERMISSION_REQUEST_CODE = 101;

    private DecoratedBarcodeView barcodeScannerView;
    private TextView tvInstrucciones;
    private TextView tvResultadoQR;
    private Button btnVolver;
    private ImageButton ibVolverHeader;

    private DatabaseHelper databaseHelper;
    private boolean isProcessingScan = false;
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lector_qr);

        // Inicializar gestor de base de datos
        databaseHelper = new DatabaseHelper(this);

        // Vincular componentes de la vista
        barcodeScannerView = findViewById(R.id.barcodeScannerView);
        tvInstrucciones = findViewById(R.id.tvInstrucciones);
        tvResultadoQR = findViewById(R.id.tvResultadoQR);
        btnVolver = findViewById(R.id.btnVolver);
        ibVolverHeader = findViewById(R.id.ibVolverHeader);

        // Configurar acciones de botones para regresar
        View.OnClickListener volverClickListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        };
        btnVolver.setOnClickListener(volverClickListener);
        ibVolverHeader.setOnClickListener(volverClickListener);

        // Solicitar permiso de cámara si no está concedido
        verificarYPedirPermisosCamara();

        // Configurar callback de escaneo en la vista de cámara
        barcodeScannerView.decodeContinuous(new BarcodeCallback() {
            @Override
            public void barcodeResult(BarcodeResult result) {
                if (result != null && result.getText() != null && !isProcessingScan) {
                    procesarCodigoQR(result.getText());
                }
            }

            @Override
            public void possibleResultPoints(List<ResultPoint> resultPoints) {
                // No se requiere acción adicional para puntos de interés
            }
        });
    }

    /**
     * Verifica si el permiso de cámara está concedido, o lo solicita al usuario.
     */
    private void verificarYPedirPermisosCamara() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.CAMERA},
                    CAMERA_PERMISSION_REQUEST_CODE
            );
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Permiso de cámara concedido", Toast.LENGTH_SHORT).show();
                barcodeScannerView.resume();
            } else {
                Toast.makeText(this, "Se requiere permiso de cámara para escanear QR", Toast.LENGTH_LONG).show();
                tvResultadoQR.setText("Permiso de cámara denegado. No se puede escanear.");
            }
        }
    }

    /**
     * Procesa la cadena de texto obtenida del código QR o código de barras escaneado.
     * Extrae sólo el código numérico/primario (lo que está antes del primer guion "-"),
     * busca al estudiante en la base de datos y registra su asistencia sólo si no fue registrada hoy.
     *
     * @param qrText Contenido escaneado del código QR o código de barras.
     */
    private void procesarCodigoQR(final String qrText) {
        isProcessingScan = true;

        // 1. Log.d y Toast para depuración mostrando el texto bruto leído
        Log.d("LectorQR", "Texto bruto leído por el lector: " + qrText);

        // 2. Extraer sólo el código numérico/primario antes del primer guion (-) y aplicar trim()
        String codigoExtraido = qrText != null ? qrText.trim() : "";
        if (codigoExtraido.contains("-")) {
            codigoExtraido = codigoExtraido.split("-")[0].trim();
        }
        if (codigoExtraido.toUpperCase().startsWith("DNI:")) {
            codigoExtraido = codigoExtraido.substring(4).trim();
        } else if (codigoExtraido.toUpperCase().startsWith("COD:")) {
            codigoExtraido = codigoExtraido.substring(4).trim();
        }

        Log.d("LectorQR", "Código extraído procesado: " + codigoExtraido);
        Toast.makeText(this, "Lectura: " + qrText + " -> Cód: " + codigoExtraido, Toast.LENGTH_SHORT).show();

        // 3. Buscar al estudiante en la base de datos por el código o DNI extraído
        Estudiante estudiante = databaseHelper.buscarEstudiantePorCodigo(codigoExtraido);

        if (estudiante != null) {
            // Obtener fecha actual en formato dd/MM/yyyy
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            String fechaActual = sdf.format(new Date());

            List<Curso> cursosDisponibles = databaseHelper.obtenerTodosCursos();
            String nombreCurso = "Curso General";
            if (cursosDisponibles != null && !cursosDisponibles.isEmpty()) {
                nombreCurso = cursosDisponibles.get(0).getNombreCurso();
            }

            // 4. Verificar si la asistencia para este estudiante ya fue registrada hoy
            boolean yaRegistrado = databaseHelper.existeAsistenciaEnFecha(estudiante.getNombre(), fechaActual);

            if (yaRegistrado) {
                String msjDuplicado = "La asistencia para " + estudiante.getNombre() + " ya fue registrada hoy (" + fechaActual + ")";
                Toast.makeText(LectorQRActivity.this, msjDuplicado, Toast.LENGTH_LONG).show();
                tvResultadoQR.setText("ℹ️ " + msjDuplicado);
            } else {
                // Reproducir tono de confirmación sólo al registrar una nueva asistencia
                reproducirTonoConfirmacion();

                Asistencia nuevaAsistencia = new Asistencia(
                        estudiante.getNombre(),
                        nombreCurso,
                        fechaActual,
                        "Presente",
                        0,
                        "Registrado vía Lector QR (" + codigoExtraido + ")"
                );

                boolean exito = databaseHelper.insertarAsistencia(nuevaAsistencia);

                if (exito) {
                    String mensajeExito = "Asistencia registrada para " + estudiante.getNombre();
                    Toast.makeText(LectorQRActivity.this, mensajeExito, Toast.LENGTH_SHORT).show();
                    tvResultadoQR.setText("✓ " + mensajeExito + " (" + fechaActual + ")");
                } else {
                    tvResultadoQR.setText("Error al guardar asistencia para " + estudiante.getNombre());
                }
            }

        } else {
            // 5. Estudiante no encontrado: Mostrar Toast con el código leído y NO registrar nada
            String msjError = "Estudiante no encontrado para código: " + codigoExtraido;
            Toast.makeText(LectorQRActivity.this, msjError, Toast.LENGTH_LONG).show();
            tvResultadoQR.setText("⚠️ " + msjError);
        }

        // Reactivar el escaneo tras 2.5 segundos para evitar lecturas continuas
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                isProcessingScan = false;
            }
        }, 2500);
    }

    /**
     * Emite un beep sonoro de confirmación con ToneGenerator.
     */
    private void reproducirTonoConfirmacion() {
        try {
            ToneGenerator toneGen = new ToneGenerator(AudioManager.STREAM_MUSIC, 100);
            toneGen.startTone(ToneGenerator.TONE_PROP_BEEP, 150);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            barcodeScannerView.resume();
        }
        com.alef.asistemnb.util.GoldenSnowView snowView = findViewById(R.id.snowView);
        if (snowView != null) {
            snowView.resumeAnimation();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        barcodeScannerView.pause();
        com.alef.asistemnb.util.GoldenSnowView snowView = findViewById(R.id.snowView);
        if (snowView != null) {
            snowView.pauseAnimation();
        }
    }
}
