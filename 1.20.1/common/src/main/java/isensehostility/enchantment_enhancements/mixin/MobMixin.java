package isensehostility.enchantment_enhancements.mixin;

import isensehostility.enchantment_enhancements.handler.EnchantingTableHandler;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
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
}
