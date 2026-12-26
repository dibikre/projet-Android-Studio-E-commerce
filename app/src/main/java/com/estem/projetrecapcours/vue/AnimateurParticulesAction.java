package com.estem.projetrecapcours.vue;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewGroupOverlay;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Random;

/**
 * Declenche des animations d'eclatement multicolore pour Like et de recul avec
 * particules sobres pour Dislike via l'overlay de la vue racine.
 * Responsabilite unique : animer le retour visuel des boutons d'interaction.
 */
public final class AnimateurParticulesAction {

    private static final int[] COULEURS_LIKE = {
            0xFFE53935, // rouge
            0xFFFF9800, // orange
            0xFFFFD600, // jaune
            0xFF26A69A, // turquoise
            0xFF3F51B5, // indigo
            0xFFEC407A, // rose
            0xFFAB47BC, // violet
            0xFF00BCD4  // cyan
    };

    private static final int[] COULEURS_DISLIKE = {
            0xFF0B1F52, // bleu marine
            0xFF455A64, // ardoise foncee
            0xFF78909C, // gris bleu
            0xFF90A4AE, // gris clair
            0xFF5C6BC0, // bleu sourd
            0xFF7986CB  // indigo doux
    };

    private static final Random ALEATOIRE = new Random();

    private AnimateurParticulesAction() {
        // Utilitaire statique
    }

    public static void animerLike(View iconeCoeur, View vueRacineAnimation) {
        animerRebondCoeur(iconeCoeur);
        lancerParticules(iconeCoeur, vueRacineAnimation, COULEURS_LIKE, 16, false);
    }

    public static void animerDislike(View iconePouce, View vueRacineAnimation) {
        animerSecoussePouce(iconePouce);
        lancerParticules(iconePouce, vueRacineAnimation, COULEURS_DISLIKE, 10, true);
    }

    private static void animerRebondCoeur(View icone) {
        icone.animate().cancel();
        icone.setScaleX(0.75f);
        icone.setScaleY(0.75f);
        icone.animate()
                .scaleX(1.38f)
                .scaleY(1.38f)
                .setDuration(170)
                .setInterpolator(new OvershootInterpolator(2.2f))
                .withEndAction(() -> icone.animate()
                        .scaleX(1.0f)
                        .scaleY(1.0f)
                        .setDuration(180)
                        .setInterpolator(new DecelerateInterpolator())
                        .start())
                .start();
    }

    private static void animerSecoussePouce(View icone) {
        float densite = icone.getResources().getDisplayMetrics().density;
        icone.animate().cancel();
        icone.setRotation(0f);
        icone.setTranslationY(0f);
        icone.animate()
                .scaleX(1.24f)
                .scaleY(1.24f)
                .translationY(4f * densite)
                .rotation(-18f)
                .setDuration(130)
                .withEndAction(() -> icone.animate()
                        .rotation(12f)
                        .translationY(1f * densite)
                        .setDuration(110)
                        .withEndAction(() -> icone.animate()
                                .scaleX(1.0f)
                                .scaleY(1.0f)
                                .rotation(0f)
                                .translationY(0f)
                                .setDuration(140)
                                .setInterpolator(new DecelerateInterpolator())
                                .start())
                        .start())
                .start();
    }

    private static void lancerParticules(
            View vueOrigine,
            View vueRacine,
            int[] palette,
            int nombre,
            boolean graviteVersBas
    ) {
        if (!(vueRacine instanceof ViewGroup) || !vueOrigine.isAttachedToWindow()) {
            return;
        }
        ViewGroup racine = (ViewGroup) vueRacine;
        ViewGroupOverlay superposition = racine.getOverlay();

        int[] posOrigine = new int[2];
        int[] posRacine = new int[2];
        vueOrigine.getLocationOnScreen(posOrigine);
        racine.getLocationOnScreen(posRacine);

        float centreX = (posOrigine[0] - posRacine[0]) + (vueOrigine.getWidth() / 2f);
        float centreY = (posOrigine[1] - posRacine[1]) + (vueOrigine.getHeight() / 2f);
        float densite = vueOrigine.getResources().getDisplayMetrics().density;

        for (int i = 0; i < nombre; i++) {
            float angle;
            if (graviteVersBas) {
                angle = (float) Math.toRadians(20 + (140f * i / Math.max(1, nombre - 1)) + ALEATOIRE.nextInt(18) - 9);
            } else {
                angle = (float) ((2.0 * Math.PI * i / nombre) + ((ALEATOIRE.nextFloat() - 0.5f) * 0.35));
            }
            float distance = (graviteVersBas ? (28f + ALEATOIRE.nextFloat() * 24f) : (36f + ALEATOIRE.nextFloat() * 32f)) * densite;
            float rayon = (2.8f + ALEATOIRE.nextFloat() * 2.6f) * densite;
            int couleur = palette[i % palette.length];
            boolean estCarre = (!graviteVersBas && i % 3 == 0);

            DrawableParticule particule = new DrawableParticule(couleur, rayon, estCarre);
            int tailleBoite = (int) Math.ceil(rayon * 3f);
            particule.setBounds(
                    (int) (centreX - tailleBoite / 2f),
                    (int) (centreY - tailleBoite / 2f),
                    (int) (centreX + tailleBoite / 2f),
                    (int) (centreY + tailleBoite / 2f)
            );
            superposition.add(particule);

            long duree = graviteVersBas
                    ? (440 + ALEATOIRE.nextInt(120))
                    : (500 + ALEATOIRE.nextInt(180));
            float gravite = graviteVersBas ? (22f * densite) : (10f * densite);
            float dxFinal = (float) Math.cos(angle) * distance;
            float dyFinal = (float) Math.sin(angle) * distance;

            ValueAnimator animateur = ValueAnimator.ofFloat(0f, 1f);
            animateur.setDuration(duree);
            animateur.setInterpolator(new DecelerateInterpolator(1.3f));
            animateur.addUpdateListener(animation -> {
                float p = (float) animation.getAnimatedValue();
                float x = centreX + dxFinal * p;
                float y = centreY + dyFinal * p + gravite * p * p;
                float alpha = Math.max(0f, 1f - (p * p));
                float echelle = 1f - (0.45f * p);

                particule.setAlpha((int) (alpha * 255));
                particule.definirEchelle(echelle);
                particule.definirAngle(p * (estCarre ? 190f : 0f));
                particule.setBounds(
                        (int) (x - tailleBoite / 2f),
                        (int) (y - tailleBoite / 2f),
                        (int) (x + tailleBoite / 2f),
                        (int) (y + tailleBoite / 2f)
                );
            });
            animateur.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    superposition.remove(particule);
                }
            });
            animateur.start();
        }
    }

    private static final class DrawableParticule extends Drawable {

        private final Paint pinceau = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float rayonBase;
        private final boolean estCarre;
        private float echelle = 1f;
        private float angle = 0f;

        DrawableParticule(int couleur, float rayonBase, boolean estCarre) {
            this.pinceau.setColor(couleur);
            this.pinceau.setStyle(Paint.Style.FILL);
            this.rayonBase = rayonBase;
            this.estCarre = estCarre;
        }

        void definirEchelle(float nouvelleEchelle) {
            this.echelle = nouvelleEchelle;
            invalidateSelf();
        }

        void definirAngle(float nouvelAngle) {
            this.angle = nouvelAngle;
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            Rect limites = getBounds();
            float cx = limites.exactCenterX();
            float cy = limites.exactCenterY();
            float r = rayonBase * echelle;

            canvas.save();
            canvas.rotate(angle, cx, cy);
            if (estCarre) {
                canvas.drawRoundRect(cx - r, cy - r, cx + r, cy + r, r * 0.35f, r * 0.35f, pinceau);
            } else {
                canvas.drawCircle(cx, cy, r, pinceau);
            }
            canvas.restore();
        }

        @Override
        public void setAlpha(int alpha) {
            pinceau.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(@Nullable ColorFilter colorFilter) {
            pinceau.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
