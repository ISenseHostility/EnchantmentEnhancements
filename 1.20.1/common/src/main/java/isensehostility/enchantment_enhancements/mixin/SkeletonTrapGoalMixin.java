package isensehostility.enchantment_enhancements.mixin;

import isensehostility.enchantment_enhancements.handler.EnchantingTableHandler;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.animal.horse.SkeletonTrapGoal;
import net.minecraft.world.entity.monster.Skeleton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// The bow and helmet of a skeleton horseman count as mob gear too, as they do in 1.21.
@Mixin(SkeletonTrapGoal.class)
public abstract class SkeletonTrapGoalMixin {
    @Inject(method = "createSkeleton", at = @At("HEAD"))
    private void enchantmentEnhancements$start(DifficultyInstance difficulty, AbstractHorse horse, CallbackInfoReturnable<Skeleton> cir) {
        EnchantingTableHandler.startMobOrTradedGear();
    }

    @Inject(method = "createSkeleton", at = @At("RETURN"))
    private void enchantmentEnhancements$end(DifficultyInstance difficulty, AbstractHorse horse, CallbackInfoReturnable<Skeleton> cir) {
        EnchantingTableHandler.endMobOrTradedGear();
    }
}
