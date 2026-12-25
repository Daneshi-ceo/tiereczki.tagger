package pl.tiereczki.tagger;

import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.Locale;
import java.util.Map;

/**
 * Ikony trybow jako glify czcionki tiereczki-tagger:modes (font/modes.json).
 *
 * Aby dodac tryb: dodaj PNG w textures/font/, wpis w font/modes.json z nowym znakiem
 * z zakresu + i dopisz go tutaj. Klucz = nazwa trybu z API (male litery, bez znakow
 * specjalnych), np. "NethOP" -> "nethop".
 */
public class ModeIcons {
    private static final Style FONT = Style.EMPTY.withFont(
            new StyleSpriteSource.Font(Identifier.of(TiereczkiTagger.MOD_ID, "modes")));

    private static final Map<String, String> GLYPHS = Map.of(
            "sword", "",
            "crystal", "",
            "axe", "",
            "mace", "",
            "pot", "",
            "uhc", "",
            "smp", "",
            "nethop", "",
            "vanilla", ""
    );

    /** Zwraca ikone trybu albo null, jesli tryb nie ma ikony. */
    public static Text forMode(String mode) {
        if (mode == null) return null;
        String key = mode.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
        String glyph = GLYPHS.get(key);
        if (glyph == null) return null;
        MutableText t = Text.literal(glyph).setStyle(FONT);
        return t;
    }
}
