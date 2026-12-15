package isensehostility.enchantment_enhancements.mixin;

import isensehostility.enchantment_enhancements.handler.ProjectileHandler;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractArrow.class)
public abstract class AbstractArrowMixin {
    @Inject(method = "<init>(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/Level;)V", at = @At("TAIL"))
    private void enchantmentEnhancements$onCreated(EntityType<? extends AbstractArrow> type, LivingEntity shooter, Level level, CallbackInfo ci) {
        ProjectileHandler.onArrowCreated((AbstractArrow) (Object) this, shooter);
    }

    @Inject(method = "onHitEntity", at = @At("HEAD"), cancellable = true)
    private void enchantmentEnhancements$onHitEntity(EntityHitResult result, CallbackInfo ci) {
        if (ProjectileHandler.onArrowImpact((AbstractArrow) (Object) this)) {
            ci.cancel();
        }
    }

    @Inject(method = "onHitBlock", at = @At("HEAD"), cancellable = true)
    private void enchantmentEnhancements$onHitBlock(BlockHitResult result, CallbackInfo ci) {
        if (ProjectileHandler.onArrowImpact((AbstractArrow) (Object) this)) {
            ci.cancel();
        }
    }
}
