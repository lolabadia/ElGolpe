package edu.upc.dsa.elgolpe.museus;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import edu.upc.dsa.elgolpe.R;
import edu.upc.dsa.elgolpe.api.ApiClient;
import edu.upc.dsa.elgolpe.models.Museo;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Detall d'un museu (issue #49, GET /museos/{id}): les dades i el mapa dibuixat amb MapaView (issue #59).
 * Rep l'id del museu a l'Intent (EXTRA_ID).
 */
public class MuseuActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "museuId";

    private int museuId;
    private TextView tvMissatge;
    private ProgressBar progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_museu);
        setTitle(R.string.museus_titol);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        museuId = getIntent().getIntExtra(EXTRA_ID, -1);
        tvMissatge = findViewById(R.id.tvMissatge);
        progress = findViewById(R.id.progress);
        tvMissatge.setOnClickListener(v -> carregarMuseu()); // tocar per reintentar

        carregarMuseu();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void carregarMuseu() {
        progress.setVisibility(View.VISIBLE);
        tvMissatge.setVisibility(View.GONE);

        ApiClient.getApi().getMuseo(museuId).enqueue(new Callback<Museo>() {
            @Override
            public void onResponse(@NonNull Call<Museo> call, @NonNull Response<Museo> response) {
                progress.setVisibility(View.GONE);
                if (response.code() == 200 && response.body() != null) {
                    mostrarMuseu(response.body());
                } else if (response.code() == 404) {
                    mostrarMissatge(getString(R.string.museu_no_existeix));
                } else {
                    mostrarMissatge(getString(R.string.error_servidor, response.code())
                            + "\n" + getString(R.string.tocar_reintentar));
                }
            }

            @Override
            public void onFailure(@NonNull Call<Museo> call, @NonNull Throwable t) {
                progress.setVisibility(View.GONE);
                mostrarMissatge(getString(R.string.error_connexio) + "\n" + getString(R.string.tocar_reintentar));
            }
        });
    }

    private void mostrarMuseu(Museo m) {
        setTitle(m.getNombre());
        ((TextView) findViewById(R.id.tvNom)).setText(m.getNombre());
        ((TextView) findViewById(R.id.tvDificultat)).setText(
                getString(R.string.museu_dificultat, MuseuAdapter.estrelles(m.getDificultad())));
        ((TextView) findViewById(R.id.tvObra)).setText(getString(R.string.museu_obra, m.getNombreObra()));
        ((TextView) findViewById(R.id.tvRecompensa)).setText(getString(R.string.museu_recompensa, m.getRecompensa()));
        ((TextView) findViewById(R.id.tvMida)).setText(getString(R.string.museu_mida, m.getAncho(), m.getAlto()));

        if (m.getMapa() == null || m.getMapa().isEmpty()) {
            mostrarMissatge(getString(R.string.museu_sense_mapa));
            return;
        }
        MapaView mapa = findViewById(R.id.mapa);
        mapa.setMapa(m.getMapa());
        mapa.setVisibility(View.VISIBLE);
        findViewById(R.id.tvLlegenda).setVisibility(View.VISIBLE);
    }

    private void mostrarMissatge(String missatge) {
        tvMissatge.setText(missatge);
        tvMissatge.setVisibility(View.VISIBLE);
    }
}
