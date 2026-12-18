package com.alef.asistemnb.util;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.Choreographer;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.Random;

/**
 * Vista personalizada ultraligera para simulación de nieve dorada animada con copos brillantes.
 *
 * Características:
 * - 75 copos con variación de tamaño (pequeños, medianos y grandes prominentes).
 * - Balanceo horizontal oscilatorio suave (movimiento pendular de caída natural).
 * - Destello/parpadeo luminoso dinámico (#FFF176, #FFD54F, #FFC107, #FFECB3).
 * - Rayos de destello en estrella de 4 puntos para copos grandes.
 * - Paso transparente de eventos táctiles (clickable=false, onTouchEvent retorna false).
 * - Control de ciclo de vida (pauseAnimation/resumeAnimation) para óptimo rendimiento a 60fps.
 */
public class GoldenSnowView extends View implements Choreographer.FrameCallback {

    private static final int NUM_PARTICLES = 75;
    private final Particle[] particles = new Particle[NUM_PARTICLES];
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint starPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Random random = new Random();

    private boolean isRunning = false;
    private long lastTimeMs = 0;

    // Colores cálidos y destellantes dorados navideños
    private static final int[] GOLD_COLORS = new int[]{
            0xFFFF176, // Limón dorado brillante
            0xFFFFD54F, // Dorado cálido
            0xFFFFC107, // Ámbar intenso
            0xFFFFECB3, // Champaña destellante
            0xFFFFFFFF  // Blanco destello puro
    };

    public GoldenSnowView(Context context) {
        super(context);
        init();
    }

    public GoldenSnowView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public GoldenSnowView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        paint.setStyle(Paint.Style.FILL);

        starPaint.setStyle(Paint.Style.STROKE);
        starPaint.setStrokeWidth(1.2f);

        for (int i = 0; i < NUM_PARTICLES; i++) {
            particles[i] = new Particle();
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        // Ningún toque es interceptado por la nieve dorada
        return false;
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w > 0 && h > 0) {
            for (Particle p : particles) {
                p.reset(w, h, true);
            }
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int width = getWidth();
        int height = getHeight();

        if (width <= 0 || height <= 0) return;

        long now = SystemClock.uptimeMillis();
        float delta = (lastTimeMs == 0) ? 0.016f : (now - lastTimeMs) / 1000f;
        if (delta > 0.05f) delta = 0.05f; // Evitar saltos de cuadro
        lastTimeMs = now;

        for (Particle p : particles) {
            p.update(delta, width, height);

            // Ajustar alfa dinámico según destello de parpadeo
            int alphaInt = (int) (p.alpha * p.sparkleFactor * 255);
            if (alphaInt < 30) alphaInt = 30;
            if (alphaInt > 255) alphaInt = 255;

            paint.setColor(p.color);
            paint.setAlpha(alphaInt);

            // Dibujar cuerpo circular del copo
            canvas.drawCircle(p.x, p.y, p.radius, paint);

            // Para copos grandes, dibujar un destello de estrella de 4 puntos
            if (p.radius > 6.5f && p.sparkleFactor > 0.7f) {
                starPaint.setColor(p.color);
                starPaint.setAlpha((int) (alphaInt * 0.75f));

                float rayLen = p.radius * 1.8f;
                canvas.drawLine(p.x - rayLen, p.y, p.x + rayLen, p.y, starPaint);
                canvas.drawLine(p.x, p.y - rayLen, p.x, p.y + rayLen, starPaint);
            }
        }

        if (isRunning) {
            Choreographer.getInstance().postFrameCallback(this);
        }
    }

    @Override
    public void doFrame(long frameTimeNanos) {
        if (isRunning) {
            invalidate();
        }
    }

    /**
     * Inicia o reanuda la animación de lluvia de nieve dorada.
     */
    public void resumeAnimation() {
        if (!isRunning) {
            isRunning = true;
            lastTimeMs = SystemClock.uptimeMillis();
            Choreographer.getInstance().postFrameCallback(this);
        }
    }

    /**
     * Pausa la animación de nieve dorada para conservar batería en segundo plano.
     */
    public void pauseAnimation() {
        isRunning = false;
        Choreographer.getInstance().removeFrameCallback(this);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        resumeAnimation();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        pauseAnimation();
    }

    /**
     * Estructura que representa un copo de nieve dorada individual con física de caída,
     * balanceo horizontal y destellos luminosos.
     */
    private class Particle {
        float x;
        float y;
        float radius;
        float speedY;
        float speedX;
        float swayPhase;
        float swayFrequency;
        float swayAmplitude;
        float alpha;

        float sparklePhase;
        float sparkleSpeed;
        float sparkleFactor;
        int color;

        void reset(int width, int height, boolean randomY) {
            x = random.nextFloat() * width;
            y = randomY ? random.nextFloat() * height : -30f;

            // Gran variedad de tamaños: pequeños (2.5 - 4.5), medianos (4.5 - 6.5), grandes (6.5 - 9.5)
            radius = 2.5f + random.nextFloat() * 7.0f;

            speedY = 35f + random.nextFloat() * 65f; // Velocidad suave
            speedX = -10f + random.nextFloat() * 20f;

            swayPhase = random.nextFloat() * 6.28f;
            swayFrequency = 1.5f + random.nextFloat() * 2.5f;
            swayAmplitude = 8f + random.nextFloat() * 16f;

            alpha = 0.55f + random.nextFloat() * 0.45f;

            sparklePhase = random.nextFloat() * 6.28f;
            sparkleSpeed = 2f + random.nextFloat() * 4f;
            sparkleFactor = 1f;

            color = GOLD_COLORS[random.nextInt(GOLD_COLORS.length)];
        }

        void update(float delta, int width, int height) {
            swayPhase += delta * swayFrequency;
            sparklePhase += delta * sparkleSpeed;

            // Parpadeo destellante entre 0.5 y 1.0
            sparkleFactor = (float) (0.75 + 0.25 * Math.sin(sparklePhase));

            y += speedY * delta;
            x += (speedX + Math.sin(swayPhase) * swayAmplitude) * delta;

            if (y > height + 35f || x < -40f || x > width + 40f) {
                reset(width, height, false);
            }
        }
    }
}
