package com.example.brisbane_ethan_s2531013.network;

import com.example.brisbane_ethan_s2531013.BuildConfig;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class TrafficApiClient {

    public static final String INCIDENTS_URL = "https://datex2.trafficscotland.org/rest/2.3/publications/UnplannedEvents/Content.xml";
    public static final String ROADWORKS_URL = "https://datex2.trafficscotland.org/rest/2.3/publications/CurrentRoadworks/Content.xml";

    public String downloadXml(String feedUrl) throws IOException {

        HttpURLConnection connection = null;

        try {
            URL url = new URL(feedUrl);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");

            String credentials = BuildConfig.TRAFFIC_SCOTLAND_CLIENT_ID + ":" + BuildConfig.TRAFFIC_SCOTLAND_CLIENT_KEY;
            String encodedCredentials = Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8));

            connection.setRequestProperty("Authorization", encodedCredentials);

            int responseCode = connection.getResponseCode();

            if (responseCode != HttpURLConnection.HTTP_OK) {
                throw new IOException("HTTP error: " + responseCode);
            }

            StringBuilder result = new StringBuilder();

            try (InputStream input = connection.getInputStream(); BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {

                String inputLine;

                while ((inputLine = reader.readLine()) != null) {
                    result.append(inputLine).append('\n');
                }
            }

            // Remove any leading characters before the XML declaration.
            String xml = result.toString();
            int xmlStart = xml.indexOf("<?");

            if (xmlStart >= 0) {
                xml = xml.substring(xmlStart);
            }

            return xml;

        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }
}

