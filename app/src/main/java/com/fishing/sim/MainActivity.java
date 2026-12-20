package com.fishing.sim;

import android.app.Activity;
import android.media.AudioAttributes;
import android.os.Build;
import android.os.Bundle;
import android.os.Vibrator;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;

/**
 * Faithful re-implementation of the original APK's single class
 * (com.fishing.sim.MainActivity), decompiled from classes.dex.
 *
 * Original behaviour (dex strings/opcodes):
 *   - WebView created in code, kept in field "w"
 *   - Settings: setJavaScriptEnabled(true), setDomStorageEnabled(true),
 *     setMediaPlaybackRequiresUserGesture(false)
 *   - WebView.setBackgroundColor(0xFF0B1519)
 *   - setContentView(webView)
 *   - getWindow().addFlags(0x80)  -> FLAG_KEEP_SCREEN_ON
 *   - getWindow().getDecorView().setSystemUiVisibility(0x1706)
 *   - addJavascriptInterface(this, "AndroidVib")
 *   - loadUrl("file:///android_asset/www/index.html")
 *   - onPause/onResume -> super + webView.onPause()/onResume()
 *   - onWindowFocusChanged(hasFocus) -> re-apply 0x1706 when hasFocus
 *   - @JavascriptInterface vib(int ms) -> Vibrator.vibrate((long) ms,
 *       new AudioAttributes.Builder().setUsage(USAGE_ALARM).build())
 *
 * targetSdk 36 note: on Android 11+ (API 30+) the legacy
 * setSystemUiVisibility() flags are deprecated (and Android 15+ enforces
 * edge-to-edge), so on API 30+ the same immersive fullscreen state is applied
 * through WindowInsetsController + setDecorFitsSystemWindows(false).
 * On API 21-29 the exact original call (0x1706) is used.
 */
public class MainActivity extends Activity {

    /** SYSTEM_UI_FLAG_LAYOUT_STABLE | LAYOUT_HIDE_NAVIGATION | LAYOUT_FULLSCREEN | IMMERSIVE_STICKY | FULLSCREEN | HIDE_NAVIGATION */
    private static final int ORIGINAL_SYSTEM_UI_FLAGS = 0x1706;

    /** Same colour as the page body (#0b1519), matches original 0xFF0B1519. */
    private static final int ORIGINAL_BACKGROUND_COLOR = 0xFF0B1519;

    WebView w;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WebView webView = new WebView(this);
        this.w = webView;

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);

        webView.setBackgroundColor(ORIGINAL_BACKGROUND_COLOR);

        setContentView(webView);

        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON); // 0x80, same as original

        applyImmersiveFullscreen(window);

        webView.addJavascriptInterface(this, "AndroidVib");
        webView.loadUrl("file:///android_asset/www/index.html");
    }

    private void applyImmersiveFullscreen(Window window) {
        View decorView = window.getDecorView();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // API 30+: modern, non-deprecated equivalent of the original 0x1706 flags,
            // also covers Android 15/16 enforced edge-to-edge (targetSdk 36).
            window.setDecorFitsSystemWindows(false);
            WindowInsetsController controller = window.getInsetsController();
            if (controller != null) {
                controller.hide(WindowInsets.Type.systemBars());
                controller.setSystemBarsBehavior(
                        WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        } else {
            // API 21-29: exact original call.
            decorView.setSystemUiVisibility(ORIGINAL_SYSTEM_UI_FLAGS);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (w != null) {
            w.onPause();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (w != null) {
            w.onResume();
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            applyImmersiveFullscreen(getWindow());
        }
    }

    @JavascriptInterface
    public void vib(int ms) {
        Vibrator vibrator = (Vibrator) getSystemService("vibrator");
        if (vibrator == null) {
            return;
        }
        AudioAttributes attributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .build();
        vibrator.vibrate((long) ms, attributes);
    }
}
