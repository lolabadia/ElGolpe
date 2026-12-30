package edu.upc.dsa.elgolpe.ranking;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import edu.upc.dsa.elgolpe.R;
import edu.upc.dsa.elgolpe.api.ApiClient;
import edu.upc.dsa.elgolpe.models.Ranking;
import edu.upc.dsa.elgolpe.models.RankingMonedas;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Rànquing (issue #50): per museus completats (GET /ranking) o per monedes (GET /ranking/monedas).
 */
public class RankingActivity extends AppCompatActivity {

    private RankingAdapter adapter;
    private TextView tvTipus;
    private TextView tvMissatge;
    private ProgressBar progress;
    private boolean perMonedes = false; // quin rànquing s'està mostrant

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ranking);
        setTitle(R.string.ranking_titol);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        tvTipus = findViewById(R.id.tvTipus);
        tvMissatge = findViewById(R.id.tvMissatge);
        progress = findViewById(R.id.progress);

        RecyclerView recycler = findViewById(R.id.recycler);
        adapter = new RankingAdapter();
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        recycler.setAdapter(adapter);

        Button btnMuseus = findViewById(R.id.btnMuseus);
        Button btnMonedes = findViewById(R.id.btnMonedes);
        btnMuseus.setOnClickListener(v -> {
            perMonedes = false;
            carregar();
        });
        btnMonedes.setOnClickListener(v -> {
            perMonedes = true;
            carregar();
        });
        tvMissatge.setOnClickListener(v -> carregar()); // tocar per reintentar

        carregar();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void carregar() {
        adapter.setFiles(new ArrayList<>());
        progress.setVisibility(View.VISIBLE);
        tvMissatge.setVisibility(View.GONE);
        if (perMonedes) carregarMonedes();
        else carregarMuseus();
    }

    private void carregarMuseus() {
        tvTipus.setText(R.string.ranking_per_museus);
        ApiClient.getApi().getRanking().enqueue(new Callback<List<Ranking>>() {
            @Override
            public void onResponse(@NonNull Call<List<Ranking>> call, @NonNull Response<List<Ranking>> response) {
                progress.setVisibility(View.GONE);
                if (response.code() == 200 && response.body() != null) {
                    List<RankingAdapter.Fila> files = new ArrayList<>();
                    for (Ranking r : response.body()) {
                        String valor = getString(R.string.ranking_valor_museus,
                                r.getMuseosCompletados(), temps(r.getTiempoTotal()));
                        files.add(new RankingAdapter.Fila(r.getPosicion(), r.getNombre(), valor));
                    }
                    mostrar(files);
                } else {
                    errorServidor(response.code());
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Ranking>> call, @NonNull Throwable t) {
                errorConnexio();
            }
        });
    }

    private void carregarMonedes() {
        tvTipus.setText(R.string.ranking_per_monedes);
        ApiClient.getApi().getRankingMonedas().enqueue(new Callback<List<RankingMonedas>>() {
            @Override
            public void onResponse(@NonNull Call<List<RankingMonedas>> call, @NonNull Response<List<RankingMonedas>> response) {
                progress.setVisibility(View.GONE);
                if (response.code() == 200 && response.body() != null) {
                    List<RankingAdapter.Fila> files = new ArrayList<>();
                    for (RankingMonedas r : response.body()) {
                        String valor = getString(R.string.ranking_valor_monedes, r.getMonedas());
                        files.add(new RankingAdapter.Fila(r.getPosicion(), r.getNombre(), valor));
                    }
                    mostrar(files);
                } else {
                    errorServidor(response.code());
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<RankingMonedas>> call, @NonNull Throwable t) {
                errorConnexio();
            }
        });
    }

    private void mostrar(List<RankingAdapter.Fila> files) {
        adapter.setFiles(files);
        if (files.isEmpty()) mostrarMissatge(getString(R.string.ranking_buit));
    }

    private void errorServidor(int codi) {
        progress.setVisibility(View.GONE);
        mostrarMissatge(getString(R.string.error_servidor, codi) + "\n" + getString(R.string.tocar_reintentar));
    }

    private void errorConnexio() {
        progress.setVisibility(View.GONE);
        mostrarMissatge(getString(R.string.error_connexio) + "\n" + getString(R.string.tocar_reintentar));
    }

    private void mostrarMissatge(String missatge) {
        tvMissatge.setText(missatge);
        tvMissatge.setVisibility(View.VISIBLE);
    }

    /** Els segons com a minuts:segons, p. ex. 125 -> "2:05". */
    private static String temps(int segons) {
        return String.format(Locale.getDefault(), "%d:%02d", segons / 60, segons % 60);
    }
}