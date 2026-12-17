package isensehostility.enchantment_enhancements.registry;

import isensehostility.enchantment_enhancements.EnchantmentEnhancements;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

/**
 * Tags read by the Java code. The data-driven enchantments use more tags in their JSON files.
 */
public final class ModTags {
    /** Blocks whose drops Curse of Midas leaves alone. Contains {@code #minecraft:shulker_boxes}. */
    public static final TagKey<Block> MIDAS_IMMUNE = block("midas_immune");
    /** Crops Sickle harvests on top of every {@code CropBlock}. Contains nether wart and cocoa. */
    public static final TagKey<Block> SICKLE_CROPS = block("sickle_crops");

    private ModTags() {
    }

    private static TagKey<Block> block(String name) {
        return TagKey.create(Registries.BLOCK, EnchantmentEnhancements.id(name));
    }
}
