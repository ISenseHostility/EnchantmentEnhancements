package isensehostility.enchantment_enhancements.mixin;

import isensehostility.enchantment_enhancements.handler.ItemEntityHandler;
import isensehostility.enchantment_enhancements.handler.ProjectileHandler;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractArrow.class)
public abstract class AbstractArrowMixin {
    /** The hit in progress, if Explosive Tip or Deflection does something with it. */
    @Unique
    private @Nullable ProjectileHandler.Hit enchantmentEnhancements$hit;

    @Inject(method = "<init>(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/Level;)V", at = @At("TAIL"))
    private void enchantmentEnhancements$onCreated(EntityType<? extends AbstractArrow> type, LivingEntity shooter, Level level, CallbackInfo ci) {
        ProjectileHandler.onArrowCreated((AbstractArrow) (Object) this, shooter);
    }

    @Inject(method = "onHitEntity", at = @At("HEAD"))
    private void enchantmentEnhancements$beforeHitEntity(EntityHitResult result, CallbackInfo ci) {
        enchantmentEnhancements$hit = ProjectileHandler.beforeArrowHitEntity((AbstractArrow) (Object) this, result.getEntity());
    }

    // After the hit, so the arrow deals its damage and Power, Punch, Flame and Freeze apply first.
    @Inject(method = "onHitEntity", at = @At("RETURN"))
    private void enchantmentEnhancements$afterHitEntity(EntityHitResult result, CallbackInfo ci) {
        ProjectileHandler.afterArrowHitEntity((AbstractArrow) (Object) this, enchantmentEnhancements$hit);
        enchantmentEnhancements$hit = null;
    }

    @Inject(method = "onHitBlock", at = @At("HEAD"), cancellable = true)
    private void enchantmentEnhancements$onHitBlock(BlockHitResult result, CallbackInfo ci) {
        if (ProjectileHandler.onArrowHitBlock((AbstractArrow) (Object) this, result)) {
            ci.cancel();
        }
    }

    // Curse of Detonation: a thrown trident that has been stuck in a block for a minute.
    @Inject(method = "tickDespawn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/projectile/AbstractArrow;discard()V"))
    private void enchantmentEnhancements$beforeDespawn(CallbackInfo ci) {
        if ((Object) this instanceof ThrownTrident trident) {
            ItemEntityHandler.beforeDespawn(trident);
        }
    }
}
