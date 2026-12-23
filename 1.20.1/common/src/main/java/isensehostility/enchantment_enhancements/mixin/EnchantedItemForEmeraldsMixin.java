package isensehostility.enchantment_enhancements.mixin;

import isensehostility.enchantment_enhancements.handler.EnchantingTableHandler;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.trading.MerchantOffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// The enchanted tools, weapons and armor villagers sell: never Dodge, Explosive Tip, Freeze or
// Paralysis. Enchanted books are another trade and still have them.
// By name: the class is only public with Fabric's access wideners, not in vanilla or on Forge.
@Mixin(targets = "net.minecraft.world.entity.npc.VillagerTrades$EnchantedItemForEmeralds")
public abstract class EnchantedItemForEmeraldsMixin {
    @Inject(method = "getOffer", at = @At("HEAD"))
    private void enchantmentEnhancements$start(Entity trader, RandomSource random, CallbackInfoReturnable<MerchantOffer> cir) {
        EnchantingTableHandler.startMobOrTradedGear();
    }

    @Inject(method = "getOffer", at = @At("RETURN"))
    private void enchantmentEnhancements$end(Entity trader, RandomSource random, CallbackInfoReturnable<MerchantOffer> cir) {
        EnchantingTableHandler.endMobOrTradedGear();
    }
}
