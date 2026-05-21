package org.example.services;

import org.example.models.WeatherData;
import redis.clients.jedis.Jedis;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.List;
import org.example.models.Location;

// cacheowanie danych przy użyciu Redis (klient do komunikacji z serwerem cache)
public class ServiceCache {
    private final Jedis jedis;
    private final Gson gson; // do konwersji Java -- Json
    private final Type dataPogodaListType;

    public ServiceCache(Jedis jedis, Gson gson) {
        this.jedis = jedis;
        this.gson = gson;
        this.dataPogodaListType = new TypeToken<List<WeatherData>>(){}.getType();
    }

    // zapis danych pogodowych
    public void zapiszDanePogodowe(String klucz, List<WeatherData> dane, boolean isHistorical) {
        try {
            String json = gson.toJson(dane, dataPogodaListType);
            jedis.set(klucz, json);
            if (!isHistorical) {
                // TTL  dla prognozy 1 godzina
                jedis.expire(klucz, 3600);
            }
            System.out.println("Dane zapisane do cache pod kluczem: " + klucz);
        }
        catch (Exception e) {
            System.err.println("Błąd zapisu cache: " + e.getMessage());
        }
    }

    // odczyt danych pogodowych
    public List<WeatherData> pobierzDanePogodowe(String klucz) {
        try {
            String json = jedis.get(klucz);
            if (json == null) {
                System.out.println("Brak danych w cache pod kluczem: " + klucz);
                return null;
            }
            System.out.println("Dane pobrane z cache pod kluczem: " + klucz);
            return gson.fromJson(json, dataPogodaListType);
        }
        catch (Exception e) {
            System.err.println("Błąd odczytu cache: " + e.getMessage());
            return null;
        }
    }

    // zapis geokodowania do cache
    public void zapiszDaneGeokodowania(String nazwaMiasta, Location lokacja) {
        try {
            String json = gson.toJson(lokacja);
            jedis.set("geokodowanie:" + nazwaMiasta, json);
            jedis.expire("geokodowanie:" + nazwaMiasta, 86400);  // cache na 24 godziny
            System.out.println("Geokodowanie zapisane do cache: " + nazwaMiasta);
        } catch (Exception e) {
            System.err.println("Błąd zapisu geokodowania: " + e.getMessage());
        }
    }

    // odczyt geokodowania z cache
    public Location pobierzDaneGeokodowania(String nazwaMiasta) {
        try {
            String json = jedis.get("geokodowanie:" + nazwaMiasta);
            if (json == null) {
                return null;
            }
            return gson.fromJson(json, Location.class);
        } catch (Exception e) {
            System.err.println("Błąd odczytu geokodowania: " + e.getMessage());
            return null;
        }
    }

}