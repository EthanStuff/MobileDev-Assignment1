package com.example.brisbane_ethan_s2531013.network;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;

import androidx.core.content.ContextCompat;

public class TrafficLocationManager {

    private final Context context;
    private final LocationManager locationManager;

    public TrafficLocationManager(Context context) {
        this.context = context;
        locationManager = (LocationManager)
                context.getSystemService(Context.LOCATION_SERVICE);
    }

    public void requestLocationUpdates(LocationListener listener) {

        boolean finePermission = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        boolean coarsePermission = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;

        if (!finePermission && !coarsePermission) {
            return;
        }

        try {
            if (finePermission) {
                locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0L, 0f, listener);
            } else {
                locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 0L, 0f, listener);
            }
        } catch (SecurityException e) {
            // Permission may have changed.
        }
    }

    public void stopLocationUpdates(LocationListener listener) {
        locationManager.removeUpdates(listener);
    }
}


