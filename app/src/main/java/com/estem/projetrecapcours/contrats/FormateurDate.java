package com.estem.projetrecapcours.contrats;

/**
 * Contrat de formatage d'une date de publication ISO en chaine lisible.
 */
public interface FormateurDate {

    String formater(String dateIso);
}
