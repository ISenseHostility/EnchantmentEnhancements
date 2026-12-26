package isensehostility.enchantment_enhancements.mixin;

import isensehostility.enchantment_enhancements.handler.MobTargetHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Curse of Notoriety: without this, a mob forgets a target it noticed from beyond its follow range right away. */
@Mixin(TargetGoal.class)
public abstract class TargetGoalMixin {
    @Shadow
    @Final
    protected Mob mob;

    @Shadow
    protected @Nullable LivingEntity targetMob;

    @ModifyVariable(method = "canContinueToUse", at = @At("STORE"), ordinal = 0)
    private double enchantmentEnhancements$notoriety(double followDistance) {
        LivingEntity target = mob.getTarget();
        return followDistance * MobTargetHandler.detectionRange(target == null ? targetMob : target);
    }
}
