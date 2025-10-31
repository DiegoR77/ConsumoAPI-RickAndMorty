package com.example.rickandmorty.Model;

import java.util.List;

public class RespuestaApi {
    private List<Personaje> results;

    public RespuestaApi(List<Personaje> results) {
        this.results = results;
    }

    public List<Personaje> getResultado() {
        return results;
    }
}
