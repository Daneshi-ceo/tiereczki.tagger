package pl.tiereczki.tagger;

import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

/** Cache snapshotu tierow z asynchronicznym pobieraniem (nigdy nie blokuje watku renderu). */
public class TierCache {
    private static volatile Map<String, List<TierApi.Entry>> data = null;
    private static volatile long fetchedAt = 0;
    private static volatile long lastAttempt = 0;
    private static final AtomicBoolean LOADING = new AtomicBoolean(false);
    private static final long RETRY_MS = 60_000;

    /** Zwraca tier-tekst do doklejenia albo null, jesli (jeszcze) nic nie ma. */
    public static Text tagFor(String playerName) {
        if (playerName == null) return null;
        refreshIfNeeded();
        Map<String, List<TierApi.Entry>> d = data;
        if (d == null) return null;
        List<TierApi.Entry> list = d.get(playerName.toLowerCase(Locale.ROOT));
        if (list == null || list.isEmpty()) return null;
        TierApi.Entry e = pick(list);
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

    private static void refreshIfNeeded() {
        long now = System.currentTimeMillis();
        long ttl = Math.max(1, Config.get().cacheMinutes) * 60_000L;
        if (data != null && now - fetchedAt < ttl) return;
        if (now - lastAttempt < RETRY_MS) return;
        if (!LOADING.compareAndSet(false, true)) return;
        lastAttempt = now;
        Thread t = new Thread(() -> {
            try {
                TierApi.fetchSnapshot().ifPresent(m -> {
                    data = m;
                    fetchedAt = System.currentTimeMillis();
                });
            } finally {
                LOADING.set(false);
            }
        }, "tiereczki-fetch");
        t.setDaemon(true);
        t.start();
    }

    public static void clear() {
        data = null;
        fetchedAt = 0;
        lastAttempt = 0;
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
        Config cfg = Config.get();
        String core = (e.retired() ? "R" : "") + e.tier().toUpperCase(Locale.ROOT);
        String label = core; // Tier bez nawiasow.
        Style style = Style.EMPTY.withColor(TextColor.fromRgb(colorRgb(e.tier())));
        style = style.withBold(false); // Cienka, niepogrubiona czcionka tieru.
        t.append(Text.literal(label).setStyle(style));
        return t;
    }
}
