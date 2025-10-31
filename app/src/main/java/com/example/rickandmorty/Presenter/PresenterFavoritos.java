package com.example.rickandmorty.Presenter;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.rickandmorty.Model.Personaje;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class PresenterFavoritos {
    private List<Personaje> favoritos = new ArrayList<>();
    private SharedPreferences preferences;
    private FavoritosView view;

    public interface FavoritosView {
        void agregarFavorito(Personaje personaje);
        void removerFavorito(Personaje personaje);
    }

    public PresenterFavoritos(SharedPreferences preferences, Context context, FavoritosView view) {
        this.preferences = context.getSharedPreferences("favoritos", Context.MODE_PRIVATE);
        this.view = view;
        cargarFavoritos(context);
    }

    public void agregarFavoritos(Personaje personaje){
        if (!esFavorito(personaje)) {
            favoritos.add(personaje);
            view.agregarFavorito(personaje);
            guardarFavoritos();
        }
    }

    public void removerFavorito(Personaje personaje) {
        Personaje existente = encontrarPersonajePorId(personaje.getId());
        if (existente != null && favoritos.remove(existente)) {
            view.removerFavorito(personaje);
            guardarFavoritos();
        }
    }

    private Personaje encontrarPersonajePorId(int id) {
        for (Personaje p : favoritos) {
            if (p.getId() == id) {
                return p;
            }
        }
        return null;
    }

    private void guardarFavoritos() {
        Gson gson = new Gson();
        String json = gson.toJson(favoritos);
        preferences.edit().putString("fav", json).apply();
    }

    private void cargarFavoritos(Context context) {
        String json = preferences.getString("fav", null);
        if (json != null) {
            Type type = new TypeToken<ArrayList<Personaje>>(){}.getType();
            favoritos = new Gson().fromJson(json, type);
            if (favoritos == null) {
                favoritos = new ArrayList<>();
            }
        }
    }

    public boolean esFavorito(Personaje personaje) {
        for (Personaje favorito : favoritos) {
            if (favorito.getId() == personaje.getId()) {
                return true;
            }
        }
        return false;
    }

    public List<Personaje> getFavoritos() {
        return new ArrayList<>(favoritos);
    }


}