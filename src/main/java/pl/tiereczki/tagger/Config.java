package pl.tiereczki.tagger;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Konfiguracja: config/tiereczki-tagger.json
 *
 * WAZNE: apiUrlTemplate i nazwy pol JSON (patrz TierApi) trzeba dopasowac do
 * prawdziwego API tiereczki.pl. {name} zostanie podmienione nickiem gracza.
 */
public class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("tiereczki-tagger.json");

    public boolean enabled = true;
    public boolean showInNametag = true;
    public boolean showInTabList = true;
    /** Pokazuj ikone trybu przed tierem (jesli dla trybu jest ikona). */
    public boolean showModeIcon = true;
    /** Tier przed nickiem (true) albo po nicku (false). */
    public boolean tagBeforeName = true;
    /** Ktory tryb pokazywac (klucz, np. "sword"). "" = najwyzszy tier gracza ze wszystkich trybow. */
    public String selectedMode = "";
    /** Wybrany wariant ikony (1-3) dla kazdego trybu; brak wpisu = wariant 1. */
    public Map<String, Integer> iconVariants = new HashMap<>();
    /** Szablon adresu API; {name} = nick gracza. DO UZUPELNIENIA. */
    public String apiUrlTemplate = "https://tiereczki.pl/api/player/{name}";
    public int cacheMinutes = 10;

    private static Config instance;

    public static Config get() {
        if (instance == null) load();
        return instance;
    }

    public static void load() {
        try {
            if (Files.exists(PATH)) {
                instance = GSON.fromJson(Files.readString(PATH), Config.class);
            }
        } catch (Exception e) {
            TiereczkiTagger.LOGGER.warn("Nie udalo sie wczytac configu, uzywam domyslnego", e);
        }
        if (instance == null) instance = new Config();
        save();
    }

    public static void save() {
        try {
            Files.writeString(PATH, GSON.toJson(instance));
        } catch (IOException e) {
            TiereczkiTagger.LOGGER.warn("Nie udalo sie zapisac configu", e);
        }
    }
}
