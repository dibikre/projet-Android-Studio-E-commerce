package com.estem.projetrecapcours.contrats;

import com.estem.projetrecapcours.modele.Article;

/**
 * Contrat notifiant la selection d'un produit dans la liste principale.
 */
public interface EcouteurSelectionArticle {

    void surSelectionArticle(Article article);
}
