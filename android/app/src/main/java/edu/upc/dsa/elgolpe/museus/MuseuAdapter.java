package edu.upc.dsa.elgolpe.museus;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import edu.upc.dsa.elgolpe.R;
import edu.upc.dsa.elgolpe.models.Museo;

/** Llista de museus (issue #49): nom, dificultat, obra i recompensa. Tocant-ne un s'obre el detall. */
public class MuseuAdapter extends RecyclerView.Adapter<MuseuAdapter.ViewHolder> {

    public interface OnMuseuListener {
        void onMuseu(Museo museo);
    }

    private final List<Museo> museus = new ArrayList<>();
    private final OnMuseuListener listener;

    public MuseuAdapter(OnMuseuListener listener) {
        this.listener = listener;
    }

    public void setMuseus(List<Museo> nous) {
        museus.clear();
        if (nous != null) museus.addAll(nous);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_museu, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Museo m = museus.get(position);
        Context c = h.itemView.getContext();
        h.tvNom.setText(m.getNombre());
        h.tvDificultat.setText(c.getString(R.string.museu_dificultat, estrelles(m.getDificultad())));
        h.tvObra.setText(c.getString(R.string.museu_obra, m.getNombreObra()));
        h.tvRecompensa.setText(c.getString(R.string.museu_recompensa, m.getRecompensa()));
        h.itemView.setOnClickListener(v -> listener.onMuseu(m));
    }

    @Override
    public int getItemCount() {
        return museus.size();
    }

    /** La dificultat en estrelles, com a la web: 3 -> "★★★". */
    static String estrelles(int dificultat) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < dificultat; i++) sb.append("★");
        return sb.toString();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvNom, tvDificultat, tvObra, tvRecompensa;

        ViewHolder(View v) {
            super(v);
            tvNom = v.findViewById(R.id.tvNom);
            tvDificultat = v.findViewById(R.id.tvDificultat);
            tvObra = v.findViewById(R.id.tvObra);
            tvRecompensa = v.findViewById(R.id.tvRecompensa);
        }
    }
}
