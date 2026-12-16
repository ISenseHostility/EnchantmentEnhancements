package isensehostility.enchantment_enhancements.handler;

import isensehostility.enchantment_enhancements.registry.ModEnchantments;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

import java.util.List;

/**
 * Sickle and Curse of Midas.
 */
public final class ToolHandler {
    private ToolHandler() {
    }

    /**
     * Sickle: breaking a crop with a Sickle hoe also harvests the fully grown crops in the 3x3
     * area around it. Unripe crops are left alone. Fortune on the hoe applies to every crop.
     */
    public static void onBlockBroken(ServerLevel level, Player player, BlockPos center, BlockState brokenState) {
        if (!(brokenState.getBlock() instanceof CropBlock)) {
            return;
        }
        ItemStack tool = player.getMainHandItem();
        if (ModEnchantments.level(level, ModEnchantments.SICKLE, tool) <= 0) {
            return;
        }
        for (BlockPos mutablePos : BlockPos.betweenClosed(center.offset(-1, 0, -1), center.offset(1, 0, 1))) {
            if (mutablePos.equals(center)) {
                continue;
            }
            BlockPos pos = mutablePos.immutable();
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof CropBlock crop && crop.isMaxAge(state) && level.mayInteract(player, pos)) {
                Block.dropResources(state, level, pos, null, player, tool);
                level.destroyBlock(pos, false, player);
            }
        }
    }

    /**
     * Curse of Midas: whatever a cursed pickaxe mines drops a single gold nugget instead.
     * Blocks that would drop nothing still drop nothing.
     */
    public static void applyMidas(LootContext context, List<ItemStack> drops) {
        if (drops.isEmpty() || !context.hasParameter(LootContextParams.BLOCK_STATE)) {
            return;
        }
        ItemInstance tool = context.getOptionalParameter(LootContextParams.TOOL);
        if (ModEnchantments.level(context.getLevel(), ModEnchantments.MIDAS, tool) <= 0) {
            return;
        }
        drops.clear();
        drops.add(new ItemStack(Items.GOLD_NUGGET));
    }
}
