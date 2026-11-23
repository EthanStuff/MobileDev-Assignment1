package com.example.brisbane_ethan_s2531013.data;

import android.content.Context;

import com.example.brisbane_ethan_s2531013.models.TrafficSituation;
import com.example.brisbane_ethan_s2531013.network.TrafficApiClient;
import com.example.brisbane_ethan_s2531013.network.TrafficDataService;
import com.example.brisbane_ethan_s2531013.network.TrafficApiClient;
import android.os.Handler;
import android.os.Looper;

import java.util.List;

public class TrafficViewModel {

    public interface TrafficDataCallback {
        void onDataLoaded(List<TrafficSituation> situations);
        void onError(Exception exception);
    }

    private final TrafficRepository repository;
    private final TrafficDataService dataService;
    private final Handler refreshHandler = new Handler(Looper.getMainLooper());

    private Runnable refreshRunnable;

    public TrafficViewModel(Context context) {
        repository = new TrafficRepository(context);
        dataService = new TrafficDataService();
    }

    public void loadTrafficData(TrafficDataCallback callback) {

        dataService.execute(() -> {
            try {
                List<TrafficSituation> situations;

                try {
                    TrafficApiClient apiClient = new TrafficApiClient();

                    situations = repository.loadLiveTrafficData(apiClient, TrafficApiClient.INCIDENTS_URL, TrafficApiClient.ROADWORKS_URL);

                } catch (Exception networkException) {
                    situations = repository.loadAvailableTrafficData();
                }

                List<TrafficSituation> loadedSituations = situations;

                dataService.postToMainThread(() -> callback.onDataLoaded(loadedSituations));

            } catch (Exception e) {
                dataService.postToMainThread(() -> callback.onError(e));
            }
        });
    }

    public void startAutoRefresh(TrafficDataCallback callback) {

        stopAutoRefresh();

        refreshRunnable = new Runnable() {
            @Override
            public void run() {

                loadTrafficData(callback);

                refreshHandler.postDelayed(this, 5 * 60 * 1000);
                //refreshHandler.postDelayed(this, 30 * 1000);
            }
        };

        refreshHandler.postDelayed(refreshRunnable, 5 * 60 * 1000);
        //refreshHandler.postDelayed(refreshRunnable, 30 * 1000);
    }

    public void stopAutoRefresh() {

        if (refreshRunnable != null) {
            refreshHandler.removeCallbacks(refreshRunnable);
            refreshRunnable = null;
        }
    }

    public void shutdown() {
        dataService.shutdown();
    }
}


