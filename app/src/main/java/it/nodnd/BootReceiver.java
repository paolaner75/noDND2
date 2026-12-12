// Compilazione: gradle assembleDebug
package it.nodnd;

import android.content.*;

/** Riavvia il servizio dopo l'accensione o l'aggiornamento dell'app. */
public class BootReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i) {
        String a = i.getAction();
        boolean valido = Intent.ACTION_BOOT_COMPLETED.equals(a)
                || Intent.ACTION_MY_PACKAGE_REPLACED.equals(a);
        if (valido && c.getSharedPreferences("cfg", Context.MODE_PRIVATE)
                .getBoolean("attivo", false)) {
            DndService.avvia(c);
        }
    }
}
