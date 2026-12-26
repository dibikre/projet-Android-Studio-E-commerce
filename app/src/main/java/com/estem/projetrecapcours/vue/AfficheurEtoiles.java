package com.estem.projetrecapcours.vue;

import android.view.View;
import android.widget.ImageView;

import com.estem.projetrecapcours.R;

/**
 * Affiche une note sur 5 etoiles ou masque le conteneur si la note est absente (< 0).
 */
public final class AfficheurEtoiles {

    private AfficheurEtoiles() {
        // Utilitaire statique
    }

    public static void afficher(View conteneur, ImageView[] etoiles, float noteSurCinq) {
        if (conteneur == null || etoiles == null) {
            return;
        }
        if (noteSurCinq < 0f) {
            conteneur.setVisibility(View.GONE);
            return;
        }
        conteneur.setVisibility(View.VISIBLE);
        int etoilesPleines = Math.max(0, Math.min(5, Math.round(noteSurCinq)));
        conteneur.setContentDescription(
                conteneur.getContext().getString(R.string.description_note, noteSurCinq)
        );
        for (int i = 0; i < etoiles.length; i++) {
            if (etoiles[i] != null) {
                etoiles[i].setImageResource(
                        i < etoilesPleines ? R.drawable.icone_etoile_pleine : R.drawable.icone_etoile_vide
                );
            }
        }
    }
}
