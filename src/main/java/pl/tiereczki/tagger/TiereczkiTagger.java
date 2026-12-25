package pl.tiereczki.tagger;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.text.Text;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TiereczkiTagger implements ClientModInitializer {
    public static final String MOD_ID = "tiereczki-tagger";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        Config.load();

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("tiereczki")
                        .then(ClientCommandManager.literal("reload").executes(ctx -> {
                            Config.load();
                            TierCache.clear();
                            ctx.getSource().sendFeedback(Text.literal("Tiereczki: przeladowano config i cache."));
                            return 1;
                        }))
                        .then(ClientCommandManager.literal("toggle").executes(ctx -> {
                            Config.get().enabled = !Config.get().enabled;
                            Config.save();
                            ctx.getSource().sendFeedback(Text.literal(
                                    "Tiereczki: " + (Config.get().enabled ? "wlaczone" : "wylaczone")));
                            return 1;
                        }))));
        LOGGER.info("Tiereczki Tagger zaladowany.");
    }
}
