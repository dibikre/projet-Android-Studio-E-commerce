package com.estem.projetrecapcours.vue;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.estem.projetrecapcours.R;
import com.estem.projetrecapcours.modele.Article;
import com.estem.projetrecapcours.services.GestionnaireInteractionsProduits;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * Popup d'ajout de commentaire (280 caracteres max) avec MaterialAlertDialogBuilder.
 */
public final class DialogueCommentaire {

    private static final int LONGUEUR_MAX = 280;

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
        EditText champCommentaire = vueDialogue.findViewById(R.id.champ_commentaire);
        TextView texteCompteur = vueDialogue.findViewById(R.id.texte_compteur_caracteres);
        Button boutonAnnuler = vueDialogue.findViewById(R.id.bouton_annuler_commentaire);
        Button boutonPublier = vueDialogue.findViewById(R.id.bouton_publier_commentaire);

        texteSousTitre.setText(article.obtenirTitre());
        texteCompteur.setText(contexte.getString(R.string.compteur_caracteres, 0, LONGUEUR_MAX));
        boutonPublier.setEnabled(false);

        champCommentaire.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // Rien avant modification
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                int longueur = s != null ? s.length() : 0;
                boolean nonVide = s != null && !s.toString().trim().isEmpty();
                texteCompteur.setText(contexte.getString(R.string.compteur_caracteres, longueur, LONGUEUR_MAX));
                boutonPublier.setEnabled(nonVide);
            }

            @Override
            public void afterTextChanged(Editable s) {
                // Rien apres modification
            }
        });

        AlertDialog dialogue = new MaterialAlertDialogBuilder(contexte)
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
                return;
            }
            gestionnaire.ajouterCommentaire(
                    article.obtenirIdentifiant(),
                    contexte.getString(R.string.auteur_vous),
                    saisie
            );
            dialogue.dismiss();
            if (ecouteur != null) {
                ecouteur.surCommentaireAjoute();
            }
            Toast.makeText(contexte, R.string.commentaire_publie, Toast.LENGTH_SHORT).show();
        });

        dialogue.show();
    }
}
