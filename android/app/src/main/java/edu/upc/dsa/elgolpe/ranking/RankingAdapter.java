package edu.upc.dsa.elgolpe.ranking;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import edu.upc.dsa.elgolpe.R;

/** Files del rànquing (issue #50): posició, nom i el valor (museus i temps, o monedes). */
public class RankingAdapter extends RecyclerView.Adapter<RankingAdapter.ViewHolder> {

    /** Una fila ja preparada per mostrar: així el mateix adapter serveix per als dos rànquings. */
    public static class Fila {
        final int posicio;
        final String nom;
        final String valor;

        public Fila(int posicio, String nom, String valor) {
            this.posicio = posicio;
            this.nom = nom;
            this.valor = valor;
        }
    }

    private final List<Fila> files = new ArrayList<>();

    public void setFiles(List<Fila> noves) {
        files.clear();
        files.addAll(noves);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_ranking, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Fila f = files.get(position);
        h.tvPosicio.setText(h.itemView.getContext().getString(R.string.ranking_posicio, f.posicio));
        h.tvNom.setText(f.nom);
        h.tvValor.setText(f.valor);
    }

    @Override
    public int getItemCount() {
        return files.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvPosicio, tvNom, tvValor;

        ViewHolder(View v) {
            super(v);
            tvPosicio = v.findViewById(R.id.tvPosicio);
            tvNom = v.findViewById(R.id.tvNom);
            tvValor = v.findViewById(R.id.tvValor);
        }
    }
}