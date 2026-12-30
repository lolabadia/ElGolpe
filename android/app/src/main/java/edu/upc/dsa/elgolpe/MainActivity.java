package edu.upc.dsa.elgolpe;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import edu.upc.dsa.elgolpe.botiga.BotigaActivity;
import edu.upc.dsa.elgolpe.botiga.InventariActivity;
import edu.upc.dsa.elgolpe.museus.MuseusActivity;
import edu.upc.dsa.elgolpe.ranking.RankingActivity;

/**
 * Pantalla després del login: mostra l'usuari i les monedes i porta al joc, als museus, a la botiga, a l'inventari i al perfil.
 */
public class MainActivity extends AppCompatActivity {

    // L'activitat del joc. Va pel nom perquè, si no s'ha exportat el joc, la classe no existeix
    private static final String ACTIVITAT_JOC = "com.unity3d.player.UnityPlayerGameActivity";

    private SessionManager sessio;

    // En sortir del joc, Unity retorna les monedes que té ara l'usuari (onResume les mostra)
    private final ActivityResultLauncher<Intent> joc = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), resultat -> {
                if (resultat.getResultCode() == RESULT_OK && resultat.getData() != null) {
                    sessio.setMonedas(resultat.getData().getIntExtra("monedas", sessio.getMonedas()));
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessio = new SessionManager(this);
        if (!sessio.haySesion()) {
            tornarAlLogin();
            return;
        }

        setContentView(R.layout.activity_main);

        Button btnJugar = findViewById(R.id.btnJugar);
        btnJugar.setOnClickListener(v -> jugar());

        Button btnMuseus = findViewById(R.id.btnMuseus);
        btnMuseus.setOnClickListener(v -> startActivity(new Intent(this, MuseusActivity.class)));

        Button btnRanking = findViewById(R.id.btnRanking);
        btnRanking.setOnClickListener(v -> startActivity(new Intent(this, RankingActivity.class)));

        Button btnBotiga = findViewById(R.id.btnBotiga);
        Button btnInventari = findViewById(R.id.btnInventari);
        btnBotiga.setOnClickListener(v -> startActivity(new Intent(this, BotigaActivity.class)));
        btnInventari.setOnClickListener(v -> startActivity(new Intent(this, InventariActivity.class)));

        Button btnPerfil = findViewById(R.id.btnPerfil);
        btnPerfil.setOnClickListener(v -> startActivity(new Intent(this, PerfilActivity.class)));

        // Minim 2: preguntes freqüents (GET /faqs)
        Button btnFaqs = findViewById(R.id.btnFaqs);
        btnFaqs.setOnClickListener(v -> startActivity(new Intent(this, FaqsActivity.class)));

        Button btnTancarSessio = findViewById(R.id.btnTancarSessio);
        btnTancarSessio.setOnClickListener(v -> {
            sessio.cerrarSesion();
            tornarAlLogin();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!sessio.haySesion()) return;
        // Al tornar d'altres pantalles (p. ex. després d'una compra) es refresquen les monedes
        TextView tvSalutacio = findViewById(R.id.tvSalutacio);
        TextView tvMonedes = findViewById(R.id.tvMonedes);
        tvSalutacio.setText(getString(R.string.main_salutacio, sessio.getNombre()));
        tvMonedes.setText(getString(R.string.main_monedes, sessio.getMonedas()));
    }

    /** Obre el joc de Unity amb l'usuari de la sessió, així no torna a demanar el login. */
    private void jugar() {
        try {
            Class.forName(ACTIVITAT_JOC, false, getClassLoader()); // false: només mira si existeix
        } catch (ClassNotFoundException e) {
            Toast.makeText(this, R.string.main_falta_joc, Toast.LENGTH_LONG).show();
            return;
        }
        Intent intent = new Intent();
        intent.setClassName(this, ACTIVITAT_JOC);
        intent.putExtra("id", sessio.getUsuarioId());
        intent.putExtra("nombre", sessio.getNombre());
        intent.putExtra("monedas", sessio.getMonedas());
        joc.launch(intent);
    }

    private void tornarAlLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}