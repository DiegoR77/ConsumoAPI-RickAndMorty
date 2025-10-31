package com.example.rickandmorty.Model;

import java.util.List;

public class Personaje {
    private int id;
    private String name;
    private String status;
    private String species;
    private String gender;
    private String image;
    private String created;
    private Origin origin;
    private Location location;
    private List<String> episode;

    public Personaje(int id, String name, String status, String species, String gender, String image, String created, Origin origin, Location location, List<String> episode) {
        this.id = id;
        this.name = name;
        this.status = status;
        this.species = species;
        this.gender = gender;
        this.image = image;
        this.created = created;
        this.origin = origin;
        this.location = location;
        this.episode = episode;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getStatus() {
        return status;
    }

    public String getSpecies() {
        return species;
    }

    public String getGender() {
        return gender;
    }

    public String getImage() {
        return image;
    }

    public String getCreated() {
        return created;
    }

    public Origin getOrigin() {
        return origin;
    }

    public Location getLocation() {
        return location;
    }

    public List<String> getEpisode() {
        return episode;
    }
}
