package isensehostility.enchantment_enhancements.handler;

import isensehostility.enchantment_enhancements.enchantment.ModEnchantment;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentInstance;

import java.util.List;

/**
 * Keeps the enchanting table consistent with what an anvil allows.
 * <p>
 * Vanilla only checks the broad enchantment category at the table, so without this a Sickle could
 * roll on a pickaxe or Midas on a shovel. Books never receive this mod's curses from the table,
 * which keeps books a safe way to collect the enchantments.
 */
public final class EnchantingTableHandler {
    private EnchantingTableHandler() {
    }

    public static void filterTableResults(ItemStack stack, List<EnchantmentInstance> results) {
        boolean book = stack.is(Items.BOOK);
        results.removeIf(instance -> instance.enchantment instanceof ModEnchantment enchantment
                && (book ? enchantment.isCurse() : !enchantment.canEnchant(stack)));
    }
}
