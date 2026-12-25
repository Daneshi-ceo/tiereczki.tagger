package pl.tiereczki.tagger.mixin;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.tiereczki.tagger.Config;
import pl.tiereczki.tagger.TierCache;

/** Dokleja tier do nametagu nad glowa gracza. */
@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin {
    @Inject(method = "getDisplayName", at = @At("RETURN"), cancellable = true)
    private void tiereczki$addTier(CallbackInfoReturnable<Text> cir) {
        Config cfg = Config.get();
        if (!cfg.enabled || !cfg.showInNametag) return;
        PlayerEntity self = (PlayerEntity) (Object) this;
        Text tag = TierCache.tagFor(self.getGameProfile().getName());
        if (tag == null) return;
        MutableText out = tag.copy();
        out.append(cir.getReturnValue());
        cir.setReturnValue(out);
    }
}
