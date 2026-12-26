package isensehostility.enchantment_enhancements.mixin;

import isensehostility.enchantment_enhancements.handler.MobTargetHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Sense. Compares the target on every tick instead of hooking {@code setTarget}, which piglins,
 * hoglins, wardens and other mobs with a brain don't use.
 */
@Mixin(Mob.class)
public abstract class MobMixin {
    @Unique
    private static final int enchantmentEnhancements$NO_TARGET = -1;

    /** The ID of the entity the mob was hunting on its last tick. */
    @Unique
    private int enchantmentEnhancements$lastTarget = enchantmentEnhancements$NO_TARGET;

    @Inject(method = "serverAiStep", at = @At("TAIL"))
    private void enchantmentEnhancements$checkTarget(CallbackInfo ci) {
        Mob self = (Mob) (Object) this;
        LivingEntity target = self.getTarget();
        int id = target == null ? enchantmentEnhancements$NO_TARGET : target.getId();
        if (id != enchantmentEnhancements$lastTarget) {
            enchantmentEnhancements$lastTarget = id;
            if (target != null) {
                MobTargetHandler.onNewTarget(self, target);
            }
        }
    }
}
