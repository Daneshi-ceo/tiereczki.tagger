package pl.tiereczki.tagger.mixin;

import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.tiereczki.tagger.Config;
import pl.tiereczki.tagger.TierCache;

/** Dokleja tier na liscie graczy (TAB). */
@Mixin(PlayerListHud.class)
public abstract class PlayerListHudMixin {
    @Inject(method = "getPlayerName", at = @At("RETURN"), cancellable = true)
    private void tiereczki$addTier(PlayerListEntry entry, CallbackInfoReturnable<Text> cir) {
        Config cfg = Config.get();
        if (!cfg.enabled || !cfg.showInTabList) return;
        Text tag = TierCache.tagFor(entry.getProfile().getName());
        if (tag == null) return;
        MutableText out = tag.copy();
        out.append(cir.getReturnValue());
        cir.setReturnValue(out);
    }
}
