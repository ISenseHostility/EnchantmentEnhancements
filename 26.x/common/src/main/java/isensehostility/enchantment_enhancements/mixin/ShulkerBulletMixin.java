package isensehostility.enchantment_enhancements.mixin;

import isensehostility.enchantment_enhancements.handler.ProjectileHandler;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraft.world.phys.HitResult;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Deflection: the bullets of shulkers, which steer towards their target. See also {@link FireballMixin}. */
@Mixin(ShulkerBullet.class)
public abstract class ShulkerBulletMixin {
    @Shadow
    private @Nullable EntityReference<Entity> finalTarget;

    /** The hit in progress, if a Deflection shield is in the way. */
    @Unique
    private ProjectileHandler.@Nullable Hit enchantmentEnhancements$hit;

    /** Who the bullet has to fly back to, once this tick is over. */
    @Unique
    private @Nullable Entity enchantmentEnhancements$flyBackTo;

    /** How fast it flies, compared to a bullet that no shield sent back. Not saved. */
    @Unique
    private double enchantmentEnhancements$speed = 1.0;

    @Shadow
    private void selectNextMoveDirection(Direction.@Nullable Axis avoidAxis, @Nullable Entity target) {
    }

    @Inject(method = "onHit", at = @At("HEAD"))
    private void enchantmentEnhancements$beforeHit(HitResult result, CallbackInfo ci) {
        enchantmentEnhancements$hit = ProjectileHandler.beforeFireballHit((ShulkerBullet) (Object) this, result);
    }

    // The hit itself is over, so the shield has blocked it as usual. What follows is the end of the bullet.
    @Inject(method = "onHit", cancellable = true, at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lnet/minecraft/world/entity/projectile/Projectile;onHit(Lnet/minecraft/world/phys/HitResult;)V"))
    private void enchantmentEnhancements$afterHit(HitResult result, CallbackInfo ci) {
        enchantmentEnhancements$flyBackTo = ProjectileHandler.afterBulletHit((ShulkerBullet) (Object) this, enchantmentEnhancements$hit);
        if (enchantmentEnhancements$flyBackTo != null) {
            ci.cancel();
        }
    }

    // After the hit, the bullet still steers towards its old target for the rest of the tick. So only now.
    @Inject(method = "tick", at = @At("RETURN"))
    private void enchantmentEnhancements$flyBack(CallbackInfo ci) {
        Entity shooter = enchantmentEnhancements$flyBackTo;
        ProjectileHandler.Hit hit = enchantmentEnhancements$hit;
        enchantmentEnhancements$flyBackTo = null;
        enchantmentEnhancements$hit = null;
        ShulkerBullet self = (ShulkerBullet) (Object) this;
        if (shooter == null || hit == null || self.isRemoved()) {
            return;
        }
        ProjectileHandler.changeOwner(self, hit.target());
        finalTarget = EntityReference.of(shooter);
        enchantmentEnhancements$speed *= hit.deflection();
        self.setDeltaMovement(hit.velocity().scale(-hit.deflection()));
        selectNextMoveDirection(null, shooter);
    }

    @ModifyConstant(method = "selectNextMoveDirection", constant = @Constant(doubleValue = 0.15))
    private double enchantmentEnhancements$slowDown(double speed) {
        return speed * enchantmentEnhancements$speed;
    }
}
