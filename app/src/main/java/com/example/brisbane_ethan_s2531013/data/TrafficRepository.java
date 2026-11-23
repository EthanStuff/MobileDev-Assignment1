package com.example.brisbane_ethan_s2531013.data;

import android.content.Context;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import com.example.brisbane_ethan_s2531013.models.TrafficSituation;
import com.example.brisbane_ethan_s2531013.parser.TrafficParser;
import com.example.brisbane_ethan_s2531013.network.TrafficApiClient;

public class TrafficRepository {

    private final Context context;
    private final TrafficParser parser;

    public TrafficRepository(Context context) {
        this.context = context.getApplicationContext();
        this.parser = new TrafficParser();
    }

    public List<TrafficSituation> loadTrafficData() throws Exception {

        String incidentsXml = readAsset("unplanned.xml");
        String roadworksXml = readAsset("roadworks.xml");

        return parseTrafficData(incidentsXml, roadworksXml);
    }

    public List<TrafficSituation> parseTrafficData(String incidentsXml, String roadworksXml) throws Exception {

        List<TrafficSituation> allSituations = new ArrayList<>();

        // Convert HTML middle-dot entities into valid XML character references.
        incidentsXml = incidentsXml.replace("&middot;", "&#183;");
        roadworksXml = roadworksXml.replace("&middot;", "&#183;");

        allSituations.addAll(parser.parse(incidentsXml, "Incident"));
        allSituations.addAll(parser.parse(roadworksXml, "Roadwork"));

        return allSituations;
    }

    private String readAsset(String fileName) throws Exception {

        StringBuilder content = new StringBuilder();

        try (InputStream input = context.getAssets().open(fileName);

             BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {

            String line;

            while ((line = reader.readLine()) != null) {
                content.append(line).append('\n');
            }
        }

        return content.toString();
    }

    public void saveCachedXml(String fileName, String xml) throws Exception {
        try (java.io.FileOutputStream output =
                     context.openFileOutput(fileName, Context.MODE_PRIVATE)) {

            output.write(xml.getBytes(StandardCharsets.UTF_8));
        }
    }

    public String readCachedXml(String fileName) throws Exception {
        StringBuilder content = new StringBuilder();

        try (InputStream input = context.openFileInput(fileName);
             BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {

            String line;

            while ((line = reader.readLine()) != null) {
                content.append(line).append('\n');
            }
        }

        return content.toString();
    }

    public List<TrafficSituation> loadAvailableTrafficData() throws Exception {

        String incidentsXml;
        String roadworksXml;

        try {
            incidentsXml = readCachedXml("cached_incidents.xml");

            if (incidentsXml == null ||
                    incidentsXml.trim().isEmpty() || !incidentsXml.contains("<d2LogicalModel")) {

                incidentsXml = readAsset("unplanned.xml");
            }

        } catch (Exception e) {
            incidentsXml = readAsset("unplanned.xml");
        }

        try {
            roadworksXml = readCachedXml("cached_roadworks.xml");

            if (roadworksXml == null || roadworksXml.trim().isEmpty() || !roadworksXml.contains("<d2LogicalModel")) {

                roadworksXml = readAsset("roadworks.xml");
            }

        } catch (Exception e) {
            roadworksXml = readAsset("roadworks.xml");
        }

        return parseTrafficData(incidentsXml, roadworksXml);
    }

    public List<TrafficSituation> loadLiveTrafficData(TrafficApiClient apiClient, String incidentsUrl, String roadworksUrl) throws Exception {

        String incidentsXml = apiClient.downloadXml(incidentsUrl);
        String roadworksXml = apiClient.downloadXml(roadworksUrl);

        saveCachedXml("cached_incidents.xml", incidentsXml);
        saveCachedXml("cached_roadworks.xml", roadworksXml);

        return parseTrafficData(incidentsXml, roadworksXml);
    }
}
