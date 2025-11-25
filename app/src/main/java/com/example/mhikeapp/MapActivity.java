package com.example.mhikeapp;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.mhikeapp.database.DatabaseHelper;
import com.example.mhikeapp.model.Hike;
import com.example.mhikeapp.utils.LocationHelper;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

public class MapActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private DatabaseHelper databaseHelper;
    private int hikeId;
    private Hike currentHike;

    private ImageView btnBack;
    private TextView textViewMapTitle;
    private TextView textViewMapInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        // Get hike ID from intent
        hikeId = getIntent().getIntExtra("HIKE_ID", -1);
        if (hikeId == -1) {
            Toast.makeText(this, "Error loading map", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        databaseHelper = DatabaseHelper.getInstance(this);

        // Initialize views
        btnBack = findViewById(R.id.btnBack);
        textViewMapTitle = findViewById(R.id.textViewMapTitle);
        textViewMapInfo = findViewById(R.id.textViewMapInfo);

        btnBack.setOnClickListener(v -> finish());

        // Load hike data
        loadHikeData();

        // Initialize map
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    private void loadHikeData() {
        currentHike = databaseHelper.getHike(hikeId);
        if (currentHike != null) {
            textViewMapTitle.setText(currentHike.getName());

            if (currentHike.hasGpsCoordinates()) {
                String coordinates = LocationHelper.formatCoordinates(
                        currentHike.getLatitude(),
                        currentHike.getLongitude()
                );
                textViewMapInfo.setText(currentHike.getLocation() + "\n" + coordinates);
            } else {
                textViewMapInfo.setText(currentHike.getLocation() + "\nNo GPS data");
            }
        }
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        android.util.Log.d("MapActivity", "onMapReady called");

        if (currentHike != null && currentHike.hasGpsCoordinates()) {
            double latitude = currentHike.getLatitude();
            double longitude = currentHike.getLongitude();

            android.util.Log.d("MapActivity", "Hike location: lat=" + latitude + ", lon=" + longitude);
            android.util.Log.d("MapActivity", "Raw values - Lat: " + currentHike.getLatitude() + ", Lon: " + currentHike.getLongitude());

            // Validate coordinates are within Vietnam bounds
            if (latitude < 8 || latitude > 24 || longitude < 102 || longitude > 110) {
                android.util.Log.e("MapActivity", "WARNING: Coordinates outside Vietnam!");
                android.util.Log.d("MapActivity", "Possible lat/lon swap detected");
            }

            LatLng hikeLocation = new LatLng(latitude, longitude);
            android.util.Log.d("MapActivity", "LatLng object created: " + hikeLocation.toString());

            // Add marker
            MarkerOptions markerOptions = new MarkerOptions()
                    .position(hikeLocation)
                    .title(currentHike.getName())
                    .snippet(currentHike.getLocation());
            mMap.addMarker(markerOptions);
            android.util.Log.d("MapActivity", "Marker added at position: " + hikeLocation.toString());

            // Move camera with animation
            CameraUpdateFactory.newLatLngZoom(hikeLocation, 16f);
            mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(hikeLocation, 16f));

            // Enable zoom controls
            mMap.getUiSettings().setZoomControlsEnabled(true);
            mMap.getUiSettings().setCompassEnabled(true);
            mMap.getUiSettings().setMyLocationButtonEnabled(false);

            // Set map type to normal (easier to see)
            mMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);

            android.util.Log.d("MapActivity", "Marker added successfully");

        } else {
            android.util.Log.e("MapActivity", "No GPS coordinates available");
            Toast.makeText(this, "No GPS coordinates available", Toast.LENGTH_SHORT).show();

            // Show default location (Ho Chi Minh City)
            LatLng defaultLocation = new LatLng(10.8034578, 106.6524116);
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 10f));
        }
    }
}