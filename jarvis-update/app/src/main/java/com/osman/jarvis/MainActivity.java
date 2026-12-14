package com.osman.jarvis;

import android.Manifest;
import android.app.Activity;
import android.app.SearchManager;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.location.Location;
import android.location.LocationManager;
import android.media.AudioManager;
import android.net.Uri;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.AlarmClock;
import android.provider.ContactsContract;
import android.provider.MediaStore;
import android.provider.Settings;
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


        /* ===== управление телефоном через службу доступа ===== */

        private String needA11y() {
            if (JarvisAccessibilityService.enabled()) return null;
            try {
                Intent i = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(i);
            } catch (Exception ignored) {}
            return "error: служба доступа выключена. Я открыл настройки: нужно включить Jarvis в списке служб (на Android 13+ сначала в «О приложении» нажать три точки и «Разрешить ограниченные настройки»).";
        }

        @JavascriptInterface
        public String a11yStatus() {
            return JarvisAccessibilityService.enabled() ? "включена" : "выключена";
        }

        @JavascriptInterface
        public String readScreen() {
            String e = needA11y();
            return e != null ? e : JarvisAccessibilityService.readScreen();
        }

        @JavascriptInterface
        public String tapText(String text) {
            String e = needA11y();
            return e != null ? e : JarvisAccessibilityService.tapText(text);
        }

        @JavascriptInterface
        public String tapXY(String x, String y) {
            String e = needA11y();
            if (e != null) return e;
            try {
                return JarvisAccessibilityService.tapXY((int) Double.parseDouble(x), (int) Double.parseDouble(y));
            } catch (Exception ex) {
                return "error: неверные координаты";
            }
        }

        @JavascriptInterface
        public String typeText(String text) {
            String e = needA11y();
            return e != null ? e : JarvisAccessibilityService.typeText(text);
        }

        @JavascriptInterface
        public String pressKey(String key) {
            String e = needA11y();
            return e != null ? e : JarvisAccessibilityService.press(key);
        }

        @JavascriptInterface
        public String swipe(String dir) {
            String e = needA11y();
            return e != null ? e : JarvisAccessibilityService.swipe(dir);
        }

        /* ===== система телефона ===== */

        @JavascriptInterface
        public String setAlarm(String hour, String minute, String label) {
            try {
                Intent i = new Intent(AlarmClock.ACTION_SET_ALARM);
                i.putExtra(AlarmClock.EXTRA_HOUR, Integer.parseInt(hour.trim()));
                i.putExtra(AlarmClock.EXTRA_MINUTES, Integer.parseInt(minute.trim()));
                i.putExtra(AlarmClock.EXTRA_MESSAGE, label == null ? "Jarvis" : label);
                i.putExtra(AlarmClock.EXTRA_SKIP_UI, true);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(i);
                return "ok: будильник на " + hour + ":" + minute;
            } catch (Exception e) {
                return "error: " + e.getMessage();
            }
        }

        @JavascriptInterface
        public String setTimer(String seconds, String label) {
            try {
                Intent i = new Intent(AlarmClock.ACTION_SET_TIMER);
                i.putExtra(AlarmClock.EXTRA_LENGTH, Integer.parseInt(seconds.trim()));
                i.putExtra(AlarmClock.EXTRA_MESSAGE, label == null ? "Jarvis" : label);
                i.putExtra(AlarmClock.EXTRA_SKIP_UI, true);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(i);
                return "ok: таймер на " + seconds + " с";
            } catch (Exception e) {
                return "error: " + e.getMessage();
            }
        }

        @JavascriptInterface
        public String flashlight(String on) {
            try {
                boolean enable = on != null && on.toLowerCase(Locale.ROOT).matches(".*(on|вкл|true|1).*");
                CameraManager cm = (CameraManager) getSystemService(Context.CAMERA_SERVICE);
                for (String id : cm.getCameraIdList()) {
                    Boolean flash = cm.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE);
                    if (flash != null && flash) {
                        cm.setTorchMode(id, enable);
                        return enable ? "ok: фонарик включён" : "ok: фонарик выключен";
                    }
                }
                return "error: на телефоне нет вспышки";
            } catch (Exception e) {
                return "error: " + e.getMessage();
            }
        }

        @JavascriptInterface
        public String setVolume(String level) {
            try {
                AudioManager am = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
                String l = level == null ? "" : level.toLowerCase(Locale.ROOT).trim();
                if (l.startsWith("up") || l.startsWith("громче")) {
                    am.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_RAISE, AudioManager.FLAG_SHOW_UI);
                } else if (l.startsWith("down") || l.startsWith("тише")) {
                    am.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_LOWER, AudioManager.FLAG_SHOW_UI);
                } else if (l.startsWith("mute")) {
                    am.setStreamVolume(AudioManager.STREAM_MUSIC, 0, AudioManager.FLAG_SHOW_UI);
                } else {
                    int pct = Integer.parseInt(l.replaceAll("[^0-9]", ""));
                    pct = Math.max(0, Math.min(100, pct));
                    int max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
                    am.setStreamVolume(AudioManager.STREAM_MUSIC, Math.round(max * pct / 100f), AudioManager.FLAG_SHOW_UI);
                }
                int cur = am.getStreamVolume(AudioManager.STREAM_MUSIC);
                int mx = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
                return "ok: громкость " + Math.round(cur * 100f / mx) + "%";
            } catch (Exception e) {
                return "error: " + e.getMessage();
            }
        }

        @JavascriptInterface
        public String deviceInfo() {
            try {
                Intent b = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
                String battery = "неизвестно";
                if (b != null) {
                    int lv = b.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
                    int sc = b.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
                    int st = b.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
                    boolean ch = st == BatteryManager.BATTERY_STATUS_CHARGING || st == BatteryManager.BATTERY_STATUS_FULL;
                    battery = (lv * 100 / Math.max(1, sc)) + "%" + (ch ? ", заряжается" : "");
                }
                return "Телефон: " + Build.MANUFACTURER + " " + Build.MODEL + ", Android " + Build.VERSION.RELEASE
                        + ", батарея " + battery;
            } catch (Exception e) {
                return "error: " + e.getMessage();
            }
        }

        @JavascriptInterface
        public String getLocation() {
            if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                askPermission(Manifest.permission.ACCESS_FINE_LOCATION, 5);
                return "error: нет доступа к геолокации. Окно разрешения открыто: попроси разрешить и повторить.";
            }
            try {
                LocationManager lm = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
                Location best = null;
                for (String p : lm.getProviders(true)) {
                    Location l = lm.getLastKnownLocation(p);
                    if (l != null && (best == null || l.getTime() > best.getTime())) best = l;
                }
                if (best == null) return "error: местоположение пока неизвестно: включи геолокацию";
                return "lat=" + best.getLatitude() + ", lon=" + best.getLongitude();
            } catch (Exception e) {
                return "error: " + e.getMessage();
            }
        }

        @JavascriptInterface
        public String clipboardGet() {
            try {
                ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                ClipData cd = cm.getPrimaryClip();
                if (cd == null || cd.getItemCount() == 0) return "буфер обмена пуст";
                CharSequence t = cd.getItemAt(0).coerceToText(MainActivity.this);
                return t == null ? "буфер обмена пуст" : t.toString();
            } catch (Exception e) {
                return "error: " + e.getMessage();
            }
        }

        @JavascriptInterface
        public String clipboardSet(String text) {
            try {
                ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                cm.setPrimaryClip(ClipData.newPlainText("jarvis", text == null ? "" : text));
                return "ok: скопировано";
            } catch (Exception e) {
                return "error: " + e.getMessage();
            }
        }

        @JavascriptInterface
        public String shareText(String text) {
            try {
                Intent i = new Intent(Intent.ACTION_SEND);
                i.setType("text/plain");
                i.putExtra(Intent.EXTRA_TEXT, text == null ? "" : text);
                Intent c = Intent.createChooser(i, "Поделиться");
                c.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(c);
                return "ok: открыл выбор приложения";
            } catch (Exception e) {
                return "error: " + e.getMessage();
            }
        }

        @JavascriptInterface
        public String openSettings(String section) {
            try {
                String s = section == null ? "" : section.toLowerCase(Locale.ROOT).trim();
                String action;
                if (s.contains("wifi") || s.contains("wi-fi") || s.contains("вай")) action = Settings.ACTION_WIFI_SETTINGS;
                else if (s.contains("bluetooth") || s.contains("блют")) action = Settings.ACTION_BLUETOOTH_SETTINGS;
                else if (s.contains("location") || s.contains("гео")) action = Settings.ACTION_LOCATION_SOURCE_SETTINGS;
                else if (s.contains("display") || s.contains("экран") || s.contains("яркост")) action = Settings.ACTION_DISPLAY_SETTINGS;
                else if (s.contains("sound") || s.contains("звук")) action = Settings.ACTION_SOUND_SETTINGS;
                else if (s.contains("battery") || s.contains("батар")) action = Settings.ACTION_BATTERY_SAVER_SETTINGS;
                else if (s.contains("apps") || s.contains("прилож")) action = Settings.ACTION_APPLICATION_SETTINGS;
                else if (s.contains("access") || s.contains("доступ") || s.contains("возможност")) action = Settings.ACTION_ACCESSIBILITY_SETTINGS;
                else if (s.contains("airplane") || s.contains("авиа") || s.contains("полёт") || s.contains("полет")) action = Settings.ACTION_AIRPLANE_MODE_SETTINGS;
                else if (s.contains("date") || s.contains("врем") || s.contains("дата")) action = Settings.ACTION_DATE_SETTINGS;
                else if (s.contains("tts") || s.contains("голос") || s.contains("речи")) action = "com.android.settings.TTS_SETTINGS";
                else action = Settings.ACTION_SETTINGS;
                Intent i = new Intent(action);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(i);
                return "ok: открыл настройки (" + s + ")";
            } catch (Exception e) {
                return "error: " + e.getMessage();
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
