package isensehostility.enchantment_enhancements.handler;

import isensehostility.enchantment_enhancements.effect.EquipmentEffects;
import isensehostility.enchantment_enhancements.registry.ModEffects;
import isensehostility.enchantment_enhancements.registry.ModEnchantments;
import isensehostility.enchantment_enhancements.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * What the enchanted tool does to the blocks a player breaks: Sickle, Smelting and Curse of Midas,
 * and the start of Timber (see {@link TreeFeller}).
 */
public final class ToolHandler {
    /** The widest area Sickle harvests, whatever the level or a datapack says: 17x17. */
    private static final int MAX_HARVEST_RADIUS = 8;
    /** Set while Sickle or Timber breaks more blocks, whose own break events must not start it again. */
    private static boolean breakingMore;
    /** Finds the smelting recipe for a drop. Remembers the last recipe, as most drops are the same item. */
    private static final RecipeManager.CachedCheck<SingleRecipeInput, SmeltingRecipe> SMELTING_RECIPES = RecipeManager.createCheck(RecipeType.SMELTING);
    /** Crops a player is breaking with a Sickle hoe, to replant once they are broken. */
    private static final Map<BlockPos, Replant> PENDING_REPLANTS = new HashMap<>();

    /** A crop to replant: the block it was, how it is planted, and the seed for it once one is taken from the loot. */
    private static final class Replant {
        private final Block crop;
        private final BlockState young;
        private final Item seed;
        private boolean seedTaken;

        private Replant(Block crop, BlockState young, Item seed) {
            this.crop = crop;
            this.young = young;
            this.seed = seed;
        }
    }

    private ToolHandler() {
    }

    /**
     * Called when a player breaks a block: Sickle and Timber break more blocks along with it. Each of
     * them is broken as if the player broke it, so land-claim and protection mods see (and can
     * cancel) every block, and the usual statistics and tool rules apply.
     */
    public static void onBlockBroken(ServerLevel level, Player player, BlockPos pos, BlockState brokenState) {
        if (breakingMore || !(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        breakingMore = true;
        try {
            if (isCrop(brokenState)) {
                harvestAround(level, serverPlayer, pos);
            } else if (brokenState.is(BlockTags.LOGS)) {
                TreeFeller.onLogBroken(level, serverPlayer, pos, brokenState);
            }
        } finally {
            breakingMore = false;
        }
    }

    /**
     * Curse of Butterfingers: called when a player has mined a block. The blocks that Sickle and Timber
     * break along with it don't count, so a big tree is no more likely to make the player drop the axe.
     */
    public static void onBlockMined(ServerPlayer player) {
        if (!breakingMore) {
            ButterfingersHandler.onToolUsed(player);
        }
    }

    /**
     * Sickle: breaking a crop with a Sickle hoe also harvests the fully grown crops around it, 3x3,
     * 5x5 or 7x7 blocks depending on the level. Unripe crops are left alone. Fortune on the hoe
     * applies to every crop, and the ripe crops are replanted (see {@link #beforePlayerBreaksBlock}).
     */
    private static void harvestAround(ServerLevel level, ServerPlayer player, BlockPos center) {
        if (ModEnchantments.level(level, ModEnchantments.SICKLE, player.getMainHandItem()) <= 0) {
            return;
        }
        // At least 1, for a datapack's sickle.json from before 1.12.0, which has no radius.
        int radius = Math.clamp(Math.round(EquipmentEffects.value(player, EquipmentSlot.MAINHAND, ModEffects.CROP_HARVEST_RADIUS)), 1, MAX_HARVEST_RADIUS);
        for (BlockPos mutablePos : BlockPos.betweenClosed(center.offset(-radius, 0, -radius), center.offset(radius, 0, radius))) {
            if (mutablePos.equals(center)) {
                continue;
            }
            // Cocoa costs durability, so the hoe can break before all of it is harvested.
            if (ModEnchantments.level(level, ModEnchantments.SICKLE, player.getMainHandItem()) <= 0) {
                return;
            }
            BlockPos pos = mutablePos.immutable();
            BlockState state = level.getBlockState(pos);
            if (isCrop(state) && isRipe(state) && level.mayInteract(player, pos)) {
                player.gameMode.destroyBlock(pos);
            }
        }
    }

    /**
     * Sickle replanting, step 1: called when a player starts breaking a block. A ripe crop broken
     * with a Sickle hoe is remembered, to be replanted once it is broken.
     */
    public static void beforePlayerBreaksBlock(ServerLevel level, ServerPlayer player, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        Replant replant = null;
        if (isCrop(state) && isRipe(state) && ModEnchantments.level(level, ModEnchantments.SICKLE, player.getMainHandItem()) > 0) {
            Item seed = state.getBlock().asItem();
            BlockState young = youngState(state);
            if (seed != Items.AIR && young != null) {
                replant = new Replant(state.getBlock(), young, seed);
            }
        }
        if (replant != null) {
            PENDING_REPLANTS.put(pos.immutable(), replant);
        } else {
            PENDING_REPLANTS.remove(pos);
        }
    }

    /**
     * Sickle replanting, step 2: a loot modifier, called while the broken crop's loot is rolled. One
     * seed is taken out of the loot to plant. Taking it here, before the drops exist, works with mods
     * that put the drops straight into an inventory. No seed in the loot (creative mode), no replanting.
     */
    public static void takeReplantSeed(LootContext context, List<ItemStack> loot) {
        if (PENDING_REPLANTS.isEmpty()) {
            return;
        }
        Vec3 origin = optional(context, LootContextParams.ORIGIN);
        BlockState state = optional(context, LootContextParams.BLOCK_STATE);
        if (origin == null || state == null) {
            return;
        }
        Replant replant = PENDING_REPLANTS.get(BlockPos.containing(origin));
        if (replant == null || replant.seedTaken || !state.is(replant.crop)) {
            return;
        }
        for (ItemStack stack : loot) {
            if (stack.is(replant.seed)) {
                stack.shrink(1);
                replant.seedTaken = true;
                break;
            }
        }
        loot.removeIf(ItemStack::isEmpty);
    }

    /**
     * Sickle replanting, step 3: called when the player is done breaking the block. If the crop is
     * gone, the seed taken from its loot is planted where it grew; if it can't be planted there any
     * more, the seed drops instead, so it is never lost.
     */
    public static void afterPlayerBreaksBlock(ServerLevel level, BlockPos pos) {
        Replant replant = PENDING_REPLANTS.remove(pos);
        if (replant == null || !replant.seedTaken) {
            return;
        }
        if (level.getBlockState(pos).isAir() && replant.young.canSurvive(level, pos)) {
            level.setBlockAndUpdate(pos, replant.young);
        } else {
            Block.popResource(level, pos, new ItemStack(replant.seed));
        }
    }

    /** The crop as freshly planted: age 0, keeping its other properties (such as cocoa's facing). */
    private static @Nullable BlockState youngState(BlockState state) {
        if (state.getBlock() instanceof CropBlock crop) {
            return crop.getStateForAge(0);
        }
        IntegerProperty age = ageProperty(state);
        return age == null ? null : state.setValue(age, Collections.min(age.getPossibleValues()));
    }

    private static @Nullable IntegerProperty ageProperty(BlockState state) {
        for (Property<?> property : state.getProperties()) {
            if (property instanceof IntegerProperty age && property.getName().equals("age")) {
                return age;
            }
        }
        return null;
    }

    /**
     * Every {@code CropBlock}, plus the blocks in {@code #enchantment_enhancements:sickle_crops}, minus
     * those in {@code #enchantment_enhancements:sickle_ignores}.
     */
    private static boolean isCrop(BlockState state) {
        return (state.getBlock() instanceof CropBlock || state.is(ModTags.SICKLE_CROPS)) && !state.is(ModTags.SICKLE_IGNORES);
    }

    /**
     * A crop is ripe at its maximum age. Blocks from the tag that are not a {@code CropBlock} use their
     * {@code age} property; a block without one is always ripe.
     */
    private static boolean isRipe(BlockState state) {
        if (state.getBlock() instanceof CropBlock crop) {
            return crop.isMaxAge(state);
        }
        IntegerProperty age = ageProperty(state);
        return age == null || state.getValue(age) >= Collections.max(age.getPossibleValues());
    }

    /**
     * Smelting: a loot modifier that smelts what a block drops with the game's own smelting recipes,
     * so the ores of other mods work too. It runs after the loot is rolled, so Fortune still counts.
     * Only for blocks the tool is made for, so a Smelting pickaxe doesn't bake potatoes. Drops without
     * a recipe, or that carry data of their own (see {@link #carriesData}), stay as they are.
     */
    public static void smeltDrops(LootContext context, List<ItemStack> drops) {
        BlockState state = optional(context, LootContextParams.BLOCK_STATE);
        if (drops.isEmpty() || state == null || !(optional(context, LootContextParams.TOOL) instanceof ItemStack tool) || !tool.isCorrectToolForDrops(state)
                || ModEnchantments.level(context.getLevel(), ModEnchantments.SMELTING, tool) <= 0) {
            return;
        }
        List<ItemStack> smelted = new ArrayList<>();
        for (ItemStack drop : drops) {
            ItemStack result = carriesData(drop) ? ItemStack.EMPTY : smelt(context.getLevel(), drop);
            if (result.isEmpty()) {
                smelted.add(drop);
                continue;
            }
            for (int left = result.getCount() * drop.getCount(); left > 0; left -= result.getMaxStackSize()) {
                smelted.add(result.copyWithCount(Math.min(left, result.getMaxStackSize())));
            }
        }
        drops.clear();
        drops.addAll(smelted);
    }

    /** What a furnace makes of one of the item, empty if it can't smelt it. */
    private static ItemStack smelt(ServerLevel level, ItemStack stack) {
        SingleRecipeInput input = new SingleRecipeInput(stack);
        return SMELTING_RECIPES.getRecipeFor(input, level)
                .map(recipe -> recipe.value().assemble(input))
                .orElse(ItemStack.EMPTY);
    }

    /**
     * Curse of Midas: whatever a cursed pickaxe mines drops a single gold nugget instead.
     * Blocks that would drop nothing still drop nothing. Blocks in
     * {@code #enchantment_enhancements:midas_immune} (shulker boxes) are left alone, and so is every
     * block whose drop carries data of its own (see {@link #carriesData}), so nothing is lost with it.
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
        if (drops.stream().anyMatch(ToolHandler::carriesData)) {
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

    /**
     * A drop that remembers something: the items inside (a filled shulker box, a bundle, a chest that
     * still has its loot table), a name, banner patterns, the bees in a nest, or a modded backpack
     * that keeps its contents elsewhere under an ID. Plain drops, such as cobblestone or raw iron,
     * carry nothing.
     */
    private static boolean carriesData(ItemStack stack) {
        return !stack.getComponentsPatch().isEmpty();
    }
}
