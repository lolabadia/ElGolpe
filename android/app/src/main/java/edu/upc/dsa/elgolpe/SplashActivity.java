package edu.upc.dsa.elgolpe;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Pantalla d'inici (splash screen). És la primera que s'obre en engegar l'app:
 * mostra el nom del joc una estona i després decideix on anar.
 * - Si hi ha una sessió guardada a SharedPreferences, va directament a MainActivity.
 * - Si no, va a LoginActivity.
 */
public class SplashActivity extends AppCompatActivity {

    /** Quant de temps es veu l'splash, en mil·lisegons. */
    private static final long DURADA_MS = 1500;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable anarALaSeguent = this::anarALaSeguentPantalla;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        handler.postDelayed(anarALaSeguent, DURADA_MS);
    }

    @Override
    protected void onDestroy() {
        // Si l'usuari surt de l'app durant l'splash, no obrim cap pantalla després
        handler.removeCallbacks(anarALaSeguent);
        super.onDestroy();
    }

    private void anarALaSeguentPantalla() {
        SessionManager sessio = new SessionManager(this);
        Class<?> seguent = sessio.haySesion() ? MainActivity.class : LoginActivity.class;

        Intent intent = new Intent(this, seguent);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
