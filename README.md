# Tiereczki Tagger (Fabric 1.21.11)

Mod w stylu Tier Taggera, który pokazuje tiery z tiereczki.pl przy nickach graczy (nametag + lista TAB).

## Budowanie
Wymagane: JDK 21 i Gradle (albo wygeneruj wrapper: `gradle wrapper`).

    gradle build

Gotowy plik: `build/libs/tiereczki-tagger-1.0.0.jar` (wrzuć do `mods/`, razem z Fabric API).

Jeśli Gradle nie znajdzie jakiejś wersji, sprawdź aktualne wartości na https://fabricmc.net/develop/ i popraw `gradle.properties`.

## WAŻNE: dopasowanie do API tiereczki.pl
1. W `config/tiereczki-tagger.json` ustaw `apiUrlTemplate` (`{name}` = nick gracza).
2. Jeśli JSON z API wygląda inaczej niż zakładam, popraw tylko metodę `parse()` w `TierApi.java`
   (zakładany format: `{"tiers":[{"mode":"Sword","tier":"HT3"}]}`).

## Komendy
- `/tiereczki reload` – przeładuj config i wyczyść cache
- `/tiereczki toggle` – włącz/wyłącz mod

## Config
`enabled`, `showInNametag`, `showInTabList`, `showModeIcon`, `preferredMode` (pusty = najlepszy tier), `cacheMinutes`.

## Ikony trybów
Ikony to glify czcionki `tiereczki-tagger:modes` (`assets/tiereczki-tagger/font/modes.json`),
PNG 16x16 w `assets/tiereczki-tagger/textures/font/mode_<nazwa>.png`.
Dołączone ikony są tymczasowe, podmień je własnymi (te same nazwy plików).
Nowy tryb: dodaj PNG, wpis w `modes.json` (nowy znak od ``) i dopisz go w `ModeIcons.java`.
Klucz trybu = nazwa z API małymi literami, bez znaków specjalnych (np. "NethOP" -> `nethop`).

## Gotowy .jar bez instalowania czegokolwiek
Wrzuć projekt na GitHub (push). Zakładka Actions -> workflow "build" -> artefakt `tiereczki-tagger`
zawiera gotowy .jar (użyj pliku bez `-sources`). Lokalnie: `gradle build` (JDK 21, Gradle 8.14+).
