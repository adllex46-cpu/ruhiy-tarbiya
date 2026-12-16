package uz.ruhiytarbiya.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import org.json.JSONObject;

public class Updater {
    // version.json manzili (GitHub ombori ulanganda to'ldiriladi)
    static final String URL_JSON = "@UPDATE_URL@";

    static int currentCode(Activity a) {
        try { return a.getPackageManager().getPackageInfo(a.getPackageName(), 0).versionCode; } catch (Exception e) { return 0; }
    }
    static String currentName(Activity a) {
        try { return a.getPackageManager().getPackageInfo(a.getPackageName(), 0).versionName; } catch (Exception e) { return "?"; }
    }

    static void check(final Activity a, final boolean manual) {
        if (URL_JSON.startsWith("@")) return;
        new Thread(new Runnable() { public void run() {
            try {
                HttpURLConnection c = (HttpURLConnection) new URL(URL_JSON + "?t=" + System.currentTimeMillis()).openConnection();
                c.setConnectTimeout(8000); c.setReadTimeout(8000); c.setUseCaches(false);
                BufferedReader r = new BufferedReader(new InputStreamReader(c.getInputStream(), "UTF-8"));
                StringBuilder sb = new StringBuilder(); String l;
                while ((l = r.readLine()) != null) sb.append(l).append('\n');
                r.close();
                final JSONObject o = new JSONObject(sb.toString());
                final int code = o.getInt("versionCode");
                if (code > currentCode(a)) {
                    a.runOnUiThread(new Runnable() { public void run() { prompt(a, o); } });
                } else if (manual) {
                    toast(a, "Sizda eng yangi versiya o'rnatilgan");
                }
            } catch (Exception e) {
                if (manual) toast(a, "Tekshirib bo'lmadi. Internetni tekshiring");
            }
        }}).start();
    }

    static void toast(final Activity a, final String t) {
        a.runOnUiThread(new Runnable() { public void run() { Toast.makeText(a, t, Toast.LENGTH_LONG).show(); } });
    }

    static void prompt(final Activity a, JSONObject o) {
        if (a.isFinishing()) return;
        final String apk = o.optString("apk");
        String msg = "Yangi versiya: " + o.optString("versionName") + "\n\n" + o.optString("notes")
            + "\n\nYozuvlaringiz saqlanib qoladi.";
        new AlertDialog.Builder(a)
            .setTitle("Yangilanish bor")
            .setMessage(msg)
            .setPositiveButton("Yangilash", new android.content.DialogInterface.OnClickListener() {
                public void onClick(android.content.DialogInterface d, int w) {
                    try { a.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(apk))); }
                    catch (Exception e) { toast(a, "Brauzer topilmadi"); }
                }})
            .setNegativeButton("Keyinroq", null)
            .show();
    }
}
