package pl.tiereczki.tagger;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Klient API tiereczki.pl: jedno zapytanie /api/v1/snapshot zwraca wszystkich graczy.
 *
 * Format (skrot):
 * { "players": [ { "nick": "Goral8", "tiers": { "sword": { "tier": "HT3", "retired": false }, ... } } ] }
 */
public class TierApi {
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8))
            .build();

    private static final Pattern TIER = Pattern.compile("^[HL]T[1-5]$");

    /** mode = klucz trybu z API (np. "sword", "ogv", "cart"), tier = np. "HT3" (bez R), retired = tier wycofany. */
    public record Entry(String mode, String tier, boolean retired) {}

    /** Zwraca mape: nick (male litery) -> tiery gracza. Pusty Optional = blad pobierania. */
    public static Optional<Map<String, List<Entry>>> fetchSnapshot() {
        try {
            HttpRequest req = HttpRequest.newBuilder(URI.create(Config.get().snapshotUrl))
                    .timeout(Duration.ofSeconds(20))
                    .header("Accept", "application/json")
                    .header("User-Agent", "tiereczki-tagger/1.0")
                    .GET().build();
            HttpResponse<String> res = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() != 200) {
                TiereczkiTagger.LOGGER.warn("Tiereczki: API zwrocilo status {}", res.statusCode());
                return Optional.empty();
            }
            Map<String, List<Entry>> parsed = parse(res.body());
            TiereczkiTagger.LOGGER.info("Tiereczki: pobrano {} graczy", parsed.size());
            return Optional.of(parsed);
        } catch (Exception e) {
            TiereczkiTagger.LOGGER.warn("Tiereczki: nie udalo sie pobrac tierow: {}", e.toString());
            return Optional.empty();
        }
    }

    static Map<String, List<Entry>> parse(String body) {
        Map<String, List<Entry>> out = new HashMap<>();
        JsonElement root = JsonParser.parseString(body);
        if (!root.isJsonObject() || !root.getAsJsonObject().has("players")) return out;
        for (JsonElement pe : root.getAsJsonObject().getAsJsonArray("players")) {
            if (!pe.isJsonObject()) continue;
            JsonObject p = pe.getAsJsonObject();
            if (!p.has("nick") || p.get("nick").isJsonNull()) continue;
            String nick = p.get("nick").getAsString().toLowerCase(Locale.ROOT);
            List<Entry> list = new ArrayList<>();
            if (p.has("tiers") && p.get("tiers").isJsonObject()) {
                for (Map.Entry<String, JsonElement> te : p.getAsJsonObject("tiers").entrySet()) {
                    if (!te.getValue().isJsonObject()) continue;
                    JsonObject t = te.getValue().getAsJsonObject();
                    if (!t.has("tier") || t.get("tier").isJsonNull()) continue;
                    String tier = t.get("tier").getAsString().toUpperCase(Locale.ROOT);
                    if (!TIER.matcher(tier).matches()) continue; // pomija np. UNRANKED
                    boolean retired = t.has("retired") && t.get("retired").isJsonPrimitive()
                            && t.get("retired").getAsBoolean();
                    list.add(new Entry(te.getKey().toLowerCase(Locale.ROOT), tier, retired));
                }
            }
            if (!list.isEmpty()) out.put(nick, list);
        }
        return out;
    }
}
