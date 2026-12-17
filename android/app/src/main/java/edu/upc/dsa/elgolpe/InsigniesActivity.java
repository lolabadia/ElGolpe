package edu.upc.dsa.elgolpe;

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

import edu.upc.dsa.elgolpe.api.ApiClient;
import edu.upc.dsa.elgolpe.models.Insignia;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Mínim 2 (EJ1): llista d'insígnies d'un usuari, amb la imatge i el nom.
 * S'obre des del perfil i rep l'id de l'usuari a l'Intent (EXTRA_USUARI_ID).
 * Demana les insígnies a l'API amb Retrofit: GET /user/{id}/badges.
 */
public class InsigniesActivity extends AppCompatActivity {

    public static final String EXTRA_USUARI_ID = "usuariId";

    private ProgressBar progress;
    private TextView tvMissatge;
    private InsigniaAdapter adapter;
    private int usuariId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_insignies);
        setTitle(R.string.insignies_titol);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        usuariId = getIntent().getIntExtra(EXTRA_USUARI_ID, -1);

        progress = findViewById(R.id.progress);
        tvMissatge = findViewById(R.id.tvMissatge);
        // si hi ha hagut un error, tocant el missatge es torna a intentar
        tvMissatge.setOnClickListener(v -> carregarInsignies());

        RecyclerView rvInsignies = findViewById(R.id.rvInsignies);
        rvInsignies.setLayoutManager(new LinearLayoutManager(this));
        rvInsignies.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        adapter = new InsigniaAdapter();
        rvInsignies.setAdapter(adapter);

        carregarInsignies();
    }

    /** Demana les insígnies de l'usuari a l'API i les mostra a la llista. */
    private void carregarInsignies() {
        progress.setVisibility(View.VISIBLE);
        tvMissatge.setVisibility(View.GONE);
        ApiClient.getApi().getInsignias(usuariId).enqueue(new Callback<List<Insignia>>() {
            @Override
            public void onResponse(@NonNull Call<List<Insignia>> call, @NonNull Response<List<Insignia>> response) {
                progress.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    adapter.setInsignies(response.body());
                    if (response.body().isEmpty()) mostrarMissatge(getString(R.string.insignies_buit));
                } else {
                    mostrarMissatge(getString(R.string.error_servidor, response.code()));
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Insignia>> call, @NonNull Throwable t) {
                progress.setVisibility(View.GONE);
                mostrarMissatge(getString(R.string.error_connexio) + "\n" + getString(R.string.insignies_reintentar));
            }
        });
    }

    private void mostrarMissatge(String missatge) {
        tvMissatge.setText(missatge);
        tvMissatge.setVisibility(View.VISIBLE);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
