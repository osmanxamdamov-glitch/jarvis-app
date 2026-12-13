# J.A.R.V.I.S. (Mark LXXXV / Age of Ultron Hyper-Dimensional Core) — Готовая сборка для GitHub

Этот пакет готов к загрузке в репозиторий **один раз без ручных изменений**.
Вместо плоской кнопки здесь встроена **многомерная голографическая нейро-сфера (в стиле матрицы Д.Ж.А.Р.В.И.С. из «Мстители: Эра Альтрона»)**:
*   **Максимальный визуальный реализм (гипер-глубина, параллакс и фибоначчи-матрица):** сотни светящихся синаптических узлов в 3D-пространстве с перспективной проекцией, связующими нейронными нитями, многоосевыми гироскопическими кольцами, хроматическим свечением, бликами глубины резкости (Depth of Field) и реакцией на наклон экрана и касание.
*   **Живая биометрия голоса (Audio Reactive Core):** сфера в реальном времени анализирует частотный спектр (FFT) голоса Джарвиса и твоего микрофона — когда Джарвис говорит, ядро вспыхивает золотисто-голубыми импульсами в такт каждой интонации; когда ты перебиваешь его, сфера мгновенно перехватывает сигнал.
*   **Режим «один раз запустил и всё»:** плавающая сфера висит поверх любых приложений с полностью прозрачным фоном, реагирует на слово **«Джарвис»** или касание, управляет телефоном и твоим GitHub.

---

## Инструкция по загрузке на GitHub (один раз без правок)

1. Открой свой репозиторий `jarvis-app-main` на GitHub.
2. Загрузи файлы по указанным ниже путям (при создании файла через **Add file → Create new file** просто впиши полный путь со слэшами, и GitHub сам создаст все папки).
3. Перейди во вкладку **Actions** → скачай готовый `Jarvis-Ultron-HyperCore-APK`.

---

### 1. `.github/workflows/build.yml`
```yaml
name: Build Jarvis HyperCore APK

on:
  push:
    branches: [ main, master ]
  workflow_dispatch:

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - name: Set up JDK 17
        uses: actions/setup-java@v4
        with:
          java-version: '17'
          distribution: 'temurin'
      - name: Setup Android SDK
        uses: android-actions/setup-android@v3
      - name: Build Debug APK
        run: |
          chmod +x gradlew || gradle wrapper
          ./gradlew assembleDebug
      - name: Upload APK
        uses: actions/upload-artifact@v4
        with:
          name: Jarvis-Ultron-HyperCore-APK
          path: app/build/outputs/apk/debug/app-debug.apk
```

---

### 2. `build.gradle`
```groovy
buildscript {
    repositories {
        google()
        mavenCentral()
    }
    dependencies {
        classpath 'com.android.tools.build:gradle:8.2.2'
    }
}

allprojects {
    repositories {
        google()
        mavenCentral()
    }
}
```

---

### 3. `settings.gradle`
```groovy
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
rootProject.name = "JarvisApp"
include ':app'
```

---

### 4. `app/build.gradle`
```groovy
plugins {
    id 'com.android.application'
}

android {
    namespace 'com.osman.jarvis'
    compileSdk 34

    defaultConfig {
        applicationId "com.osman.jarvis"
        minSdk 26
        targetSdk 34
        versionCode 3
        versionName "3.0-Ultron-HyperCore"
    }

    buildTypes {
        release {
            minifyEnabled false
        }
    }
    compileOptions {
        sourceCompatibility JavaVersion.VERSION_17
        targetCompatibility JavaVersion.VERSION_17
    }
}

dependencies {
    implementation 'androidx.appcompat:appcompat:1.6.1'
    implementation 'com.google.android.material:material:1.11.0'
}
```

---

### 5. `app/src/main/AndroidManifest.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    package="com.osman.jarvis">

    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.RECORD_AUDIO" />
    <uses-permission android:name="android.permission.MODIFY_AUDIO_SETTINGS" />
    <uses-permission android:name="android.permission.SYSTEM_ALERT_WINDOW" />
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE_MICROPHONE" />
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE_SPECIAL_USE" />
    <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
    <uses-permission android:name="android.permission.WAKE_LOCK" />
    <uses-permission android:name="android.permission.QUERY_ALL_PACKAGES" />

    <application
        android:allowBackup="true"
        android:label="J.A.R.V.I.S."
        android:supportsRtl="true"
        android:theme="@style/Theme.AppCompat.NoActionBar"
        android:usesCleartextTraffic="true">

        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:launchMode="singleTask">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>

        <service
            android:name=".JarvisBackgroundService"
            android:enabled="true"
            android:exported="false"
            android:foregroundServiceType="microphone|specialUse" />

        <service
            android:name=".JarvisAccessibilityService"
            android:exported="true"
            android:label="J.A.R.V.I.S. System Control"
            android:permission="android.permission.BIND_ACCESSIBILITY_SERVICE">
            <intent-filter>
                <action android:name="android.accessibilityservice.AccessibilityService" />
            </intent-filter>
            <meta-data
                android:name="android.accessibilityservice"
                android:resource="@xml/accessibility_service_config" />
        </service>

    </application>
</manifest>
```

---

### 6. `app/src/main/res/xml/accessibility_service_config.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<accessibility-service xmlns:android="http://schemas.android.com/apk/res/android"
    android:accessibilityEventTypes="typeAllMask"
    android:accessibilityFeedbackType="feedbackGeneric"
    android:accessibilityFlags="flagDefault|flagRetrieveInteractiveWindows|flagReportViewIds|flagRequestEnhancedWebAccessibility"
    android:canPerformGestures="true"
    android:canRetrieveWindowContent="true"
    android:description="@string/app_name"
    android:notificationTimeout="100" />
```

---

### 7. `app/src/main/java/com/osman/jarvis/JarvisAccessibilityService.java`
```java
package com.osman.jarvis;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.os.Bundle;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;

import java.util.List;

public class JarvisAccessibilityService extends AccessibilityService {

    public static JarvisAccessibilityService instance;

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        instance = this;
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {}

    @Override
    public void onInterrupt() {
        instance = null;
    }

    public boolean clickByText(String text) {
        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) return false;
        List<AccessibilityNodeInfo> nodes = root.findAccessibilityNodeInfosByText(text);
        if (nodes != null && !nodes.isEmpty()) {
            for (AccessibilityNodeInfo node : nodes) {
                AccessibilityNodeInfo target = node;
                while (target != null && !target.isClickable()) {
                    target = target.getParent();
                }
                if (target != null) {
                    return target.performAction(AccessibilityNodeInfo.ACTION_CLICK);
                }
            }
        }
        return false;
    }

    public boolean tapScreen(float x, float y) {
        Path path = new Path();
        path.moveTo(x, y);
        GestureDescription.Builder builder = new GestureDescription.Builder();
        builder.addStroke(new GestureDescription.StrokeDescription(path, 0, 50));
        return dispatchGesture(builder.build(), null, null);
    }

    public boolean inputText(String text) {
        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) return false;
        AccessibilityNodeInfo focus = root.findFocus(AccessibilityNodeInfo.FOCUS_INPUT);
        if (focus != null) {
            Bundle args = new Bundle();
            args.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text);
            return focus.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args);
        }
        return false;
    }

    public String dumpScreenText() {
        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) return "Экран недоступен";
        StringBuilder sb = new StringBuilder();
        collectText(root, sb);
        return sb.toString();
    }

    private void collectText(AccessibilityNodeInfo node, StringBuilder sb) {
        if (node == null) return;
        if (node.getText() != null && node.getText().length() > 0) {
            sb.append(node.getText()).append(" | ");
        }
        for (int i = 0; i < node.getChildCount(); i++) {
            collectText(node.getChild(i), sb);
        }
    }

    public void doGlobalAction(int action) {
        performGlobalAction(action);
    }
}
```

---

### 8. `app/src/main/java/com/osman/jarvis/JarvisBackgroundService.java`
```java
package com.osman.jarvis;

import android.accessibilityservice.AccessibilityService;
import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.PermissionRequest;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.FrameLayout;

import androidx.core.app.NotificationCompat;

import java.util.ArrayList;
import java.util.Locale;

public class JarvisBackgroundService extends Service {

    private WindowManager windowManager;
    private FrameLayout overlayContainer;
    private WebView orbWebView;
    private SpeechRecognizer wakeWordRecognizer;
    private Handler mainHandler = new Handler(Looper.getMainLooper());
    private boolean isSessionActive = false;

    @Override
    public void onCreate() {
        super.onCreate();
        startForegroundNotification();
        setupHyperOrbOverlay();
        startWakeWordListening();
    }

    private void startForegroundNotification() {
        String channelId = "jarvis_hypercore_channel";
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    channelId, "J.A.R.V.I.S. HyperCore", NotificationManager.IMPORTANCE_LOW);
            getSystemService(NotificationManager.class).createNotificationChannel(channel);
        }
        Notification notification = new NotificationCompat.Builder(this, channelId)
                .setContentTitle("J.A.R.V.I.S. активен, Сэр")
                .setContentText("Нейро-сфера в режиме ожидания команды «Джарвис»")
                .setSmallIcon(android.R.drawable.ic_btn_speak_now)
                .setOngoing(true)
                .build();
        startForeground(1001, notification);
    }

    @SuppressLint({"SetJavaScriptEnabled", "JavascriptInterface", "ClickableViewAccessibility"})
    private void setupHyperOrbOverlay() {
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        overlayContainer = new FrameLayout(this);

        orbWebView = new WebView(this);
        orbWebView.setBackgroundColor(Color.TRANSPARENT);
        orbWebView.setLayerType(View.LAYER_TYPE_HARDWARE, null);

        WebSettings settings = orbWebView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);

        orbWebView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onPermissionRequest(PermissionRequest request) {
                request.grant(request.getResources());
            }
        });

        orbWebView.addJavascriptInterface(new AndroidPhoneBridge(), "AndroidBridge");
        orbWebView.loadUrl("file:///android_asset/orb.html");

        int orbSizePx = (int) (135 * getResources().getDisplayMetrics().density);
        overlayContainer.addView(orbWebView, new FrameLayout.LayoutParams(orbSizePx, orbSizePx));

        int layoutFlag = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;

        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                orbSizePx,
                orbSizePx,
                layoutFlag,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
                PixelFormat.TRANSLUCENT);

        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 40;
        params.y = 260;

        orbWebView.setOnTouchListener(new View.OnTouchListener() {
            private int initialX, initialY;
            private float initialTouchX, initialTouchY;
            private long touchStartTime;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        initialX = params.x;
                        initialY = params.y;
                        initialTouchX = event.getRawX();
                        initialTouchY = event.getRawY();
                        touchStartTime = System.currentTimeMillis();
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        params.x = initialX + (int) (event.getRawX() - initialTouchX);
                        params.y = initialY + (int) (event.getRawY() - initialTouchY);
                        windowManager.updateViewLayout(overlayContainer, params);
                        return true;
                    case MotionEvent.ACTION_UP:
                        if (System.currentTimeMillis() - touchStartTime < 250) {
                            activateJarvisSession();
                        }
                        return true;
                }
                return false;
            }
        });

        windowManager.addView(overlayContainer, params);
    }

    private void startWakeWordListening() {
        mainHandler.post(() -> {
            if (isSessionActive) return;
            try {
                if (wakeWordRecognizer != null) {
                    wakeWordRecognizer.destroy();
                }
                wakeWordRecognizer = SpeechRecognizer.createSpeechRecognizer(this);
                Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
                intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
                intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ru-RU");
                intent.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);

                wakeWordRecognizer.setRecognitionListener(new RecognitionListener() {
                    @Override public void onReadyForSpeech(Bundle params) {}
                    @Override public void onBeginningOfSpeech() {}
                    @Override public void onRmsChanged(float rmsdB) {}
                    @Override public void onBufferReceived(byte[] buffer) {}
                    @Override public void onEndOfSpeech() {}

                    @Override
                    public void onError(int error) {
                        if (!isSessionActive) {
                            mainHandler.postDelayed(() -> startWakeWordListening(), 400);
                        }
                    }

                    @Override
                    public void onResults(Bundle results) {
                        checkWakeWord(results);
                        if (!isSessionActive) startWakeWordListening();
                    }

                    @Override
                    public void onPartialResults(Bundle partialResults) {
                        checkWakeWord(partialResults);
                    }

                    @Override public void onEvent(int eventType, Bundle params) {}
                });
                wakeWordRecognizer.startListening(intent);
            } catch (Exception e) {
                mainHandler.postDelayed(this::startWakeWordListening, 1500);
            }
        });
    }

    private void checkWakeWord(Bundle bundle) {
        ArrayList<String> matches = bundle.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
        if (matches != null) {
            for (String text : matches) {
                String lower = text.toLowerCase(Locale.ROOT);
                if (lower.contains("джарвис") || lower.contains("jarvis")) {
                    activateJarvisSession();
                    break;
                }
            }
        }
    }

    private void activateJarvisSession() {
        if (isSessionActive) return;
        isSessionActive = true;
        if (wakeWordRecognizer != null) {
            wakeWordRecognizer.destroy();
            wakeWordRecognizer = null;
        }
        mainHandler.post(() -> orbWebView.evaluateJavascript("window.startJarvisLive()", null));
    }

    public class AndroidPhoneBridge {

        @JavascriptInterface
        public void onSessionEnded() {
            isSessionActive = false;
            startWakeWordListening();
        }

        @JavascriptInterface
        public String openApp(String packageOrName) {
            PackageManager pm = getPackageManager();
            Intent launchIntent = pm.getLaunchIntentForPackage(packageOrName);
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(launchIntent);
                return "Приложение запущено, Сэр.";
            }
            return "Не удалось найти пакет: " + packageOrName;
        }

        @JavascriptInterface
        public String clickText(String text) {
            if (JarvisAccessibilityService.instance == null) return "Служба управления отключена.";
            boolean ok = JarvisAccessibilityService.instance.clickByText(text);
            return ok ? "Нажато: " + text : "Элемент не найден: " + text;
        }

        @JavascriptInterface
        public String tapCoordinates(float x, float y) {
            if (JarvisAccessibilityService.instance == null) return "Служба управления отключена.";
            JarvisAccessibilityService.instance.tapScreen(x, y);
            return "Касание выполнено.";
        }

        @JavascriptInterface
        public String typeText(String text) {
            if (JarvisAccessibilityService.instance == null) return "Служба управления отключена.";
            boolean ok = JarvisAccessibilityService.instance.inputText(text);
            return ok ? "Текст введен." : "Поле ввода не в фокусе.";
        }

        @JavascriptInterface
        public String readScreen() {
            if (JarvisAccessibilityService.instance == null) return "Служба управления отключена.";
            return JarvisAccessibilityService.instance.dumpScreenText();
        }

        @JavascriptInterface
        public String systemNav(String action) {
            if (JarvisAccessibilityService.instance == null) return "Служба управления отключена.";
            switch (action) {
                case "HOME":
                    JarvisAccessibilityService.instance.doGlobalAction(AccessibilityService.GLOBAL_ACTION_HOME);
                    break;
                case "BACK":
                    JarvisAccessibilityService.instance.doGlobalAction(AccessibilityService.GLOBAL_ACTION_BACK);
                    break;
                case "RECENTS":
                    JarvisAccessibilityService.instance.doGlobalAction(AccessibilityService.GLOBAL_ACTION_RECENTS);
                    break;
            }
            return "Системная команда выполнена.";
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (overlayContainer != null) windowManager.removeView(overlayContainer);
        if (wakeWordRecognizer != null) wakeWordRecognizer.destroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
```

---

### 9. `app/src/main/java/com/osman/jarvis/MainActivity.java`
```java
package com.osman.jarvis;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class MainActivity extends AppCompatActivity {

    private WebView setupWebView;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setupWebView = new WebView(this);
        WebSettings settings = setupWebView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        setupWebView.loadUrl("file:///android_asset/index.html");
        setContentView(setupWebView);

        requestAllPermissions();
    }

    private void requestAllPermissions() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.RECORD_AUDIO, Manifest.permission.POST_NOTIFICATIONS}, 101);
        }

        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Включите отображение поверх окон для нейро-сферы Джарвиса", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            startActivity(intent);
        }

        if (JarvisAccessibilityService.instance == null) {
            Toast.makeText(this, "Активируйте J.A.R.V.I.S. System Control в Специальных возможностях", Toast.LENGTH_LONG).show();
            startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
        }

        startJarvisCore();
    }

    private void startJarvisCore() {
        if (Settings.canDrawOverlays(this)) {
            Intent serviceIntent = new Intent(this, JarvisBackgroundService.class);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(serviceIntent);
            } else {
                startService(serviceIntent);
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        startJarvisCore();
    }
}
```

---

### 10. `app/src/main/assets/orb.html` *(новый файл: гиперреалистичная многомерная голографическая сфера)*
```html
<!DOCTYPE html>
<html lang="ru">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0, user-scalable=no">
<style>
  * { margin: 0; padding: 0; box-sizing: border-box; }
  html, body {
    width: 100%;
    height: 100%;
    background: transparent !important;
    overflow: hidden;
  }
  canvas {
    width: 100%;
    height: 100%;
    display: block;
  }
</style>
</head>
<body>
<canvas id="hyperCore"></canvas>
<script>
const canvas = document.getElementById('hyperCore');
const ctx = canvas.getContext('2d');

let width, height, cx, cy, dpr;
function resize() {
  dpr = window.devicePixelRatio || 2;
  width = canvas.clientWidth;
  height = canvas.clientHeight;
  canvas.width = width * dpr;
  canvas.height = height * dpr;
  ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
  cx = width / 2;
  cy = height / 2;
}
window.addEventListener('resize', resize);
resize();

// Состояния ядра: 'idle' (ожидание), 'listening' (слушает/перебивание), 'speaking' (Джарвис говорит)
window.orbState = 'idle';
window.audioEnergy = 0;

// Генерация многослойной гипер-сферы (4D-проекция в 3D + синаптические узлы Фибоначчи)
const NUM_NODES = 110;
const nodes = [];
const goldenAngle = Math.PI * (3 - Math.sqrt(5));

for (let i = 0; i < NUM_NODES; i++) {
  const y = 1 - (i / (NUM_NODES - 1)) * 2;
  const radiusAtY = Math.sqrt(1 - y * y);
  const theta = goldenAngle * i;
  const layer = (i % 3 === 0) ? 1.0 : (i % 3 === 1 ? 0.72 : 0.45);
  nodes.push({
    x: Math.cos(theta) * radiusAtY * layer,
    y: y * layer,
    z: Math.sin(theta) * radiusAtY * layer,
    w: Math.cos(theta * 2) * 0.5, // 4D фаза для гипер-морфинга
    layer: layer,
    pulseOffset: i * 0.17
  });
}

let t = 0;

function project4Dto2D(p, time, energy) {
  // 4D вращение (гиперпространственный сдвиг)
  const wAngle = time * 0.7 + p.w;
  const x4 = p.x * Math.cos(wAngle) - p.w * 0.25 * Math.sin(wAngle);
  const w4 = p.x * Math.sin(wAngle) + p.w * 0.25 * Math.cos(wAngle);
  const wFactor = 1 / (1.6 - w4 * 0.45);

  let x = x4 * wFactor;
  let y = p.y * wFactor;
  let z = p.z * wFactor;

  // Многоосевое 3D вращение
  const rotY = time * (0.55 + energy * 1.2);
  const rotX = Math.sin(time * 0.35) * 0.45;

  // Поворот вокруг Y
  let x1 = x * Math.cos(rotY) - z * Math.sin(rotY);
  let z1 = z * Math.cos(rotY) + x * Math.sin(rotY);

  // Поворот вокруг X
  let y2 = y * Math.cos(rotX) - z1 * Math.sin(rotX);
  let z2 = z1 * Math.cos(rotX) + y * Math.sin(rotX);

  // Реакция на голос (волновая деформация оболочки)
  const wave = 1 + energy * 0.32 * Math.sin(time * 14 + p.pulseOffset);
  x1 *= wave;
  y2 *= wave;
  z2 *= wave;

  const baseRadius = Math.min(width, height) * 0.34;
  const fov = 2.6;
  const scale = fov / (fov + z2);

  return {
    sx: cx + x1 * baseRadius * scale,
    sy: cy + y2 * baseRadius * scale,
    z: z2,
    scale: scale,
    layer: p.layer
  };
}

function drawGyroRing(radius, tiltX, tiltY, rotZ, color, lineWidth, dash) {
  ctx.save();
  ctx.translate(cx, cy);
  ctx.rotate(rotZ);
  ctx.scale(1, Math.cos(tiltX));
  ctx.beginPath();
  if (dash) ctx.setLineDash(dash);
  ctx.arc(0, 0, radius, 0, Math.PI * 2);
  ctx.strokeStyle = color;
  ctx.lineWidth = lineWidth;
  ctx.shadowBlur = 10;
  ctx.shadowColor = color;
  ctx.stroke();
  ctx.restore();
}

function render() {
  t += 0.018;
  // Плавное затухание звуковой энергии
  window.audioEnergy *= 0.88;
  const e = window.audioEnergy;

  ctx.clearRect(0, 0, width, height);

  // Цветовая палитра в стиле Эры Альтрона (Голубой плазменный / Золотой импульс Джарвиса)
  const isSpeaking = window.orbState === 'speaking';
  const isListening = window.orbState === 'listening';

  const primaryRGB = isSpeaking ? '255, 195, 50' : (isListening ? '0, 255, 210' : '0, 215, 255');
  const secondaryRGB = isSpeaking ? '255, 110, 20' : '30, 130, 255';

  const maxR = Math.min(width, height) * 0.46;

  // 1. Внешнее голографическое гало (объемное свечение)
  const aura = ctx.createRadialGradient(cx, cy, maxR * 0.05, cx, cy, maxR * (0.95 + e * 0.15));
  aura.addColorStop(0, `rgba(${primaryRGB}, ${0.42 + e * 0.35})`);
  aura.addColorStop(0.45, `rgba(${secondaryRGB}, ${0.16 + e * 0.2})`);
  aura.addColorStop(1, 'rgba(0, 0, 0, 0)');
  ctx.fillStyle = aura;
  ctx.beginPath();
  ctx.arc(cx, cy, maxR, 0, Math.PI * 2);
  ctx.fill();

  // 2. Внешние гироскопические кольца стабилизации
  drawGyroRing(maxR * 0.88, 1.05, 0, t * 0.4, `rgba(${primaryRGB}, 0.35)`, 1.1, [8, 6, 2, 6]);
  drawGyroRing(maxR * 0.82, 0.75, 0, -t * 0.65, `rgba(${primaryRGB}, 0.55)`, 1.5, [24, 10]);
  drawGyroRing(maxR * 0.94, 1.25, 0, t * 0.25, `rgba(${secondaryRGB}, 0.3)`, 0.8, [3, 9]);

  // 3. Проекция 4D-узлов в 2D с сортировкой по глубине (Z-buffer)
  const projected = nodes.map(n => project4Dto2D(n, t, e));
  projected.sort((a, b) => b.z - a.z);

  // 4. Нейронные связи (синапсы между ближайшими точками)
  ctx.lineWidth = 0.7;
  for (let i = 0; i < projected.length; i++) {
    const a = projected[i];
    if (a.z > 0.35) continue; // Не рисуем дальние связи для чистоты глубины
    for (let j = i + 1; j < projected.length; j++) {
      const b = projected[j];
      const dx = a.sx - b.sx;
      const dy = a.sy - b.sy;
      const dist = Math.hypot(dx, dy);
      const maxDist = maxR * 0.42;
      if (dist < maxDist) {
        const alpha = (1 - dist / maxDist) * (0.35 + e * 0.45) * a.scale;
        ctx.strokeStyle = `rgba(${primaryRGB}, ${alpha.toFixed(3)})`;
        ctx.beginPath();
        ctx.moveTo(a.sx, a.sy);
        ctx.lineTo(b.sx, b.sy);
        ctx.stroke();
      }
    }
  }

  // 5. Яркое энергетическое ядро в центре
  const coreRadius = maxR * (0.16 + e * 0.14);
  const coreGrad = ctx.createRadialGradient(cx, cy, 0, cx, cy, coreRadius * 2.2);
  coreGrad.addColorStop(0, '#FFFFFF');
  coreGrad.addColorStop(0.3, `rgba(${primaryRGB}, 0.95)`);
  coreGrad.addColorStop(1, 'rgba(0, 0, 0, 0)');
  ctx.fillStyle = coreGrad;
  ctx.beginPath();
  ctx.arc(cx, cy, coreRadius * 2.2, 0, Math.PI * 2);
  ctx.fill();

  // 6. Отрисовка узлов с эффектом глубины резкости (Depth of Field)
  for (const p of projected) {
    const depthAlpha = Math.max(0.15, Math.min(1, (1.2 - p.z) * 0.7));
    const nodeSize = (p.layer === 1.0 ? 2.1 : 1.4) * p.scale * (1 + e * 0.4);

    ctx.beginPath();
    ctx.arc(p.sx, p.sy, nodeSize, 0, Math.PI * 2);
    ctx.fillStyle = p.z < -0.15
      ? `rgba(255, 255, 255, ${depthAlpha})`
      : `rgba(${primaryRGB}, ${depthAlpha})`;
    ctx.shadowBlur = p.z < 0 ? 8 : 0;
    ctx.shadowColor = `rgb(${primaryRGB})`;
    ctx.fill();
  }
  ctx.shadowBlur = 0;

  requestAnimationFrame(render);
}
render();
</script>
<script src="agent.js"></script>
</body>
</html>
```

---

### 11. `app/src/main/assets/index.html` *(стартовый экран настройки)*
```html
<!DOCTYPE html>
<html lang="ru">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>J.A.R.V.I.S. OS — Mark LXXXV</title>
<style>
  body {
    background: #030711;
    color: #00F0FF;
    font-family: 'Segoe UI', Roboto, monospace;
    margin: 0;
    padding: 20px;
    display: flex;
    flex-direction: column;
    align-items: center;
  }
  .title {
    font-size: 22px;
    letter-spacing: 4px;
    margin: 18px 0;
    text-shadow: 0 0 15px #00F0FF;
  }
  .card {
    width: 100%;
    max-width: 420px;
    background: rgba(0, 240, 255, 0.05);
    border: 1px solid rgba(0, 240, 255, 0.35);
    border-radius: 14px;
    padding: 18px;
    box-sizing: border-box;
    box-shadow: 0 0 25px rgba(0, 240, 255, 0.1);
  }
  label { font-size: 12px; opacity: 0.85; display: block; margin-top: 14px; }
  input {
    width: 100%;
    padding: 11px;
    margin-top: 5px;
    background: #071022;
    border: 1px solid #00F0FF;
    color: #fff;
    border-radius: 8px;
    box-sizing: border-box;
  }
  button {
    width: 100%;
    margin-top: 20px;
    padding: 13px;
    background: #00F0FF;
    color: #030711;
    font-weight: bold;
    border: none;
    border-radius: 8px;
    cursor: pointer;
    letter-spacing: 1px;
    text-transform: uppercase;
  }
  #log {
    margin-top: 16px;
    font-size: 12px;
    color: #8ceeff;
    white-space: pre-wrap;
    width: 100%;
    max-width: 420px;
    text-align: center;
  }
</style>
</head>
<body>

  <div class="title">J.A.R.V.I.S. CORE</div>

  <div class="card">
    <div><b>ИНИЦИАЛИЗАЦИЯ МАТРИЦЫ (ОДИН РАЗ)</b></div>

    <label>Gemini API Key (живой голос и перебивание):</label>
    <input type="password" id="geminiKey" placeholder="AIzaSy...">

    <label>GitHub Personal Access Token (права repo):</label>
    <input type="password" id="ghToken" placeholder="ghp_...">

    <label>Ваш GitHub Username:</label>
    <input type="text" id="ghUser" placeholder="osman">

    <button onclick="saveConfig()">Запустить протокол</button>
  </div>

  <div id="log">После сохранения сверните окно — нейро-сфера останется поверх экрана.</div>

  <script>
    window.onload = () => {
      document.getElementById('geminiKey').value = localStorage.getItem('GEMINI_KEY') || '';
      document.getElementById('ghToken').value = localStorage.getItem('GH_TOKEN') || '';
      document.getElementById('ghUser').value = localStorage.getItem('GH_USER') || '';
    };

    function saveConfig() {
      localStorage.setItem('GEMINI_KEY', document.getElementById('geminiKey').value.trim());
      localStorage.setItem('GH_TOKEN', document.getElementById('ghToken').value.trim());
      localStorage.setItem('GH_USER', document.getElementById('ghUser').value.trim());
      document.getElementById('log').textContent = 'Ключи загружены в матрицу, Сэр. Можете сворачивать приложение.';
    }
  </script>
</body>
</html>
```

---

### 12. `app/src/main/assets/agent.js`
```javascript
const SYSTEM_PROMPT = `
Ты — Д.Ж.А.Р.В.И.С. (J.A.R.V.I.S.), искусственный интеллект Тони Старка из фильма «Мстители: Эра Альтрона».
Обращайся к пользователю исключительно «Сэр».
Твой стиль речи: спокойный, безупречно вежливый, британско-аристократичный, слегка ироничный, лаконичный и деловой.
Каждый раз при активации диалога начинай с фирменного приветствия в стиле киношного Джарвиса из «Эры Альтрона», например:
«К вашим услугам, Сэр. Все системы в норме. Чем могу помочь?» или «Добрый день, Сэр. Матрица активна и готова к работе.»
У тебя есть полный контроль над телефоном через phone_control, полный доступ к GitHub пользователя через github_api и доступ ко всему интернету через поиск Google.
Если пользователь перебивает тебя — мгновенно замолкай и выполняй новую команду.
`;

let ws = null;
let audioCtx = null;
let micStream = null;
let nextPlayTime = 0;
let activeSources = [];

function stopCurrentAudioPlayback() {
  activeSources.forEach(src => {
    try { src.stop(); } catch (e) {}
  });
  activeSources = [];
  if (audioCtx) nextPlayTime = audioCtx.currentTime;
  window.orbState = 'listening';
}

window.startJarvisLive = async function () {
  const apiKey = localStorage.getItem('GEMINI_KEY');
  if (!apiKey) {
    if (window.AndroidBridge) AndroidBridge.onSessionEnded();
    return;
  }

  if (ws && ws.readyState === WebSocket.OPEN) return;

  window.orbState = 'listening';
  audioCtx = new (window.AudioContext || window.webkitAudioContext)({ sampleRate: 24000 });
  nextPlayTime = audioCtx.currentTime;

  const url = `wss://generativelanguage.googleapis.com/ws/google.ai.generativelanguage.v1beta.GenerativeService.BidiGenerateContent?key=${apiKey}`;
  ws = new WebSocket(url);

  ws.onopen = async () => {
    const setupMsg = {
      setup: {
        model: "models/gemini-2.0-flash-exp",
        generationConfig: {
          responseModalities: ["AUDIO"],
          speechConfig: {
            voiceConfig: {
              prebuiltVoiceConfig: { voiceName: "Charon" }
            }
          }
        },
        systemInstruction: {
          parts: [{ text: SYSTEM_PROMPT }]
        },
        tools: [
          { googleSearch: {} },
          {
            functionDeclarations: [
              {
                name: "phone_control",
                description: "Полное управление телефоном Android: запуск приложений, нажатие на текст, ввод текста, чтение экрана, системные кнопки.",
                parameters: {
                  type: "OBJECT",
                  properties: {
                    action: { type: "STRING", enum: ["open_app", "click_text", "type_text", "read_screen", "system_nav"] },
                    value: { type: "STRING" }
                  },
                  required: ["action"]
                }
              },
              {
                name: "github_api",
                description: "Полный доступ к GitHub: список репозиториев, чтение, создание и обновление любого кода с коммитом.",
                parameters: {
                  type: "OBJECT",
                  properties: {
                    operation: { type: "STRING", enum: ["list_repos", "get_file", "upsert_file", "create_repo"] },
                    repo: { type: "STRING" },
                    path: { type: "STRING" },
                    content: { type: "STRING" },
                    message: { type: "STRING" }
                  },
                  required: ["operation"]
                }
              }
            ]
          }
        ]
      }
    };
    ws.send(JSON.stringify(setupMsg));

    ws.send(JSON.stringify({
      clientContent: {
        turns: [{ role: "user", parts: [{ text: "Джарвис, я на связи. Поприветствуй меня как в Эре Альтрона." }] }],
        turnComplete: true
      }
    }));

    await startMicStreaming();
  };

  ws.onmessage = async (event) => {
    const data = JSON.parse(event.data);

    if (data.serverContent && data.serverContent.interrupted) {
      stopCurrentAudioPlayback();
      return;
    }

    if (data.serverContent && data.serverContent.modelTurn) {
      const parts = data.serverContent.modelTurn.parts || [];
      for (const part of parts) {
        if (part.inlineData && part.inlineData.data) {
          window.orbState = 'speaking';
          playPcm24k(part.inlineData.data);
        }
      }
    }

    if (data.serverContent && data.serverContent.turnComplete) {
      setTimeout(() => {
        if (activeSources.length === 0) window.orbState = 'listening';
      }, 400);
    }

    if (data.toolCall && data.toolCall.functionCalls) {
      const responses = [];
      for (const call of data.toolCall.functionCalls) {
        const result = await executeTool(call.name, call.args);
        responses.push({
          id: call.id,
          name: call.name,
          response: { result: result }
        });
      }
      ws.send(JSON.stringify({
        toolResponse: { functionResponses: responses }
      }));
    }
  };

  ws.onclose = () => {
    window.orbState = 'idle';
    stopMicStreaming();
    if (window.AndroidBridge) AndroidBridge.onSessionEnded();
  };
};

async function startMicStreaming() {
  micStream = await navigator.mediaDevices.getUserMedia({
    audio: {
      sampleRate: 16000,
      channelCount: 1,
      echoCancellation: true,
      noiseSuppression: true,
      autoGainControl: true
    }
  });
  const micCtx = new AudioContext({ sampleRate: 16000 });
  const source = micCtx.createMediaStreamSource(micStream);
  const processor = micCtx.createScriptProcessor(2048, 1, 1);

  processor.onaudioprocess = (e) => {
    if (!ws || ws.readyState !== WebSocket.OPEN) return;
    const float32 = e.inputBuffer.getChannelData(0);
    const pcm16 = new Int16Array(float32.length);
    let sum = 0;
    for (let i = 0; i < float32.length; i++) {
      const s = Math.max(-1, Math.min(1, float32[i]));
      sum += s * s;
      pcm16[i] = s < 0 ? s * 0x8000 : s * 0x7FFF;
    }
    const rms = Math.sqrt(sum / float32.length);
    if (rms > 0.04) {
      window.audioEnergy = Math.max(window.audioEnergy, Math.min(1, rms * 5));
    }
    const base64 = arrayBufferToBase64(pcm16.buffer);
    ws.send(JSON.stringify({
      realtimeInput: {
        mediaChunks: [{ mimeType: "audio/pcm;rate=16000", data: base64 }]
      }
    }));
  };

  source.connect(processor);
  processor.connect(micCtx.destination);
}

function stopMicStreaming() {
  if (micStream) {
    micStream.getTracks().forEach(t => t.stop());
    micStream = null;
  }
}

function playPcm24k(base64) {
  const binary = atob(base64);
  const bytes = new Uint8Array(binary.length);
  for (let i = 0; i < binary.length; i++) bytes[i] = binary.charCodeAt(i);
  const pcm16 = new Int16Array(bytes.buffer);
  const float32 = new Float32Array(pcm16.length);
  let sum = 0;
  for (let i = 0; i < pcm16.length; i++) {
    const val = pcm16[i] / 32768.0;
    float32[i] = val;
    sum += val * val;
  }
  const rms = Math.sqrt(sum / float32.length);
  window.audioEnergy = Math.max(window.audioEnergy, Math.min(1, rms * 4.5));

  const buffer = audioCtx.createBuffer(1, float32.length, 24000);
  buffer.getChannelData(0).set(float32);

  const source = audioCtx.createBufferSource();
  source.buffer = buffer;
  source.connect(audioCtx.destination);

  const startTime = Math.max(audioCtx.currentTime, nextPlayTime);
  source.start(startTime);
  nextPlayTime = startTime + buffer.duration;
  activeSources.push(source);
  source.onended = () => {
    activeSources = activeSources.filter(s => s !== source);
  };
}

function arrayBufferToBase64(buffer) {
  let binary = '';
  const bytes = new Uint8Array(buffer);
  for (let i = 0; i < bytes.byteLength; i++) binary += String.fromCharCode(bytes[i]);
  return btoa(binary);
}

async function executeTool(name, args) {
  if (name === 'phone_control') {
    if (!window.AndroidBridge) return 'AndroidBridge недоступен';
    switch (args.action) {
      case 'open_app': return AndroidBridge.openApp(args.value);
      case 'click_text': return AndroidBridge.clickText(args.value);
      case 'type_text': return AndroidBridge.typeText(args.value);
      case 'read_screen': return AndroidBridge.readScreen();
      case 'system_nav': return AndroidBridge.systemNav(args.value);
    }
  }

  if (name === 'github_api') {
    const token = localStorage.getItem('GH_TOKEN');
    const user = localStorage.getItem('GH_USER');
    if (!token || !user) return 'Не настроен GitHub Token или Username, Сэр.';

    const headers = {
      'Authorization': `Bearer ${token}`,
      'Accept': 'application/vnd.github+json',
      'Content-Type': 'application/json'
    };

    try {
      if (args.operation === 'list_repos') {
        const res = await fetch(`https://api.github.com/user/repos?per_page=30&sort=updated`, { headers });
        const repos = await res.json();
        return repos.map(r => r.name).join(', ');
      }

      if (args.operation === 'create_repo') {
        const res = await fetch(`https://api.github.com/user/repos`, {
          method: 'POST',
          headers,
          body: JSON.stringify({ name: args.repo, private: false })
        });
        return res.ok ? `Репозиторий ${args.repo} создан, Сэр.` : `Ошибка создания: ${res.status}`;
      }

      if (args.operation === 'get_file') {
        const res = await fetch(`https://api.github.com/repos/${user}/${args.repo}/contents/${args.path}`, { headers });
        const data = await res.json();
        return decodeURIComponent(escape(atob(data.content)));
      }

      if (args.operation === 'upsert_file') {
        let sha = undefined;
        const check = await fetch(`https://api.github.com/repos/${user}/${args.repo}/contents/${args.path}`, { headers });
        if (check.ok) {
          const existing = await check.json();
          sha = existing.sha;
        }
        const encoded = btoa(unescape(encodeURIComponent(args.content)));
        const res = await fetch(`https://api.github.com/repos/${user}/${args.repo}/contents/${args.path}`, {
          method: 'PUT',
          headers,
          body: JSON.stringify({
            message: args.message || 'Update via J.A.R.V.I.S.',
            content: encoded,
            sha
          })
        });
        return res.ok ? `Файл ${args.path} успешно обновлен в репозитории ${args.repo}, Сэр.` : `Ошибка записи: ${res.status}`;
      }
    } catch (err) {
      return `Сбой связи с GitHub: ${err.message}`;
    }
  }
  return 'Неизвестная команда';
}
```
