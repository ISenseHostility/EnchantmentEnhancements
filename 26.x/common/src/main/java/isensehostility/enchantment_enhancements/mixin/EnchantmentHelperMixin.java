package isensehostility.enchantment_enhancements.mixin;

import isensehostility.enchantment_enhancements.handler.EnchantingTableHandler;
import isensehostility.enchantment_enhancements.handler.MobLootHandler;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.stream.Stream;

@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperMixin {
    @Inject(method = "getAvailableEnchantmentResults", at = @At("RETURN"))
    private static void enchantmentEnhancements$filterTableResults(int power, ItemStack stack, Stream<Holder<Enchantment>> possible,
                                                                  CallbackInfoReturnable<List<EnchantmentInstance>> cir) {
        EnchantingTableHandler.filterTableResults(stack, cir.getReturnValue());
    }

    // Beheading with a thrown trident: the loot table reads the level from what the killer holds.
    @Inject(method = "getEnchantmentLevel(Lnet/minecraft/core/Holder;Lnet/minecraft/world/entity/LivingEntity;)I", at = @At("RETURN"), cancellable = true)
    private static void enchantmentEnhancements$thrownWeaponLevel(Holder<Enchantment> enchantment, LivingEntity entity, CallbackInfoReturnable<Integer> cir) {
        int level = cir.getReturnValueI();
        int held = MobLootHandler.heldLevel(enchantment, entity, level);
        if (held != level) {
            cir.setReturnValue(held);
        }
    }
}
