package com.roblox.tracker;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDateTime;

public class RobloxTracker {
    private static final String USER_ID = "12345678"; // Replace with your ID
    private static final int INTERVAL = 30; 

    public static void main(String[] args) throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        boolean isPlaying = false;
        LocalDateTime start = null;

        System.out.println("🚀 Tracker Online for User: " + USER_ID);

        while (true) {
            String jsonResponse = fetchStatus(client);
            JsonObject data = JsonParser.parseString(jsonResponse)
                                        .getAsJsonObject()
                                        .get("userPresences").getAsJsonArray()
                                        .get(0).getAsJsonObject();

            int status = data.get("userPresenceType").getAsInt();
            String gameName = data.has("lastLocation") ? data.get("lastLocation").getAsString() : "Unknown";

            if (status == 2 && !isPlaying) { // Just started playing
                isPlaying = true;
                start = LocalDateTime.now();
                System.out.println("Started: " + gameName);
            } 
            else if (status != 2 && isPlaying) { // Just stopped
                Duration playTime = Duration.between(start, LocalDateTime.now());
                System.out.println("Finished: " + gameName + " | Duration: " + playTime.toMinutes() + " mins");
                isPlaying = false;
            }

            Thread.sleep(INTERVAL * 1000);
        }
    }

    private static String fetchStatus(HttpClient client) throws Exception {
        String body = "{\"userIds\": [" + USER_ID + "]}";
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://presence.roblox.com/v1/presence/users"))
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .header("Content-Type", "application/json")
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString()).body();
    }
}
