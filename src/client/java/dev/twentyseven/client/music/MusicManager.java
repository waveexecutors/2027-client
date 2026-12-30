package dev.twentyseven.client.music;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import javazoom.jl.player.Player;

import java.io.BufferedInputStream;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicReference;

public final class MusicManager {
    public record Track(String title, String artist, String previewUrl) { }

    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8)).build();
    private static final ExecutorService WORKERS = Executors.newFixedThreadPool(2, r -> {
        Thread t = new Thread(r, "2027-music-worker");
        t.setDaemon(true);
        return t;
    });
    private static final AtomicReference<Player> ACTIVE = new AtomicReference<>();
    private static volatile List<Track> tracks = List.of();
    private static volatile Track playing;
    private static volatile String status = "Search for a track";
    private static volatile long searchId;

    private MusicManager() { }

    public static List<Track> tracks() { return tracks; }
    public static Track playing() { return playing; }
    public static String status() { return status; }

    public static CompletableFuture<List<Track>> search(String query) {
        String clean = query == null ? "" : query.trim();
        if (clean.isEmpty()) {
            status = "Enter an artist or song name";
            tracks = List.of();
            return CompletableFuture.completedFuture(tracks);
        }
        long requestId = ++searchId;
        status = "Searching Apple Music previews…";
        tracks = List.of();
        return CompletableFuture.supplyAsync(() -> {
            try {
                String encoded = URLEncoder.encode(clean, StandardCharsets.UTF_8);
                URI uri = URI.create("https://itunes.apple.com/search?term=" + encoded + "&entity=song&limit=20");
                HttpRequest request = HttpRequest.newBuilder(uri)
                        .timeout(Duration.ofSeconds(12))
                        .header("User-Agent", "2027Client/1.0")
                        .GET().build();
                HttpResponse<String> response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() != 200) throw new IllegalStateException("Search service returned HTTP " + response.statusCode());
                JsonObject root = JsonParser.parseString(response.body()).getAsJsonObject();
                JsonArray results = root.has("results") ? root.getAsJsonArray("results") : new JsonArray();
                List<Track> found = new ArrayList<>();
                for (JsonElement element : results) {
                    JsonObject item = element.getAsJsonObject();
                    if (!item.has("previewUrl") || item.get("previewUrl").isJsonNull()) continue;
                    String title = string(item, "trackName");
                    String artist = string(item, "artistName");
                    String preview = string(item, "previewUrl");
                    if (!title.isBlank() && !preview.isBlank()) found.add(new Track(title, artist, preview));
                }
                if (requestId == searchId) {
                    tracks = List.copyOf(found);
                    status = found.isEmpty() ? "No preview tracks found" : found.size() + " preview tracks found";
                }
                return List.copyOf(found);
            } catch (Exception exception) {
                if (requestId == searchId) status = "Music search failed: " + exception.getClass().getSimpleName();
                return List.of();
            }
        }, WORKERS);
    }

    private static String string(JsonObject object, String key) {
        return object.has(key) && !object.get(key).isJsonNull() ? object.get(key).getAsString() : "";
    }

    public static void play(Track track) {
        stop();
        playing = track;
        status = "Loading preview: " + track.title();
        WORKERS.submit(() -> {
            Player player = null;
            try (BufferedInputStream input = new BufferedInputStream(new URL(track.previewUrl()).openStream())) {
                player = new Player(input);
                ACTIVE.set(player);
                status = "Playing preview: " + track.title();
                player.play();
                status = "Preview finished";
            } catch (Exception exception) {
                status = "Playback failed: " + exception.getClass().getSimpleName();
            } finally {
                if (player != null) {
                    player.close();
                    ACTIVE.compareAndSet(player, null);
                }
            }
        });
    }

    public static void stop() {
        Player player = ACTIVE.getAndSet(null);
        if (player != null) player.close();
        playing = null;
        status = "Stopped";
    }
}
