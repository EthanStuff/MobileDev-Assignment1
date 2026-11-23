package com.example.brisbane_ethan_s2531013.ui.roadworks;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.brisbane_ethan_s2531013.R;
import com.example.brisbane_ethan_s2531013.data.TrafficViewModel;
import com.example.brisbane_ethan_s2531013.models.TrafficSituation;
import com.example.brisbane_ethan_s2531013.ui.TrafficAdapter;
import com.example.brisbane_ethan_s2531013.ui.details.DetailsFragment;
import android.widget.SearchView;

import java.util.ArrayList;
import java.util.List;

public class RoadworksFragment extends Fragment {

    private RecyclerView recyclerView;
    private TrafficViewModel trafficViewModel;
    private SearchView searchView;
    private List<TrafficSituation> allRoadworks = new ArrayList<>();

    public RoadworksFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_roadworks, container, false);

        recyclerView = view.findViewById(R.id.roadworksRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        searchView = view.findViewById(R.id.roadworksSearchView);

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filterRoadworks(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterRoadworks(newText);
                return true;
            }
        });

        trafficViewModel = new TrafficViewModel(requireContext());

        loadRoadworks();

        return view;
    }

    private void loadRoadworks() {

        trafficViewModel.loadTrafficData(createTrafficCallback());
    }

    private TrafficViewModel.TrafficDataCallback createTrafficCallback() {

        return new TrafficViewModel.TrafficDataCallback() {

            @Override
            public void onDataLoaded(List<TrafficSituation> situations) {

                allRoadworks.clear();

                for (TrafficSituation situation : situations) {

                    if ("Roadwork".equals(situation.getCategory())) {
                        allRoadworks.add(situation);
                    }
                }

                if (isAdded() && recyclerView != null) {
                    String currentQuery = searchView.getQuery().toString();
                    filterRoadworks(currentQuery);
                }
            }

            @Override
            public void onError(Exception exception) {
                exception.printStackTrace();
            }
        };
    }

    private void filterRoadworks(String query) {

        List<TrafficSituation> filteredRoadworks = new ArrayList<>();

        for (TrafficSituation situation : allRoadworks) {

            String roadName = situation.getRoadName();

            if (roadName != null && roadName.toLowerCase().contains(query.toLowerCase())) {
                filteredRoadworks.add(situation);
            }
        }

        recyclerView.setAdapter(new TrafficAdapter(filteredRoadworks, situation -> {

            DetailsFragment detailsFragment = DetailsFragment.newInstance(situation);

            requireActivity().getSupportFragmentManager().beginTransaction().replace(R.id.fragmentContainer, detailsFragment).addToBackStack(null).commit();
        }));
    }

    @Override
    public void onResume() {
        super.onResume();

        if (trafficViewModel != null) {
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


