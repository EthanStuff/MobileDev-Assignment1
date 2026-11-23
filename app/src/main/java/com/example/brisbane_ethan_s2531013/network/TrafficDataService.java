package com.example.brisbane_ethan_s2531013.network;

import android.os.Handler;
import android.os.Looper;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TrafficDataService {

    private final ExecutorService executor;
    private final Handler mainHandler;

    public TrafficDataService() {
        executor = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());
    }

    public void execute(Runnable backgroundTask) {
        executor.execute(backgroundTask);
    }

    public void postToMainThread(Runnable uiTask) {
        mainHandler.post(uiTask);
    }

    public void shutdown() {
        executor.shutdown();
    }
}

