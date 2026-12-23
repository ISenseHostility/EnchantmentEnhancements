package isensehostility.enchantment_enhancements.handler;

import isensehostility.enchantment_enhancements.enchantment.ModEnchantment;
import isensehostility.enchantment_enhancements.registry.ModTags;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;

import java.util.List;

/**
 * Keeps the enchanting table consistent with what an anvil allows.
 * <p>
 * Vanilla only checks the broad enchantment category at the table, so without this a Sickle could
 * roll on a pickaxe or Midas on a shovel. Books never receive this mod's curses from the table,
 * which keeps books a safe way to collect the enchantments.
 * <p>
 * The other way round, modded weapons and tools that a tag makes eligible (see
 * {@code ItemPredicates}) don't extend the vanilla item classes, so they are outside the vanilla
 * category and the table skipped them; they are added back here.
 */
public final class EnchantingTableHandler {
    private EnchantingTableHandler() {
    }

    /**
     * How deep the current thread is in enchanting the gear a mob spawns with or a villager sells.
     * Per thread, as mobs in structures spawn on the world generation threads.
     */
    private static final ThreadLocal<int[]> ENCHANTING_MOB_OR_TRADED_GEAR = ThreadLocal.withInitial(() -> new int[1]);

    /** Called when the game starts enchanting gear for a mob or a villager's trade. */
    public static void startMobOrTradedGear() {
        ENCHANTING_MOB_OR_TRADED_GEAR.get()[0]++;
    }

    /** Called when that is done. */
    public static void endMobOrTradedGear() {
        int[] depth = ENCHANTING_MOB_OR_TRADED_GEAR.get();
        depth[0] = Math.max(0, depth[0] - 1);
    }

    public static void adjustTableResults(int power, ItemStack stack, boolean allowTreasure, List<EnchantmentInstance> results) {
        boolean book = stack.is(Items.BOOK);
        results.removeIf(instance -> instance.enchantment instanceof ModEnchantment enchantment
                && (book ? enchantment.isCurse() : !enchantment.canEnchant(stack)));
        if (!book) {
            addModEnchantments(power, stack, allowTreasure, results);
        }
        // Mob and traded gear: without #enchantment_enhancements:not_on_mob_or_traded_gear, as
        // 1.21 does with #minecraft:on_mob_spawn_equipment and #minecraft:on_traded_equipment.
        if (ENCHANTING_MOB_OR_TRADED_GEAR.get()[0] > 0) {
            results.removeIf(instance -> BuiltInRegistries.ENCHANTMENT.wrapAsHolder(instance.enchantment).is(ModTags.NOT_ON_MOB_OR_TRADED_GEAR));
        }
    }

    /** The mod's enchantments for items their vanilla category misses (Sickle on hoes, modded weapons). */
    private static void addModEnchantments(int power, ItemStack stack, boolean allowTreasure, List<EnchantmentInstance> results) {
        for (Enchantment enchantment : BuiltInRegistries.ENCHANTMENT) {
            if (!(enchantment instanceof ModEnchantment mod) || enchantment.category.canEnchant(stack.getItem())
                    || !mod.canEnchant(stack) || !mod.isDiscoverable() || (mod.isTreasureOnly() && !allowTreasure)
                    || results.stream().anyMatch(instance -> instance.enchantment == enchantment)) {
                continue;
            }
            // The same level choice as vanilla: the highest level whose cost range holds the power.
            for (int level = mod.getMaxLevel(); level >= mod.getMinLevel(); level--) {
                if (power >= mod.getMinCost(level) && power <= mod.getMaxCost(level)) {
                    results.add(new EnchantmentInstance(mod, level));
                    break;
                }
            }
        }
    }
}
