package isensehostility.enchantment_enhancements.handler;

import isensehostility.enchantment_enhancements.EnchantmentEnhancements;
import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.platform.event.callback.BlockCallback;
import net.minecraft.server.level.ServerLevel;
//? if <26.4 {
/*import net.blay09.mods.balm.world.level.storage.loot.BalmLootModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;

import java.util.List;
import java.util.function.BiConsumer;
*///?}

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

        //? if >=26.4 {
        Balm.lootModifiers().registerLootModifier(EnchantmentEnhancements.id("midas"),
                (context, loot, lootTableId) -> ToolHandler.applyMidas(context, loot));
        Balm.lootModifiers().registerLootModifier(EnchantmentEnhancements.id("sickle_replant"),
                (context, loot, lootTableId) -> ToolHandler.takeReplantSeed(context, loot));
        Balm.lootModifiers().registerLootModifier(EnchantmentEnhancements.id("smelting"),
                (context, loot, lootTableId) -> ToolHandler.smeltDrops(context, loot));
        //?} else {
        /*Balm.lootModifiers().registerLootModifier(EnchantmentEnhancements.id("midas"), new LootModifier(ToolHandler::applyMidas));
        Balm.lootModifiers().registerLootModifier(EnchantmentEnhancements.id("sickle_replant"), new LootModifier(ToolHandler::takeReplantSeed));
        Balm.lootModifiers().registerLootModifier(EnchantmentEnhancements.id("smelting"), new LootModifier(ToolHandler::smeltDrops));
        *///?}
    }

    //? if <26.4 {
    /*// A class rather than a lambda: Balm 26.1.0.x declares apply(LootContext, List) as the only
    // method, while Balm 26.1.2.x calls a new overload whose default falls back to this one.
    // Overriding it works with both.
    private record LootModifier(BiConsumer<LootContext, List<ItemStack>> action) implements BalmLootModifier {
        @Override
        public void apply(LootContext context, List<ItemStack> loot) {
            action.accept(context, loot);
        }
    }
    *///?}
}
