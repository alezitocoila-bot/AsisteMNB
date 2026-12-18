package com.alef.asistemnb;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Pantalla de bienvenida (Splash Screen) para la aplicación AsisteMNB.
 * Permanece en pantalla durante 2.5 segundos y verifica el estado de la sesión
 * en SharedPreferences para redirigir al Login o al Menú Principal.
 */
public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_TIME_OUT = 2500; // 2.5 segundos
    private static final String PREF_NAME = "AsisteMNBPrefs";
    private static final String KEY_SESION_ACTIVA = "sesion_activa";
    private static final String KEY_USUARIO_NOMBRE = "usuario_nombre";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Usar Handler y Looper para el retardo de 2.5 segundos
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                // Revisar el estado de la sesión guardado en SharedPreferences
                SharedPreferences preferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
                boolean sesionActiva = preferences.getBoolean(KEY_SESION_ACTIVA, false);

                Intent intent;
                if (sesionActiva) {
                    // Si la sesión está activa, ir al menú principal
                    intent = new Intent(SplashActivity.this, MenuActivity.class);
                    String usuario = preferences.getString(KEY_USUARIO_NOMBRE, "");
                    intent.putExtra("nombre_usuario", usuario);
                } else {
                    // Si la sesión no está activa, ir al login
                    intent = new Intent(SplashActivity.this, LoginActivity.class);
                }

                startActivity(intent);
                finish(); // Cerrar el SplashActivity
            }
        }, SPLASH_TIME_OUT);
    }

    @Override
    protected void onResume() {
        super.onResume();
        com.alef.asistemnb.util.FestiveAudioHelper.getInstance(this).startOrResume(this);
    }

    @Override
    protected void onPause() {
        super.onPause();
        com.alef.asistemnb.util.FestiveAudioHelper.getInstance(this).pause();
    }
}
