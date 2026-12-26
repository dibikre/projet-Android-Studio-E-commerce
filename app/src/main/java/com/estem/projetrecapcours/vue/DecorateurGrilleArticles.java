package com.estem.projetrecapcours.vue;

import android.graphics.Rect;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

/**
 * Applique des marges d'ecran et un espace entre cartes uniformes dans la grille.
 */
public final class DecorateurGrilleArticles extends RecyclerView.ItemDecoration {

    private final int nombreColonnes;
    private final int espacement;
    private final int margeExterieure;

    public DecorateurGrilleArticles(int nombreColonnes, int espacement, int margeExterieure) {
        this.nombreColonnes = Math.max(1, nombreColonnes);
        this.espacement = espacement;
        this.margeExterieure = margeExterieure;
    }

    @Override
    public void getItemOffsets(
            @NonNull Rect decalages,
            @NonNull View vue,
            @NonNull RecyclerView parent,
            @NonNull RecyclerView.State etat
    ) {
        int position = parent.getChildAdapterPosition(vue);
        if (position == RecyclerView.NO_POSITION) {
            return;
        }
        int colonne = position % nombreColonnes;
        int espaceTotalInterieur = espacement * (nombreColonnes - 1);
        int largeurDisponible = (margeExterieure * 2) + espaceTotalInterieur;
        int part = largeurDisponible / nombreColonnes;

        decalages.left = margeExterieure + (colonne * (espacement - part));
        decalages.right = part - decalages.left;
        decalages.top = position < nombreColonnes ? espacement / 2 : 0;
        decalages.bottom = espacement;
    }
}
