package com.example.brisbane_ethan_s2531013.ui.nearby;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.Manifest;
import android.content.pm.PackageManager;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;
import android.location.Location;
import com.example.brisbane_ethan_s2531013.network.TrafficLocationManager;
import java.util.Locale;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.brisbane_ethan_s2531013.data.TrafficViewModel;
import com.example.brisbane_ethan_s2531013.models.TrafficSituation;
import com.example.brisbane_ethan_s2531013.ui.TrafficAdapter;
import com.example.brisbane_ethan_s2531013.ui.details.DetailsFragment;
import android.location.LocationListener;

import java.util.ArrayList;
import java.util.List;

import com.example.brisbane_ethan_s2531013.R;

public class NearbyFragment extends Fragment {

    private TextView nearbyStatus;
    private Button findNearbyButton;
    private RecyclerView nearbyRecyclerView;
    private TrafficViewModel trafficViewModel;
    private List<TrafficSituation> allSituations = new ArrayList<>();
    private TrafficLocationManager locationManager;
    private LocationListener locationListener;
    private Location lastKnownUserLocation;

    private final ActivityResultLauncher<String[]> locationPermissionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestMultiplePermissions(), permissions -> {

                        boolean granted = Boolean.TRUE.equals(permissions.get(Manifest.permission.ACCESS_FINE_LOCATION)) || Boolean.TRUE.equals(permissions.get(Manifest.permission.ACCESS_COARSE_LOCATION));

                        if (granted) {
                            displayLocation();
                        } else {
                            nearbyStatus.setText("Location permission denied. Please enable it in app settings.");
                        }
                    }
            );

    public NearbyFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_nearby, container, false);

        nearbyStatus = view.findViewById(R.id.nearbyStatus);
        findNearbyButton = view.findViewById(R.id.findNearbyButton);
        nearbyRecyclerView = view.findViewById(R.id.nearbyRecyclerView);
        nearbyRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        trafficViewModel = new TrafficViewModel(requireContext());

        findNearbyButton.setOnClickListener(v -> {

            boolean finePermission = ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
            boolean coarsePermission = ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;

            if (finePermission || coarsePermission) {
                displayLocation();
            } else {
                locationPermissionLauncher.launch(new String[]{
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                });
            }
        });

        return view;
    }

    private void displayLocation() {

        nearbyStatus.setText("Waiting for updated GPS location...");

        locationManager = new TrafficLocationManager(requireContext());

        locationListener = new LocationListener() {

            @Override
            public void onLocationChanged(Location location) {

                locationManager.stopLocationUpdates(this);
                locationListener = null;

                if (!isAdded()) {
                    return;
                }

                nearbyStatus.setText(String.format(Locale.UK, "Your location:\nLatitude: %.6f\nLongitude: %.6f", location.getLatitude(), location.getLongitude()));

                loadNearbyTraffic(location);
            }

            @Override
            public void onProviderEnabled(String provider) { }

            @Override
            public void onProviderDisabled(String provider) { }

            @Override
            public void onStatusChanged(String provider, int status, Bundle extras) {

            }
        };

        locationManager.requestLocationUpdates(locationListener);
    }

    private void loadNearbyTraffic(Location userLocation) {

        lastKnownUserLocation = userLocation;

        nearbyStatus.setText("Loading nearby traffic situations...");

        trafficViewModel.loadTrafficData(createTrafficCallback());

        trafficViewModel.startAutoRefresh(createTrafficCallback());
    }

    private TrafficViewModel.TrafficDataCallback createTrafficCallback() {

        return new TrafficViewModel.TrafficDataCallback() {

            @Override
            public void onDataLoaded(List<TrafficSituation> situations) {

                allSituations.clear();
                allSituations.addAll(situations);

                if (isAdded() && lastKnownUserLocation != null) {
                    filterNearbyTraffic(lastKnownUserLocation);
                }
            }

            @Override
            public void onError(Exception exception) {
                nearbyStatus.setText("Unable to load traffic data.");
            }
        };
    }

    private void filterNearbyTraffic(Location userLocation) {

        List<TrafficSituation> nearbySituations = new ArrayList<>();

        int totalSituations = allSituations.size();
        int validCoordinates = 0;
        int missingCoordinates = 0;
        float nearestDistance = Float.MAX_VALUE;
        double nearestLatitude = 0;
        double nearestLongitude = 0;

        for (TrafficSituation situation : allSituations) {

            double latitude = situation.getFromLatitude();
            double longitude = situation.getFromLongitude();

            if (latitude == 0.0 && longitude == 0.0) {
                missingCoordinates++;
                continue;
            }

            validCoordinates++;

            float[] distance = new float[1];

            Location.distanceBetween(userLocation.getLatitude(), userLocation.getLongitude(), latitude, longitude, distance);

            if (distance[0] < nearestDistance) {
                nearestDistance = distance[0];
                nearestLatitude = latitude;
                nearestLongitude = longitude;
            }

            if (distance[0] <= 10000) {
                nearbySituations.add(situation);
            }
        }

        nearbyRecyclerView.setAdapter(
                new TrafficAdapter(nearbySituations, situation -> {
                    DetailsFragment detailsFragment = DetailsFragment.newInstance(situation);

                    requireActivity().getSupportFragmentManager().beginTransaction().replace(R.id.fragmentContainer, detailsFragment).addToBackStack(null).commit();
                })
        );

        nearbyStatus.setText(
                "Total situations: " + totalSituations +
                        "\nValid coordinates: " + validCoordinates +
                        "\nMissing coordinates: " + missingCoordinates +
                        "\nYour location: " +
                        userLocation.getLatitude() + ", " +
                        userLocation.getLongitude() +
                        "\nNearest traffic: " +
                        String.format(Locale.UK, "%.2f km", nearestDistance / 1000) +
                        "\nTraffic coordinates: " +
                        nearestLatitude + ", " + nearestLongitude
        );
    }

    @Override
    public void onStop() {
        super.onStop();

        if (locationManager != null && locationListener != null) {
            locationManager.stopLocationUpdates(locationListener);
            locationListener = null;
        }
    }

    @Override
    public void onResume() {
        super.onResume();

        if (trafficViewModel != null && lastKnownUserLocation != null) {
            trafficViewModel.startAutoRefresh(createTrafficCallback());
        }
    }

    @Override
    public void onPause() {

        if (trafficViewModel != null) {
            trafficViewModel.stopAutoRefresh();
        }

        super.onPause();
    }

}

