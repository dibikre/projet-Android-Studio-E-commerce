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
import com.estem.projetrecapcours.services.ConstructeurHtmlYoutube;
import com.estem.projetrecapcours.services.FormateurDateFrancais;
import com.estem.projetrecapcours.services.FournisseurArticlesSimules;
import com.estem.projetrecapcours.vue.AfficheurDetailProduit;
import com.estem.projetrecapcours.vue.ConfigureurLecteurYoutube;

/**
 * Ecran affichant la video YouTube integree du produit et ses details en dessous.
 * Responsabilite unique : assembler la page de detail et gerer son cycle de vie Android.
 */
public class ActiviteDetailProduit extends AppCompatActivity {

    private ControleurDetailProduit controleurDetail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detail_produit);
        appliquerMargesSysteme();

        findViewById(R.id.bouton_retour).setOnClickListener(vue -> finish());

        controleurDetail = creerControleurDetail();
        String identifiant = getIntent().getStringExtra(ControleurAccueil.CLE_IDENTIFIANT_ARTICLE);
        if (!controleurDetail.chargerProduit(identifiant)) {
            finish();
        }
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
        AfficheurDetailProduit afficheurDetail = new AfficheurDetailProduit(findViewById(R.id.detail_main));
        ConfigureurLecteurYoutube lecteurYoutube = new ConfigureurLecteurYoutube(
                findViewById(R.id.lecteur_video_youtube),
                findViewById(R.id.texte_video_indisponible),
                new ConstructeurHtmlYoutube()
        );
        return new ControleurDetailProduit(sourceArticles, afficheurDetail, lecteurYoutube);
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
