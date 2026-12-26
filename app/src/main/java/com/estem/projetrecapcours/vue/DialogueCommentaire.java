package com.estem.projetrecapcours.vue;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

import com.estem.projetrecapcours.R;
import com.estem.projetrecapcours.modele.Article;
import com.estem.projetrecapcours.services.GestionnaireInteractionsProduits;

import java.util.List;

/**
 * Affiche un popup permettant de consulter et d'ajouter des commentaires sur un produit.
 * Responsabilite unique : gerer la fenetre modale de commentaires.
 */
public final class DialogueCommentaire {

    public interface EcouteurCommentaireAjoute {
        void surCommentaireAjoute();
    }

    private DialogueCommentaire() {
        // Utilitaire statique
    }

    public static void afficher(
            Context contexte,
            Article article,
            GestionnaireInteractionsProduits gestionnaire,
            EcouteurCommentaireAjoute ecouteur
    ) {
        View vueDialogue = LayoutInflater.from(contexte).inflate(R.layout.dialogue_commentaire, null);

        TextView texteSousTitre = vueDialogue.findViewById(R.id.texte_sous_titre_produit);
        LinearLayout conteneurCommentaires = vueDialogue.findViewById(R.id.conteneur_liste_commentaires);
        TextView texteAucunCommentaire = vueDialogue.findViewById(R.id.texte_aucun_commentaire);
        EditText champCommentaire = vueDialogue.findViewById(R.id.champ_commentaire);
        View boutonAnnuler = vueDialogue.findViewById(R.id.bouton_annuler_commentaire);
        View boutonPublier = vueDialogue.findViewById(R.id.bouton_publier_commentaire);

        texteSousTitre.setText(article.obtenirTitre());

        List<String> commentaires = gestionnaire.obtenirEtat(article.obtenirIdentifiant()).obtenirCommentaires();
        if (commentaires.isEmpty()) {
            texteAucunCommentaire.setVisibility(View.VISIBLE);
        } else {
            texteAucunCommentaire.setVisibility(View.GONE);
            remplirCommentaires(contexte, conteneurCommentaires, commentaires);
            if (commentaires.size() > 3) {
                View scrollCommentaires = vueDialogue.findViewById(R.id.scroll_commentaires);
                float densite = contexte.getResources().getDisplayMetrics().density;
                scrollCommentaires.getLayoutParams().height = Math.round(180f * densite);
            }
        }

        AlertDialog dialogue = new AlertDialog.Builder(contexte)
                .setView(vueDialogue)
                .create();

        if (dialogue.getWindow() != null) {
            dialogue.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        boutonAnnuler.setOnClickListener(vue -> dialogue.dismiss());
        boutonPublier.setOnClickListener(vue -> {
            String saisie = champCommentaire.getText() != null
                    ? champCommentaire.getText().toString().trim()
                    : "";
            if (saisie.isEmpty()) {
                champCommentaire.setError(contexte.getString(R.string.commentaire_vide));
                return;
            }
            gestionnaire.ajouterCommentaire(article.obtenirIdentifiant(), saisie);
            Toast.makeText(contexte, R.string.commentaire_ajoute, Toast.LENGTH_SHORT).show();
            if (ecouteur != null) {
                ecouteur.surCommentaireAjoute();
            }
            dialogue.dismiss();
        });

        dialogue.show();
    }

    private static void remplirCommentaires(
            Context contexte,
            LinearLayout conteneur,
            List<String> commentaires
    ) {
        float densite = contexte.getResources().getDisplayMetrics().density;
        int paddingH = Math.round(12f * densite);
        int paddingV = Math.round(8f * densite);
        int margeBas = Math.round(8f * densite);
        int couleurTexte = ContextCompat.getColor(contexte, R.color.couleur_texte_corps);

        for (int i = 0; i < commentaires.size(); i++) {
            TextView bulle = new TextView(contexte);
            bulle.setText(commentaires.get(i));
            bulle.setTextColor(couleurTexte);
            bulle.setTextSize(13f);
            bulle.setBackgroundResource(R.drawable.fond_bulle_commentaire);
            bulle.setPadding(paddingH, paddingV, paddingH, paddingV);

            LinearLayout.LayoutParams parametres = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            if (i < commentaires.size() - 1) {
                parametres.bottomMargin = margeBas;
            }
            bulle.setLayoutParams(parametres);
            conteneur.addView(bulle);
        }
    }
}
