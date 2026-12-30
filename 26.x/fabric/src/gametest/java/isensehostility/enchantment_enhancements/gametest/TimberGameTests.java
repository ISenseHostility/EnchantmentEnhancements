//~ game_test_names
package isensehostility.enchantment_enhancements.gametest;

import com.mojang.authlib.GameProfile;
import isensehostility.enchantment_enhancements.registry.ModEnchantments;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
//? if >=26.4 {
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
//?} else {
/*import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
*///?}
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * Timber, on every tree and huge fungus the game grows and on things that only look like trees.
 */
public class TimberGameTests {
    /** How many trees of each kind are felled, as no two are the same. */
    private static final int TREES_PER_KIND = 4;
    /** More of these, as only one in 17 wild fungi has the thick stem. */
    private static final int FUNGI_PER_KIND = 30;
    private static final int LIMIT = 128;

    private static FakePlayer lumberjack(GameTestHelper helper, String name, int damage) {
        FakePlayer player = FakePlayer.get(helper.getLevel(), new GameProfile(UUID.nameUUIDFromBytes(name.getBytes()), name));
        ItemStack axe = new ItemStack(Items.NETHERITE_AXE);
        axe.enchant(helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(ModEnchantments.TIMBER), 1);
        axe.setDamageValue(damage);
        player.setItemInHand(InteractionHand.MAIN_HAND, axe);
        player.setShiftKeyDown(false);
        return player;
    }

    private static List<BlockPos> logs(ServerLevel level, AABB area) {
        List<BlockPos> logs = new ArrayList<>();
        BlockPos.betweenClosedStream(area).forEach(pos -> {
            if (level.getBlockState(pos).is(BlockTags.LOGS)) {
                logs.add(pos.immutable());
            }
        });
        return logs;
    }

    @GameTest(maxTicks = 400)
    public void timberFellsEveryKindOfTree(GameTestHelper helper) {
        fellEveryKind(helper, "ee-timber", false);
    }

    @GameTest(maxTicks = 400)
    public void timberFellsHugeFungi(GameTestHelper helper) {
        fellEveryKind(helper, "ee-timber-fungi", true);
    }

    /** Grows a few of every kind of tree, or of every kind of huge fungus, and fells them. */
    private static void fellEveryKind(GameTestHelper helper, String name, boolean fungi) {
        ServerLevel level = helper.getLevel();
        // High above the other tests, with room for the biggest trees.
        BlockPos ground = helper.absolutePos(new BlockPos(3, 0, 3)).above(80);
        AABB area = AABB.encapsulatingFullBlocks(ground.offset(-14, 0, -14), ground.offset(14, 47, 14));
        //? if >=26.4 {
        List<Holder.Reference<Feature>> kinds = level.registryAccess().lookupOrThrow(Registries.FEATURE).listElements()
                .filter(kind -> fungi ? isHugeFungus(kind.key()) : kind.value() instanceof TreeFeature).toList();
        //?} else {
        /*List<Holder.Reference<ConfiguredFeature<?, ?>>> kinds = level.registryAccess().lookupOrThrow(Registries.CONFIGURED_FEATURE).listElements()
                .filter(kind -> fungi ? isHugeFungus(kind.key()) : kind.value().feature() == Feature.TREE).toList();
        *///?}
        helper.assertTrue(fungi ? kinds.size() == 4 : kinds.size() > 25, "Expected all vanilla trees or fungi, found " + kinds.size());
        int rounds = fungi ? FUNGI_PER_KIND : TREES_PER_KIND;

        FakePlayer player = lumberjack(helper, name, 0);
        List<String> problems = new ArrayList<>();
        for (var kind : kinds) {
            BlockState soil = !fungi ? Blocks.GRASS_BLOCK.defaultBlockState()
                    : (kind.key().identifier().getPath().startsWith("crimson") ? Blocks.CRIMSON_NYLIUM : Blocks.WARPED_NYLIUM).defaultBlockState();
            for (int i = 0; i < rounds; i++) {
                clear(level, area);
                BlockPos.betweenClosed(ground.offset(-4, 0, -4), ground.offset(4, 0, 4)).forEach(pos -> level.setBlock(pos, soil, Block.UPDATE_CLIENTS));
                boolean grown = false;
                for (int attempt = 0; attempt < 20 && !grown; attempt++) {
                    grown = kind.value().place(level, level.getChunkSource().getGenerator(), level.getRandom(), ground.above());
                }
                List<BlockPos> logs = logs(level, area);
                if (!grown || logs.isEmpty()) {
                    problems.add(kind.key().identifier() + " did not grow");
                    break;
                }
                // Under a stem, nylium turns into netherrack after a while.
                if (fungi && i % 2 == 0) {
                    BlockPos.betweenClosed(ground.offset(-4, 0, -4), ground.offset(4, 0, 4)).forEach(pos -> level.setBlock(pos, Blocks.NETHERRACK.defaultBlockState(), Block.UPDATE_CLIENTS));
                }
                // Chop the trunk one block up, as a player would, so the stump has to go too.
                BlockPos bottom = logs.stream().min(Comparator.comparingInt(BlockPos::getY)).orElseThrow();
                BlockPos chopped = level.getBlockState(bottom.above()).is(BlockTags.LOGS) ? bottom.above() : bottom;
                player.getMainHandItem().setDamageValue(0);
                player.gameMode.destroyBlock(chopped);
                int left = logs(level, area).size();
                int expected = Math.max(0, logs.size() - LIMIT);
                if (left != expected) {
                    problems.add(kind.key().identifier() + " kept " + left + " of " + logs.size() + " logs, expected " + expected);
                }
                if (player.getMainHandItem().getDamageValue() != logs.size() - left) {
                    problems.add(kind.key().identifier() + " cost " + player.getMainHandItem().getDamageValue() + " durability for " + (logs.size() - left) + " logs");
                }
            }
        }
        clear(level, area);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        helper.assertTrue(problems.isEmpty(), String.join("; ", problems));
        helper.succeed();
    }

    private static boolean isHugeFungus(ResourceKey<?> feature) {
        return feature.identifier().getPath().matches("(crimson|warped)_fungus(_planted)?");
    }

    private static void clear(ServerLevel level, AABB area) {
        BlockPos.betweenClosedStream(area.inflate(2)).forEach(pos -> {
            if (!level.getBlockState(pos).isAir()) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
            }
        });
        level.getEntitiesOfClass(ItemEntity.class, area.inflate(20)).forEach(ItemEntity::discard);
    }

    /** A trunk of oak logs with leaves around its top, like a small oak. */
    private static void tree(GameTestHelper helper, int x, int z, int height, boolean natural) {
        for (int y = 1; y <= height; y++) {
            helper.setBlock(x, y, z, Blocks.OAK_LOG);
        }
        BlockState leaves = Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, !natural).setValue(LeavesBlock.DISTANCE, 1);
        for (BlockPos side : List.of(new BlockPos(x - 1, height, z), new BlockPos(x + 1, height, z), new BlockPos(x, height, z - 1),
                new BlockPos(x, height, z + 1), new BlockPos(x, height + 1, z))) {
            helper.setBlock(side, leaves);
        }
    }

    @GameTest
    public void timberLeavesBuildingsAlone(GameTestHelper helper) {
        FakePlayer player = lumberjack(helper, "ee-timber-buildings", 0);

        // A natural tree with a wall of planks, another wood and stripped logs against it.
        tree(helper, 3, 3, 5, true);
        helper.setBlock(2, 1, 3, Blocks.SPRUCE_LOG);
        helper.setBlock(4, 1, 3, Blocks.STRIPPED_OAK_LOG);
        helper.setBlock(3, 1, 4, Blocks.OAK_WOOD);
        player.gameMode.destroyBlock(helper.absolutePos(new BlockPos(3, 2, 3)));
        for (int y = 1; y <= 5; y++) {
            helper.assertBlockPresent(Blocks.AIR, new BlockPos(3, y, 3));
        }
        helper.assertBlockPresent(Blocks.SPRUCE_LOG, new BlockPos(2, 1, 3));
        helper.assertBlockPresent(Blocks.STRIPPED_OAK_LOG, new BlockPos(4, 1, 3));
        helper.assertBlockNotPresent(Blocks.OAK_WOOD, new BlockPos(3, 1, 4));

        // Leaves that a player placed, or no leaves at all: only the chopped log breaks.
        tree(helper, 6, 6, 5, false);
        player.gameMode.destroyBlock(helper.absolutePos(new BlockPos(6, 2, 6)));
        helper.assertBlockPresent(Blocks.AIR, new BlockPos(6, 2, 6));
        helper.assertBlockPresent(Blocks.OAK_LOG, new BlockPos(6, 3, 6));
        helper.assertBlockPresent(Blocks.OAK_LOG, new BlockPos(6, 1, 6));
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        helper.succeed();
    }

    /** An upright stem on the given ground, with a cap of wart blocks around and on its top. */
    private static void fungus(GameTestHelper helper, int x, int z, Block ground) {
        helper.setBlock(x, 1, z, ground);
        for (int y = 2; y <= 5; y++) {
            helper.setBlock(x, y, z, Blocks.CRIMSON_STEM);
        }
        for (BlockPos side : List.of(new BlockPos(x - 1, 5, z), new BlockPos(x + 1, 5, z), new BlockPos(x, 5, z - 1), new BlockPos(x, 5, z + 1), new BlockPos(x, 6, z))) {
            helper.setBlock(side, Blocks.NETHER_WART_BLOCK);
        }
    }

    @GameTest
    public void timberLeavesNetherBuildingsAlone(GameTestHelper helper) {
        FakePlayer player = lumberjack(helper, "ee-timber-nether-buildings", 0);
        BlockPos chopped = new BlockPos(3, 3, 3);
        BlockPos above = new BlockPos(3, 4, 3);

        // One that could have grown: the stem falls, the cap stays.
        fungus(helper, 3, 3, Blocks.CRIMSON_NYLIUM);
        player.gameMode.destroyBlock(helper.absolutePos(chopped));
        for (int y = 2; y <= 5; y++) {
            helper.assertBlockPresent(Blocks.AIR, new BlockPos(3, y, 3));
        }
        helper.assertBlockPresent(Blocks.NETHER_WART_BLOCK, new BlockPos(3, 6, 3));

        // A pillar on a floor.
        fungus(helper, 3, 3, Blocks.CRIMSON_PLANKS);
        player.gameMode.destroyBlock(helper.absolutePos(chopped));
        helper.assertBlockPresent(Blocks.AIR, chopped);
        helper.assertBlockPresent(Blocks.CRIMSON_STEM, above);

        // A pillar that holds up a beam.
        fungus(helper, 3, 3, Blocks.CRIMSON_NYLIUM);
        helper.setBlock(new BlockPos(4, 4, 3), Blocks.CRIMSON_STEM.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X));
        player.gameMode.destroyBlock(helper.absolutePos(chopped));
        helper.assertBlockPresent(Blocks.CRIMSON_STEM, above);
        helper.setBlock(new BlockPos(4, 4, 3), Blocks.AIR);

        // A wall, wider than any stem.
        fungus(helper, 3, 3, Blocks.CRIMSON_NYLIUM);
        for (int x = 4; x <= 6; x++) {
            helper.setBlock(x, 2, 3, Blocks.CRIMSON_STEM);
        }
        player.gameMode.destroyBlock(helper.absolutePos(chopped));
        helper.assertBlockPresent(Blocks.CRIMSON_STEM, above);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        helper.succeed();
    }

    @GameTest
    public void timberIsOffWhileSneaking(GameTestHelper helper) {
        FakePlayer player = lumberjack(helper, "ee-timber-sneak", 0);
        tree(helper, 3, 3, 5, true);
        player.setShiftKeyDown(true);
        player.gameMode.destroyBlock(helper.absolutePos(new BlockPos(3, 2, 3)));
        helper.assertBlockPresent(Blocks.OAK_LOG, new BlockPos(3, 1, 3));
        helper.assertBlockPresent(Blocks.OAK_LOG, new BlockPos(3, 3, 3));
        player.setShiftKeyDown(false);

        // Without the enchantment nothing else breaks either.
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.NETHERITE_AXE));
        player.gameMode.destroyBlock(helper.absolutePos(new BlockPos(3, 3, 3)));
        helper.assertBlockPresent(Blocks.OAK_LOG, new BlockPos(3, 4, 3));
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        helper.succeed();
    }

    @GameTest
    public void timberStopsWhenTheAxeBreaks(GameTestHelper helper) {
        // Two more uses: the top two logs go, then the axe is gone.
        FakePlayer player = lumberjack(helper, "ee-timber-broken", new ItemStack(Items.NETHERITE_AXE).getMaxDamage() - 2);
        tree(helper, 3, 3, 6, true);
        player.gameMode.destroyBlock(helper.absolutePos(new BlockPos(3, 1, 3)));
        helper.assertTrue(player.getMainHandItem().isEmpty(), "The axe should break, has " + player.getMainHandItem());
        for (int y : new int[]{1, 5, 6}) {
            helper.assertBlockPresent(Blocks.AIR, new BlockPos(3, y, 3));
        }
        for (int y : new int[]{2, 3, 4}) {
            helper.assertBlockPresent(Blocks.OAK_LOG, new BlockPos(3, y, 3));
        }
        helper.succeed();
    }

    @GameTest
    public void timberFellsAtMost128Logs(GameTestHelper helper) {
        // 6x6x4 = 144 logs with leaves on top.
        for (BlockPos pos : BlockPos.betweenClosed(1, 1, 1, 6, 4, 6)) {
            helper.setBlock(pos, Blocks.OAK_LOG);
        }
        for (BlockPos pos : BlockPos.betweenClosed(1, 5, 1, 6, 5, 6)) {
            helper.setBlock(pos, Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, false).setValue(LeavesBlock.DISTANCE, 1));
        }
        FakePlayer player = lumberjack(helper, "ee-timber-limit", 0);
        player.gameMode.destroyBlock(helper.absolutePos(new BlockPos(1, 1, 1)));
        int left = 0;
        for (BlockPos pos : BlockPos.betweenClosed(1, 1, 1, 6, 4, 6)) {
            if (helper.getBlockState(pos).is(Blocks.OAK_LOG)) {
                left++;
                helper.assertTrue(pos.getY() == 1, "What is left should be at the bottom, found a log at " + pos.toShortString());
            }
        }
        helper.assertTrue(left == 144 - LIMIT, "Timber should fell 128 logs at once, left " + left);
        helper.assertTrue(player.getMainHandItem().getDamageValue() == LIMIT, "Each log should cost durability, axe at " + player.getMainHandItem().getDamageValue());
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        helper.getEntities(EntityTypes.ITEM).forEach(ItemEntity::discard);
        helper.succeed();
    }
}
