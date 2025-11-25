package com.example.mhikeapp.utils;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import androidx.core.content.ContextCompat;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

public class LocationHelper {

    private static final String TAG = "LocationHelper";
    private Context context;
    private FusedLocationProviderClient fusedLocationClient;
    private LocationCallback locationCallback;
    private OnLocationReceivedListener listener;
    private Handler mainHandler;

    public interface OnLocationReceivedListener {
        void onLocationReceived(double latitude, double longitude);
        void onLocationError(String error);
    }

    public LocationHelper(Context context) {
        this.context = context;
        this.fusedLocationClient = LocationServices.getFusedLocationProviderClient(context);
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    public boolean hasLocationPermission() {
        return ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    public void getCurrentLocation(OnLocationReceivedListener listener) {
        this.listener = listener;

        Log.d(TAG, "getCurrentLocation called");

        if (!hasLocationPermission()) {
            Log.e(TAG, "Location permission not granted");
            listener.onLocationError("Location permission not granted");
            return;
        }

        try {
            // Stop any previous updates first
            stopLocationUpdates();

            // Try to get last known location
            fusedLocationClient.getLastLocation()
                    .addOnSuccessListener(location -> {
                        Log.d(TAG, "Last location result: " + location);

                        if (location != null) {
                            double lat = location.getLatitude();
                            double lon = location.getLongitude();
                            Log.d(TAG, "Got last location: " + lat + ", " + lon);
                            listener.onLocationReceived(lat, lon);
                        } else {
                            Log.d(TAG, "Last location is null, requesting new update");
                            requestNewLocationUpdate(listener);
                        }
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Failed to get last location: " + e.getMessage());
                        listener.onLocationError("Failed to get location: " + e.getMessage());
                    });

        } catch (Exception e) {
            Log.e(TAG, "Exception in getCurrentLocation: " + e.getMessage());
            listener.onLocationError("Exception: " + e.getMessage());
        }
    }

    private void requestNewLocationUpdate(OnLocationReceivedListener listener) {
        if (!hasLocationPermission()) {
            listener.onLocationError("Location permission not granted");
            return;
        }

        try {
            fusedLocationClient.flushLocations();
            LocationRequest locationRequest = new LocationRequest.Builder(
                    Priority.PRIORITY_HIGH_ACCURACY, 10000)
                    .setWaitForAccurateLocation(false)
                    .setMinUpdateIntervalMillis(5000)
                    .build();

            locationCallback = new LocationCallback() {
                private boolean received = false;

                @Override
                public void onLocationResult(LocationResult locationResult) {
                    if (received) return;

                    Location location = locationResult.getLastLocation();
                    if (location != null) {
                        received = true;
                        double lat = location.getLatitude();
                        double lon = location.getLongitude();
                        Log.d(TAG, "Got new location: " + lat + ", " + lon);
                        listener.onLocationReceived(lat, lon);
                        stopLocationUpdates();
                    }
                }
            };

            Log.d(TAG, "Requesting location updates");
            fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper());

            // Timeout after 15 seconds
            mainHandler.postDelayed(() -> {
                if (locationCallback != null) {
                    Log.d(TAG, "Location request timeout");
                    stopLocationUpdates();
                    listener.onLocationError("Could not get location. Please enable GPS and try again.");
                }
            }, 15000);

        } catch (Exception e) {
            Log.e(TAG, "Exception in requestNewLocationUpdate: " + e.getMessage());
            listener.onLocationError("Exception: " + e.getMessage());
        }
    }

    public void startLocationTracking(OnLocationReceivedListener listener) {
        this.listener = listener;

        if (!hasLocationPermission()) {
            listener.onLocationError("Location permission not granted");
            return;
        }

        try {
            stopLocationUpdates();

            LocationRequest locationRequest = new LocationRequest.Builder(
                    Priority.PRIORITY_HIGH_ACCURACY, 5000)
                    .setMinUpdateIntervalMillis(3000)
                    .build();

            locationCallback = new LocationCallback() {
                @Override
                public void onLocationResult(LocationResult locationResult) {
                    Location location = locationResult.getLastLocation();
                    if (location != null) {
                        listener.onLocationReceived(location.getLatitude(), location.getLongitude());
                    }
                }
            };

            fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper());
            Log.d(TAG, "Location tracking started");

        } catch (Exception e) {
            Log.e(TAG, "Exception in startLocationTracking: " + e.getMessage());
            listener.onLocationError("Exception: " + e.getMessage());
        }
    }

    public void stopLocationUpdates() {
        try {
            if (locationCallback != null && fusedLocationClient != null) {
                fusedLocationClient.removeLocationUpdates(locationCallback);
                locationCallback = null;
                Log.d(TAG, "Location updates stopped");
            }
        } catch (Exception e) {
            Log.e(TAG, "Exception in stopLocationUpdates: " + e.getMessage());
        }
    }

    public static double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        final int EARTH_RADIUS = 6371;

        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);

        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS * c;
    }

    public static String formatCoordinates(double latitude, double longitude) {
        String latDir = latitude >= 0 ? "N" : "S";
        String lonDir = longitude >= 0 ? "E" : "W";
        return String.format("%.6f°%s, %.6f°%s",
                Math.abs(latitude), latDir,
                Math.abs(longitude), lonDir);
    }
}