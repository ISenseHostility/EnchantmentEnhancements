package isensehostility.enchantment_enhancements.handler;

import isensehostility.enchantment_enhancements.EnchantmentEnhancements;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentInstance;

import java.util.List;

/**
 * Books never receive this mod's curses from the enchanting table, which keeps books a safe way
 * to collect the enchantments. Which items each enchantment rolls on is set by its
 * {@code primary_items} in data.
 */
public final class EnchantingTableHandler {
    private EnchantingTableHandler() {
    }

    public static void filterTableResults(ItemStack stack, List<EnchantmentInstance> results) {
        if (!stack.is(Items.BOOK)) {
            return;
        }
        results.removeIf(instance -> instance.enchantment().is(EnchantmentTags.CURSE)
                && instance.enchantment().unwrapKey().map(key -> key.identifier().getNamespace().equals(EnchantmentEnhancements.MOD_ID)).orElse(false));
    }
}
