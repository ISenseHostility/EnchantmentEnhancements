package isensehostility.enchantment_enhancements.mixin;

import isensehostility.enchantment_enhancements.handler.ProjectileHandler;
import net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;
import net.minecraft.world.phys.HitResult;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Deflection: the skulls that withers shoot, see {@link FireballMixin}. */
@Mixin(WitherSkull.class)
public abstract class WitherSkullMixin {
    /** The hit in progress, if a Deflection shield is in the way. */
    @Unique
    private ProjectileHandler.@Nullable Hit enchantmentEnhancements$hit;

    @Inject(method = "onHit", at = @At("HEAD"))
    private void enchantmentEnhancements$beforeHit(HitResult result, CallbackInfo ci) {
        enchantmentEnhancements$hit = ProjectileHandler.beforeFireballHit((AbstractHurtingProjectile) (Object) this, result);
    }

    // The hit itself is over, so the shield has blocked it as usual. What follows is the end of the projectile.
    @Inject(method = "onHit", cancellable = true, at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lnet/minecraft/world/entity/projectile/hurtingprojectile/AbstractHurtingProjectile;onHit(Lnet/minecraft/world/phys/HitResult;)V"))
    private void enchantmentEnhancements$afterHit(HitResult result, CallbackInfo ci) {
        ProjectileHandler.Hit hit = enchantmentEnhancements$hit;
        enchantmentEnhancements$hit = null;
        if (ProjectileHandler.afterFireballHit((AbstractHurtingProjectile) (Object) this, hit)) {
            ci.cancel();
        }
    }
}
