package isensehostility.enchantment_enhancements.mixin;

import isensehostility.enchantment_enhancements.handler.ProjectileHandler;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractArrow.class)
public abstract class AbstractArrowMixin {
    // After the hit, so the arrow deals its damage and Power, Punch, Flame and Freeze apply first.
    @Inject(method = "onHitEntity", at = @At("RETURN"))
    private void enchantmentEnhancements$afterHitEntity(EntityHitResult result, CallbackInfo ci) {
        ProjectileHandler.afterArrowHitEntity((AbstractArrow) (Object) this);
    }

    @Inject(method = "onHitBlock", at = @At("HEAD"), cancellable = true)
    private void enchantmentEnhancements$onHitBlock(BlockHitResult result, CallbackInfo ci) {
        if (ProjectileHandler.onArrowHitBlock((AbstractArrow) (Object) this, result)) {
            ci.cancel();
        }
    }
}
