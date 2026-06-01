package com.example.lab13;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "Lab13";
    private static final int CODE_PERMISSION = 100;
    private static final String URL_SERVEUR = "http://10.0.2.2/map_project/savePosition.php";

    private TextView tvCoords;
    private TextView tvStatut;
    private double latitude, longitude;

    private RequestQueue volleyQueue;
    private LocationManager locationManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvCoords = findViewById(R.id.tvCoords);
        tvStatut = findViewById(R.id.tvStatut);

        Button btnCarte = findViewById(R.id.btnMap);
        btnCarte.setOnClickListener(v ->
                startActivity(new Intent(this, MapsActivity.class)));

        volleyQueue    = Volley.newRequestQueue(this);
        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);

        verifierPermissions();
    }

    private void verifierPermissions() {
        boolean gpsOk = ActivityCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;

        if (!gpsOk) {
            ActivityCompat.requestPermissions(this,
                    new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION,
                            Manifest.permission.READ_PHONE_STATE
                    }, CODE_PERMISSION);
        } else {
            demarrerGPS();
        }
    }

    @SuppressLint("MissingPermission")
    private void demarrerGPS() {
        tvStatut.setText("⏳ GPS actif — mise à jour toutes les 60s / 150m");
        locationManager.requestLocationUpdates(
                LocationManager.GPS_PROVIDER,
                60_000,
                150f,
                ecouteurPosition
        );
    }

    private final LocationListener ecouteurPosition = new LocationListener() {
        @Override
        public void onLocationChanged(@NonNull Location loc) {
            latitude  = loc.getLatitude();
            longitude = loc.getLongitude();

            tvCoords.setText(String.format(Locale.FRENCH,
                    "📍 Lat : %.6f°\n📍 Lon : %.6f°\n🎯 Précision : %.1f m",
                    latitude, longitude, loc.getAccuracy()));
            tvStatut.setText("✅ Position reçue — envoi au serveur...");

            envoyerPosition(latitude, longitude);
        }

        @Override
        public void onProviderEnabled(@NonNull String provider) {
            tvStatut.setText("✅ GPS activé");
        }

        @Override
        public void onProviderDisabled(@NonNull String provider) {
            tvStatut.setText("⚠️ GPS désactivé");
            Toast.makeText(MainActivity.this, "Veuillez activer le GPS", Toast.LENGTH_LONG).show();
        }
    };

    private void envoyerPosition(final double lat, final double lon) {
        StringRequest requete = new StringRequest(Request.Method.POST, URL_SERVEUR,
                reponse -> {
                    Log.i(TAG, "Serveur : " + reponse);
                    tvStatut.setText("✅ Position synchronisée avec le serveur");
                },
                erreur -> {
                    Log.e(TAG, "Erreur réseau : " + erreur.getMessage());
                    tvStatut.setText("❌ Échec de synchronisation");
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                String horodatage = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                        .format(new Date());
                String idAppareil = Settings.Secure.getString(
                        getContentResolver(), Settings.Secure.ANDROID_ID);

                params.put("latitude",  String.valueOf(lat));
                params.put("longitude", String.valueOf(lon));
                params.put("date",      horodatage);
                params.put("imei",      idAppareil);
                return params;
            }
        };

        volleyQueue.add(requete);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CODE_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                demarrerGPS();
            } else {
                Toast.makeText(this, "Permissions GPS requises", Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (locationManager != null) locationManager.removeUpdates(ecouteurPosition);
    }
}
