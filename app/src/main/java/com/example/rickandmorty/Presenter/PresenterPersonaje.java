package com.example.rickandmorty.Presenter;

import android.os.Handler;
import android.os.Looper;

import java.util.List;

import com.example.rickandmorty.Interface.ApiService;
import com.example.rickandmorty.Model.Personaje;
import com.example.rickandmorty.Model.RespuestaApi;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class PresenterPersonaje {
    private final ApiService apiService;
    private View view;
    public PresenterPersonaje (View view){

        this.view = view;

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://rickandmortyapi.com/api/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        this.apiService = retrofit.create(ApiService.class);
    }

    public interface View {
        void mostrarPersonajes(List<Personaje> personajes);
        void mostrarCargando();
        void ocultarCargando();
    }

    public void obtenerPersonaje(){
        view.mostrarCargando();

        Call<RespuestaApi> call = apiService.getPersonajes();
        call.enqueue(new Callback<RespuestaApi>() {
            @Override
            public void onResponse(Call<RespuestaApi> call, Response<RespuestaApi> response) {
                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    if (response.isSuccessful() && response.body() != null) {
                        List<Personaje> personajes = response.body().getResultado();
                        view.mostrarPersonajes(personajes);
                    }
                    view.ocultarCargando();
                }, 2500);
            }

            @Override
            public void onFailure(Call<RespuestaApi> call, Throwable t) {
                view.ocultarCargando();
            }
        });
    }

}
