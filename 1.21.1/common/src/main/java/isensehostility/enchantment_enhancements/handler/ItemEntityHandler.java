package isensehostility.enchantment_enhancements.handler;

import isensehostility.enchantment_enhancements.registry.ModEnchantments;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Enduring and Curse of Detonation, both of which act on dropped items.
 */
public final class ItemEntityHandler {
    public static final int DETONATION_BASE_POWER = 1;
    public static final int DETONATION_POWER_PER_LEVEL = 1;

    private ItemEntityHandler() {
    }

    /** Enduring: called whenever an item entity's stack is set (spawn and load from disk). */
    public static void onItemSet(ItemEntity itemEntity, ItemStack stack) {
        if (ModEnchantments.level(itemEntity.level(), ModEnchantments.ENDURING, stack) > 0) {
            itemEntity.setUnlimitedLifetime();
        }
    }

    /** Curse of Detonation: called right before a dropped item despawns. */
    public static void beforeDespawn(ItemEntity itemEntity) {
        Level level = itemEntity.level();
        ItemStack stack = itemEntity.getItem();
        if (level.isClientSide || stack.isEmpty()) {
            return;
        }
        int detonation = ModEnchantments.level(level, ModEnchantments.DETONATION, stack);
        if (detonation > 0) {
            float power = DETONATION_BASE_POWER + DETONATION_POWER_PER_LEVEL * detonation;
            level.explode(itemEntity, itemEntity.getX(), itemEntity.getY(), itemEntity.getZ(), power, Level.ExplosionInteraction.TNT);
        }
    }
}
