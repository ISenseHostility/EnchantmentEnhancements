package isensehostility.enchantment_enhancements.handler;

import isensehostility.enchantment_enhancements.EnchantmentEnhancementsConfig;
import isensehostility.enchantment_enhancements.registry.ModEnchantments;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;

import java.util.UUID;

/**
 * Curses that act every tick while equipped: Rusting and Weighing.
 */
public final class EquipmentHandler {
    private static final UUID WEIGHING_MODIFIER_ID = UUID.fromString("7c1a3f52-9e6d-4b8a-a1f4-2d5e8b9c0a17");

    private EquipmentHandler() {
    }

    /** Called every tick for players and mobs. */
    public static void tick(LivingEntity wearer) {
        if (wearer.level().isClientSide) {
            return;
        }
        tickWeighing(wearer);
        if (wearer.tickCount % rustingInterval() == 0) {
            tickRusting(wearer);
        }
    }

    /** Curse of Weighing: a movement speed penalty while the cursed boots are worn. */
    private static void tickWeighing(LivingEntity wearer) {
        AttributeInstance speed = wearer.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) {
            return;
        }
        boolean cursed = ModEnchantments.level(ModEnchantments.WEIGHING, wearer, EquipmentSlot.FEET) > 0;
        AttributeModifier applied = speed.getModifier(WEIGHING_MODIFIER_ID);
        double penalty = -Math.max(0, Math.min(100, EnchantmentEnhancementsConfig.get().weighingSlowdownPercent)) / 100.0;
        if (cursed && (applied == null || applied.getAmount() != penalty)) {
            // Also when the option changed while the boots are worn.
            if (applied != null) {
                speed.removeModifier(WEIGHING_MODIFIER_ID);
            }
            speed.addTransientModifier(new AttributeModifier(WEIGHING_MODIFIER_ID, "Curse of Weighing", penalty, AttributeModifier.Operation.MULTIPLY_TOTAL));
        } else if (!cursed && applied != null) {
            speed.removeModifier(WEIGHING_MODIFIER_ID);
        }
    }

    /** How often Curse of Rusting wears down cursed items, in ticks: at least every tick. */
    public static int rustingInterval() {
        return Math.max(1, EnchantmentEnhancementsConfig.get().rustingIntervalTicks);
    }

    /** Curse of Rusting: every 10 seconds (by default), each equipped cursed item loses durability. */
    private static void tickRusting(LivingEntity wearer) {
        int damage = EnchantmentEnhancementsConfig.get().rustingDamage;
        if (damage <= 0) {
            return;
        }
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = wearer.getItemBySlot(slot);
            if (ModEnchantments.level(ModEnchantments.RUSTING, stack) > 0) {
                stack.hurtAndBreak(damage, wearer, entity -> entity.broadcastBreakEvent(slot));
            }
        }
    }
}
