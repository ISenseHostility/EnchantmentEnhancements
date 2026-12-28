package isensehostility.enchantment_enhancements.mixin;

import isensehostility.enchantment_enhancements.handler.ItemEntityHandler;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ThrownTrident.class)
public abstract class ThrownTridentMixin {
    // Enduring: the trident stays where it landed. Vanilla only keeps tridents with Loyalty.
    @Inject(method = "tickDespawn", at = @At("HEAD"), cancellable = true)
    private void enchantmentEnhancements$keepEnduring(CallbackInfo ci) {
        if (ItemEntityHandler.neverDespawns((ThrownTrident) (Object) this)) {
            ci.cancel();
        }
    }
}
