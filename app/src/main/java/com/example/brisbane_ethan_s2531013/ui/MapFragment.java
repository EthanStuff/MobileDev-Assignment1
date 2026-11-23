package com.example.brisbane_ethan_s2531013.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.brisbane_ethan_s2531013.R;
import com.google.android.gms.maps.SupportMapFragment;
import com.example.brisbane_ethan_s2531013.data.TrafficViewModel;
import com.example.brisbane_ethan_s2531013.models.TrafficSituation;
import com.google.android.gms.maps.GoogleMap;
import java.util.List;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.example.brisbane_ethan_s2531013.ui.details.DetailsFragment;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;

public class MapFragment extends Fragment implements OnMapReadyCallback {

    private GoogleMap googleMap;
    private TrafficViewModel trafficViewModel;
    private List<TrafficSituation> trafficSituations;

    public MapFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        return inflater.inflate(R.layout.fragment_map, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.googleMap);

        if (mapFragment == null) {
            mapFragment = SupportMapFragment.newInstance();

            getChildFragmentManager().beginTransaction().replace(R.id.mapContainer, mapFragment).commit();
        }

        mapFragment.getMapAsync(this);
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {

        this.googleMap = googleMap;

        googleMap.setOnInfoWindowClickListener(marker -> {

            Object tag = marker.getTag();

            if (tag instanceof Integer && trafficSituations != null) {

                int position = (int) tag;

                if (position >= 0 && position < trafficSituations.size()) {

                    TrafficSituation situation = trafficSituations.get(position);

                    requireActivity().getSupportFragmentManager()
                            .beginTransaction()
                            .replace(R.id.fragmentContainer,
                                    DetailsFragment.newInstance(situation))
                            .addToBackStack(null)
                            .commit();
                }
            }
        });

        trafficViewModel = new TrafficViewModel(requireContext());

        trafficViewModel.loadTrafficData(createTrafficCallback());

        trafficViewModel.startAutoRefresh(createTrafficCallback());
    }

    private TrafficViewModel.TrafficDataCallback createTrafficCallback() {

        return new TrafficViewModel.TrafficDataCallback() {

            @Override
            public void onDataLoaded(List<TrafficSituation> situations) {

                if (isAdded() && googleMap != null) {
                    displayTrafficMarkers(situations);
                }
            }

            @Override
            public void onError(Exception exception) {
                exception.printStackTrace();
            }
        };
    }

    private void displayTrafficMarkers(List<TrafficSituation> situations) {

        trafficSituations = situations;

        googleMap.clear();

        LatLngBounds.Builder boundsBuilder = new LatLngBounds.Builder();
        int markerCount = 0;

        for (int i = 0; i < trafficSituations.size(); i++) {

            TrafficSituation situation = trafficSituations.get(i);

            double latitude = situation.getFromLatitude();
            double longitude = situation.getFromLongitude();

            if (latitude == 0 || longitude == 0) {
                continue;
            }

            LatLng position = new LatLng(latitude, longitude);

            boundsBuilder.include(position);
            markerCount++;

            String title = situation.getSpecificType();

            if (title == null || title.isEmpty()) {
                title = situation.getRecordType();
            }

            String snippet = situation.getRoadName();

            float markerColour;

            if ("Incident".equals(situation.getCategory())) {
                markerColour = BitmapDescriptorFactory.HUE_RED;
            } else {
                markerColour = BitmapDescriptorFactory.HUE_AZURE;
            }

            com.google.android.gms.maps.model.Marker marker = googleMap.addMarker(new MarkerOptions().position(position).title(title).snippet(snippet).icon(BitmapDescriptorFactory.defaultMarker(markerColour)));

            if (marker != null) {
                marker.setTag(i);
            }
        }

        if (markerCount > 0) {
            googleMap.animateCamera(CameraUpdateFactory.newLatLngBounds(boundsBuilder.build(), 80));
        }
    }

}
