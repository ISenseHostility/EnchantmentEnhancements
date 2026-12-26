package isensehostility.enchantment_enhancements.mixin;

import isensehostility.enchantment_enhancements.handler.EnchantingTableHandler;
import isensehostility.enchantment_enhancements.handler.MobTargetHandler;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// The gear a mob spawns with: never Dodge, Explosive Tip, Freeze or Paralysis.
@Mixin(Mob.class)
public abstract class MobMixin {
    @Inject(method = "enchantSpawnedWeapon", at = @At("HEAD"))
    private void enchantmentEnhancements$startWeapon(RandomSource random, float chanceMultiplier, CallbackInfo ci) {
        EnchantingTableHandler.startMobOrTradedGear();
    }

    @Inject(method = "enchantSpawnedWeapon", at = @At("RETURN"))
    private void enchantmentEnhancements$endWeapon(RandomSource random, float chanceMultiplier, CallbackInfo ci) {
        EnchantingTableHandler.endMobOrTradedGear();
    }

    @Inject(method = "enchantSpawnedArmor", at = @At("HEAD"))
    private void enchantmentEnhancements$startArmor(RandomSource random, float chanceMultiplier, EquipmentSlot slot, CallbackInfo ci) {
        EnchantingTableHandler.startMobOrTradedGear();
    }

    @Inject(method = "enchantSpawnedArmor", at = @At("RETURN"))
    private void enchantmentEnhancements$endArmor(RandomSource random, float chanceMultiplier, EquipmentSlot slot, CallbackInfo ci) {
        EnchantingTableHandler.endMobOrTradedGear();
    }

    @Unique
    private static final int enchantmentEnhancements$NO_TARGET = -1;

    /** The ID of the entity the mob was hunting on its last tick. */
    @Unique
    private int enchantmentEnhancements$lastTarget = enchantmentEnhancements$NO_TARGET;

    // Sense. Compares the target on every tick instead of hooking setTarget, which piglins, hoglins,
    // wardens and other mobs with a brain don't use.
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
