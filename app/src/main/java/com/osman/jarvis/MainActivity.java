package com.osman.jarvis;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.PermissionRequest;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import java.util.Locale;

public class MainActivity extends Activity {
    private WebView wv;
    private TextToSpeech tts;
    private boolean ttsReady = false;
    private int pending = 0;
    private int uid = 0;
    private final Handler ui = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 1);
        }

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                    @Override public void onStart(String id) {}
                    @Override public void onDone(String id) { utteranceFinished(); }
                    @Override public void onError(String id) { utteranceFinished(); }
                });
                ttsReady = true;
            }
        });

        wv = new WebView(this);
        setContentView(wv);
        WebSettings s = wv.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setCacheMode(WebSettings.LOAD_NO_CACHE);
        wv.addJavascriptInterface(new Bridge(), "Android");
        wv.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onPermissionRequest(final PermissionRequest request) {
                runOnUiThread(() -> request.grant(request.getResources()));
            }
        });

        wv.setWebViewClient(new WebViewClient());
        wv.loadUrl("https://osmanxamdamov-glitch.github.io/jarvis-app/");
    }

    private void js(String code) {
        wv.evaluateJavascript(code, null);
    }

    private void utteranceFinished() {
        ui.post(() -> {
            if (pending > 0) pending--;
            if (pending == 0) js("window.ttsIdle&&window.ttsIdle()");
        });
    }

    private Locale pickBestLocale(String lang) {
        String code = (lang == null) ? "uz" : lang.trim().toLowerCase(Locale.ROOT);
        Locale target;
        if ("uz".equals(code)) {
            target = new Locale("uz", "UZ");
        } else if ("tr".equals(code)) {
            target = new Locale("tr", "TR");
        } else if ("en".equals(code)) {
            target = Locale.US;
        } else if ("ru".equals(code)) {
            target = new Locale("ru", "RU");
        } else {
            target = Locale.forLanguageTag(code);
        }

        int avail = tts.isLanguageAvailable(target);
        if (avail == TextToSpeech.LANG_AVAILABLE || avail == TextToSpeech.LANG_COUNTRY_AVAILABLE || avail == TextToSpeech.LANG_COUNTRY_VAR_AVAILABLE) {
            return target;
        }

        if ("uz".equals(code)) {
            Locale tr = new Locale("tr", "TR");
            int trAvail = tts.isLanguageAvailable(tr);
            if (trAvail == TextToSpeech.LANG_AVAILABLE || trAvail == TextToSpeech.LANG_COUNTRY_AVAILABLE) {
                return tr;
            }
        }
        return new Locale("ru", "RU");
    }

    public class Bridge {
        @JavascriptInterface
        public void speak(final String text, final String lang) {
            ui.post(() -> {
                if (!ttsReady || text == null || text.trim().isEmpty()) {
                    js("window.ttsIdle&&window.ttsIdle()");
                    return;
                }
                Locale chosen = pickBestLocale(lang);
                tts.setLanguage(chosen);
                tts.setSpeechRate("uz".equalsIgnoreCase(lang) ? 0.94f : 1.03f);
                pending++;
                int res = tts.speak(text, TextToSpeech.QUEUE_ADD, null, "u" + (++uid));
                if (res != TextToSpeech.SUCCESS) {
                    pending--;
                    if (pending == 0) js("window.ttsIdle&&window.ttsIdle()");
                }
            });
        }

        @JavascriptInterface
        public void stopSpeak() {
            ui.post(() -> {
                tts.stop();
                pending = 0;
            });
        }

        @JavascriptInterface
        public void exit() {
            ui.post(() -> finishAndRemoveTask());
        }
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        if (wv != null) wv.destroy();
        super.onDestroy();
    }
}
