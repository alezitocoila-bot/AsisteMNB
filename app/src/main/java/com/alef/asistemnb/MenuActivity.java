package com.alef.asistemnb;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.alef.asistemnb.database.DatabaseHelper;

/**
 * Panel Principal Dashboard de la aplicación AsisteMNB.
 * Presenta el resumen en tiempo real de estadísticas de la base de datos y
 * la navegación hacia los módulos CRUD de Estudiantes, Cursos y Asistencias.
 */
public class MenuActivity extends AppCompatActivity {

    private TextView tvBienvenida;
    private ImageButton ibCerrarSesionTop;
    private ImageButton ibAcercaDeTop;

    // Tarjetas de resumen en tiempo real
    private TextView tvTotalEstudiantes;
    private TextView tvTotalCursos;
    private TextView tvTotalAsistencias;

    // Botones de navegación de módulos
    private LinearLayout btnModuloEstudiantes;
    private LinearLayout btnModuloCursos;
    private LinearLayout btnModuloAsistencias;
    private LinearLayout btnModuloLectorQR;

    // Botones de acción inferior
    private Button btnAcercaDe;
    private Button btnCerrarSesion;

    private DatabaseHelper databaseHelper;

    private static final String PREF_NAME = "AsisteMNBPrefs";
    private static final String KEY_USUARIO_NOMBRE = "usuario_nombre";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        // Inicializar Helper de Base de Datos
        databaseHelper = new DatabaseHelper(this);

        // Vincular componentes de la interfaz
        tvBienvenida = findViewById(R.id.tvBienvenida);
        ibCerrarSesionTop = findViewById(R.id.ibCerrarSesionTop);
        ibAcercaDeTop = findViewById(R.id.ibAcercaDeTop);

        tvTotalEstudiantes = findViewById(R.id.tvTotalEstudiantes);
        tvTotalCursos = findViewById(R.id.tvTotalCursos);
        tvTotalAsistencias = findViewById(R.id.tvTotalAsistencias);

        btnModuloEstudiantes = findViewById(R.id.btnModuloEstudiantes);
        btnModuloCursos = findViewById(R.id.btnModuloCursos);
        btnModuloAsistencias = findViewById(R.id.btnModuloAsistencias);
        btnModuloLectorQR = findViewById(R.id.btnModuloLectorQR);

        btnAcercaDe = findViewById(R.id.btnAcercaDe);
        btnCerrarSesion = findViewById(R.id.btnCerrarSesion);

        // Ejecutar animación de entrada suave
        View rootContainer = findViewById(R.id.rootMenuContainer);
        com.alef.asistemnb.util.CyberAnimHelper.aplicarEntradaCyberGlow(rootContainer, null);

        // Animar balanceo pendular navideño en adornos
        View decorTree = findViewById(R.id.ivDecorTree);
        View decorGift = findViewById(R.id.ivDecorGift);
        if (decorTree != null) {
            com.alef.asistemnb.util.CyberAnimHelper.aplicarBalanceoNavideno(decorTree);
        }
        if (decorGift != null) {
            com.alef.asistemnb.util.CyberAnimHelper.aplicarBalanceoNavideno(decorGift);
        }

        // Obtener el nombre de usuario de los extras del Intent o SharedPreferences como respaldo
        String nombreUsuario = getIntent().getStringExtra("nombre_usuario");
        if (nombreUsuario == null || nombreUsuario.trim().isEmpty()) {
            SharedPreferences preferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
            nombreUsuario = preferences.getString(KEY_USUARIO_NOMBRE, "Usuario");
        }

        // Mostrar saludo de bienvenida
        tvBienvenida.setText("Bienvenido, " + nombreUsuario);

        // Configurar acciones de los botones de navegación de módulos
        btnModuloEstudiantes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                com.alef.asistemnb.util.CyberAnimHelper.aplicarPulsoBoton(v);
                Intent intent = new Intent(MenuActivity.this, EstudiantesActivity.class);
                startActivity(intent);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            }
        });

        btnModuloCursos.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                com.alef.asistemnb.util.CyberAnimHelper.aplicarPulsoBoton(v);
                Intent intent = new Intent(MenuActivity.this, CursosActivity.class);
                startActivity(intent);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            }
        });

        btnModuloAsistencias.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                com.alef.asistemnb.util.CyberAnimHelper.aplicarPulsoBoton(v);
                Intent intent = new Intent(MenuActivity.this, AsistenciasActivity.class);
                startActivity(intent);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            }
        });

        btnModuloLectorQR.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                com.alef.asistemnb.util.CyberAnimHelper.aplicarPulsoBoton(v);
                Intent intent = new Intent(MenuActivity.this, LectorQRActivity.class);
                startActivity(intent);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            }
        });

        // Configurar acción para los botones "Acerca de"
        View.OnClickListener acercaDeClickListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mostrarDialogoAcercaDe();
            }
        };

        if (ibAcercaDeTop != null) {
            ibAcercaDeTop.setOnClickListener(acercaDeClickListener);
        }
        if (btnAcercaDe != null) {
            btnAcercaDe.setOnClickListener(acercaDeClickListener);
        }

        // Configurar acción para los botones de cerrar sesión (superior e inferior)
        ibCerrarSesionTop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cerrarSesion();
            }
        });

        btnCerrarSesion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cerrarSesion();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Actualizar automáticamente los contadores en tiempo real cada vez que la actividad vuelve al primer plano
        actualizarContadores();

        com.alef.asistemnb.util.GoldenSnowView snowView = findViewById(R.id.snowView);
        if (snowView != null) {
            snowView.resumeAnimation();
        }
        com.alef.asistemnb.util.FestiveAudioHelper.getInstance(this).startOrResume(this);
    }

    @Override
    protected void onPause() {
        super.onPause();
        com.alef.asistemnb.util.GoldenSnowView snowView = findViewById(R.id.snowView);
        if (snowView != null) {
            snowView.pauseAnimation();
        }
        com.alef.asistemnb.util.FestiveAudioHelper.getInstance(this).pause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        com.alef.asistemnb.util.FestiveAudioHelper.getInstance(this).release();
    }

    /**
     * Consulta a la base de datos SQLite y actualiza el valor de las tarjetas de resumen.
     */
    private void actualizarContadores() {
        int totalEst = databaseHelper.obtenerTotalEstudiantes();
        int totalCur = databaseHelper.obtenerTotalCursos();
        int totalAsis = databaseHelper.obtenerTotalAsistencias();

        tvTotalEstudiantes.setText(String.valueOf(totalEst));
        tvTotalCursos.setText(String.valueOf(totalCur));
        tvTotalAsistencias.setText(String.valueOf(totalAsis));
    }

    /**
     * Cierra la sesión activa borrando SharedPreferences, muestra un mensaje de despedida
     * y redirige al usuario a LoginActivity limpiando el stack de actividades.
     */
    private void cerrarSesion() {
        SharedPreferences preferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        editor.clear();
        editor.apply();

        Toast.makeText(this, "Sesión cerrada correctamente", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(MenuActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    /**
     * Muestra un diálogo informativo "Acerca de" con la información institucional del proyecto.
     */
    private void mostrarDialogoAcercaDe() {
        View viewCustom = LayoutInflater.from(this).inflate(R.layout.dialog_acerca_de, null);

        new AlertDialog.Builder(this)
                .setView(viewCustom)
                .setPositiveButton("Entendido", null)
                .show();
    }
}
