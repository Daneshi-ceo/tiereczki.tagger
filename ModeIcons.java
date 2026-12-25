package pl.tiereczki.tagger;

import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.List;
import java.util.Locale;

/**
 * Ikony trybow jako glify czcionki tiereczki-tagger:modes (font/modes.json).
 * Kazdy tryb ma 3 warianty ikony. Znak glifu = 0xE000 + indeks_trybu * 3 + (wariant - 1).
 *
 * Klucz trybu = klucz z API snapshotu (np. "ogv", "cart", "diasmp", "nethop").
 * Aby dodac tryb: dopisz go do MODES (na koncu!), dodaj 3 PNG (mode_<nazwa>_1..3.png)
 * i 3 wpisy w font/modes.json z kolejnymi znakami.
 */
public class ModeIcons {
    public record Mode(String key, String name) {}

    /** Kolejnosc = kolejnosc w menu. Indeks 0 to "Najwyzszy" (brak filtra trybu). */
    public static final List<Mode> MODES = List.of(
            new Mode("", "Najwyższy"),
            new Mode("sword", "Sword"),
            new Mode("pot", "Pot"),
            new Mode("nethop", "NethPot"),
            new Mode("axe", "Axe"),
            new Mode("uhc", "UHC"),
            new Mode("smp", "SMP"),
            new Mode("crystal", "Crystal"),
            new Mode("mace", "Mace"),
            new Mode("gildie", "Gildie"),
            new Mode("totemy", "Totemy"),
            new Mode("ogv", "OG Vanilla"),
            new Mode("speed", "Speed"),
            new Mode("cart", "Minecart"),
            new Mode("creeper", "Creeper"),
            new Mode("diasmp", "DSMP"),
            new Mode("spearmace", "SpearMace")
    );

    private static final Style FONT = Style.EMPTY.withFont(
            new StyleSpriteSource.Font(Identifier.of(TiereczkiTagger.MOD_ID, "modes")));

    /** Nazwa trybu z API -> klucz (male litery, bez znakow specjalnych), np. "Sword" -> "sword". */
    public static String key(String apiMode) {
        if (apiMode == null) return "";
        return apiMode.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
    }

    public static int indexOf(String key) {
        for (int i = 0; i < MODES.size(); i++) {
            if (MODES.get(i).key().equals(key)) return i;
        }
        return -1;
    }

    public static int variantFor(String key) {
        Integer v = Config.get().iconVariants.get(key);
        if (v == null) return 1;
        return Math.max(1, Math.min(3, v));
    }

    public static Text glyph(int modeIndex, int variant) {
        char c = (char) (0xE000 + modeIndex * 3 + (variant - 1));
        MutableText t = Text.literal(String.valueOf(c));
        t.setStyle(FONT);
        return t;
    }

    /** Ikona do tagu przy graczu (wedlug wybranego wariantu) albo null, gdy tryb nie ma ikony. */
    public static Text forMode(String apiMode) {
        int i = indexOf(key(apiMode));
        if (i <= 0) return null;
        return glyph(i, variantFor(MODES.get(i).key()));
    }
}
