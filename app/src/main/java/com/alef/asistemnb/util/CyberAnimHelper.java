package com.alef.asistemnb.util;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;

/**
 * Utilidad para la ejecución de animaciones fluidas, entradas de interfaz,
 * efectos de pulso táctil y balanceos festivos navideños.
 */
public class CyberAnimHelper {

    /**
     * Aplica la animación de entrada con aparición progresiva y suave del contenedor principal.
     *
     * @param rootLayout        Contenedor principal a animar.
     * @param flashOverlayView  Capa opcional para destellos de barrido (opcional).
     */
    public static void aplicarEntradaCyberGlow(final View rootLayout, final View flashOverlayView) {
        if (rootLayout != null) {
            rootLayout.setAlpha(0f);
            rootLayout.setTranslationY(20f);
            rootLayout.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(420)
                    .setInterpolator(new AccelerateDecelerateInterpolator())
                    .start();
        }

        if (flashOverlayView != null) {
            flashOverlayView.setAlpha(0.85f);
            flashOverlayView.setTranslationX(-1000f);
            flashOverlayView.setVisibility(View.VISIBLE);

            flashOverlayView.animate()
                    .translationX(1200f)
                    .alpha(0f)
                    .setDuration(450)
                    .setInterpolator(new AccelerateDecelerateInterpolator())
                    .setListener(new AnimatorListenerAdapter() {
                        @Override
                        public void onAnimationEnd(Animator animation) {
                            flashOverlayView.setVisibility(View.GONE);
                        }
                    })
                    .start();
        }
    }

    /**
     * Aplica un pulso y escala elástica suave al presionar un botón o elemento interactivo.
     *
     * @param view Vista que recibe el toque.
     */
    public static void aplicarPulsoBoton(View view) {
        if (view == null) return;
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(view, "scaleX", 1f, 0.94f, 1.02f, 1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(view, "scaleY", 1f, 0.94f, 1.02f, 1f);
        scaleX.setDuration(220).start();
        scaleY.setDuration(220).start();
    }

    /**
     * Aplica un balanceo pendular suave (±6 grados) para adornos, regalos e íconos navideños.
     *
     * @param view Vista del adorno navideño.
     */
    public static void aplicarBalanceoNavideno(View view) {
        if (view == null) return;
        ObjectAnimator rotation = ObjectAnimator.ofFloat(view, "rotation", -6f, 6f);
        rotation.setDuration(1800);
        rotation.setRepeatCount(ValueAnimator.INFINITE);
        rotation.setRepeatMode(ValueAnimator.REVERSE);
        rotation.setInterpolator(new AccelerateDecelerateInterpolator());
        rotation.start();
    }

    /**
     * Aplica un pulso suave de respiración/resplandor a títulos o tarjetas destacadas.
     *
     * @param view Vista a animar.
     */
    public static void aplicarRespiracionResplandor(View view) {
        if (view == null) return;
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(view, "scaleX", 1f, 1.04f, 1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(view, "scaleY", 1f, 1.04f, 1f);
        scaleX.setDuration(2200);
        scaleX.setRepeatCount(ValueAnimator.INFINITE);
        scaleX.setRepeatMode(ValueAnimator.REVERSE);
        scaleY.setDuration(2200);
        scaleY.setRepeatCount(ValueAnimator.INFINITE);
        scaleY.setRepeatMode(ValueAnimator.REVERSE);
        scaleX.start();
        scaleY.start();
    }
}
