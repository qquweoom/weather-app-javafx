package org.example.services;

import org.example.models.Location;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.CompletableFuture;
import redis.clients.jedis.Jedis;
import com.google.gson.Gson;

public class ServiceGeocoding {
    private static final String API = "https://nominatim.openstreetmap.org/search";
    private final HttpClient httpClient;
    private final ServiceCache cache;

    public ServiceGeocoding(Jedis jedis, Gson gson) {
        this.httpClient = HttpClient.newHttpClient();
        this.cache = new ServiceCache(jedis, gson);
    }

    // konwersja nazwy miasta na współrzędne geograficzne
    public CompletableFuture<Location> znajdzWspolrzedne(String nazwaMiasta) {
        if (nazwaMiasta == null || nazwaMiasta.trim().isEmpty()) {
            return CompletableFuture.completedFuture(null);
        }

        // sprawdzanie cache w Redis
        Location cachedLocation = cache.pobierzDaneGeokodowania(nazwaMiasta);
        if (cachedLocation != null) {
            System.out.println("Geokodowanie z cache: " + cachedLocation.getNazwaMiasta());
            return CompletableFuture.completedFuture(cachedLocation);
        }

        // brak w Redis -> bierzemy z API
        String encodedCity = nazwaMiasta.replace(" ", "%20");
        String url = String.format("%s?city=%s&format=json&limit=1", API, encodedCity);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("User-Agent", "WeatherApp/1.0")
                .GET()
                .build();

        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() == 200) {
                        Location location = parseApiResponse(response.body(), nazwaMiasta);

                        // zapis do cache
                        if (location != null) {
                            cache.zapiszDaneGeokodowania(nazwaMiasta, location);
                        }

                        return location;
                    }
                    return null;
                })
                .exceptionally(ex -> {
                    System.err.println("Geocoding API error: " + ex.getMessage());
                    return null;
                });
    }

    // parsowanie odpowiedzi json z API (do tworzenia obiektu klasy Location)
    private Location parseApiResponse(String json, String originalName) {
        try {
            JsonObject firstResult = JsonParser.parseString(json)
                    .getAsJsonArray()
                    .get(0)
                    .getAsJsonObject();

            double lat = firstResult.get("lat").getAsDouble();
            double lon = firstResult.get("lon").getAsDouble();

            Location location = new Location(originalName, lat, lon);
            return location;
        } catch (Exception e) {
            System.err.println("Blad parsowania " + e.getMessage());
            return null;
        }
    }


}