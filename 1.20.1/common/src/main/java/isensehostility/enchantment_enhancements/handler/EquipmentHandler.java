package isensehostility.enchantment_enhancements.handler;

import isensehostility.enchantment_enhancements.registry.ModEnchantments;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;

import java.util.UUID;

/**
 * Curses that act every tick while equipped: Rusting and Weighing.
 */
public final class EquipmentHandler {
    public static final int RUSTING_INTERVAL_TICKS = 200;
    public static final int RUSTING_DAMAGE = 1;
    /** Same strength as Slowness I. */
    public static final double WEIGHING_SPEED_PENALTY = -0.15;

    private static final UUID WEIGHING_MODIFIER_ID = UUID.fromString("7c1a3f52-9e6d-4b8a-a1f4-2d5e8b9c0a17");

    private EquipmentHandler() {
    }

    public static void onPlayerTick(ServerPlayer player) {
        tickWeighing(player);
        if (player.tickCount % RUSTING_INTERVAL_TICKS == 0) {
            tickRusting(player);
        }
    }

    /** Curse of Weighing: a movement speed penalty while the cursed boots are worn. */
    private static void tickWeighing(ServerPlayer player) {
        AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) {
            return;
        }
        boolean cursed = ModEnchantments.level(ModEnchantments.WEIGHING, player, EquipmentSlot.FEET) > 0;
        boolean applied = speed.getModifier(WEIGHING_MODIFIER_ID) != null;
        if (cursed && !applied) {
            speed.addTransientModifier(new AttributeModifier(WEIGHING_MODIFIER_ID, "Curse of Weighing", WEIGHING_SPEED_PENALTY, AttributeModifier.Operation.MULTIPLY_TOTAL));
        } else if (!cursed && applied) {
            speed.removeModifier(WEIGHING_MODIFIER_ID);
        }
    }

    /** Curse of Rusting: every 10 seconds, each equipped cursed item loses durability. */
    private static void tickRusting(ServerPlayer player) {
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = player.getItemBySlot(slot);
            if (ModEnchantments.level(ModEnchantments.RUSTING, stack) > 0) {
                stack.hurtAndBreak(RUSTING_DAMAGE, player, p -> p.broadcastBreakEvent(slot));
            }
        }
    }
}
