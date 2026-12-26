package com.estem.projetrecapcours.vue;

import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;

/**
 * Animations signatures conformes a DESIGN.md :
 * - J'aime : echelle 1 -> 1.35 -> 1 en 300 ms avec OvershootInterpolator.
 * - Je n'aime pas : rotation 0 -> -15 -> 0 degres en 300 ms.
 */
public final class AnimateurParticulesAction {

    private AnimateurParticulesAction() {
        // Utilitaire statique
    }

    public static void animerLike(View iconeCoeur) {
        if (iconeCoeur == null) {
            return;
        }
        iconeCoeur.animate().cancel();
        iconeCoeur.setScaleX(1f);
        iconeCoeur.setScaleY(1f);
        iconeCoeur.animate()
                .scaleX(1.35f)
                .scaleY(1.35f)
                .setDuration(150L)
                .setInterpolator(new OvershootInterpolator())
                .withEndAction(() -> iconeCoeur.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(150L)
                        .setInterpolator(new DecelerateInterpolator())
                        .start())
                .start();
    }

    public static void animerDislike(View iconePouce) {
        if (iconePouce == null) {
            return;
        }
        iconePouce.animate().cancel();
        iconePouce.setRotation(0f);
        iconePouce.animate()
                .rotation(-15f)
                .setDuration(150L)
                .setInterpolator(new DecelerateInterpolator())
                .withEndAction(() -> iconePouce.animate()
                        .rotation(0f)
                        .setDuration(150L)
                        .setInterpolator(new DecelerateInterpolator())
                        .start())
                .start();
    }

    public static void reinitialiser(View iconeCoeur, View iconePouce) {
        if (iconeCoeur != null) {
            iconeCoeur.animate().cancel();
            iconeCoeur.setScaleX(1f);
            iconeCoeur.setScaleY(1f);
        }
        if (iconePouce != null) {
            iconePouce.animate().cancel();
            iconePouce.setRotation(0f);
        }
    }
}
