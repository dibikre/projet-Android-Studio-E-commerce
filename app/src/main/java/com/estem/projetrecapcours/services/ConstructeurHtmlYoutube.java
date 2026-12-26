package com.estem.projetrecapcours.services;

import java.util.regex.Pattern;

/**
 * Valide un identifiant YouTube et genere le HTML responsive d'integration iframe.
 * Responsabilite unique : construire une integration YouTube securisee pour WebView.
 */
public final class ConstructeurHtmlYoutube {

    private static final Pattern MOTIF_IDENTIFIANT_YOUTUBE = Pattern.compile("^[A-Za-z0-9_-]{11}$");

    public boolean estIdentifiantValide(String identifiantVideo) {
        return identifiantVideo != null
                && MOTIF_IDENTIFIANT_YOUTUBE.matcher(identifiantVideo.trim()).matches();
    }

    public String construireHtml(String identifiantVideo) {
        if (!estIdentifiantValide(identifiantVideo)) {
            return "";
        }

        String idPropre = identifiantVideo.trim();
        String urlMiniature = "https://i.ytimg.com/vi/" + idPropre + "/hqdefault.jpg";
        String urlIntegration = "https://www.youtube.com/embed/" + idPropre
                + "?autoplay=1&rel=0&playsinline=1&controls=1"
                + "&fs=1&modestbranding=1&iv_load_policy=3"
                + "&enablejsapi=1&hl=fr&origin=https://www.youtube.com";

        return "<!DOCTYPE html>"
                + "<html>"
                + "<head>"
                + "<meta charset=\"utf-8\">"
                + "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no\">"
                + "<style>"
                + "* { box-sizing: border-box; -webkit-tap-highlight-color: transparent; }"
                + "html, body { margin: 0; padding: 0; width: 100%; height: 100%; background: #000000; overflow: hidden; }"
                + ".conteneur-video { position: fixed; top: 0; left: 0; right: 0; bottom: 0; width: 100%; height: 100%; background: #000000; overflow: hidden; }"
                + ".bouton-lecture { position: relative; display: block; width: 100%; height: 100%; margin: 0; padding: 0; border: 0; background: #000000; cursor: pointer; overflow: hidden; }"
                + ".miniature { position: absolute; top: 0; left: 0; width: 100%; height: 100%; object-fit: cover; object-position: center; display: block; }"
                + ".voile { position: absolute; top: 0; left: 0; right: 0; bottom: 0; background: rgba(0, 0, 0, 0.22); }"
                + ".icone-lecture { position: absolute; top: 50%; left: 50%; width: 64px; height: 64px; margin: -32px 0 0 -32px; border-radius: 50%; background: #0B1F52; display: flex; align-items: center; justify-content: center; box-shadow: 0 6px 20px rgba(0, 0, 0, 0.35); }"
                + ".icone-lecture svg { width: 26px; height: 26px; margin-left: 3px; fill: #FFFFFF; }"
                + "iframe { position: fixed; top: 0; left: 0; width: 100%; height: 100%; border: 0; display: block; background: #000000; }"
                + "</style>"
                + "</head>"
                + "<body>"
                + "<div class=\"conteneur-video\" id=\"conteneur\">"
                + "<button type=\"button\" class=\"bouton-lecture\" id=\"boutonLecture\" aria-label=\"Lire la video\">"
                + "<img class=\"miniature\" src=\"" + urlMiniature + "\" alt=\"\" onerror=\"this.style.display='none'\">"
                + "<span class=\"voile\"></span>"
                + "<span class=\"icone-lecture\">"
                + "<svg viewBox=\"0 0 24 24\" aria-hidden=\"true\"><path d=\"M8 5v14l11-7z\"/></svg>"
                + "</span>"
                + "</button>"
                + "</div>"
                + "<script>"
                + "document.getElementById('boutonLecture').addEventListener('click', function() {"
                + "  var conteneur = document.getElementById('conteneur');"
                + "  var cadre = document.createElement('iframe');"
                + "  cadre.setAttribute('src', '" + urlIntegration + "');"
                + "  cadre.setAttribute('width', '100%');"
                + "  cadre.setAttribute('height', '100%');"
                + "  cadre.setAttribute('frameborder', '0');"
                + "  cadre.setAttribute('referrerpolicy', 'strict-origin-when-cross-origin');"
                + "  cadre.setAttribute('allow', 'accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share; fullscreen');"
                + "  cadre.setAttribute('allowfullscreen', '');"
                + "  conteneur.innerHTML = '';"
                + "  conteneur.appendChild(cadre);"
                + "});"
                + "</script>"
                + "</body>"
                + "</html>";
    }
}
