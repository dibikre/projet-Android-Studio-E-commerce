package com.estem.projetrecapcours;

import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.estem.projetrecapcours.contrats.FormateurDate;
import com.estem.projetrecapcours.contrats.SourceArticles;
import com.estem.projetrecapcours.controleur.ControleurAccueil;
import com.estem.projetrecapcours.controleur.ControleurDetailProduit;
import com.estem.projetrecapcours.modele.Article;
import com.estem.projetrecapcours.services.ConstructeurHtmlYoutube;
import com.estem.projetrecapcours.services.FormateurDateFrancais;
import com.estem.projetrecapcours.services.FournisseurArticlesSimules;
import com.estem.projetrecapcours.services.GestionnaireInteractionsProduits;
import com.estem.projetrecapcours.vue.AfficheurDetailProduit;
import com.estem.projetrecapcours.vue.AnimateurParticulesAction;
import com.estem.projetrecapcours.vue.ConfigureurLecteurYoutube;
import com.estem.projetrecapcours.vue.DialogueCommentaire;
import com.estem.projetrecapcours.vue.PartageProduit;

/**
 * Ecran detail produit conforme a DESIGN.md : partage, likes/dislikes synchronises,
 * lecteur YouTube 16:9, apercu, caracteristiques et commentaires avec bouton fixe.
 */
public class ActiviteDetailProduit extends AppCompatActivity {

    private ControleurDetailProduit controleurDetail;
    private AfficheurDetailProduit afficheurDetail;
    private GestionnaireInteractionsProduits gestionnaireInteractions;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detail_produit);
        appliquerMargesSysteme();

        findViewById(R.id.bouton_retour).setOnClickListener(vue -> finish());

        gestionnaireInteractions = GestionnaireInteractionsProduits.obtenirInstance();
        controleurDetail = creerControleurDetail();
        String identifiant = getIntent().getStringExtra(ControleurAccueil.CLE_IDENTIFIANT_ARTICLE);
        if (!controleurDetail.chargerProduit(identifiant)) {
            finish();
            return;
        }

        Article article = controleurDetail.obtenirArticleActif();
        actualiserInteractions(article);
        configurerActions(article);
    }

    private void appliquerMargesSysteme() {
        View vueRacine = findViewById(R.id.detail_main);
        ViewCompat.setOnApplyWindowInsetsListener(vueRacine, (vue, marges) -> {
            Insets barresSysteme = marges.getInsets(WindowInsetsCompat.Type.systemBars());
            vue.setPadding(
                    barresSysteme.left,
                    barresSysteme.top,
                    barresSysteme.right,
                    barresSysteme.bottom
            );
            return marges;
        });
    }

    private ControleurDetailProduit creerControleurDetail() {
        FormateurDate formateurDate = new FormateurDateFrancais(getString(R.string.date_inconnue));
        SourceArticles sourceArticles = new FournisseurArticlesSimules(formateurDate);
        afficheurDetail = new AfficheurDetailProduit(findViewById(R.id.detail_main));
        ConfigureurLecteurYoutube lecteurYoutube = new ConfigureurLecteurYoutube(
                findViewById(R.id.lecteur_video_youtube),
                findViewById(R.id.texte_video_indisponible),
                new ConstructeurHtmlYoutube()
        );
        return new ControleurDetailProduit(sourceArticles, afficheurDetail, lecteurYoutube);
    }

    private void configurerActions(Article article) {
        findViewById(R.id.bouton_partager_detail).setOnClickListener(
                vue -> PartageProduit.partager(this, article)
        );

        View iconeLike = findViewById(R.id.icone_like_detail);
        View iconeDislike = findViewById(R.id.icone_dislike_detail);

        findViewById(R.id.bouton_like_detail).setOnClickListener(vue -> {
            boolean devientAime = gestionnaireInteractions.basculerLike(article.obtenirIdentifiant());
            actualiserInteractions(article);
            if (devientAime) {
                AnimateurParticulesAction.animerLike(iconeLike);
            }
        });

        findViewById(R.id.bouton_dislike_detail).setOnClickListener(vue -> {
            boolean devientDesapprouve = gestionnaireInteractions.basculerDislike(article.obtenirIdentifiant());
            actualiserInteractions(article);
            if (devientDesapprouve) {
                AnimateurParticulesAction.animerDislike(iconeDislike);
            }
        });

        findViewById(R.id.bouton_ajouter_commentaire_detail).setOnClickListener(vue ->
                DialogueCommentaire.afficher(
                        this,
                        article,
                        gestionnaireInteractions,
                        () -> actualiserInteractions(article)
                )
        );
    }

    private void actualiserInteractions(Article article) {
        if (afficheurDetail != null && article != null) {
            afficheurDetail.afficherInteractions(
                    gestionnaireInteractions.obtenirEtat(article.obtenirIdentifiant())
            );
        }
    }

    @Override
    protected void onPause() {
        if (controleurDetail != null) {
            controleurDetail.mettreEnPause();
        }
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (controleurDetail != null) {
            controleurDetail.reprendre();
            actualiserInteractions(controleurDetail.obtenirArticleActif());
        }
    }

    @Override
    protected void onDestroy() {
        if (controleurDetail != null) {
            controleurDetail.libererRessources();
        }
        super.onDestroy();
    }
}
