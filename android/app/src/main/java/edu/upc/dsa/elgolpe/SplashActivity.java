package edu.upc.dsa.elgolpe;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Pantalla d'inici: es veu un moment i després va al menú (si ja hi ha sessió guardada
 * a SharedPreferences) o al login.
 */
public class SplashActivity extends AppCompatActivity {

    private static final long ESPERA_MS = 1500;

    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        handler.postDelayed(this::continuar, ESPERA_MS);
    }

    private void continuar() {
        SessionManager sessio = new SessionManager(this);
        Class<?> destinacio = sessio.haySesion() ? MainActivity.class : LoginActivity.class;
        startActivity(new Intent(this, destinacio));
        finish();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
