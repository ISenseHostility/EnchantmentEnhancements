package isensehostility.enchantment_enhancements.handler;

import isensehostility.enchantment_enhancements.effect.EquipmentEffects;
import isensehostility.enchantment_enhancements.registry.ModEffects;
import isensehostility.enchantment_enhancements.registry.ModEnchantments;
import isensehostility.enchantment_enhancements.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Timber: chopping a log of a tree or a stem of a huge fungus fells the rest of it.
 */
final class TreeFeller {
    /** How many logs are looked at to find the top of the tree. More than Timber fells at once. */
    private static final int MAX_TREE_SIZE = 512;
    /** How many natural leaves the top of the tree has to touch. A log in a wall under a tree touches fewer. */
    private static final int MIN_LEAVES = 3;
    /** The same for the wart blocks and shroomlights around the top of a huge fungus. */
    private static final int MIN_CAP_BLOCKS = 3;
    /** How many blocks wide the thickest stem of a huge fungus is. */
    private static final int MAX_STEM_WIDTH = 3;

    private TreeFeller() {
    }

    /**
     * Fells the tree the log is part of, from the top down, so what is left when the axe breaks or the
     * tree is too big can be reached from the ground. Sneaking turns it off. Every log is broken as if
     * the player broke it, and costs the axe durability.
     */
    static void onLogBroken(ServerLevel level, ServerPlayer player, BlockPos start, BlockState log) {
        int limit = Math.round(EquipmentEffects.value(player, EquipmentSlot.MAINHAND, ModEffects.MAX_FELLED_LOGS));
        if (limit <= 1 || player.isShiftKeyDown()) {
            return;
        }
        List<BlockPos> tree = findLogs(level, start, log);
        if (!hasNaturalLeaves(level, tree) && !isHugeFungus(level, tree)) {
            return;
        }
        List<BlockPos> toFell = tree.stream().skip(1).sorted(Comparator.comparingInt(Vec3i::getY).reversed()).limit(limit - 1L).toList();
        for (BlockPos pos : toFell) {
            if (ModEnchantments.level(level, ModEnchantments.TIMBER, player.getMainHandItem()) <= 0) {
                return;
            }
            if (level.mayInteract(player, pos)) {
                player.gameMode.destroyBlock(pos);
            }
        }
    }

    /**
     * The logs of the same wood that are connected to the start, which comes first. Diagonals count,
     * as the branches of acacias and big oaks grow that way.
     */
    private static List<BlockPos> findLogs(ServerLevel level, BlockPos start, BlockState log) {
        String wood = wood(log);
        List<BlockPos> logs = new ArrayList<>(List.of(start.immutable()));
        Set<BlockPos> seen = new HashSet<>(logs);
        for (int i = 0; i < logs.size() && logs.size() < MAX_TREE_SIZE; i++) {
            BlockPos center = logs.get(i);
            for (BlockPos next : BlockPos.betweenClosed(center.offset(-1, -1, -1), center.offset(1, 1, 1))) {
                if (seen.contains(next) || !level.isLoaded(next)) {
                    continue;
                }
                BlockState state = level.getBlockState(next);
                if (state.is(BlockTags.LOGS) && wood(state).equals(wood)) {
                    BlockPos found = next.immutable();
                    seen.add(found);
                    logs.add(found);
                }
            }
        }
        return logs;
    }

    /**
     * What a log is made of: its ID without the "log" or "wood" at the end, as some trees of other mods
     * are built from both. A stripped log counts as another wood, as trees don't grow those.
     */
    private static String wood(BlockState state) {
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return id.toString().replaceFirst("_(log|wood)$", "");
    }

    /**
     * Whether leaves that grew there surround the top of the tree. Leaves that a player placed never
     * decay, which tells them apart, so buildings and planted decoration are safe.
     */
    private static boolean hasNaturalLeaves(ServerLevel level, List<BlockPos> tree) {
        int top = tree.stream().mapToInt(Vec3i::getY).max().orElseThrow();
        for (BlockPos log : tree) {
            if (log.getY() != top) {
                continue;
            }
            int leaves = 0;
            for (BlockPos next : BlockPos.betweenClosed(log.offset(-1, -1, -1), log.offset(1, 1, 1))) {
                BlockState state = level.getBlockState(next);
                if (state.is(BlockTags.LEAVES) && state.hasProperty(LeavesBlock.PERSISTENT) && !state.getValue(LeavesBlock.PERSISTENT)
                        && ++leaves >= MIN_LEAVES) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Whether the logs are the stem of a huge crimson or warped fungus. Its cap looks the same whether it
     * grew or a player built it, so the stem has to look grown as well: one upright trunk that stands on
     * nylium, or on the netherrack that nylium turns into under a stem. Walls, beams and rows of pillars
     * don't, so buildings are safe.
     */
    private static boolean isHugeFungus(ServerLevel level, List<BlockPos> stem) {
        BlockPos first = stem.get(0);
        int minX = first.getX(), maxX = minX, minY = first.getY(), maxY = minY, minZ = first.getZ(), maxZ = minZ;
        for (BlockPos pos : stem) {
            BlockState state = level.getBlockState(pos);
            if (!state.hasProperty(RotatedPillarBlock.AXIS) || state.getValue(RotatedPillarBlock.AXIS) != Direction.Axis.Y) {
                return false;
            }
            minX = Math.min(minX, pos.getX());
            maxX = Math.max(maxX, pos.getX());
            minY = Math.min(minY, pos.getY());
            maxY = Math.max(maxY, pos.getY());
            minZ = Math.min(minZ, pos.getZ());
            maxZ = Math.max(maxZ, pos.getZ());
        }
        if (maxX - minX >= MAX_STEM_WIDTH || maxZ - minZ >= MAX_STEM_WIDTH) {
            return false;
        }
        boolean onFungusSoil = false;
        boolean hasCap = false;
        for (BlockPos pos : stem) {
            onFungusSoil |= pos.getY() == minY && isFungusSoil(level.getBlockState(pos.below()));
            hasCap |= pos.getY() == maxY && touchesCap(level, pos);
        }
        return onFungusSoil && hasCap;
    }

    private static boolean isFungusSoil(BlockState state) {
        return state.is(BlockTags.NYLIUM) || state.is(Blocks.NETHERRACK);
    }

    private static boolean touchesCap(ServerLevel level, BlockPos log) {
        int blocks = 0;
        for (BlockPos next : BlockPos.betweenClosed(log.offset(-1, -1, -1), log.offset(1, 1, 1))) {
            if (level.getBlockState(next).is(ModTags.FUNGUS_CAPS) && ++blocks >= MIN_CAP_BLOCKS) {
                return true;
            }
        }
        return false;
    }
}
