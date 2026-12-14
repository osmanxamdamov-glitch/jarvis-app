package com.osman.jarvis;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.graphics.Rect;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Служба доступа: позволяет Джарвису видеть экран и управлять телефоном
 * (нажатия, ввод текста, прокрутка, кнопки назад/домой).
 * Включается вручную: Настройки -> Специальные возможности -> Jarvis.
 */
public class JarvisAccessibilityService extends AccessibilityService {
    public static volatile JarvisAccessibilityService instance;

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        instance = this;
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
    }

    @Override
    public void onInterrupt() {
    }

    @Override
    public boolean onUnbind(android.content.Intent intent) {
        instance = null;
        return super.onUnbind(intent);
    }

    @Override
    public void onDestroy() {
        instance = null;
        super.onDestroy();
    }

    public static boolean enabled() {
        return instance != null;
    }

    private static AccessibilityNodeInfo root() {
        JarvisAccessibilityService s = instance;
        return s == null ? null : s.getRootInActiveWindow();
    }

    /* ---------- чтение экрана ---------- */

    public static String readScreen() {
        AccessibilityNodeInfo r = root();
        if (r == null) return "error: экран сейчас недоступен, попробуй ещё раз";
        StringBuilder sb = new StringBuilder();
        sb.append("Приложение: ").append(r.getPackageName()).append("\n");
        int[] count = {0};
        walk(r, sb, count, 0);
        return sb.toString();
    }

    private static void walk(AccessibilityNodeInfo n, StringBuilder sb, int[] count, int depth) {
        if (n == null || count[0] >= 80 || depth > 30) return;
        if (!n.isVisibleToUser()) return;
        CharSequence t = n.getText();
        CharSequence d = n.getContentDescription();
        String label = "";
        if (t != null && t.length() > 0) label = t.toString();
        else if (d != null && d.length() > 0) label = d.toString();
        if (label.length() > 120) label = label.substring(0, 120);
        boolean edit = n.isEditable();
        if (label.length() > 0 || edit) {
            Rect b = new Rect();
            n.getBoundsInScreen(b);
            if (edit) sb.append("[поле] ");
            else if (n.isClickable()) sb.append("[кнопка] ");
            sb.append(label).append(" (").append(b.centerX()).append(",").append(b.centerY()).append(")\n");
            count[0]++;
        }
        for (int i = 0; i < n.getChildCount(); i++) {
            walk(n.getChild(i), sb, count, depth + 1);
        }
    }

    /* ---------- нажатия ---------- */

    public static String tapText(String text) {
        AccessibilityNodeInfo r = root();
        if (r == null) return "error: экран сейчас недоступен";
        if (text == null || text.trim().isEmpty()) return "error: пустой текст";
        List<AccessibilityNodeInfo> found = r.findAccessibilityNodeInfosByText(text);
        if (found == null || found.isEmpty()) {
            AccessibilityNodeInfo m = findByLabel(r, text.toLowerCase(Locale.ROOT));
            if (m == null) return "error: на экране нет «" + text + "»";
            found = Collections.singletonList(m);
        }
        for (AccessibilityNodeInfo n : found) {
            AccessibilityNodeInfo c = n;
            int up = 0;
            while (c != null && !c.isClickable() && up < 6) {
                c = c.getParent();
                up++;
            }
            if (c != null && c.isClickable() && c.performAction(AccessibilityNodeInfo.ACTION_CLICK)) {
                return "ok: нажал «" + text + "»";
            }
        }
        Rect b = new Rect();
        found.get(0).getBoundsInScreen(b);
        return tapXY(b.centerX(), b.centerY());
    }

    private static AccessibilityNodeInfo findByLabel(AccessibilityNodeInfo n, String q) {
        if (n == null) return null;
        CharSequence d = n.getContentDescription();
        CharSequence t = n.getText();
        if ((d != null && d.toString().toLowerCase(Locale.ROOT).contains(q))
                || (t != null && t.toString().toLowerCase(Locale.ROOT).contains(q))) {
            return n;
        }
        for (int i = 0; i < n.getChildCount(); i++) {
            AccessibilityNodeInfo r = findByLabel(n.getChild(i), q);
            if (r != null) return r;
        }
        return null;
    }

    public static String tapXY(int x, int y) {
        JarvisAccessibilityService s = instance;
        if (s == null) return "error: служба доступа не включена";
        Path p = new Path();
        p.moveTo(x, y);
        GestureDescription.Builder b = new GestureDescription.Builder();
        b.addStroke(new GestureDescription.StrokeDescription(p, 0, 60));
        boolean ok = s.dispatchGesture(b.build(), null, null);
        return ok ? "ok: тап (" + x + "," + y + ")" : "error: жест не принят системой";
    }

    public static String swipe(String dir) {
        JarvisAccessibilityService s = instance;
        if (s == null) return "error: служба доступа не включена";
        DisplayMetrics m = s.getResources().getDisplayMetrics();
        float w = m.widthPixels;
        float h = m.heightPixels;
        float x1 = w / 2f, y1 = h / 2f, x2 = x1, y2 = y1;
        String d = dir == null ? "" : dir.toLowerCase(Locale.ROOT).trim();
        if (d.startsWith("down") || d.startsWith("вниз")) {
            y1 = h * 0.75f;
            y2 = h * 0.25f;
        } else if (d.startsWith("up") || d.startsWith("вверх")) {
            y1 = h * 0.25f;
            y2 = h * 0.75f;
        } else if (d.startsWith("left") || d.startsWith("влево")) {
            x1 = w * 0.8f;
            x2 = w * 0.2f;
        } else if (d.startsWith("right") || d.startsWith("вправо")) {
            x1 = w * 0.2f;
            x2 = w * 0.8f;
        } else {
            return "error: направление: up, down, left или right";
        }
        Path p = new Path();
        p.moveTo(x1, y1);
        p.lineTo(x2, y2);
        GestureDescription.Builder b = new GestureDescription.Builder();
        b.addStroke(new GestureDescription.StrokeDescription(p, 0, 320));
        boolean ok = s.dispatchGesture(b.build(), null, null);
        return ok ? "ok: свайп " + d : "error: жест не принят системой";
    }

    /* ---------- ввод текста ---------- */

    public static String typeText(String text) {
        AccessibilityNodeInfo r = root();
        if (r == null) return "error: экран сейчас недоступен";
        AccessibilityNodeInfo f = r.findFocus(AccessibilityNodeInfo.FOCUS_INPUT);
        if (f == null) f = firstEditable(r);
        if (f == null) return "error: на экране нет поля ввода";
        f.performAction(AccessibilityNodeInfo.ACTION_FOCUS);
        Bundle args = new Bundle();
        args.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text == null ? "" : text);
        boolean ok = f.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args);
        return ok ? "ok: текст введён" : "error: не удалось ввести текст";
    }

    private static AccessibilityNodeInfo firstEditable(AccessibilityNodeInfo n) {
        if (n == null) return null;
        if (n.isEditable() && n.isVisibleToUser()) return n;
        for (int i = 0; i < n.getChildCount(); i++) {
            AccessibilityNodeInfo r = firstEditable(n.getChild(i));
            if (r != null) return r;
        }
        return null;
    }

    /* ---------- системные кнопки ---------- */

    public static String press(String key) {
        JarvisAccessibilityService s = instance;
        if (s == null) return "error: служба доступа не включена";
        String k = key == null ? "" : key.toLowerCase(Locale.ROOT).trim();
        int action;
        switch (k) {
            case "back":
                action = GLOBAL_ACTION_BACK;
                break;
            case "home":
                action = GLOBAL_ACTION_HOME;
                break;
            case "recents":
                action = GLOBAL_ACTION_RECENTS;
                break;
            case "notifications":
                action = GLOBAL_ACTION_NOTIFICATIONS;
                break;
            case "quick_settings":
                action = GLOBAL_ACTION_QUICK_SETTINGS;
                break;
            case "lock":
                action = GLOBAL_ACTION_LOCK_SCREEN;
                break;
            case "screenshot":
                action = GLOBAL_ACTION_TAKE_SCREENSHOT;
                break;
            case "power":
                action = GLOBAL_ACTION_POWER_DIALOG;
                break;
            default:
                return "error: кнопки: back, home, recents, notifications, quick_settings, lock, screenshot";
        }
        return s.performGlobalAction(action) ? "ok: " + k : "error: система не выполнила " + k;
    }
}
