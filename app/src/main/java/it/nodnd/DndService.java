// Compilazione: gradle assembleDebug
package it.nodnd;

import android.app.*;
import android.content.*;
import android.content.pm.ServiceInfo;
import android.os.*;

/** Servizio in primo piano: appena il Non disturbare si attiva, lo spegne. */
public class DndService extends Service {
    private static final String CANALE = "nodnd";

    private final BroadcastReceiver ricevitore = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) { spegni(); }
    };

    static void avvia(Context c) {
        c.startForegroundService(new Intent(c, DndService.class));
    }

    @Override public void onCreate() {
        super.onCreate();
        NotificationManager nm = getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel(
                CANALE, "Servizio attivo", NotificationManager.IMPORTANCE_LOW));
        PendingIntent apri = PendingIntent.getActivity(this, 0,
                new Intent(this, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
        Notification n = new Notification.Builder(this, CANALE)
                .setSmallIcon(android.R.drawable.ic_lock_silent_mode_off)
                .setContentTitle("No DND attivo")
                .setContentText("Il Non disturbare viene disattivato automaticamente")
                .setContentIntent(apri)
                .setOngoing(true)
                .build();
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        } else {
            startForeground(1, n);
        }
        IntentFilter f = new IntentFilter(NotificationManager.ACTION_INTERRUPTION_FILTER_CHANGED);
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(ricevitore, f, Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(ricevitore, f);
        }
    }

    @Override public int onStartCommand(Intent i, int flags, int id) {
        spegni();
        return START_STICKY;
    }

    private void spegni() {
        NotificationManager nm = getSystemService(NotificationManager.class);
        if (!nm.isNotificationPolicyAccessGranted()) return;
        int stato = nm.getCurrentInterruptionFilter();
        if (stato != NotificationManager.INTERRUPTION_FILTER_ALL
                && stato != NotificationManager.INTERRUPTION_FILTER_UNKNOWN) {
            nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_ALL);
        }
    }

    @Override public void onDestroy() {
        unregisterReceiver(ricevitore);
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent i) { return null; }
}
