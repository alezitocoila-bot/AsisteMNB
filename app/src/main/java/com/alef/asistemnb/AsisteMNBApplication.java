package com.alef.asistemnb;

import android.app.Application;

import com.alef.asistemnb.util.FestiveAudioHelper;

/**
 * Clase Application principal de la aplicación AsisteMNB.
 * Inicializa los gestores compartidos a nivel de aplicación para garantizar
 * la reproducción continua e ininterrumpida de la música navideña (R.raw.navidad)
 * durante la navegación entre el menú y todos los módulos.
 */
public class AsisteMNBApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        // Inicializar el gestor de audio navideño registrado en el ciclo de vida global
        FestiveAudioHelper.getInstance(this).initLifecycleCallbacks(this);
    }
}
