package com.example.rickandmorty;

import android.annotation.SuppressLint;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.airbnb.lottie.LottieAnimationView;

import java.util.ArrayList;
import java.util.List;

import com.example.rickandmorty.Adapter.AdapterDetallePersonaje;
import com.example.rickandmorty.Adapter.AdapterPersonaje;
import com.example.rickandmorty.Model.Personaje;
import com.example.rickandmorty.Presenter.PresenterFavoritos;
import com.example.rickandmorty.Presenter.PresenterPersonaje;
import com.example.rickandmorty.Utils.NetworkChangeReceiver;
import com.example.rickandmorty.Utils.NetworkUtils;

public class MainActivity extends AppCompatActivity implements PresenterPersonaje.View, AdapterPersonaje.OnItemClickListener, PresenterFavoritos.FavoritosView,  NetworkChangeReceiver.NetworkChangeListener {

    private RecyclerView rv,rv2,rvAtributos,rvFavoritos;
    private AdapterPersonaje adapterPersonaje,adapterCarrusel, adapterFavoritos;
    private AdapterDetallePersonaje adapterDetallePersonaje;
    private List<Personaje> personajes = new ArrayList<>();
    private List<Personaje> listFavoritos = new ArrayList<>();
    private PresenterPersonaje presenter;
    private PresenterFavoritos presenterFavoritos;
    private GridLayoutManager layoutManager;
    private LottieAnimationView loadingAnimation, noInternetLottie;
    private LinearLayout mainContent,atributosContent, favoritosContent;
    private ImageView imgFavoritos;
    private String origenAtributos;
    private NetworkChangeReceiver networkChangeReceiver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        inicializarAnimacion();
        inicializarFavoritos();
        inicializarAtributos();
        inicializarRecicleView();
        inicializarCarrusel();
        mostrarCargando();
        presenter = new PresenterPersonaje(this);
        presenter.obtenerPersonaje();
        cargarFavoritos();
        checkInternetConnection();
    }

    @Override
    protected void onStart() {
        super.onStart();
        IntentFilter filter = new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION);
        registerReceiver(networkChangeReceiver, filter);
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (networkChangeReceiver != null) {
            unregisterReceiver(networkChangeReceiver);
        }
    }

    private void checkInternetConnection() {
        if (!NetworkUtils.isNetworkAvailable(this)) {
            showNoInternet();
        } else {
            hideNoInternet();
        }
    }

    private void showNoInternet() {
        runOnUiThread(() -> {
            noInternetLottie.setVisibility(View.VISIBLE);
            noInternetLottie.playAnimation();
            mainContent.setVisibility(View.VISIBLE);
            loadingAnimation.setVisibility(View.GONE);
        });
    }

    private void hideNoInternet() {
        runOnUiThread(() -> {
            noInternetLottie.setVisibility(View.GONE);
            noInternetLottie.pauseAnimation();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarFavoritos();
        checkInternetConnection();
    }

    public void inicializarFavoritos(){
        SharedPreferences sharedPreferences = getSharedPreferences("app_prefs", MODE_PRIVATE);
        presenterFavoritos = new PresenterFavoritos(sharedPreferences, this, this);
        mainContent = findViewById(R.id.main_content);
        atributosContent = findViewById(R.id.atributos_content);
        favoritosContent = findViewById(R.id.mostrar_favoritos);
        imgFavoritos = findViewById(R.id.favoritos);
        rvFavoritos = findViewById(R.id.rv_favoritos);
        rvFavoritos.setLayoutManager(new LinearLayoutManager(this));

        imgFavoritos.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mostrarFavoritosCompletos();
            }
        });
    }

    public void inicializarAtributos(){
        rvAtributos = findViewById(R.id.rv_atributos);
        rvAtributos.setLayoutManager(new LinearLayoutManager(this));
    }

    public void inicializarAnimacion(){
        loadingAnimation = findViewById(R.id.loading_animation);
        loadingAnimation.setAnimation(R.raw.animation);

        noInternetLottie = findViewById(R.id.no_internet_lottie);
        noInternetLottie.setAnimation(R.raw.cargar);
        networkChangeReceiver = new NetworkChangeReceiver(this);
    }

    public void inicializarRecicleView(){
        rv = findViewById(R.id.recyclerView);
        layoutManager = new GridLayoutManager(this, 2);
        rv.setLayoutManager(layoutManager);

        adapterPersonaje = new AdapterPersonaje(personajes, this,false,this,presenterFavoritos);
        rv.setAdapter(adapterPersonaje);
    }

    public void inicializarCarrusel(){
        rv2 = findViewById(R.id.recyclerView2);
        rv2.setLayoutManager(new LinearLayoutManager(this,LinearLayoutManager.HORIZONTAL,false));

        adapterCarrusel = new AdapterPersonaje(personajes,this,true,this,presenterFavoritos);
        rv2.setAdapter(adapterCarrusel);
    }

    private void mostrarFavoritosCompletos() {
        mainContent.setVisibility(View.GONE);
        atributosContent.setVisibility(View.GONE);
        favoritosContent.setVisibility(View.VISIBLE);

        LinearLayoutManager layoutManager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
        rvFavoritos.setLayoutManager(layoutManager);

        adapterFavoritos = new AdapterPersonaje(listFavoritos, this, true, this, presenterFavoritos);
        rvFavoritos.setAdapter(adapterFavoritos);

        cargarFavoritos();
    }

    @SuppressLint("NotifyDataSetChanged")
    private void cargarFavoritos() {
        if (presenterFavoritos != null) {
            listFavoritos.clear();
            listFavoritos.addAll(presenterFavoritos.getFavoritos());

            if (adapterFavoritos != null) {
                adapterFavoritos.notifyDataSetChanged();
            }
            if (adapterPersonaje != null) {
                adapterPersonaje.notifyDataSetChanged();
            }
            if (adapterCarrusel != null) {
                adapterCarrusel.notifyDataSetChanged();
            }
            if (adapterDetallePersonaje != null) {
                adapterDetallePersonaje.notifyDataSetChanged();
            }
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    @Override
    public void mostrarPersonajes(List<Personaje> personajes) {
        this.personajes.clear();
        this.personajes.addAll(personajes);
        adapterPersonaje.notifyDataSetChanged();
        adapterCarrusel.notifyDataSetChanged();
        cargarFavoritos();
    }

    @Override
    public void mostrarCargando() {
        runOnUiThread(() -> {
            if (loadingAnimation != null) {
                loadingAnimation.setVisibility(View.VISIBLE);
                loadingAnimation.playAnimation();
                mainContent.setVisibility(View.GONE);
                atributosContent.setVisibility(View.GONE);
                favoritosContent.setVisibility(View.GONE);
            }
        });
    }

    @Override
    public void ocultarCargando() {
        runOnUiThread(() -> {
            if (loadingAnimation != null) {
                loadingAnimation.setVisibility(View.GONE);
                loadingAnimation.pauseAnimation();
                mainContent.setVisibility(View.VISIBLE);
            }
        });
    }

    @Override
    public void onItemClick(Personaje personaje) {
        mostrarDetallePersonaje(personaje);
    }

    private void mostrarDetallePersonaje(Personaje personaje) {
        List<Personaje> personajeUnico = new ArrayList<>();
        personajeUnico.add(personaje);

        adapterDetallePersonaje = new AdapterDetallePersonaje(personajeUnico, this,presenterFavoritos);

        rvAtributos.setAdapter(adapterDetallePersonaje);
        if (favoritosContent.getVisibility() == View.VISIBLE) {
            irAAtrbutosDesdeFavoritos();
        } else {
            irAAtrbutosDesdeMain();
        }
    }

    public void volverALista(View view) {
        volver();
    }

    public void volver(){
        if (atributosContent.getVisibility() == View.VISIBLE) {
            if ("favoritos".equals(origenAtributos)) {
                mainContent.setVisibility(View.GONE);
                favoritosContent.setVisibility(View.VISIBLE);
                atributosContent.setVisibility(View.GONE);
            } else {
                mainContent.setVisibility(View.VISIBLE);
                favoritosContent.setVisibility(View.GONE);
                atributosContent.setVisibility(View.GONE);
            }
            origenAtributos = "";
        } else if (favoritosContent.getVisibility() == View.VISIBLE) {
            mainContent.setVisibility(View.VISIBLE);
            favoritosContent.setVisibility(View.GONE);
            atributosContent.setVisibility(View.GONE);
        } else {
            mainContent.setVisibility(View.VISIBLE);
            favoritosContent.setVisibility(View.GONE);
            atributosContent.setVisibility(View.GONE);
        }

        if (favoritosContent.getVisibility() == View.VISIBLE) {
            cargarFavoritos();
        }
    }

    public void irAAtrbutosDesdeFavoritos() {
        mainContent.setVisibility(View.GONE);
        favoritosContent.setVisibility(View.GONE);
        atributosContent.setVisibility(View.VISIBLE);
        origenAtributos = "favoritos";
    }

    public void irAAtrbutosDesdeMain() {
        mainContent.setVisibility(View.GONE);
        favoritosContent.setVisibility(View.GONE);
        atributosContent.setVisibility(View.VISIBLE);
        origenAtributos = "main";
    }

    @SuppressLint("NotifyDataSetChanged")
    @Override
    public void agregarFavorito(Personaje personaje) {
        cargarFavoritos();
        if (adapterPersonaje != null) adapterPersonaje.notifyDataSetChanged();
        if (adapterCarrusel != null) adapterCarrusel.notifyDataSetChanged();
        if (adapterFavoritos != null) adapterFavoritos.notifyDataSetChanged();
        Toast.makeText(this, personaje.getName() + " agregado a favoritos", Toast.LENGTH_SHORT).show();
    }

    @SuppressLint("NotifyDataSetChanged")
    @Override
    public void removerFavorito(Personaje personaje) {
        cargarFavoritos();
        if (adapterPersonaje != null) adapterPersonaje.notifyDataSetChanged();
        if (adapterCarrusel != null) adapterCarrusel.notifyDataSetChanged();
        if (adapterFavoritos != null) adapterFavoritos.notifyDataSetChanged();
        Toast.makeText(this, personaje.getName() + " removido de favoritos", Toast.LENGTH_SHORT).show();
    }

    @SuppressLint({"GestureBackNavigation", "MissingSuperCall"})
    @Override
    public void onBackPressed(){
        volver();
    }

    @Override
    public void onNetworkChanged(boolean isConnected) {
        runOnUiThread(() -> {
            if (isConnected) {
                hideNoInternet();
                if (personajes.isEmpty()) {
                    mostrarCargando();
                    presenter.obtenerPersonaje();
                }
            } else {
                showNoInternet();
            }
        });
    }
}