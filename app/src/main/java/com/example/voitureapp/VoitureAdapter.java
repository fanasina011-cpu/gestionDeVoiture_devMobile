package com.example.voitureapp;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class VoitureAdapter extends RecyclerView.Adapter<VoitureAdapter.VoitureViewHolder> {

    public interface OnVoitureActionListener {
        void onEdit(Voiture voiture);
        void onDelete(Voiture voiture);
        void onClick(Voiture voiture);
        void onToggleFavori(Voiture voiture);
        void onLongClick(Voiture voiture);
        void onSelectionToggled(Voiture voiture);
    }

    private List<Voiture> voitures = new ArrayList<>();
    private final OnVoitureActionListener listener;
    private boolean selectionMode = false;
    private final Set<Integer> selectedIds = new HashSet<>();

    public VoitureAdapter(OnVoitureActionListener listener) {
        this.listener = listener;
    }

    public void setVoitures(List<Voiture> nouvelleListe) {
        this.voitures = nouvelleListe;
        notifyDataSetChanged();
    }

    /** Utilise par le swipe-to-delete (ItemTouchHelper) pour recuperer l'element a une position */
    public Voiture getVoitureAt(int position) {
        return voitures.get(position);
    }

    public void setSelectionMode(boolean actif) {
        this.selectionMode = actif;
        if (!actif) selectedIds.clear();
        notifyDataSetChanged();
    }

    public boolean isSelectionMode() {
        return selectionMode;
    }

    public void toggleSelection(int id) {
        if (selectedIds.contains(id)) {
            selectedIds.remove(id);
        } else {
            selectedIds.add(id);
        }
        notifyDataSetChanged();
    }

    public List<Integer> getSelectedIds() {
        return new ArrayList<>(selectedIds);
    }

    public int getSelectionCount() {
        return selectedIds.size();
    }

    public void clearSelection() {
        selectedIds.clear();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VoitureViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_voiture, parent, false);
        return new VoitureViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VoitureViewHolder holder, int position) {
        Voiture v = voitures.get(position);
        holder.txtNom.setText(v.getTitreComplet());

        String sousTitre = (v.getDatenais() != null ? v.getDatenais() : "");
        if (v.getPrix() > 0) {
            NumberFormat nf = NumberFormat.getNumberInstance(Locale.FRANCE);
            sousTitre += "  ·  " + nf.format(v.getPrix()) + " Ar";
        }
        holder.txtDate.setText(sousTitre);
        holder.txtBadge.setVisibility(v.isControleDepasse() ? View.VISIBLE : View.GONE);

        if (v.getPhoto() != null && !v.getPhoto().isEmpty()) {
            try {
                holder.imgPhoto.setImageURI(Uri.parse(v.getPhoto()));
                holder.imgPhoto.setPadding(0, 0, 0, 0);
            } catch (Exception e) {
                holder.imgPhoto.setImageResource(R.drawable.ic_car_placeholder);
            }
        } else {
            holder.imgPhoto.setImageResource(R.drawable.ic_car_placeholder);
            int pad = (int) (10 * holder.itemView.getResources().getDisplayMetrics().density);
            holder.imgPhoto.setPadding(pad, pad, pad, pad);
        }

        holder.btnFavori.setImageResource(v.isFavori() ? R.drawable.ic_star : R.drawable.ic_star_border);

        boolean selectionne = selectedIds.contains(v.getIdvoit());
        holder.imgCheck.setVisibility(selectionMode ? View.VISIBLE : View.GONE);
        holder.layoutActions.setVisibility(selectionMode ? View.GONE : View.VISIBLE);
        holder.imgCheck.setImageResource(selectionne ? R.drawable.ic_check_circle : R.drawable.ic_radio_unchecked);

        holder.itemView.setOnClickListener(v1 -> {
            if (selectionMode) {
                listener.onSelectionToggled(v);
            } else {
                listener.onClick(v);
            }
        });
        holder.itemView.setOnLongClickListener(v1 -> {
            listener.onLongClick(v);
            return true;
        });
        holder.btnEdit.setOnClickListener(v1 -> listener.onEdit(v));
        holder.btnDelete.setOnClickListener(v1 -> listener.onDelete(v));
        holder.btnFavori.setOnClickListener(v1 -> listener.onToggleFavori(v));
    }

    @Override
    public int getItemCount() {
        return voitures.size();
    }

    static class VoitureViewHolder extends RecyclerView.ViewHolder {
        ImageView imgPhoto, imgCheck;
        TextView txtNom, txtDate, txtBadge;
        View btnEdit, btnDelete, layoutActions;
        ImageView btnFavori;

        VoitureViewHolder(@NonNull View itemView) {
            super(itemView);
            imgPhoto = itemView.findViewById(R.id.imgPhoto);
            imgCheck = itemView.findViewById(R.id.imgCheck);
            txtNom = itemView.findViewById(R.id.txtNom);
            txtDate = itemView.findViewById(R.id.txtDate);
            txtBadge = itemView.findViewById(R.id.txtBadge);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnFavori = itemView.findViewById(R.id.btnFavori);
            layoutActions = itemView.findViewById(R.id.layoutActions);
        }
    }
}
