package isensehostility.enchantment_enhancements.handler;

import isensehostility.enchantment_enhancements.EnchantmentEnhancementsConfig;
import isensehostility.enchantment_enhancements.registry.ModEnchantments;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Curse of Butterfingers: a chance to drop the cursed item after hitting something or mining a block with it.
 */
public final class ButterfingersHandler {
    /**
     * Players who used what they hold since their last tick. The item is only dropped on their next
     * tick, once the hit or the block is dealt with and everything else that reads the item is done.
     */
    private static final Set<Player> USED_TOOL = Collections.newSetFromMap(new WeakHashMap<>());

    private ButterfingersHandler() {
    }

    /** Called when a player's melee hit lands, and when they mined a block. */
    public static void onToolUsed(Player player) {
        if (!player.getAbilities().instabuild && ModEnchantments.level(ModEnchantments.BUTTERFINGERS, player.getMainHandItem()) > 0) {
            USED_TOOL.add(player);
        }
    }

    /** Called on every tick of a living entity. One roll per tick, so a sweeping hit counts once. */
    public static void tick(LivingEntity entity) {
        if (USED_TOOL.isEmpty() || !(entity instanceof ServerPlayer player) || !USED_TOOL.remove(player)) {
            return;
        }
        if (ModEnchantments.level(ModEnchantments.BUTTERFINGERS, player.getMainHandItem()) > 0
                && player.getRandom().nextDouble() * 100.0 < EnchantmentEnhancementsConfig.get().butterfingersDropChancePercent) {
            player.drop(true);
            // Dropping marks the slot as known to the player's client, as normally that is where the drop
            // started. This one comes from the server, so the client has to hear that the item is gone.
            player.containerMenu.sendAllDataToRemote();
        }
    }
}
