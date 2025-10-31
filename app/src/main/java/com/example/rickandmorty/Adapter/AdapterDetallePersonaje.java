package com.example.rickandmorty.Adapter;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.rickandmorty.Model.Personaje;
import com.example.rickandmorty.Presenter.PresenterFavoritos;
import com.example.rickandmorty.R;
import com.example.rickandmorty.Utils.TransformacionCircular;
import com.squareup.picasso.Picasso;

import java.util.List;

public class AdapterDetallePersonaje extends RecyclerView.Adapter<AdapterDetallePersonaje.DetalleViewHolder> {

    private List<Personaje> personajes;
    private Context context;
    private PresenterFavoritos presenterFavoritos;
    public interface OnFavoritoClickListener {
        void onFavoritoClick(Personaje personaje, boolean esFavorito);
    }

    private OnFavoritoClickListener favoritoClickListener;
    public AdapterDetallePersonaje(List<Personaje> personajes, Context context, PresenterFavoritos presenterFavoritos) {
        this.personajes = personajes;
        this.context = context;
        this.presenterFavoritos = presenterFavoritos;
    }

    @NonNull
    @Override
    public DetalleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.card_personaje, parent, false);
        return new DetalleViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DetalleViewHolder holder, int position) {
        Personaje character = personajes.get(position);

        int strokeColor = getStatusColor(character.getStatus());
        GradientDrawable border = new GradientDrawable();
        border.setShape(GradientDrawable.OVAL);
        border.setStroke(4, strokeColor);
        border.setColor(Color.TRANSPARENT);
        holder.imageView.setBackground(border);

        Picasso.get()
                .load(character.getImage())
                .transform(new TransformacionCircular())
                .into(holder.imageView);

        int statusColor = getStatusColor(character.getStatus());
        GradientDrawable statusBackground = new GradientDrawable();
        statusBackground.setShape(GradientDrawable.RECTANGLE);
        statusBackground.setCornerRadius(16f);
        statusBackground.setColor(statusColor);
        holder.status.setBackground(statusBackground);
        holder.status.setText(character.getStatus());

        holder.name.setText(character.getName());
        holder.species.setText(character.getSpecies());
        holder.gender.setText(character.getGender());
        holder.created.setText(character.getCreated());
        holder.id.setText("#" + character.getId());

        if (character.getOrigin() != null) {
            holder.origin.setText(character.getOrigin().getName());
        } else {
            holder.origin.setText("Desconocido");
        }

        if (character.getLocation() != null) {
            holder.location.setText(character.getLocation().getName());
        } else {
            holder.location.setText("Desconocida");
        }

        if (character.getEpisode() != null && !character.getEpisode().isEmpty()) {
            holder.episodes.setText(String.format("Aparece en %d episodios", character.getEpisode().size()));
        } else {
            holder.episodes.setText("No aparece en episodios");
        }

        actualizarIconoFavorito(holder, character);

        holder.imgFavorito.setOnClickListener(v -> {
            if (presenterFavoritos != null) {
                if (presenterFavoritos.esFavorito(character)) {
                    presenterFavoritos.removerFavorito(character);
                } else {
                    presenterFavoritos.agregarFavoritos(character);
                }
                actualizarIconoFavorito(holder, character);
            }
        });
    }

    private void actualizarIconoFavorito(DetalleViewHolder holder, Personaje character) {
        if (presenterFavoritos != null) {
            boolean esFavorito = presenterFavoritos.esFavorito(character);
            int resId = esFavorito ? R.drawable.ic_corazon_lleno : R.drawable.ic_corazon_vacio;
            holder.imgFavorito.setImageResource(resId);
        }
    }

    @Override
    public int getItemCount() {
        return personajes.size();
    }

    private int getStatusColor(String status) {
        if (status.equalsIgnoreCase("Alive")) {
            return ContextCompat.getColor(context, R.color.text_border);
        } else if (status.equalsIgnoreCase("Dead")) {
            return ContextCompat.getColor(context, R.color.red);
        }
        return ContextCompat.getColor(context, R.color.default_color);
    }


    public void setOnFavoritoClickListener(OnFavoritoClickListener listener) {
        this.favoritoClickListener = listener;
    }

    public static class DetalleViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView,imgFavorito;
        TextView name, status, species, gender,created , origin, location, episodes,id;

        public DetalleViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.img_personaje);
            name = itemView.findViewById(R.id.tv_nombre);
            status = itemView.findViewById(R.id.tv_estado);
            species = itemView.findViewById(R.id.tv_especie);
            gender = itemView.findViewById(R.id.tv_genero);
            created = itemView.findViewById(R.id.tv_created);
            origin = itemView.findViewById(R.id.tv_origin);
            location = itemView.findViewById(R.id.tv_location);
            episodes = itemView.findViewById(R.id.tv_episode);
            id = itemView.findViewById(R.id.tv_id);
            imgFavorito = itemView.findViewById(R.id.img_favoritos);
        }
    }
}
