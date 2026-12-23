package isensehostility.enchantment_enhancements.handler;

import isensehostility.enchantment_enhancements.EnchantmentEnhancements;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.event.BreakBlockEvent;
import net.blay09.mods.balm.api.event.TickPhase;
import net.blay09.mods.balm.api.event.TickType;
import net.minecraft.server.level.ServerLevel;

/**
 * Hooks that go through Balm's cross-loader events. Damage, projectile and item entity hooks need
 * precise injection points and live in the mixins instead.
 */
public final class ModEventHandlers {
    private ModEventHandlers() {
    }

    public static void initialize() {
        Balm.getEvents().onEvent(BreakBlockEvent.class, event -> {
            if (event.getLevel() instanceof ServerLevel level && event.getPlayer() != null) {
                ToolHandler.onBlockBroken(level, event.getPlayer(), event.getPos(), event.getState());
            }
        });

        Balm.getEvents().onTickEvent(TickType.ServerPlayer, TickPhase.Start, EquipmentHandler::onPlayerTick);

        Balm.getLootTables().registerLootModifier(EnchantmentEnhancements.id("midas"), ToolHandler::applyMidas);
        Balm.getLootTables().registerLootModifier(EnchantmentEnhancements.id("sickle_replant"), ToolHandler::takeReplantSeed);
    }
}
