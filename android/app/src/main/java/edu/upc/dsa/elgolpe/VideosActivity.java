package edu.upc.dsa.elgolpe;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

import edu.upc.dsa.elgolpe.api.ApiClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class VideosActivity extends AppCompatActivity {

    public static class Video {
        String video;
        String description;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ListView lista = new ListView(this);
        setContentView(lista);
        setTitle("Vídeos de suport");

        ApiClient.getApi().getVideos().enqueue(new Callback<List<Video>>() {
            @Override
            public void onResponse(Call<List<Video>> call, Response<List<Video>> response) {
                if (response.isSuccessful()) {
                    List<String> textos = new ArrayList<>();
                    for (Video v : response.body()) {
                        String descripcio = v.description != null ? v.description : "";
                        textos.add(descripcio + "\n" + v.video);
                    }
                    lista.setAdapter(new ArrayAdapter<>(VideosActivity.this, android.R.layout.simple_list_item_1, textos));
                    lista.setOnItemClickListener((parent, view, position, id) -> {
                        String url = response.body().get(position).video;
                        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                    });
                } else {
                    Toast.makeText(VideosActivity.this, "Error del servidor: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Video>> call, Throwable t) {
                Toast.makeText(VideosActivity.this, "No es pot connectar amb el servidor", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
