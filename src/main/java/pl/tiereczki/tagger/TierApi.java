package pl.tiereczki.tagger;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Klient API tiereczki.pl.
 *
 * ZAKLADANY FORMAT (do dopasowania w parse()):
 * {
 *   "name": "Nick",
 *   "tiers": [ { "mode": "Sword", "tier": "HT3" }, { "mode": "Crystal", "tier": "LT2" } ]
 * }
 * Jesli prawdziwy JSON wyglada inaczej, zmien tylko metode parse().
 */
public class TierApi {
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    public record Entry(String mode, String tier) {}

    public static Optional<List<Entry>> fetch(String playerName) {
        try {
            String url = Config.get().apiUrlTemplate.replace("{name}",
                    URLEncoder.encode(playerName, StandardCharsets.UTF_8));
            HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(8))
                    .header("Accept", "application/json")
                    .header("User-Agent", "tiereczki-tagger/1.0")
                    .GET().build();
            HttpResponse<String> res = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() == 404) return Optional.of(List.of()); // gracz bez tierow
            if (res.statusCode() != 200) return Optional.empty();
            return Optional.of(parse(res.body()));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    static List<Entry> parse(String body) {
        List<Entry> out = new ArrayList<>();
        JsonElement root = JsonParser.parseString(body);
        if (!root.isJsonObject()) return out;
        JsonObject obj = root.getAsJsonObject();
        JsonArray arr = obj.has("tiers") && obj.get("tiers").isJsonArray() ? obj.getAsJsonArray("tiers") : new JsonArray();
        for (JsonElement el : arr) {
            if (!el.isJsonObject()) continue;
            JsonObject t = el.getAsJsonObject();
            if (t.has("mode") && t.has("tier")) {
                out.add(new Entry(t.get("mode").getAsString(), t.get("tier").getAsString()));
            }
        }
        return out;
    }
}
