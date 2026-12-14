package com.osman.jarvis;

import android.Manifest;
import android.app.Activity;
import android.app.SearchManager;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.ContactsContract;
import android.provider.MediaStore;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.speech.tts.Voice;
import android.telephony.SmsManager;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.PermissionRequest;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONObject;

public class MainActivity extends Activity {
    private WebView wv;
    private TextToSpeech tts;
    private boolean ttsReady = false;
    private int pending = 0;
    private int uid = 0;
    private int gen = 0;
    private final Handler ui = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        List<String> need = new ArrayList<>();
        String[] perms = {Manifest.permission.RECORD_AUDIO, Manifest.permission.READ_CONTACTS,
                Manifest.permission.CALL_PHONE, Manifest.permission.SEND_SMS};
        for (String p : perms) {
            if (checkSelfPermission(p) != PackageManager.PERMISSION_GRANTED) need.add(p);
        }
        if (!need.isEmpty()) requestPermissions(need.toArray(new String[0]), 1);

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                    @Override public void onStart(String id) {}
                    @Override public void onDone(String id) { utteranceFinished(id); }
                    @Override public void onError(String id) { utteranceFinished(id); }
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
        wv.loadUrl("file:///android_asset/index.html");
    }

    private void js(String code) {
        wv.evaluateJavascript(code, null);
    }

    private void utteranceFinished(final String id) {
        ui.post(() -> {
            if (id == null || !id.startsWith("g" + gen + "_")) return;
            if (pending > 0) pending--;
            if (pending == 0) js("window.ttsIdle&&window.ttsIdle()");
        });
    }

    private boolean isSupported(Locale loc) {
        if (tts == null || loc == null) return false;
        int avail = tts.isLanguageAvailable(loc);
        return avail == TextToSpeech.LANG_AVAILABLE
                || avail == TextToSpeech.LANG_COUNTRY_AVAILABLE
                || avail == TextToSpeech.LANG_COUNTRY_VAR_AVAILABLE;
    }

    private Locale pickBestLocale(String lang) {
        String code = (lang == null || lang.trim().isEmpty()) ? "uz" : lang.trim().toLowerCase(Locale.ROOT);
        Locale primary;
        if ("uz".equals(code)) primary = new Locale("uz", "UZ");
        else if ("tr".equals(code)) primary = new Locale("tr", "TR");
        else if ("en".equals(code)) primary = Locale.US;
        else if ("ru".equals(code)) primary = new Locale("ru", "RU");
        else primary = Locale.forLanguageTag(code);

        if (isSupported(primary)) return primary;

        Locale langOnly = new Locale(primary.getLanguage());
        if (isSupported(langOnly)) return langOnly;

        if ("uz".equals(code)) {
            Locale tr = new Locale("tr", "TR");
            if (isSupported(tr)) return tr;
        }
        return Locale.getDefault();
    }

    /** Выбирает самый качественный установленный голос для языка (звучит естественнее). */
    private void applyBestVoice(Locale loc) {
        try {
            Set<Voice> all = tts.getVoices();
            if (all == null) return;
            Voice best = null;
            for (Voice v : all) {
                if (!v.getLocale().getLanguage().equals(loc.getLanguage())) continue;
                if (v.getFeatures() != null && v.getFeatures().contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)) continue;
                if (best == null || v.getQuality() > best.getQuality()) best = v;
            }
            if (best != null) tts.setVoice(best);
        } catch (Exception ignored) {}
    }

    private void askPermission(final String perm, final int code) {
        ui.post(() -> requestPermissions(new String[]{perm}, code));
    }

    private String view(String url) {
        try {
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
            return "ok";
        } catch (Exception e) {
            return "error: " + e.getMessage();
        }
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
                applyBestVoice(chosen);
                tts.setSpeechRate("uz".equalsIgnoreCase(lang) ? 0.92f : 1.0f);
                pending++;
                int res = tts.speak(text, TextToSpeech.QUEUE_ADD, null, "g" + gen + "_" + (++uid));
                if (res != TextToSpeech.SUCCESS) {
                    pending--;
                    if (pending == 0) js("window.ttsIdle&&window.ttsIdle()");
                }
            });
        }

        @JavascriptInterface
        public void stopSpeak() {
            ui.post(() -> {
                gen++;
                if (tts != null) tts.stop();
                pending = 0;
            });
        }

        @JavascriptInterface
        public void exit() {
            ui.post(() -> finishAndRemoveTask());
        }

        @JavascriptInterface
        public String httpGet(final String urlStr, final String cb) {
            new Thread(() -> {
                String result;
                java.net.HttpURLConnection c = null;
                try {
                    c = (java.net.HttpURLConnection) new java.net.URL(urlStr).openConnection();
                    c.setConnectTimeout(10000);
                    c.setReadTimeout(15000);
                    c.setInstanceFollowRedirects(true);
                    c.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 Chrome/120 Mobile Safari/537.36");
                    c.setRequestProperty("Accept-Language", "ru,en;q=0.8");
                    java.io.InputStream in = c.getResponseCode() >= 400 ? c.getErrorStream() : c.getInputStream();
                    java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream();
                    byte[] b = new byte[8192];
                    int n, total = 0;
                    while (in != null && (n = in.read(b)) > 0 && total < 300000) { bo.write(b, 0, n); total += n; }
                    result = bo.toString("UTF-8");
                } catch (Exception e) {
                    result = "error: " + e.getMessage();
                } finally {
                    if (c != null) c.disconnect();
                }
                final String res = result;
                ui.post(() -> js("window.__httpDone(" + JSONObject.quote(cb) + "," + JSONObject.quote(res) + ")"));
            }).start();
            return "started";
        }

        @JavascriptInterface
        public String openUrl(String url) {
            return view(url);
        }

        @JavascriptInterface
        public String findContact(String name) {
            if (checkSelfPermission(Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
                askPermission(Manifest.permission.READ_CONTACTS, 2);
                return "error: нет доступа к контактам. Окно разрешения открыто: попроси Усмонжона разрешить и повторить.";
            }
            JSONArray out = new JSONArray();
            Set<String> seen = new HashSet<>();
            String q = name == null ? "" : name.toLowerCase(Locale.ROOT).trim();
            Cursor c = null;
            try {
                c = getContentResolver().query(ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                        new String[]{ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                                ContactsContract.CommonDataKinds.Phone.NUMBER}, null, null, null);
                while (c != null && c.moveToNext() && out.length() < 5) {
                    String n = c.getString(0);
                    String num = c.getString(1);
                    if (n == null || num == null) continue;
                    if (!n.toLowerCase(Locale.ROOT).contains(q)) continue;
                    String clean = num.replaceAll("[^0-9+]", "");
                    if (!seen.add(clean)) continue;
                    JSONObject o = new JSONObject();
                    o.put("name", n);
                    o.put("number", clean);
                    out.put(o);
                }
            } catch (Exception e) {
                return "error: " + e.getMessage();
            } finally {
                if (c != null) c.close();
            }
            return out.length() == 0 ? "error: контакт не найден" : out.toString();
        }

        @JavascriptInterface
        public String callNumber(String number) {
            try {
                String n = number.replaceAll("[^0-9+*#]", "");
                boolean ok = checkSelfPermission(Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED;
                if (!ok) askPermission(Manifest.permission.CALL_PHONE, 3);
                Intent i = new Intent(ok ? Intent.ACTION_CALL : Intent.ACTION_DIAL, Uri.parse("tel:" + n));
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(i);
                return ok ? "ok: звоню" : "ok: открыт набор номера, нужно нажать вызов";
            } catch (Exception e) {
                return "error: " + e.getMessage();
            }
        }

        @JavascriptInterface
        public String sendSms(String number, String text) {
            if (checkSelfPermission(Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
                askPermission(Manifest.permission.SEND_SMS, 4);
                return "error: нет разрешения на SMS. Окно открыто: попроси разрешить и повторить.";
            }
            try {
                String n = number.replaceAll("[^0-9+]", "");
                SmsManager sm = android.os.Build.VERSION.SDK_INT >= 31
                        ? getSystemService(SmsManager.class) : SmsManager.getDefault();
                sm.sendMultipartTextMessage(n, null, sm.divideMessage(text), null, null);
                return "ok: SMS отправлено";
            } catch (Exception e) {
                return "error: " + e.getMessage();
            }
        }

        @JavascriptInterface
        public String playMusic(String query) {
            try {
                Intent i = new Intent(MediaStore.INTENT_ACTION_MEDIA_PLAY_FROM_SEARCH);
                i.putExtra(MediaStore.EXTRA_MEDIA_FOCUS, "vnd.android.cursor.item/*");
                i.putExtra(SearchManager.QUERY, query);
                i.setPackage("com.google.android.apps.youtube.music");
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(i);
                return "ok: включаю в YouTube Music";
            } catch (Exception e) {
                String r = view("https://www.youtube.com/results?search_query=" + Uri.encode(query));
                return "ok".equals(r) ? "ok: открыл поиск YouTube, первый результат нужно нажать" : r;
            }
        }

        @JavascriptInterface
        public String openApp(String name) {
            try {
                PackageManager pm = getPackageManager();
                String q = name.toLowerCase(Locale.ROOT).trim();
                Intent found = null;
                String foundLabel = "";
                for (ApplicationInfo ai : pm.getInstalledApplications(0)) {
                    Intent li = pm.getLaunchIntentForPackage(ai.packageName);
                    if (li == null) continue;
                    String label = String.valueOf(pm.getApplicationLabel(ai)).toLowerCase(Locale.ROOT);
                    if (label.equals(q)) { found = li; foundLabel = label; break; }
                    if (found == null && label.contains(q)) { found = li; foundLabel = label; }
                }
                if (found == null) return "error: приложение не найдено";
                found.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(found);
                return "ok: открыл " + foundLabel;
            } catch (Exception e) {
                return "error: " + e.getMessage();
            }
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
