package com.mitv.app;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import java.util.Locale;

/** Pantalla principal: muestra la interfaz hecha en HTML. */
public class MainActivity extends Activity {
    private WebView web;
    private TextToSpeech voz;

    @Override
    protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        // Permite descargar la lista M3U desde la página local.
        // Solo cargamos nuestro propio index.html, nunca páginas externas.
        web.getSettings().setAllowUniversalAccessFromFileURLs(true);
        web.addJavascriptInterface(this, "Android");
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
        web.requestFocus();

        // Saludo hablado con la voz en español que tenga la tele
        voz = new TextToSpeech(this, resultado -> {
            if (resultado == TextToSpeech.SUCCESS) {
                voz.setLanguage(new Locale("es", "MX"));
                voz.speak("Hola Kaleb, es un gusto verte de nuevo",
                          TextToSpeech.QUEUE_FLUSH, null, "saludo");
            }
        });
    }

    @Override
    protected void onDestroy() {
        if (voz != null) voz.shutdown();
        super.onDestroy();
    }

    @JavascriptInterface
    public void reproducir(String url) {
        startActivity(new Intent(this, PlayerActivity.class).putExtra("url", url));
    }

    @Override
    public void onBackPressed() {
        web.evaluateJavascript("atras()", resultado -> {
            if (!"true".equals(resultado)) finish();
        });
    }
}
