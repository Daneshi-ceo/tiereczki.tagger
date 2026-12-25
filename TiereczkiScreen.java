package pl.tiereczki.tagger.gui;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextWidget;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import pl.tiereczki.tagger.Config;
import pl.tiereczki.tagger.ModeIcons;

import java.util.List;

/**
 * Menu moda (otwierane komenda /tiereczki). Dwie zakladki:
 *  - Kity: wybor trybu, ktory pokazuje sie przy graczach (albo "Najwyzszy"),
 *  - Menu glowne: wlaczanie moda, pozycja tieru, ikony (3 warianty na tryb).
 * Uzywa tylko standardowych przyciskow, a ikony to glify czcionki w tekscie przyciskow.
 */
public class TiereczkiScreen extends Screen {
    private int tab = 0;
    /** Indeks trybu (1..16) edytowanego w edytorze ikon. */
    private int iconEditMode = 1;

    public TiereczkiScreen() {
        super(Text.literal("Tiereczki Tagger"));
    }

    @Override
    protected void init() {
        Config cfg = Config.get();
        int cx = this.width / 2;

        addDrawableChild(ButtonWidget.builder(tabLabel("Kity", tab == 0), b -> {
            tab = 0;
            clearAndInit();
        }).dimensions(cx - 104, 10, 100, 20).build());
        addDrawableChild(ButtonWidget.builder(tabLabel("Menu główne", tab == 1), b -> {
            tab = 1;
            clearAndInit();
        }).dimensions(cx + 4, 10, 100, 20).build());

        if (tab == 0) {
            initKits(cfg);
        } else {
            initMain(cfg);
        }

        addDrawableChild(ButtonWidget.builder(Text.literal("Gotowe"), b -> close())
                .dimensions(cx - 50, this.height - 28, 100, 20).build());
    }

    private static Text tabLabel(String name, boolean active) {
        MutableText t = Text.literal(name);
        return active ? t.formatted(Formatting.GOLD, Formatting.BOLD) : t;
    }

    // ---------------------------------------------------------------- zakladka Kity

    private void initKits(Config cfg) {
        List<ModeIcons.Mode> modes = ModeIcons.MODES;
        String sel = cfg.selectedMode == null ? "" : cfg.selectedMode;

        int gap = 4;
        int cols = Math.max(1, Math.min(4, (this.width - 20) / 114));
        int bw = Math.min(110, (this.width - 20 - (cols - 1) * gap) / cols);
        int totalW = cols * bw + (cols - 1) * gap;
        int x0 = (this.width - totalW) / 2;
        int y0 = 44;

        for (int i = 0; i < modes.size(); i++) {
            final int idx = i;
            ModeIcons.Mode m = modes.get(i);
            boolean selected = m.key().equals(sel);
            int variant = i == 0 ? 1 : ModeIcons.variantFor(m.key());

            MutableText label = Text.empty();
            label.append(ModeIcons.glyph(i, variant)).append(Text.literal(" "));
            MutableText name = Text.literal(m.name());
            label.append(selected ? name.formatted(Formatting.GOLD, Formatting.BOLD) : name);

            int col = i % cols;
            int row = i / cols;
            addDrawableChild(ButtonWidget.builder(label, b -> {
                Config.get().selectedMode = ModeIcons.MODES.get(idx).key();
                Config.save();
                clearAndInit();
            }).dimensions(x0 + col * (bw + gap), y0 + row * 24, bw, 20).build());
        }
    }

    // ---------------------------------------------------------- zakladka Menu glowne

    private void initMain(Config cfg) {
        int cx = this.width / 2;
        int gap = 4;
        int w = Math.min(150, (this.width - 24 - gap) / 2);
        int xl = cx - gap / 2 - w;
        int xr = cx + gap / 2;
        int y = 44;
        int step = 24;

        // wiersz 1: mod + pozycja
        toggle(xl, y, w, onOff("Mod: ", cfg.enabled, "WŁĄCZONY", "WYŁĄCZONY"),
                () -> Config.get().enabled = !Config.get().enabled);
        MutableText pos = Text.literal("Tier: ");
        pos.append(Text.literal(cfg.tagBeforeName ? "PRZED nickiem" : "PO nicku").formatted(Formatting.AQUA));
        toggle(xr, y, w, pos, () -> Config.get().tagBeforeName = !Config.get().tagBeforeName);
        y += step;

        // wiersz 2: ikona + nawiasy
        toggle(xl, y, w, onOff("Ikona trybu: ", cfg.showModeIcon, "TAK", "NIE"),
                () -> Config.get().showModeIcon = !Config.get().showModeIcon);
        toggle(xr, y, w, onOff("Nawiasy [ ]: ", cfg.showBrackets, "TAK", "NIE"),
                () -> Config.get().showBrackets = !Config.get().showBrackets);
        y += step;

        // wiersz 3: pogrubienie + nad glowa
        toggle(xl, y, w, onOff("Pogrubienie: ", cfg.boldTier, "TAK", "NIE"),
                () -> Config.get().boldTier = !Config.get().boldTier);
        toggle(xr, y, w, onOff("Nad głową: ", cfg.showInNametag, "TAK", "NIE"),
                () -> Config.get().showInNametag = !Config.get().showInNametag);
        y += step;

        // wiersz 4: lista TAB
        toggle(xl, y, w, onOff("Lista TAB: ", cfg.showInTabList, "TAK", "NIE"),
                () -> Config.get().showInTabList = !Config.get().showInTabList);
        y += step + 4;

        // --- edytor ikon: wybor trybu + 3 warianty ikony
        Text header = Text.literal("Edycja ikon (kliknij tryb, potem wybierz ikonę)");
        int hw = this.textRenderer.getWidth(header);
        addDrawableChild(new TextWidget(cx - hw / 2, y, hw, 9, header, this.textRenderer));
        y += 14;

        ModeIcons.Mode editing = ModeIcons.MODES.get(iconEditMode);
        MutableText modeLabel = Text.empty();
        modeLabel.append(ModeIcons.glyph(iconEditMode, ModeIcons.variantFor(editing.key())))
                .append(Text.literal(" " + editing.name()));
        int modeW = 110;
        int varW = 36;
        int total = modeW + 3 * (varW + 4);
        int rx = cx - total / 2;
        if (rx < 4) rx = 4;

        addDrawableChild(ButtonWidget.builder(modeLabel, b -> {
            iconEditMode = (iconEditMode % (ModeIcons.MODES.size() - 1)) + 1;
            clearAndInit();
        }).dimensions(rx, y, modeW, 20).build());

        int current = ModeIcons.variantFor(editing.key());
        for (int v = 1; v <= 3; v++) {
            final int variant = v;
            MutableText vl = Text.empty();
            boolean on = v == current;
            vl.append(Text.literal(on ? "[" : " ").formatted(Formatting.GOLD));
            vl.append(ModeIcons.glyph(iconEditMode, v));
            vl.append(Text.literal(on ? "]" : " ").formatted(Formatting.GOLD));
            addDrawableChild(ButtonWidget.builder(vl, b -> {
                Config.get().iconVariants.put(ModeIcons.MODES.get(iconEditMode).key(), variant);
                Config.save();
                clearAndInit();
            }).dimensions(rx + modeW + 4 + (v - 1) * (varW + 4), y, varW, 20).build());
        }
    }

    /** Przycisk przelacznika: wykonuje akcje, zapisuje config i odswieza ekran. */
    private void toggle(int x, int y, int w, Text label, Runnable action) {
        addDrawableChild(ButtonWidget.builder(label, b -> {
            action.run();
            Config.save();
            clearAndInit();
        }).dimensions(x, y, w, 20).build());
    }

    private static Text onOff(String prefix, boolean value, String yes, String no) {
        MutableText t = Text.literal(prefix);
        t.append(Text.literal(value ? yes : no).formatted(value ? Formatting.GREEN : Formatting.RED));
        return t;
    }
}
