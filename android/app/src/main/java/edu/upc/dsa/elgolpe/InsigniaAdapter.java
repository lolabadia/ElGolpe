package edu.upc.dsa.elgolpe;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

import edu.upc.dsa.elgolpe.models.Insignia;

/** Llista d'insígnies (mínim 2): la imatge es carrega amb Glide i al costat hi ha el nom. */
public class InsigniaAdapter extends RecyclerView.Adapter<InsigniaAdapter.ViewHolder> {

    private final List<Insignia> insignies = new ArrayList<>();

    public void setInsignies(List<Insignia> noves) {
        insignies.clear();
        if (noves != null) insignies.addAll(noves);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_insignia, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Insignia insignia = insignies.get(position);
        h.tvNom.setText(insignia.getName());
        Glide.with(h.itemView)
                .load(insignia.getAvatar())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_report_image)
                .into(h.ivImatge);
    }

    @Override
    public int getItemCount() {
        return insignies.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivImatge;
        final TextView tvNom;

        ViewHolder(View v) {
            super(v);
            ivImatge = v.findViewById(R.id.ivImatge);
            tvNom = v.findViewById(R.id.tvNom);
        }
    }
}
