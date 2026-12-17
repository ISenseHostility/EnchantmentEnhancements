package isensehostility.enchantment_enhancements.handler;

import isensehostility.enchantment_enhancements.registry.ModEnchantments;
import isensehostility.enchantment_enhancements.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.jspecify.annotations.Nullable;

import java.util.Collections;
import java.util.List;

/**
 * Sickle and Curse of Midas.
 */
public final class ToolHandler {
    /** Set while Sickle breaks the neighbouring crops, whose break events must not start another sweep. */
    private static boolean harvesting;

    private ToolHandler() {
    }

    /**
     * Sickle: breaking a crop with a Sickle hoe also harvests the fully grown crops in the 3x3
     * area around it. Unripe crops are left alone. Fortune on the hoe applies to every crop.
     * <p>
     * Each crop is broken as if the player broke it, so land-claim and protection mods see (and
     * can cancel) every block, and the usual statistics and tool rules apply.
     */
    public static void onBlockBroken(ServerLevel level, Player player, BlockPos center, BlockState brokenState) {
        if (harvesting || !(player instanceof ServerPlayer serverPlayer) || !isCrop(brokenState)) {
            return;
        }
        if (ModEnchantments.level(level, ModEnchantments.SICKLE, player.getMainHandItem()) <= 0) {
            return;
        }
        harvesting = true;
        try {
            for (BlockPos mutablePos : BlockPos.betweenClosed(center.offset(-1, 0, -1), center.offset(1, 0, 1))) {
                if (mutablePos.equals(center)) {
                    continue;
                }
                BlockPos pos = mutablePos.immutable();
                BlockState state = level.getBlockState(pos);
                if (isCrop(state) && isRipe(state) && level.mayInteract(player, pos)) {
                    serverPlayer.gameMode.destroyBlock(pos);
                }
            }
        } finally {
            harvesting = false;
        }
    }

    /** Every {@code CropBlock}, plus the blocks in {@code #enchantment_enhancements:sickle_crops}. */
    private static boolean isCrop(BlockState state) {
        return state.getBlock() instanceof CropBlock || state.is(ModTags.SICKLE_CROPS);
    }

    /**
     * A crop is ripe at its maximum age. Blocks from the tag that are not a {@code CropBlock} use their
     * {@code age} property; a block without one is always ripe.
     */
    private static boolean isRipe(BlockState state) {
        if (state.getBlock() instanceof CropBlock crop) {
            return crop.isMaxAge(state);
        }
        for (Property<?> property : state.getProperties()) {
            if (property instanceof IntegerProperty age && property.getName().equals("age")) {
                return state.getValue(age) >= Collections.max(age.getPossibleValues());
            }
        }
        return true;
    }

    /**
     * Curse of Midas: whatever a cursed pickaxe mines drops a single gold nugget instead.
     * Blocks that would drop nothing still drop nothing. Blocks in
     * {@code #enchantment_enhancements:midas_immune} (shulker boxes) and drops that hold other items,
     * such as a filled shulker box or a modded backpack, are left alone so their contents survive.
     */
    public static void applyMidas(LootContext context, List<ItemStack> drops) {
        BlockState state = optional(context, LootContextParams.BLOCK_STATE);
        if (drops.isEmpty() || state == null || state.is(ModTags.MIDAS_IMMUNE)) {
            return;
        }
        ItemInstance tool = optional(context, LootContextParams.TOOL);
        if (ModEnchantments.level(context.getLevel(), ModEnchantments.MIDAS, tool) <= 0) {
            return;
        }
        if (drops.stream().anyMatch(ToolHandler::holdsContents)) {
            return;
        }
        drops.clear();
        drops.add(new ItemStack(Items.GOLD_NUGGET));
    }

    private static <T> @Nullable T optional(LootContext context, ContextKey<T> key) {
        //? if >=26.4 {
        return context.getOptional(key);
        //?} else {
        /*return context.getOptionalParameter(key);
        *///?}
    }

    private static boolean holdsContents(ItemStack stack) {
        ItemContainerContents container = stack.get(DataComponents.CONTAINER);
        if (container != null && container.nonEmptyItems().iterator().hasNext()) {
            return true;
        }
        BundleContents bundle = stack.get(DataComponents.BUNDLE_CONTENTS);
        if (bundle != null && !bundle.isEmpty()) {
            return true;
        }
        return stack.has(DataComponents.CONTAINER_LOOT) || stack.has(DataComponents.BLOCK_ENTITY_DATA);
    }
}
