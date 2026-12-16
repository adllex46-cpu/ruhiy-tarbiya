package uz.ruhiytarbiya.app;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import java.util.Calendar;

public class Reminder extends BroadcastReceiver {
    static final String CH = "eslatmalar";
    static final int IMMUTABLE = 0x04000000;

    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("rt", 0); }

    static void firstRun(Context c) {
        SharedPreferences p = prefs(c);
        if (!p.getBoolean("init", false)) {
            p.edit().putBoolean("init", true).apply();
        }
        scheduleDaily(c, "morning");
        scheduleDaily(c, "evening");
    }

    static PendingIntent pi(Context c, int code, Intent i) {
        return PendingIntent.getBroadcast(c, code, i, PendingIntent.FLAG_UPDATE_CURRENT | IMMUTABLE);
    }

    static void scheduleDaily(Context c, String which) {
        SharedPreferences p = prefs(c);
        boolean morning = which.equals("morning");
        int code = morning ? 1 : 2;
        Intent i = new Intent(c, Reminder.class).putExtra("daily", which);
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        PendingIntent op = pi(c, code, i);
        am.cancel(op);
        if (!p.getBoolean(which + "_on", true)) return;
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, p.getInt(which + "_h", morning ? 7 : 21));
        cal.set(Calendar.MINUTE, p.getInt(which + "_m", 0));
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        if (cal.getTimeInMillis() <= System.currentTimeMillis() + 1000) cal.add(Calendar.DAY_OF_YEAR, 1);
        set(am, cal.getTimeInMillis(), op);
    }

    static void scheduleOnce(Context c, long at, String title, String body) {
        if (at <= System.currentTimeMillis()) return;
        Intent i = new Intent(c, Reminder.class).putExtra("title", title).putExtra("body", body);
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        set(am, at, pi(c, 100, i));
    }

    static void set(AlarmManager am, long at, PendingIntent op) {
        if (Build.VERSION.SDK_INT >= 23) am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, op);
        else am.set(AlarmManager.RTC_WAKEUP, at, op);
    }

    @Override
    public void onReceive(Context c, Intent in) {
        String a = in.getAction();
        if (a != null && a.equals(Intent.ACTION_BOOT_COMPLETED)) { firstRun(c); return; }
        String daily = in.getStringExtra("daily");
        String title, body;
        if ("morning".equals(daily)) {
            title = "Ertalabki niyat";
            body = "Bugungi qaroringizni bir o'qib, niyat qilib oling.";
        } else if ("evening".equals(daily)) {
            title = "Kechki muhosaba";
            body = "Bugun qanday o'tdi? Uch qisqa savol sizni kutmoqda.";
        } else {
            title = in.getStringExtra("title");
            body = in.getStringExtra("body");
        }
        show(c, title == null ? "Ruhiy tarbiya" : title, body == null ? "" : body);
        if (daily != null) scheduleDaily(c, daily);
    }

    static void show(Context c, String title, String body) {
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        Notification.Builder nb;
        try {
            if (Build.VERSION.SDK_INT >= 26) {
                Class<?> chc = Class.forName("android.app.NotificationChannel");
                Object ch = chc.getConstructor(String.class, CharSequence.class, int.class)
                        .newInstance(CH, "Eslatmalar", 3);
                NotificationManager.class.getMethod("createNotificationChannel", chc).invoke(nm, ch);
                nb = Notification.Builder.class.getConstructor(Context.class, String.class).newInstance(c, CH);
            } else {
                nb = new Notification.Builder(c);
            }
        } catch (Exception e) {
            nb = new Notification.Builder(c);
        }
        Intent open = new Intent(c, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        PendingIntent cp = PendingIntent.getActivity(c, 0, open, PendingIntent.FLAG_UPDATE_CURRENT | IMMUTABLE);
        nb.setSmallIcon(android.R.drawable.ic_popup_reminder)
          .setContentTitle(title).setContentText(body)
          .setStyle(new Notification.BigTextStyle().bigText(body))
          .setColor(0xFF0F4A3C)
          .setAutoCancel(true).setContentIntent(cp);
        nm.notify((int) (System.currentTimeMillis() % 100000), nb.build());
    }
}
