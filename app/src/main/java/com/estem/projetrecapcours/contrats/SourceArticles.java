package com.estem.projetrecapcours.contrats;

import com.estem.projetrecapcours.modele.Article;

import java.util.List;

/**
 * Contrat d'acces au catalogue de produits (DIP).
 */
public interface SourceArticles {

    List<Article> recupererArticles();

    Article trouverParIdentifiant(String identifiant);
}
