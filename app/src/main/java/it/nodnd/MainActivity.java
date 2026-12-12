// Compilazione: gradle assembleDebug
package it.nodnd;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.*;
import android.provider.Settings;
import android.widget.*;

public class MainActivity extends Activity {
    private Switch interruttore;
    private TextView stato;
    private SharedPreferences cfg;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        cfg = getSharedPreferences("cfg", MODE_PRIVATE);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        int p = (int) (24 * getResources().getDisplayMetrics().density);
        box.setPadding(p, p, p, p);

        stato = new TextView(this);
        stato.setTextSize(18);
        box.addView(stato);

        Button accesso = new Button(this);
        accesso.setText("1. Consenti accesso a Non disturbare");
        accesso.setOnClickListener(v -> startActivity(
                new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)));
        box.addView(accesso);

        Button batteria = new Button(this);
        batteria.setText("2. Escludi dal risparmio batteria");
        batteria.setOnClickListener(v -> startActivity(
                new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)));
        box.addView(batteria);

        interruttore = new Switch(this);
        interruttore.setText("3. Disattiva automaticamente");
        interruttore.setTextSize(18);
        interruttore.setPadding(0, p, 0, p);
        interruttore.setOnCheckedChangeListener((v, on) -> imposta(on));
        box.addView(interruttore);

        setContentView(box);

        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }
    }

    private boolean haAccesso() {
        return getSystemService(NotificationManager.class).isNotificationPolicyAccessGranted();
    }

    private void imposta(boolean on) {
        if (on && !haAccesso()) {
            Toast.makeText(this, "Prima consenti l'accesso (punto 1)", Toast.LENGTH_LONG).show();
            interruttore.setChecked(false);
            return;
        }
        cfg.edit().putBoolean("attivo", on).apply();
        if (on) DndService.avvia(this);
        else stopService(new Intent(this, DndService.class));
        aggiorna();
    }

    private void aggiorna() {
        stato.setText("Accesso: " + (haAccesso() ? "concesso" : "mancante")
                + "\nServizio: " + (cfg.getBoolean("attivo", false) ? "attivo" : "spento"));
    }

    @Override protected void onResume() {
        super.onResume();
        boolean on = cfg.getBoolean("attivo", false) && haAccesso();
        interruttore.setChecked(on);
        if (on) DndService.avvia(this);
        aggiorna();
    }
}
