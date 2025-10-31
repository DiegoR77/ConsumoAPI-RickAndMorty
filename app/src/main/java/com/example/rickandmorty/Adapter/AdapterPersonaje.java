package com.example.rickandmorty.Adapter;

import android.content.Context;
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
import com.squareup.picasso.Picasso;
import java.util.List;

public class AdapterPersonaje extends RecyclerView.Adapter<AdapterPersonaje.ViewHolder> {
    private List<Personaje> personajes ;
    private Context context;
    private boolean isCarrusel;
    public interface OnItemClickListener {
        void onItemClick(Personaje personaje);
    }

    private OnItemClickListener listener;
    private PresenterFavoritos presenterFavoritos;

    public AdapterPersonaje(List<Personaje> personajes, Context context, boolean isCarrusel, OnItemClickListener listener, PresenterFavoritos presenterFavoritos) {
        this.personajes = personajes;
        this.context = context;
        this.isCarrusel = isCarrusel;
        this.listener = listener;
        this.presenterFavoritos = presenterFavoritos;
    }

    @Override
    public int getItemCount(){
        return personajes.size();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layoutRes = isCarrusel ? R.layout.list_carrusel : R.layout.list_element;
        View view = LayoutInflater.from(parent.getContext()).inflate(layoutRes, parent, false);
        return new ViewHolder(view, isCarrusel);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Personaje character = personajes.get(position);

        holder.nameTextView.setText(character.getName());

        Picasso.get()
                .load(character.getImage())
                .into(holder.characterImageView);

            if (holder.statusTextView != null) {
                holder.statusTextView.setText(character.getStatus());
                int statusColor = getStatusColor(character.getStatus());
                holder.statusTextView.setTextColor(statusColor);
            }

            if (holder.speciesTextView != null) {
                holder.speciesTextView.setText(character.getSpecies());
            }

            if (holder.genderTextView != null) {
                holder.genderTextView.setText(character.getGender());

                if (character.getGender().equalsIgnoreCase("male")) {
                    holder.genderTextView.setCompoundDrawablesWithIntrinsicBounds(
                            ContextCompat.getDrawable(context, R.drawable.ic_male),
                            null,
                            null,
                            null
                    );
                } else if (character.getGender().equalsIgnoreCase("female")) {
                    holder.genderTextView.setCompoundDrawablesWithIntrinsicBounds(
                            ContextCompat.getDrawable(context, R.drawable.ic_female),
                            null,
                            null,
                            null
                    );
                }


            }
    }
    private int getStatusColor(String status) {
        if (status.equalsIgnoreCase("Alive")) {
            return ContextCompat.getColor(context, R.color.green);
        } else if (status.equalsIgnoreCase("Dead")) {
            return ContextCompat.getColor(context, R.color.red);
        }
        return ContextCompat.getColor(context, R.color.default_color);
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        public ImageView characterImageView,btnFavoritos;
        public TextView nameTextView;
        public TextView statusTextView;
        public TextView speciesTextView;
        public TextView genderTextView;

        public ViewHolder(@NonNull View itemView, boolean isCarrusel) {
            super(itemView);
            characterImageView = itemView.findViewById(R.id.img_personaje);
            nameTextView = itemView.findViewById(R.id.tv_nombre);
            statusTextView = itemView.findViewById(R.id.tv_estado);
            speciesTextView = itemView.findViewById(R.id.tv_especie);
            genderTextView = itemView.findViewById(R.id.tv_genero);
            btnFavoritos = itemView.findViewById(R.id.img_favoritos);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    listener.onItemClick(personajes.get(position));
                }
            });

            if(!isCarrusel){
                genderTextView.setVisibility(View.VISIBLE);
                statusTextView.setVisibility(View.VISIBLE);
                speciesTextView.setVisibility(View.VISIBLE);
            }else{
                genderTextView.setVisibility(View.GONE);
                statusTextView.setVisibility(View.GONE);
                speciesTextView.setVisibility(View.GONE);
            }
        }
    }

}
