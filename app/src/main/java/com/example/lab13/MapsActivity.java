package com.example.lab13;

import android.os.Bundle;
import android.util.Log;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

public class MapsActivity extends AppCompatActivity {

    private static final String TAG = "MapsActivity";
    private static final String URL_POSITIONS = "http://10.0.2.2/map_project/getPositions.php";

    // Point de départ par défaut (Casablanca)
    private static final GeoPoint POINT_DEFAUT = new GeoPoint(33.5731, -7.5898);

    private MapView mapView;
    private EditText etRecherche;
    private FloatingActionButton fabPosition;
    private RequestQueue volleyQueue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Configuration.getInstance().load(this,
                getSharedPreferences("osmdroid_prefs", MODE_PRIVATE));

        setContentView(R.layout.activity_maps);

        mapView     = findViewById(R.id.map);
        etRecherche = findViewById(R.id.etSearch);
        fabPosition = findViewById(R.id.fabMyLocation);

        // Configuration de la carte OSM
        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.setBuiltInZoomControls(false);
        mapView.setMultiTouchControls(true);
        mapView.getController().setZoom(13.0);
        mapView.getController().setCenter(POINT_DEFAUT);

        // Recentrage sur le point par défaut
        fabPosition.setOnClickListener(v -> {
            mapView.getController().animateTo(POINT_DEFAUT);
            Toast.makeText(this, "Recentrage sur la position principale", Toast.LENGTH_SHORT).show();
        });

        volleyQueue = Volley.newRequestQueue(this);
        recupererEtAfficherPositions();
    }

    private void recupererEtAfficherPositions() {
        JsonObjectRequest requete = new JsonObjectRequest(
                Request.Method.POST,
                URL_POSITIONS,
                null,
                reponse -> {
                    try {
                        JSONArray positions = reponse.getJSONArray("positions");

                        if (positions.length() == 0) {
                            Toast.makeText(this, "Aucune position trouvée", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        for (int i = 0; i < positions.length(); i++) {
                            JSONObject pos = positions.getJSONObject(i);
                            double lat = pos.getDouble("latitude");
                            double lng = pos.getDouble("longitude");

                            GeoPoint point  = new GeoPoint(lat, lng);
                            Marker  marqueur = new Marker(mapView);
                            marqueur.setPosition(point);
                            marqueur.setTitle("Position n°" + (i + 1));
                            marqueur.setSnippet(String.format("Lat: %.4f | Lng: %.4f", lat, lng));
                            marqueur.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
                            mapView.getOverlays().add(marqueur);
                        }

                        mapView.invalidate();
                        Toast.makeText(this, positions.length() + " marqueur(s) affiché(s)", Toast.LENGTH_SHORT).show();

                    } catch (JSONException e) {
                        Log.e(TAG, "Erreur JSON : " + e.getMessage());
                        Toast.makeText(this, "Erreur de lecture des données", Toast.LENGTH_SHORT).show();
                    }
                },
                erreur -> {
                    Log.e(TAG, "Erreur réseau : " + erreur.getMessage());
                    Toast.makeText(this, "Impossible de contacter le serveur", Toast.LENGTH_LONG).show();
                }
        );

        volleyQueue.add(requete);
    }

    @Override
    protected void onResume() {
        super.onResume();
        mapView.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        mapView.onPause();
    }
}
