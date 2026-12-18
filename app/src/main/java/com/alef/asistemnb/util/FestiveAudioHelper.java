package com.alef.asistemnb.util;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Gestor centralizado de audio navideño registrado a nivel de Application.
 * Garantiza una única instancia controlada de MediaPlayer para R.raw.navidad (navidad.mp3),
 * verificando el estado del reproductor para evitar música duplicada o encimada al cerrar sesión,
 * navegar entre pantallas o recrear Activities.
 */
public class FestiveAudioHelper implements Application.ActivityLifecycleCallbacks {

    private static FestiveAudioHelper instance;

    private final Context appContext;
    private MediaPlayer mediaPlayer;
    private AudioTrack synthAudioTrack;
    private Thread synthThread;
    private boolean isPlaying = false;

    private int activeActivityCount = 0;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable periodicChimeRunnable;
    private final Runnable delayedPauseRunnable;

    private float currentVolume = 0.0f;
    private static final float TARGET_VOLUME = 0.75f; // Volumen claro y bien audible
    private static final int FADE_DURATION_MS = 1000; // Fade-in suave

    public static synchronized FestiveAudioHelper getInstance(Context context) {
        if (instance == null) {
            instance = new FestiveAudioHelper(context.getApplicationContext());
        }
        return instance;
    }

    private FestiveAudioHelper(Context context) {
        this.appContext = context.getApplicationContext();

        periodicChimeRunnable = new Runnable() {
            @Override
            public void run() {
                if (isPlaying) {
                    reproducirCascabelSutil();
                    handler.postDelayed(this, 20000 + (long) (Math.random() * 10000));
                }
            }
        };

        delayedPauseRunnable = new Runnable() {
            @Override
            public void run() {
                if (activeActivityCount <= 0) {
                    pauseAudio();
                }
            }
        };
    }

    /**
     * Registra los callbacks del ciclo de vida global de actividades en la Application.
     */
    public void initLifecycleCallbacks(Application application) {
        if (application != null) {
            application.registerActivityLifecycleCallbacks(this);
        }
    }

    @Override
    public void onActivityStarted(@NonNull Activity activity) {
        activeActivityCount++;
        handler.removeCallbacks(delayedPauseRunnable);
        startOrResume(activity);
    }

    @Override
    public void onActivityStopped(@NonNull Activity activity) {
        activeActivityCount--;
        if (activeActivityCount <= 0) {
            // Dar un tiempo de gracia de 400ms para cambios de actividad sin cortar la música
            handler.postDelayed(delayedPauseRunnable, 400);
        }
    }

    @Override public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle savedInstanceState) {}
    @Override public void onActivityResumed(@NonNull Activity activity) {}
    @Override public void onActivityPaused(@NonNull Activity activity) {}
    @Override public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle outState) {}
    @Override public void onActivityDestroyed(@NonNull Activity activity) {
        if (activeActivityCount <= 0) {
            release();
        }
    }

    /**
     * Inicia o reanuda la reproducción del audio navideño real de res/raw/navidad.mp3.
     * Garantiza que NO se cree una segunda instancia de MediaPlayer ni suene audio encimado.
     *
     * @param context Contexto de la aplicación.
     */
    public synchronized void startOrResume(Context context) {
        isPlaying = true;

        // 1. Si ya existe un MediaPlayer activo, verificar su estado y NO crear otro
        if (mediaPlayer != null) {
            try {
                if (mediaPlayer.isPlaying()) {
                    // Ya está reproduciendo de forma continua. ¡No duplicar ni reiniciar!
                    return;
                } else {
                    mediaPlayer.start();
                    aplicarFadeInMediaPlayer();
                    programarChimesPeriodicos();
                    return;
                }
            } catch (IllegalStateException e) {
                // Si el reproductor quedó en estado erróneo, liberarlo limpiamente antes de recrear
                try {
                    mediaPlayer.release();
                } catch (Exception ignored) {}
                mediaPlayer = null;
            }
        }

        // 2. Si no hay MediaPlayer activo, intentar cargarlo desde res/raw/navidad.mp3
        boolean reproduccionRealExitosa = false;

        try {
            int rawId = appContext.getResources().getIdentifier("navidad", "raw", appContext.getPackageName());
            if (rawId == 0) {
                rawId = appContext.getResources().getIdentifier("musica_navidad", "raw", appContext.getPackageName());
            }
            if (rawId == 0) {
                rawId = appContext.getResources().getIdentifier("villancico_ambiente", "raw", appContext.getPackageName());
            }

            if (rawId != 0) {
                mediaPlayer = MediaPlayer.create(appContext, rawId);
                if (mediaPlayer != null) {
                    mediaPlayer.setLooping(true);
                    mediaPlayer.setVolume(0.0f, 0.0f);
                    mediaPlayer.start();
                    aplicarFadeInMediaPlayer();
                    reproduccionRealExitosa = true;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            reproduccionRealExitosa = false;
        }

        // 3. Si no hay recurso raw o falla, usar sintetizador polifónico de respaldo
        if (!reproduccionRealExitosa) {
            iniciarSintetizadorPolifonicoNavideno();
        }

        programarChimesPeriodicos();
    }

    /**
     * Programar chimes periódicos de campanillas.
     */
    private void programarChimesPeriodicos() {
        handler.removeCallbacks(periodicChimeRunnable);
        handler.postDelayed(periodicChimeRunnable, 15000);
    }

    /**
     * Aplica un fade-in suave al iniciar o reanudar la música real del MediaPlayer.
     */
    private void aplicarFadeInMediaPlayer() {
        currentVolume = 0.0f;
        final int steps = 10;
        final int stepDelay = FADE_DURATION_MS / steps;

        handler.post(new Runnable() {
            @Override
            public void run() {
                if (isPlaying && mediaPlayer != null) {
                    currentVolume += TARGET_VOLUME / steps;
                    if (currentVolume > TARGET_VOLUME) currentVolume = TARGET_VOLUME;

                    try {
                        if (mediaPlayer.isPlaying()) {
                            mediaPlayer.setVolume(currentVolume, currentVolume);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                    if (currentVolume < TARGET_VOLUME) {
                        handler.postDelayed(this, stepDelay);
                    }
                }
            }
        });
    }

    /**
     * Pausa la música sólo cuando la aplicación pasa realmente a segundo plano.
     */
    public synchronized void pauseAudio() {
        isPlaying = false;
        if (mediaPlayer != null) {
            try {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.pause();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        detenerSintetizador();
        handler.removeCallbacks(periodicChimeRunnable);
    }

    public synchronized void pause() {
        // Mantenido para compatibilidad de llamadas directas en onPause
    }

    /**
     * Libera por completo los recursos de audio al destruir o cerrar la aplicación.
     */
    public synchronized void release() {
        isPlaying = false;
        handler.removeCallbacks(delayedPauseRunnable);
        handler.removeCallbacks(periodicChimeRunnable);
        detenerSintetizador();

        if (mediaPlayer != null) {
            try {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.stop();
                }
                mediaPlayer.release();
            } catch (Exception e) {
                e.printStackTrace();
            }
            mediaPlayer = null;
        }
        instance = null;
    }

    /**
     * Sintetizador Polifónico Navideño en Java de respaldo (PCM 16-bit a 44100 Hz).
     */
    private void iniciarSintetizadorPolifonicoNavideno() {
        if (synthThread != null && synthThread.isAlive()) return;

        synthThread = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    int sampleRate = 44100;
                    int minBufferSize = AudioTrack.getMinBufferSize(
                            sampleRate,
                            AudioFormat.CHANNEL_OUT_MONO,
                            AudioFormat.ENCODING_PCM_16BIT
                    );

                    synthAudioTrack = new AudioTrack(
                            AudioManager.STREAM_MUSIC,
                            sampleRate,
                            AudioFormat.CHANNEL_OUT_MONO,
                            AudioFormat.ENCODING_PCM_16BIT,
                            Math.max(minBufferSize, 8192),
                            AudioTrack.MODE_STREAM
                    );

                    synthAudioTrack.play();

                    double[] melFreqs = new double[]{
                            392.00, 440.00, 392.00, 329.63,
                            392.00, 440.00, 392.00, 329.63,
                            587.33, 587.33, 493.88,
                            523.25, 523.25, 392.00,
                            440.00, 440.00, 523.25, 493.88, 440.00,
                            392.00, 440.00, 392.00, 329.63,
                            587.33, 587.33, 698.46, 587.33, 493.88,
                            523.25, 659.25, 523.25, 392.00, 329.63, 392.00, 349.23, 293.66, 261.63
                    };

                    int[] duraciones = new int[]{
                            600, 300, 600, 900,
                            600, 300, 600, 900,
                            800, 400, 1000,
                            800, 400, 1000,
                            600, 300, 500, 400, 400,
                            600, 300, 600, 900,
                            600, 300, 500, 400, 400,
                            600, 300, 600, 600, 300, 500, 400, 400, 1200
                    };

                    double[][] acordesPad = new double[][]{
                            {130.81, 196.00},
                            {130.81, 196.00},
                            {146.83, 220.00},
                            {130.81, 196.00},
                            {174.61, 220.00},
                            {130.81, 196.00},
                            {146.83, 220.00},
                            {130.81, 196.00}
                    };

                    int noteIndex = 0;
                    long fadeStartTime = System.currentTimeMillis();

                    while (isPlaying && !Thread.currentThread().isInterrupted()) {
                        int idx = noteIndex % melFreqs.length;
                        double freqMel = melFreqs[idx];
                        int durMs = duraciones[idx];

                        double[] chord = acordesPad[(idx / 4) % acordesPad.length];
                        double freqPad1 = chord[0];
                        double freqPad2 = chord[1];

                        noteIndex++;

                        int numSamples = (int) (sampleRate * (durMs / 1000.0));
                        short[] buffer = new short[numSamples];

                        long elapsed = System.currentTimeMillis() - fadeStartTime;
                        float fadeFactor = Math.min(1.0f, (float) elapsed / FADE_DURATION_MS);

                        for (int i = 0; i < numSamples; i++) {
                            double t = (double) i / sampleRate;

                            double envMel = Math.exp(-i / (sampleRate * 0.35));
                            double attack = Math.min(1.0, i / (sampleRate * 0.015));
                            double sampleMel = (0.50 * Math.sin(2 * Math.PI * freqMel * t) +
                                                0.25 * Math.sin(2 * Math.PI * freqMel * 2 * t) +
                                                0.15 * Math.sin(2 * Math.PI * freqMel * 3 * t) +
                                                0.10 * Math.sin(2 * Math.PI * freqMel * 4 * t)) * envMel * attack;

                            double envPad = Math.exp(-i / (sampleRate * 0.60));
                            double samplePad1 = Math.sin(2 * Math.PI * freqPad1 * t) * envPad * 0.25;
                            double samplePad2 = Math.sin(2 * Math.PI * freqPad2 * t) * envPad * 0.20;

                            double mix = (0.60 * sampleMel + samplePad1 + samplePad2) * fadeFactor;
                            buffer[i] = (short) (mix * 4800);
                        }

                        if (synthAudioTrack != null && synthAudioTrack.getPlayState() == AudioTrack.PLAYSTATE_PLAYING) {
                            synthAudioTrack.write(buffer, 0, buffer.length);
                        }

                        Thread.sleep(durMs);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
        synthThread.start();
    }

    /**
     * Detiene de forma segura el sintetizador de respaldo.
     */
    private void detenerSintetizador() {
        try {
            if (synthThread != null) {
                synthThread.interrupt();
                synthThread = null;
            }
            if (synthAudioTrack != null) {
                if (synthAudioTrack.getPlayState() == AudioTrack.PLAYSTATE_PLAYING) {
                    synthAudioTrack.stop();
                }
                synthAudioTrack.release();
                synthAudioTrack = null;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Reproduce un destello de campanillas/cascabeles navideños de muy bajo volumen.
     */
    private void reproducirCascabelSutil() {
        if (!isPlaying) return;
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    int sampleRate = 44100;
                    double[] chimeFreqs = new double[]{2093.0, 2637.0, 3135.0};
                    int durMs = 180;
                    int numSamples = (int) (sampleRate * (durMs / 1000.0));

                    AudioTrack chimeTrack = new AudioTrack(
                            AudioManager.STREAM_MUSIC,
                            sampleRate,
                            AudioFormat.CHANNEL_OUT_MONO,
                            AudioFormat.ENCODING_PCM_16BIT,
                            numSamples * 2,
                            AudioTrack.MODE_STATIC
                    );

                    short[] buffer = new short[numSamples];
                    for (int f = 0; f < chimeFreqs.length; f++) {
                        double freq = chimeFreqs[f];
                        for (int i = 0; i < numSamples; i++) {
                            double t = (double) i / sampleRate;
                            double env = Math.exp(-i / (sampleRate * 0.05));
                            double sample = (0.7 * Math.sin(2 * Math.PI * freq * t) + 0.3 * Math.sin(2 * Math.PI * freq * 2 * t)) * env;
                            buffer[i] += (short) (sample * 1400);
                        }
                    }

                    chimeTrack.write(buffer, 0, buffer.length);
                    chimeTrack.play();
                    Thread.sleep(durMs + 100);
                    chimeTrack.stop();
                    chimeTrack.release();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }
}
