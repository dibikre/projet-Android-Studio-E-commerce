package com.estem.projetrecapcours.vue;

import android.content.Context;
import android.content.Intent;

import com.estem.projetrecapcours.R;
import com.estem.projetrecapcours.modele.Article;

/**
 * Ouvre la feuille de partage Android avec le nom, le prix et le lien MicroMagma reel du produit.
 */
public final class PartageProduit {

    private PartageProduit() {
        // Utilitaire statique
    }

    public static void partager(Context contexte, Article article) {
        if (contexte == null || article == null) {
            return;
        }
        String message = contexte.getString(
                R.string.partage_texte_produit,
                article.obtenirTitre(),
                article.obtenirPrix()
        );
        if (!article.obtenirUrlProduit().isEmpty()) {
            message = message + "\n" + article.obtenirUrlProduit();
        }
        Intent intention = new Intent(Intent.ACTION_SEND);
        intention.setType("text/plain");
        intention.putExtra(Intent.EXTRA_SUBJECT, article.obtenirTitre());
        intention.putExtra(Intent.EXTRA_TEXT, message);
        contexte.startActivity(Intent.createChooser(
                intention,
                contexte.getString(R.string.partage_titre_choix)
        ));
    }
}
