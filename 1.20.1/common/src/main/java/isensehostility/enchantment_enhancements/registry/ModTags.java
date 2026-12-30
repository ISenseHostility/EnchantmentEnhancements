package isensehostility.enchantment_enhancements.registry;

import isensehostility.enchantment_enhancements.EnchantmentEnhancements;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.Block;

/**
 * Tags read by the code. Data packs and other mods can add to all of them.
 */
public final class ModTags {
    /** Damage types reduced by Magic Protection. */
    public static final TagKey<DamageType> IS_MAGIC = create(Registries.DAMAGE_TYPE, "is_magic");
    /** Damage types Magic Protection never reduces, even when a loader's magic tag lists them (thorns, wither). */
    public static final TagKey<DamageType> BYPASSES_MAGIC_PROTECTION = create(Registries.DAMAGE_TYPE, "bypasses_magic_protection");

    /** Mobs that Freeze and Paralysis cannot root: the vanilla bosses plus {@code #c:bosses} and {@code #forge:bosses}. */
    public static final TagKey<EntityType<?>> IMMUNE_TO_ROOTING = create(Registries.ENTITY_TYPE, "immune_to_rooting");

    /** Blocks whose drops Curse of Midas leaves alone. Contains {@code #minecraft:shulker_boxes}. */
    public static final TagKey<Block> MIDAS_IMMUNE = create(Registries.BLOCK, "midas_immune");
    /** Crops Sickle harvests on top of every {@code CropBlock}. Contains nether wart, cocoa and sweet berry bushes. */
    public static final TagKey<Block> SICKLE_CROPS = create(Registries.BLOCK, "sickle_crops");
    /**
     * Crops Sickle never harvests or replants, though they are crops: Farmer's Delight tomato vines,
     * which are picked by hand and would be destroyed.
     */
    public static final TagKey<Block> SICKLE_IGNORES = create(Registries.BLOCK, "sickle_ignores");
    /** What the cap of a huge fungus is made of, by which Timber recognises one. Contains the wart blocks and shroomlight. */
    public static final TagKey<Block> FUNGUS_CAPS = create(Registries.BLOCK, "fungus_caps");

    /**
     * Enchantments mobs never spawn with and villagers never put on the gear they sell: Dodge,
     * Explosive Tip, Freeze and Paralysis. The enchanting table, loot and enchanted books still have them.
     */
    public static final TagKey<Enchantment> NOT_ON_MOB_OR_TRADED_GEAR = create(Registries.ENCHANTMENT, "not_on_mob_or_traded_gear");

    // Items that accept the enchantments on top of the vanilla item classes, for modded weapons and
    // tools that don't extend them. They include the loaders' common tool tags.
    public static final TagKey<Item> MELEE_WEAPON = create(Registries.ITEM, "enchantable/melee_weapon");
    public static final TagKey<Item> SWORD_OR_TRIDENT = create(Registries.ITEM, "enchantable/sword_or_trident");
    public static final TagKey<Item> TOOL_OR_MELEE = create(Registries.ITEM, "enchantable/tool_or_melee");
    public static final TagKey<Item> RANGED_WEAPON = create(Registries.ITEM, "enchantable/ranged_weapon");
    public static final TagKey<Item> GEAR = create(Registries.ITEM, "enchantable/gear");
    public static final TagKey<Item> PICKAXE = create(Registries.ITEM, "enchantable/pickaxe");
    public static final TagKey<Item> PICKAXE_OR_SHOVEL = create(Registries.ITEM, "enchantable/pickaxe_or_shovel");
    public static final TagKey<Item> AXE = create(Registries.ITEM, "enchantable/axe");
    public static final TagKey<Item> HOE = create(Registries.ITEM, "enchantable/hoe");
    public static final TagKey<Item> SHIELD = create(Registries.ITEM, "enchantable/shield");

    private ModTags() {
    }

    private static <T> TagKey<T> create(ResourceKey<? extends Registry<T>> registry, String name) {
        return TagKey.create(registry, EnchantmentEnhancements.id(name));
    }
}
