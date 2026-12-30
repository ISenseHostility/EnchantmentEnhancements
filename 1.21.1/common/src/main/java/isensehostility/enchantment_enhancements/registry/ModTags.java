package isensehostility.enchantment_enhancements.registry;

import isensehostility.enchantment_enhancements.EnchantmentEnhancements;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;

/**
 * Tags read by the Java code. The data-driven enchantments use more tags in their JSON files.
 */
public final class ModTags {
    /** Blocks whose drops Curse of Midas leaves alone. Contains {@code #minecraft:shulker_boxes}. */
    public static final TagKey<Block> MIDAS_IMMUNE = block("midas_immune");
    /** Crops Sickle harvests on top of every {@code CropBlock}. Contains nether wart, cocoa and sweet berry bushes. */
    public static final TagKey<Block> SICKLE_CROPS = block("sickle_crops");
    /**
     * Crops Sickle never harvests or replants, though they are crops: Farmer's Delight tomato vines,
     * which are picked by hand and would be destroyed.
     */
    public static final TagKey<Block> SICKLE_IGNORES = block("sickle_ignores");
    /** What the cap of a huge fungus is made of, by which Timber recognises one. Contains the wart blocks and shroomlight. */
    public static final TagKey<Block> FUNGUS_CAPS = block("fungus_caps");

    /** Entities Paralysis and Freeze never root. Contains the Ender Dragon, the Wither and {@code #c:bosses}. */
    public static final TagKey<EntityType<?>> IMMUNE_TO_ROOTING = TagKey.create(Registries.ENTITY_TYPE, EnchantmentEnhancements.id("immune_to_rooting"));

    private ModTags() {
    }

    private static TagKey<Block> block(String name) {
        return TagKey.create(Registries.BLOCK, EnchantmentEnhancements.id(name));
    }
}
