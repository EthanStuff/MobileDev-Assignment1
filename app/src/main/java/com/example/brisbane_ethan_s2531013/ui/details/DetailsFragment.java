package com.example.brisbane_ethan_s2531013.ui.details;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.brisbane_ethan_s2531013.R;
import com.example.brisbane_ethan_s2531013.models.TrafficSituation;
import com.google.android.material.appbar.MaterialToolbar;

public class DetailsFragment extends Fragment {

    private static final String ARG_SITUATION = "traffic_situation";

    public DetailsFragment() {
        // Required empty public constructor
    }

    public static DetailsFragment newInstance(TrafficSituation situation) {

        DetailsFragment fragment = new DetailsFragment();

        Bundle args = new Bundle();
        args.putSerializable(ARG_SITUATION, situation);

        fragment.setArguments(args);

        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_details, container, false);

        MaterialToolbar toolbar = view.findViewById(R.id.detailsToolbar);

        toolbar.setNavigationOnClickListener(v -> requireActivity().getSupportFragmentManager().popBackStack());

        TrafficSituation situation = (TrafficSituation) requireArguments().getSerializable(ARG_SITUATION);

        if (situation != null) {
            displaySituation(view, situation);
        }

        return view;
    }

    private void displaySituation(View view, TrafficSituation situation) {

        setText(view, R.id.detailType, situation.getSpecificType() != null ? situation.getSpecificType() : situation.getRecordType());
        setText(view, R.id.detailRoad, situation.getRoadName());
        setText(view, R.id.detailDescription, situation.getDescription());
        setText(view, R.id.detailDirection, situation.getDirection());
        setText(view, R.id.detailStartTime, situation.getStartTime());
        setText(view, R.id.detailEndTime, situation.getEndTime());
        setText(view, R.id.detailFromLocation, situation.getFromLocation());
        setText(view, R.id.detailToLocation, situation.getToLocation());

        StringBuilder additionalInfo = new StringBuilder();

        if (situation.getFromLatitude() != null && situation.getFromLongitude() != null) {

            additionalInfo.append("Start coordinates: ").append(situation.getFromLatitude()).append(", ").append(situation.getFromLongitude()).append("\n");
        }

        if (situation.getToLatitude() != null && situation.getToLongitude() != null) {

            additionalInfo.append("End coordinates: ").append(situation.getToLatitude()).append(", ").append(situation.getToLongitude());
        }

        setText(view, R.id.detailAdditionalInfo, additionalInfo.toString());
    }

    private void setText(View view, int viewId, String value) {

        TextView textView = view.findViewById(viewId);

        if (value == null || value.isEmpty()) {
            textView.setVisibility(View.GONE);
        } else {
            textView.setText(value);
        }
    }
}

