package isensehostility.enchantment_enhancements.handler;

import isensehostility.enchantment_enhancements.EnchantmentEnhancements;
import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.platform.event.callback.BlockCallback;
import net.minecraft.server.level.ServerLevel;

/**
 * Hooks that go through Balm's cross-loader events. Damage, projectile and item entity hooks need
 * precise injection points and live in the mixins instead.
 */
public final class ModEventHandlers {
    private ModEventHandlers() {
    }

    public static void initialize() {
        BlockCallback.Break.Before.EVENT.register((level, pos, state, blockEntity, player) -> {
            if (level instanceof ServerLevel serverLevel && player != null) {
                ToolHandler.onBlockBroken(serverLevel, player, pos, state);
            }
            return true;
        });

        Balm.lootModifiers().registerLootModifier(EnchantmentEnhancements.id("midas"),
                (context, loot, lootTableId) -> ToolHandler.applyMidas(context, loot));
    }
}
