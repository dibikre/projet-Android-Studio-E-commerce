package com.estem.projetrecapcours;

import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.estem.projetrecapcours.controleur.ControleurAccueil;
import com.estem.projetrecapcours.controleur.ControleurDetailProduit;
import com.estem.projetrecapcours.modele.Article;
import com.estem.projetrecapcours.services.ConstructeurHtmlYoutube;
import com.estem.projetrecapcours.services.FournisseurArticlesMicromagma;
import com.estem.projetrecapcours.services.GestionnaireInteractionsProduits;
import com.estem.projetrecapcours.services.ParseurMicromagma.AvisMicromagma;
import com.estem.projetrecapcours.vue.AfficheurDetailProduit;
import com.estem.projetrecapcours.vue.AnimateurParticulesAction;
import com.estem.projetrecapcours.vue.ConfigureurLecteurYoutube;
import com.estem.projetrecapcours.vue.DialogueCommentaire;
import com.estem.projetrecapcours.vue.PartageProduit;

import java.util.ArrayList;
import java.util.List;

/**
 * Ecran detail produit alimente par l'API MicroMagma.
 */
public class ActiviteDetailProduit extends AppCompatActivity {

    private ControleurDetailProduit controleurDetail;
    private AfficheurDetailProduit afficheurDetail;
    private GestionnaireInteractionsProduits gestionnaireInteractions;
    private List<AvisMicromagma> avisMicromagmaCharges = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detail_produit);
        appliquerMargesSysteme();

        findViewById(R.id.bouton_retour).setOnClickListener(vue -> finish());

        gestionnaireInteractions = GestionnaireInteractionsProduits.obtenirInstance(this);
        controleurDetail = creerControleurDetail();
        String identifiant = getIntent().getStringExtra(ControleurAccueil.CLE_IDENTIFIANT_ARTICLE);
        boolean trouve = controleurDetail.chargerProduit(identifiant, (articleEnrichi, avis) -> {
            avisMicromagmaCharges = avis != null ? avis : new ArrayList<>();
            actualiserInteractions(articleEnrichi);
        });
        if (!trouve) {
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
        FournisseurArticlesMicromagma sourceMicromagma = FournisseurArticlesMicromagma.obtenirInstance();
        afficheurDetail = new AfficheurDetailProduit(findViewById(R.id.detail_main));
        ConfigureurLecteurYoutube lecteurYoutube = new ConfigureurLecteurYoutube(
                findViewById(R.id.lecteur_video_youtube),
                findViewById(R.id.texte_video_indisponible),
                new ConstructeurHtmlYoutube()
        );
        return new ControleurDetailProduit(sourceMicromagma, afficheurDetail, lecteurYoutube);
    }

    private void configurerActions(Article articleInitial) {
        findViewById(R.id.bouton_partager_detail).setOnClickListener(
                vue -> PartageProduit.partager(this, controleurDetail.obtenirArticleActif())
        );

        View iconeLike = findViewById(R.id.icone_like_detail);
        View iconeDislike = findViewById(R.id.icone_dislike_detail);

        findViewById(R.id.bouton_like_detail).setOnClickListener(vue -> {
            Article actif = controleurDetail.obtenirArticleActif();
            boolean devientAime = gestionnaireInteractions.basculerLike(actif.obtenirIdentifiant());
            actualiserInteractions(actif);
            if (devientAime) {
                AnimateurParticulesAction.animerLike(iconeLike);
            }
        });

        findViewById(R.id.bouton_dislike_detail).setOnClickListener(vue -> {
            Article actif = controleurDetail.obtenirArticleActif();
            boolean devientDesapprouve = gestionnaireInteractions.basculerDislike(actif.obtenirIdentifiant());
            actualiserInteractions(actif);
            if (devientDesapprouve) {
                AnimateurParticulesAction.animerDislike(iconeDislike);
            }
        });

        findViewById(R.id.bouton_ajouter_commentaire_detail).setOnClickListener(vue -> {
            Article actif = controleurDetail.obtenirArticleActif();
            DialogueCommentaire.afficher(
                    this,
                    actif != null ? actif : articleInitial,
                    gestionnaireInteractions,
                    () -> actualiserInteractions(controleurDetail.obtenirArticleActif())
            );
        });
    }

    private void actualiserInteractions(Article article) {
        if (afficheurDetail != null && article != null) {
            afficheurDetail.afficherInteractions(
                    gestionnaireInteractions.obtenirEtat(article.obtenirIdentifiant()),
                    avisMicromagmaCharges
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
