package com.estem.projetrecapcours.services;

import com.estem.projetrecapcours.contrats.FormateurDate;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Formate les dates ISO-8601 en format francais lisible (ex. "21 déc. 2026").
 * Responsabilite unique : convertir une chaine de date brute en texte affiche.
 */
public final class FormateurDateFrancais implements FormateurDate {

    private static final String[] FORMATS_ENTREE = {
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ss.SSSZ",
            "yyyy-MM-dd'T'HH:mm:ssZ",
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd'T'HH:mm:ss",
            "yyyy-MM-dd HH:mm:ss",
            "yyyy-MM-dd"
    };

    private static final String FORMAT_SORTIE = "d MMM yyyy";

    private final String libelleDateInconnue;

    public FormateurDateFrancais(String libelleDateInconnue) {
        this.libelleDateInconnue = libelleDateInconnue != null ? libelleDateInconnue : "";
    }

    @Override
    public String formater(String dateIso) {
        if (dateIso == null || dateIso.trim().isEmpty()) {
            return libelleDateInconnue;
        }

        String dateNettoyee = normaliserDateIso(dateIso.trim());
        Date dateAnalysee = analyserDate(dateNettoyee);
        if (dateAnalysee == null) {
            return libelleDateInconnue;
        }

        SimpleDateFormat formateurSortie = new SimpleDateFormat(FORMAT_SORTIE, Locale.FRENCH);
        return formateurSortie.format(dateAnalysee);
    }

    private String normaliserDateIso(String dateBrute) {
        String resultat = dateBrute.replaceAll("(\\.\\d{3})\\d+", "$1");
        if (resultat.endsWith("+00:00") || resultat.endsWith("-00:00")) {
            resultat = resultat.substring(0, resultat.length() - 6) + "Z";
        }
        return resultat;
    }

    private Date analyserDate(String valeur) {
        for (String motif : FORMATS_ENTREE) {
            SimpleDateFormat formateurEntree = new SimpleDateFormat(motif, Locale.ROOT);
            formateurEntree.setLenient(false);
            if (motif.endsWith("'Z'")) {
                formateurEntree.setTimeZone(TimeZone.getTimeZone("UTC"));
            }
            try {
                return formateurEntree.parse(valeur);
            } catch (ParseException ignore) {
                // Essaie le format suivant
            }
        }
        return null;
    }
}
