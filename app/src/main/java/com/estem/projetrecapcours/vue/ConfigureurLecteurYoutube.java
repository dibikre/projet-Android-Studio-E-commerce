package com.estem.projetrecapcours.vue;

import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.TextView;

import com.estem.projetrecapcours.services.ConstructeurHtmlYoutube;

/**
 * Configure un WebView Android pour lire une video YouTube integree (embed).
 * Responsabilite unique : gerer l'affichage et le cycle de vie du lecteur video.
 */
public final class ConfigureurLecteurYoutube {

    private static final String URL_BASE_YOUTUBE = "https://www.youtube.com";

    private final WebView lecteurWeb;
    private final TextView texteIndisponible;
    private final ConstructeurHtmlYoutube constructeurHtml;

    public ConfigureurLecteurYoutube(
            WebView lecteurWeb,
            TextView texteIndisponible,
            ConstructeurHtmlYoutube constructeurHtml
    ) {
        this.lecteurWeb = lecteurWeb;
        this.texteIndisponible = texteIndisponible;
        this.constructeurHtml = constructeurHtml;
        initialiserParametresWeb();
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void initialiserParametresWeb() {
        WebSettings parametres = lecteurWeb.getSettings();
        parametres.setJavaScriptEnabled(true);
        parametres.setDomStorageEnabled(true);
        parametres.setLoadWithOverviewMode(false);
        parametres.setUseWideViewPort(false);
        parametres.setSupportZoom(false);
        parametres.setBuiltInZoomControls(false);
        parametres.setDisplayZoomControls(false);
        parametres.setJavaScriptCanOpenWindowsAutomatically(false);
        parametres.setMediaPlaybackRequiresUserGesture(false);
        parametres.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);
        parametres.setAllowFileAccess(false);
        parametres.setAllowContentAccess(false);

        lecteurWeb.setBackgroundColor(Color.BLACK);
        lecteurWeb.setLayerType(View.LAYER_TYPE_HARDWARE, null);
        lecteurWeb.setVerticalScrollBarEnabled(false);
        lecteurWeb.setHorizontalScrollBarEnabled(false);
        lecteurWeb.setOverScrollMode(View.OVER_SCROLL_NEVER);
        lecteurWeb.setScrollBarStyle(View.SCROLLBARS_OUTSIDE_OVERLAY);

        lecteurWeb.setWebChromeClient(new WebChromeClient() {
            @Override
            public Bitmap getDefaultVideoPoster() {
                Bitmap posterNoir = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888);
                posterNoir.eraseColor(Color.BLACK);
                return posterNoir;
            }
        });

        lecteurWeb.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView vue, WebResourceRequest requete) {
                return estSchemaBloque(requete.getUrl());
            }

            private boolean estSchemaBloque(Uri uri) {
                if (uri == null) {
                    return true;
                }
                String schema = uri.getScheme();
                return schema == null || (!"http".equalsIgnoreCase(schema) && !"https".equalsIgnoreCase(schema));
            }
        });
    }

    public void chargerVideo(String identifiantVideo) {
        String contenuHtml = constructeurHtml.construireHtml(identifiantVideo);
        if (contenuHtml.isEmpty()) {
            lecteurWeb.setVisibility(View.GONE);
            texteIndisponible.setVisibility(View.VISIBLE);
            return;
        }

        texteIndisponible.setVisibility(View.GONE);
        lecteurWeb.setVisibility(View.VISIBLE);
        lecteurWeb.loadDataWithBaseURL(
                URL_BASE_YOUTUBE,
                contenuHtml,
                "text/html",
                "utf-8",
                null
        );
    }

    public void mettreEnPause() {
        lecteurWeb.onPause();
    }

    public void reprendre() {
        lecteurWeb.onResume();
    }

    public void detruire() {
        lecteurWeb.stopLoading();
        lecteurWeb.loadUrl("about:blank");
        lecteurWeb.destroy();
    }
}
