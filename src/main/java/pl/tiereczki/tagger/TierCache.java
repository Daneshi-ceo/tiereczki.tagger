package pl.tiereczki.tagger;

import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Cache tierow z asynchronicznym pobieraniem (nigdy nie blokuje watku renderu). */
public class TierCache {
    private record Cached(List<TierApi.Entry> entries, long fetchedAt) {}

    private static final Map<String, Cached> CACHE = new ConcurrentHashMap<>();
    private static final Map<String, Long> IN_FLIGHT = new ConcurrentHashMap<>();
    private static final long RETRY_MS = 60_000;

    /** Zwraca tier-tekst do doklejenia albo null, jesli (jeszcze) nic nie ma. */
    public static Text tagFor(String playerName) {
        if (playerName == null) return null;
        String key = playerName.toLowerCase(Locale.ROOT);
        Cached c = CACHE.get(key);
        long now = System.currentTimeMillis();
        long ttl = Config.get().cacheMinutes * 60_000L;
        if (c == null || now - c.fetchedAt > ttl) request(key, playerName, now);
        if (c == null || c.entries.isEmpty()) return null;
        TierApi.Entry e = pick(c.entries);
        if (e == null) return null;
        return format(e);
    }

    /** Sklada nick z tagiem: przed albo po nicku (wedlug configu). */
    public static Text compose(Text original, Text tag) {
        MutableText out = Text.empty();
        if (Config.get().tagBeforeName) {
            out.append(tag).append(Text.literal(" ")).append(original);
        } else {
            out.append(original).append(Text.literal(" ")).append(tag);
        }
        return out;
    }

    private static void request(String key, String name, long now) {
        Long started = IN_FLIGHT.get(key);
        if (started != null && now - started < RETRY_MS) return;
        IN_FLIGHT.put(key, now);
        Thread t = new Thread(() -> {
            try {
                TierApi.fetch(name).ifPresent(list ->
                        CACHE.put(key, new Cached(list, System.currentTimeMillis())));
            } finally {
                IN_FLIGHT.remove(key);
            }
        }, "tiereczki-fetch");
        t.setDaemon(true);
        t.start();
    }

    public static void clear() {
        CACHE.clear();
    }

    /** Wybrany kit z menu; "" = najwyzszy tier. Gdy gracz nie ma wybranego kitu -> null (brak tagu). */
    private static TierApi.Entry pick(List<TierApi.Entry> entries) {
        String sel = Config.get().selectedMode;
        if (sel != null && !sel.isBlank()) {
            for (TierApi.Entry e : entries) {
                if (ModeIcons.key(e.mode()).equals(sel)) return e;
            }
            return null;
        }
        TierApi.Entry best = entries.get(0);
        for (TierApi.Entry e : entries) {
            if (rank(e.tier()) > rank(best.tier())) best = e;
        }
        return best;
    }

    /** Wyzszy = lepszy. HT1 najlepszy, LT5 najgorszy. */
    static int rank(String tier) {
        try {
            String t = tier.toUpperCase(Locale.ROOT).trim();
            int n = Integer.parseInt(t.substring(2));
            int high = t.startsWith("HT") ? 1 : 0;
            return (6 - n) * 2 + high;
        } catch (Exception e) {
            return -1;
        }
    }

    /** Kolory RGB osobno dla kazdego tieru (HT = wysoki, LT = niski). Zmien wedle gustu. */
    static int colorRgb(String tier) {
        return switch (tier.toUpperCase(Locale.ROOT).trim()) {
            case "HT1" -> 0xE8BA3A; // zolty
            case "LT1" -> 0xD5B355;
            case "HT2" -> 0xC4D3E7;
            case "LT2" -> 0xA0A7B2;
            case "HT3" -> 0xF89F5A; // pomaranczowy
            case "LT3" -> 0xB4764F; // brazowy
            case "HT4" -> 0x81749A;
            case "LT4" -> 0x655B79;
            case "HT5" -> 0x8F82A8;
            case "LT5" -> 0x655B79;
            default -> 0xAAAAAA;
        };
    }

    private static Text format(TierApi.Entry e) {
        MutableText t = Text.empty();
        if (Config.get().showModeIcon) {
            Text icon = ModeIcons.forMode(e.mode());
            if (icon != null) t.append(icon).append(Text.literal(" "));
        }
        t.append(Text.literal("[" + e.tier().toUpperCase(Locale.ROOT) + "]")
                .setStyle(Style.EMPTY.withColor(TextColor.fromRgb(colorRgb(e.tier()))).withBold(true)));
        return t;
    }
}
