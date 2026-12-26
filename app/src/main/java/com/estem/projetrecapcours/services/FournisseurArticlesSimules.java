package com.estem.projetrecapcours.services;

import com.estem.projetrecapcours.R;
import com.estem.projetrecapcours.contrats.FormateurDate;
import com.estem.projetrecapcours.contrats.SourceArticles;
import com.estem.projetrecapcours.modele.Article;

import java.util.Arrays;
import java.util.List;

/**
 * Catalogue local simule regroupant 20 appareils entierement en francais
 * avec prix, categorie, caracteristique courte, photos studio et videos YouTube.
 * Responsabilite unique : fournir les donnees du catalogue produits.
 */
public final class FournisseurArticlesSimules implements SourceArticles {

    public static final String CATEGORIE_SMARTPHONES = "Smartphones";
    public static final String CATEGORIE_CLIMATISATION = "Climatisation";
    public static final String CATEGORIE_REPASSAGE = "Repassage";
    public static final String CATEGORIE_ELECTROMENAGER = "Électroménager";
    public static final String CATEGORIE_ENTRETIEN = "Entretien";
    public static final String CATEGORIE_CUISINE = "Cuisine";
    public static final String CATEGORIE_AIR_BEAUTE = "Air & Beauté";
    public static final String CATEGORIE_TV_IMAGE = "TV & Image";

    private final List<Article> catalogue;

    public FournisseurArticlesSimules(FormateurDate formateurDate) {
        this.catalogue = Arrays.asList(
                new Article(
                        "prod_01",
                        R.drawable.visuel_smartphone_pro,
                        "Smartphone Pro 5G en titane",
                        formateurDate.formater("2026-12-21"),
                        "cMkor4V_sbo",
                        "Châssis en titane de précision intégrant un écran OLED adaptatif, une batterie longue durée et un triple appareil photo professionnel pour des clichés nets de jour comme de nuit.",
                        CATEGORIE_SMARTPHONES,
                        "12 990 DH",
                        "Titane · 256 Go",
                        "Samsung",
                        "45 W charge rapide",
                        "256 Go · 6,9 po",
                        "2 ans"
                ),
                new Article(
                        "prod_02",
                        R.drawable.visuel_telephone_pliable,
                        "Smartphone pliable à double écran",
                        formateurDate.formater("2026-12-20"),
                        "y1rdwt_Gbug",
                        "Charnière plate de haute précision transformant un smartphone compact en un grand écran intérieur idéal pour le multitâche, la lecture et l'écran partagé.",
                        CATEGORIE_SMARTPHONES,
                        "15 490 DH",
                        "Pliable · 512 Go",
                        "Galaxy Series",
                        "25 W sans fil",
                        "512 Go · 7,6 po",
                        "2 ans"
                ),
                new Article(
                        "prod_03",
                        R.drawable.visuel_climatiseur_mural,
                        "Climatiseur mural Inverter Split",
                        formateurDate.formater("2026-12-19"),
                        "AwW975vo6ws",
                        "Compresseur Inverter silencieux qui refroidit et chauffe efficacement la pièce tout en adaptant automatiquement la ventilation pour un confort stable.",
                        CATEGORIE_CLIMATISATION,
                        "5 990 DH",
                        "Inverter · 12 000 BTU",
                        "Daikin",
                        "12 000 BTU",
                        "Jusqu'à 35 m²",
                        "3 ans"
                ),
                new Article(
                        "prod_04",
                        R.drawable.visuel_climatiseur_mobile,
                        "Climatiseur mobile compact",
                        formateurDate.formater("2026-12-18"),
                        "M38MpLp2fhg",
                        "Unité mobile auto-évaporante avec roulettes et kit d'évacuation pour rafraîchir rapidement une chambre ou un bureau sans installation murale.",
                        CATEGORIE_CLIMATISATION,
                        "3 290 DH",
                        "Mobile · 10 000 BTU",
                        "Midea",
                        "10 000 BTU",
                        "Jusqu'à 28 m²",
                        "2 ans"
                ),
                new Article(
                        "prod_05",
                        R.drawable.visuel_fer_vapeur,
                        "Fer à repasser vapeur sans fil",
                        formateurDate.formater("2026-12-17"),
                        "dOtfGmDxH5w",
                        "Fer ergonomique sans fil doté d'une semelle céramique ultra-glissante, d'une base à chauffe rapide et de jets vapeur ciblés pour éliminer les plis tenaces.",
                        CATEGORIE_REPASSAGE,
                        "749 DH",
                        "Sans fil · 2 400 W",
                        "Rowenta",
                        "2 400 W",
                        "Réservoir 300 ml",
                        "2 ans"
                ),
                new Article(
                        "prod_06",
                        R.drawable.visuel_centrale_vapeur,
                        "Centrale vapeur haute pression",
                        formateurDate.formater("2026-12-16"),
                        "_W1zCDZ8614",
                        "Vapeur continue haute pression réduisant de moitié le temps de repassage grâce à un réservoir amovible et un réglage automatique sûr de la température.",
                        CATEGORIE_REPASSAGE,
                        "2 190 DH",
                        "7,5 bar · 2 600 W",
                        "Philips",
                        "2 600 W · 7,5 bar",
                        "Réservoir 1,8 L",
                        "2 ans"
                ),
                new Article(
                        "prod_07",
                        R.drawable.visuel_refrigerateur,
                        "Réfrigérateur multi-portes en inox",
                        formateurDate.formater("2026-12-15"),
                        "mZyhRTe4od0",
                        "Refroidissement multi-flux et bacs à humidité contrôlée pour conserver la fraîcheur des aliments plus longtemps dans un châssis inox anti-traces.",
                        CATEGORIE_ELECTROMENAGER,
                        "11 490 DH",
                        "Inox · 530 L",
                        "LG Electronics",
                        "Inverter classe D",
                        "530 L au total",
                        "5 ans"
                ),
                new Article(
                        "prod_08",
                        R.drawable.visuel_lave_linge,
                        "Lave-linge hublot Direct Drive",
                        formateurDate.formater("2026-12-14"),
                        "TxtHs41gaDg",
                        "Tambour à entraînement direct limitant vibrations et bruit, avec cycles vapeur pour rafraîchir le linge quotidien tout en économisant eau et énergie.",
                        CATEGORIE_ELECTROMENAGER,
                        "5 490 DH",
                        "9 kg · 1 400 tr/min",
                        "LG Electronics",
                        "1 400 tr/min",
                        "Tambour 9 kg",
                        "3 ans"
                ),
                new Article(
                        "prod_09",
                        R.drawable.visuel_micro_ondes,
                        "Four à micro-ondes Inverter",
                        formateurDate.formater("2026-12-13"),
                        "_IRAi6Nzxbk",
                        "Technologie Inverter assurant une chauffe homogène pour décongeler, réchauffer et cuire les plats sans surchauffer les bords.",
                        CATEGORIE_CUISINE,
                        "1 690 DH",
                        "28 L · 1 000 W",
                        "Panasonic",
                        "1 000 W",
                        "Cavité 28 L",
                        "2 ans"
                ),
                new Article(
                        "prod_10",
                        R.drawable.visuel_lave_vaisselle,
                        "Lave-vaisselle encastrable en inox",
                        formateurDate.formater("2026-12-12"),
                        "eKganp915WE",
                        "Bras de lavage multi-jets silencieux efficaces sur les plats encrassés, avec troisième tiroir à couverts et paniers modulables.",
                        CATEGORIE_ELECTROMENAGER,
                        "6 290 DH",
                        "14 couverts · 42 dBA",
                        "Samsung",
                        "Silencieux 42 dBA",
                        "14 couverts",
                        "2 ans"
                ),
                new Article(
                        "prod_11",
                        R.drawable.visuel_aspirateur_balai,
                        "Aspirateur balai cyclonique sans fil",
                        formateurDate.formater("2026-12-11"),
                        "4Gk8Oc6KuAs",
                        "Aspirateur balai léger convertible en aspirateur à main, associant un moteur numérique puissant et une filtration fine pour tapis et sols durs.",
                        CATEGORIE_ENTRETIEN,
                        "4 490 DH",
                        "Sans fil · 660 W",
                        "Dyson",
                        "Moteur 660 W",
                        "Collecteur 0,77 L",
                        "2 ans"
                ),
                new Article(
                        "prod_12",
                        R.drawable.visuel_aspirateur_robot,
                        "Aspirateur robot intelligent LiDAR",
                        formateurDate.formater("2026-12-10"),
                        "gz2_AksQYkg",
                        "Cartographie précise évitant les meubles, programmation multi-pièces et retour automatique à la station de charge.",
                        CATEGORIE_ENTRETIEN,
                        "3 990 DH",
                        "LiDAR · 6 000 Pa",
                        "Roborock",
                        "Aspiration 6 000 Pa",
                        "Bac 470 ml",
                        "2 ans"
                ),
                new Article(
                        "prod_13",
                        R.drawable.visuel_machine_expresso,
                        "Machine à café expresso Barista",
                        formateurDate.formater("2026-12-09"),
                        "PmsWH7xlTCw",
                        "Porte-filtre en inox, manomètre analogique et buse vapeur dédiée pour préparer des expressos riches et une mousse de lait veloutée à la maison.",
                        CATEGORIE_CUISINE,
                        "5 790 DH",
                        "15 bar · Inox 2 L",
                        "Breville",
                        "1 600 W · 15 bar",
                        "Réservoir 2,0 L",
                        "2 ans"
                ),
                new Article(
                        "prod_14",
                        R.drawable.visuel_bouilloire_electrique,
                        "Bouilloire électrique en verre borosilicate",
                        formateurDate.formater("2026-12-08"),
                        "Y-tFLuBatjU",
                        "Bouilloire sans fil à ébullition rapide avec résistance inox cachée, protection anti-surchauffe et socle pivotant à 360 degrés.",
                        CATEGORIE_CUISINE,
                        "429 DH",
                        "Verre · 1,8 L",
                        "Chefman",
                        "1 500 W",
                        "Carafe 1,8 L",
                        "1 an"
                ),
                new Article(
                        "prod_15",
                        R.drawable.visuel_mixeur_blender,
                        "Blender de comptoir haute vitesse",
                        formateurDate.formater("2026-12-07"),
                        "XUngnQj1ZTA",
                        "Lames robustes en inox broyant glace, fruits surgelés et noix pour réaliser smoothies, soupes et sauces onctueuses avec variateur précis.",
                        CATEGORIE_CUISINE,
                        "2 490 DH",
                        "1 400 W · 1,75 L",
                        "Vitamix",
                        "Moteur 1 400 W",
                        "Bol 1,75 L",
                        "3 ans"
                ),
                new Article(
                        "prod_16",
                        R.drawable.visuel_friteuse_air,
                        "Friteuse sans huile tactile digitale",
                        formateurDate.formater("2026-12-06"),
                        "WcE07xZMNDE",
                        "Circulation rapide d'air chaud pour des frites croustillantes, légumes rôtis et grillades avec très peu d'huile dans un panier antiadhésif.",
                        CATEGORIE_CUISINE,
                        "1 190 DH",
                        "6,0 L · 1 700 W",
                        "Gourmia",
                        "1 700 W",
                        "Panier 6,0 L",
                        "2 ans"
                ),
                new Article(
                        "prod_17",
                        R.drawable.visuel_purificateur_air,
                        "Purificateur d'air intelligent HEPA 360",
                        formateurDate.formater("2026-12-05"),
                        "JTK0565JuEo",
                        "Filtration triple couche charbon actif et HEPA véritable capturant poussières, pollens et odeurs en silence pour un air sain.",
                        CATEGORIE_AIR_BEAUTE,
                        "1 590 DH",
                        "HEPA · Jusqu'à 45 m²",
                        "Levoit",
                        "45 W mode éco",
                        "Jusqu'à 45 m²",
                        "2 ans"
                ),
                new Article(
                        "prod_18",
                        R.drawable.visuel_ventilateur_tour,
                        "Ventilateur tour oscillant sans pales",
                        formateurDate.formater("2026-12-04"),
                        "5PYb7JcuXCA",
                        "Flux d'air amplifié sécurisé sans pales offrant une diffusion large et homogène, minuterie de nuit silencieuse et dix vitesses réglables.",
                        CATEGORIE_AIR_BEAUTE,
                        "3 490 DH",
                        "Sans pales · 10 vit.",
                        "Dyson",
                        "40 W brushless",
                        "Oscillation 70°",
                        "2 ans"
                ),
                new Article(
                        "prod_19",
                        R.drawable.visuel_seche_cheveux,
                        "Sèche-cheveux ionique haute vitesse",
                        formateurDate.formater("2026-12-03"),
                        "YneTdX7cwuw",
                        "Régulation intelligente de la chaleur préservant la brillance naturelle tout en réduisant le temps de séchage grâce au flux ionique concentré.",
                        CATEGORIE_AIR_BEAUTE,
                        "1 890 DH",
                        "Ionique · 1 600 W",
                        "Shark Beauty",
                        "1 600 W ionique",
                        "3 niveaux · 3 vit.",
                        "2 ans"
                ),
                new Article(
                        "prod_20",
                        R.drawable.visuel_televiseur_oled,
                        "Téléviseur OLED 4K connecté ultra-fin",
                        formateurDate.formater("2026-12-02"),
                        "ZNJx5D4qd9U",
                        "Pixels OLED auto-émissifs offrant un contraste infini, des couleurs fidèles de qualité cinéma et une fluidité 120 Hz idéale pour les films et le jeu.",
                        CATEGORIE_TV_IMAGE,
                        "13 990 DH",
                        "OLED 55 po · 120 Hz",
                        "LG OLED",
                        "OLED evo 120 Hz",
                        "55 po · 4K UHD",
                        "3 ans"
                )
        );
    }

    @Override
    public List<Article> recupererArticles() {
        return catalogue;
    }

    @Override
    public Article trouverParIdentifiant(String identifiant) {
        if (identifiant == null || identifiant.trim().isEmpty()) {
            return null;
        }
        String cible = identifiant.trim();
        for (Article article : catalogue) {
            if (cible.equals(article.obtenirIdentifiant())) {
                return article;
            }
        }
        return null;
    }
}
