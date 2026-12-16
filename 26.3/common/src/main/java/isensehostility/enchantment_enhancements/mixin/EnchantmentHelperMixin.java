package isensehostility.enchantment_enhancements.mixin;

import isensehostility.enchantment_enhancements.handler.EnchantingTableHandler;
import net.minecraft.core.Holder;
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
}
