package com.example.brisbane_ethan_s2531013.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.brisbane_ethan_s2531013.R;
import com.example.brisbane_ethan_s2531013.models.TrafficSituation;
import com.google.android.material.card.MaterialCardView;
import androidx.core.content.ContextCompat;
import android.widget.ImageView;

import java.util.List;

public class TrafficAdapter extends RecyclerView.Adapter<TrafficAdapter.TrafficViewHolder> {

    public interface OnTrafficClickListener {
        void onTrafficClick(TrafficSituation situation);
    }

    private final List<TrafficSituation> situations;
    private final OnTrafficClickListener listener;

    public TrafficAdapter(List<TrafficSituation> situations, OnTrafficClickListener listener) {

        this.situations = situations;
        this.listener = listener;

    }

    @NonNull
    @Override
    public TrafficViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_traffic_situation, parent, false);

        return new TrafficViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TrafficViewHolder holder, int position) {

        TrafficSituation situation = situations.get(position);

        if ("longDelays".equals(situation.getDelayType())) {
            holder.trafficCard.setCardBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.delay_long));
        } else if ("delays".equals(situation.getDelayType())) {
            holder.trafficCard.setCardBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.delay_short));
        } else {
            holder.trafficCard.setCardBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.delay_neutral));
        }

        String type = situation.getSpecificType();

        if (type == null || type.isEmpty()) {
            type = situation.getRecordType();
        }

        holder.trafficIcon.setImageResource(getTrafficIcon(type));
        holder.trafficType.setText(type != null ? type : "Traffic incident");
        holder.trafficRoad.setText(situation.getRoadName() != null ? situation.getRoadName() : "Road not specified");
        holder.trafficDescription.setText(situation.getDescription() != null ? situation.getDescription() : "No description available");
        holder.trafficDirection.setText(situation.getDirection() != null ? situation.getDirection() : "Direction not specified");

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onTrafficClick(situation);
            }
        });
    }

    private int getTrafficIcon(String type) {

        if (type == null) {
            return android.R.drawable.ic_dialog_info;
        }

        switch (type) {
            case "accident":
                case "accidentInvolvingHeavyLorries":
                    case "accidentInvolvingMotorcycles":
                        return android.R.drawable.ic_dialog_alert;

                        case "roadClosed":
                            case "carriagewayClosure":
                                case "laneClosures":
                                    return android.R.drawable.ic_delete;

                                    case "roadworks":
                                        case "maintenanceWork":
                                            case "constructionWork":
                                                return android.R.drawable.ic_menu_manage;

                                                case "vehicleObstruction":
                                                    case "brokenDownVehicle":
                                                        return android.R.drawable.ic_dialog_info;

                                                        default:
                                                            return android.R.drawable.ic_dialog_info;
        }
    }

    @Override
    public int getItemCount() {
        return situations.size();
    }

    public static class TrafficViewHolder extends RecyclerView.ViewHolder {

        MaterialCardView trafficCard;
        TextView trafficType;
        TextView trafficRoad;
        TextView trafficDescription;
        TextView trafficDirection;
        ImageView trafficIcon;

        public TrafficViewHolder(@NonNull View itemView) {
            super(itemView);

            trafficCard = itemView.findViewById(R.id.trafficCard);
            trafficType = itemView.findViewById(R.id.trafficType);
            trafficRoad = itemView.findViewById(R.id.trafficRoad);
            trafficDescription = itemView.findViewById(R.id.trafficDescription);
            trafficDirection = itemView.findViewById(R.id.trafficDirection);
            trafficIcon = itemView.findViewById(R.id.trafficIcon);
        }
    }
}

