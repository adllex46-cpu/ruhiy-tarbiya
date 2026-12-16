package uz.ruhiytarbiya.app;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

public class MainActivity extends Activity {
    WebView web;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (Build.VERSION.SDK_INT >= 21) getWindow().setStatusBarColor(Color.parseColor("#0f4a3c"));
        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setTextZoom(100);
        web.setWebViewClient(new WebViewClient());
        web.addJavascriptInterface(new Bridge(), "Android");
        setContentView(web);
        if (b != null) web.restoreState(b);
        else web.loadUrl("file:///android_asset/index.html");
        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
        }
        Reminder.firstRun(this);
        Updater.check(this, false);
    }

    @Override
    protected void onSaveInstanceState(Bundle o) { super.onSaveInstanceState(o); web.saveState(o); }

    @Override
    public void onBackPressed() {
        web.evaluateJavascript("window.rtBack ? rtBack() : false", new android.webkit.ValueCallback<String>() {
            public void onReceiveValue(String v) { if (!"true".equals(v)) finish(); }
        });
    }

    class Bridge {
        @JavascriptInterface
        public void copy(String text) {
            final String t = text;
            runOnUiThread(new Runnable() { public void run() {
                ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                cm.setPrimaryClip(ClipData.newPlainText("Ruhiy tarbiya", t));
                Toast.makeText(MainActivity.this, "Nusxa olindi", Toast.LENGTH_SHORT).show();
            }});
        }
        @JavascriptInterface
        public void setDaily(String which, int h, int m, boolean on) {
            Reminder.prefs(MainActivity.this).edit()
                .putInt(which + "_h", h).putInt(which + "_m", m).putBoolean(which + "_on", on).apply();
            Reminder.scheduleDaily(MainActivity.this, which);
        }
        @JavascriptInterface
        public String version() { return Updater.currentName(MainActivity.this); }
        @JavascriptInterface
        public void checkUpdate() { Updater.check(MainActivity.this, true); }
        @JavascriptInterface
        public String getDaily() {
            SharedPreferences p = Reminder.prefs(MainActivity.this);
            return "{\"morning\":{\"h\":" + p.getInt("morning_h", 7) + ",\"m\":" + p.getInt("morning_m", 0) + ",\"on\":" + p.getBoolean("morning_on", true) + "},"
                + "\"evening\":{\"h\":" + p.getInt("evening_h", 21) + ",\"m\":" + p.getInt("evening_m", 0) + ",\"on\":" + p.getBoolean("evening_on", true) + "}}";
        }
        @JavascriptInterface
        public void scheduleOnce(double at, String title, String body) {
            Reminder.scheduleOnce(MainActivity.this, (long) at, title, body);
        }
    }
}
