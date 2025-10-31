package com.example.rickandmorty.Interface;

import com.example.rickandmorty.Model.RespuestaApi;
import retrofit2.Call;
import retrofit2.http.GET;

public interface ApiService {

    @GET("character")
    Call<RespuestaApi> getPersonajes();
}
