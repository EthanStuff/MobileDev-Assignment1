package com.example.brisbane_ethan_s2531013.ui.incidents;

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

public class IncidentsFragment extends Fragment {

    private RecyclerView recyclerView;
    private TrafficViewModel trafficViewModel;
    private SearchView searchView;
    private List<TrafficSituation> allIncidents = new ArrayList<>();

    public IncidentsFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_incidents, container, false);

        recyclerView = view.findViewById(R.id.incidentsRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        searchView = view.findViewById(R.id.incidentSearchView);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filterIncidents(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterIncidents(newText);
                return true;
            }
        });

        trafficViewModel = new TrafficViewModel(requireContext());

        loadIncidents();

        return view;
    }

    private void loadIncidents() {

        trafficViewModel.loadTrafficData(createTrafficCallback());
    }

    private TrafficViewModel.TrafficDataCallback createTrafficCallback() {

        return new TrafficViewModel.TrafficDataCallback() {

            @Override
            public void onDataLoaded(List<TrafficSituation> situations) {

                allIncidents.clear();

                for (TrafficSituation situation : situations) {

                    if ("Incident".equals(situation.getCategory())) {
                        allIncidents.add(situation);
                    }
                }

                if (isAdded() && recyclerView != null) {
                    String currentQuery = searchView.getQuery().toString();
                    filterIncidents(currentQuery);
                }
            }

            @Override
            public void onError(Exception exception) {
                exception.printStackTrace();
            }
        };
    }

    private void filterIncidents(String query) {
        List<TrafficSituation> filteredIncidents = new ArrayList<>();

        for (TrafficSituation situation : allIncidents) {
            String roadName = situation.getRoadName();

            if (roadName != null && roadName.toLowerCase().contains(query.toLowerCase())) {
                filteredIncidents.add(situation);
            }
        }

        recyclerView.setAdapter(new TrafficAdapter(filteredIncidents, situation -> {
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


