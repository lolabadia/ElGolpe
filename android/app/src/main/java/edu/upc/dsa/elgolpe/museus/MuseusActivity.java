package edu.upc.dsa.elgolpe.museus;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import edu.upc.dsa.elgolpe.R;
import edu.upc.dsa.elgolpe.api.ApiClient;
import edu.upc.dsa.elgolpe.models.Museo;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Llista de museus (issue #49, GET /museos). Tocant-ne un s'obre MuseuActivity amb el detall i el mapa.
 */
public class MuseusActivity extends AppCompatActivity {

    private MuseuAdapter adapter;
    private TextView tvMissatge;
    private ProgressBar progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_museus);
        setTitle(R.string.museus_titol);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        tvMissatge = findViewById(R.id.tvMissatge);
        progress = findViewById(R.id.progress);

        RecyclerView recycler = findViewById(R.id.recycler);
        adapter = new MuseuAdapter(this::obrirMuseu);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        recycler.setAdapter(adapter);

        tvMissatge.setOnClickListener(v -> carregarMuseus()); // tocar per reintentar

        carregarMuseus();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void carregarMuseus() {
        progress.setVisibility(View.VISIBLE);
        tvMissatge.setVisibility(View.GONE);

        ApiClient.getApi().getMuseos().enqueue(new Callback<List<Museo>>() {
            @Override
            public void onResponse(@NonNull Call<List<Museo>> call, @NonNull Response<List<Museo>> response) {
                progress.setVisibility(View.GONE);
                if (response.code() == 200 && response.body() != null) {
                    adapter.setMuseus(response.body());
                    if (response.body().isEmpty()) mostrarMissatge(getString(R.string.museus_buit));
                } else {
                    mostrarMissatge(getString(R.string.error_servidor, response.code())
                            + "\n" + getString(R.string.tocar_reintentar));
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Museo>> call, @NonNull Throwable t) {
                progress.setVisibility(View.GONE);
                mostrarMissatge(getString(R.string.error_connexio) + "\n" + getString(R.string.tocar_reintentar));
            }
        });
    }

    private void obrirMuseu(Museo m) {
        Intent intent = new Intent(this, MuseuActivity.class);
        intent.putExtra(MuseuActivity.EXTRA_ID, m.getId());
        startActivity(intent);
    }

    private void mostrarMissatge(String missatge) {
        tvMissatge.setText(missatge);
        tvMissatge.setVisibility(View.VISIBLE);
    }
}
