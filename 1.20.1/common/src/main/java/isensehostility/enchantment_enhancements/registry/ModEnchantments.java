package isensehostility.enchantment_enhancements.registry;

import isensehostility.enchantment_enhancements.EnchantmentEnhancements;
import isensehostility.enchantment_enhancements.enchantment.DropperEnchantment;
import isensehostility.enchantment_enhancements.enchantment.FadingEnchantment;
import isensehostility.enchantment_enhancements.enchantment.IgnitionEnchantment;
import isensehostility.enchantment_enhancements.enchantment.MagicProtectionEnchantment;
import isensehostility.enchantment_enhancements.enchantment.ModEnchantment;
import isensehostility.enchantment_enhancements.enchantment.ModEnchantment.Cost;
import isensehostility.enchantment_enhancements.enchantment.ModEnchantment.Properties;
import isensehostility.enchantment_enhancements.enchantment.ParalysisEnchantment;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.DeferredObject;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantment.Rarity;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

import java.util.function.Function;

import static net.minecraft.world.entity.EquipmentSlot.CHEST;
import static net.minecraft.world.entity.EquipmentSlot.FEET;
import static net.minecraft.world.entity.EquipmentSlot.HEAD;
import static net.minecraft.world.entity.EquipmentSlot.LEGS;
import static net.minecraft.world.entity.EquipmentSlot.MAINHAND;
import static net.minecraft.world.entity.EquipmentSlot.OFFHAND;

public final class ModEnchantments {
    private static final EquipmentSlot[] ARMOR = {HEAD, CHEST, LEGS, FEET};
    private static final EquipmentSlot[] ALL = {MAINHAND, OFFHAND, HEAD, CHEST, LEGS, FEET};

    // Enchantments
    public static DeferredObject<Enchantment> BEHEADING;
    public static DeferredObject<Enchantment> BERSERKER;
    public static DeferredObject<Enchantment> DEFLECTION;
    public static DeferredObject<Enchantment> DODGE;
    public static DeferredObject<Enchantment> DROPPER;
    public static DeferredObject<Enchantment> ENDURING;
    public static DeferredObject<Enchantment> EXPLOSIVE_TIP;
    public static DeferredObject<Enchantment> FREEZE;
    public static DeferredObject<Enchantment> MAGIC_PROTECTION;
    public static DeferredObject<Enchantment> PARALYSIS;
    public static DeferredObject<Enchantment> REFLECTION;
    public static DeferredObject<Enchantment> SCARED;
    public static DeferredObject<Enchantment> SENSE;
    public static DeferredObject<Enchantment> SICKLE;
    public static DeferredObject<Enchantment> SMELTING;
    public static DeferredObject<Enchantment> SUREFOOTED;
    public static DeferredObject<Enchantment> TIMBER;

    // Curses
    public static DeferredObject<Enchantment> BUTTERFINGERS;
    public static DeferredObject<Enchantment> DETONATION;
    public static DeferredObject<Enchantment> FADING;
    public static DeferredObject<Enchantment> IGNITION;
    public static DeferredObject<Enchantment> MIDAS;
    public static DeferredObject<Enchantment> NOTORIETY;
    public static DeferredObject<Enchantment> RUSTING;
    public static DeferredObject<Enchantment> WEIGHING;

    private ModEnchantments() {
    }

    public static void initialize() {
        BEHEADING = register("beheading", ModEnchantment::new, Properties.of(Rarity.COMMON, EnchantmentCategory.WEAPON, MAINHAND)
                .maxLevel(3).cost(Cost.STANDARD).applicableTo(ItemPredicates::isMeleeWeapon));
        BERSERKER = register("berserker", ModEnchantment::new, Properties.of(Rarity.UNCOMMON, EnchantmentCategory.WEAPON, MAINHAND)
                .maxLevel(3).cost(Cost.STANDARD).applicableTo(ItemPredicates::isMeleeWeapon));
        // Vanilla has no shield category either. No enchanting table offers anything for a shield, so this
        // comes from books.
        DEFLECTION = register("deflection", ModEnchantment::new, Properties.of(Rarity.RARE, EnchantmentCategory.BREAKABLE, MAINHAND, OFFHAND)
                .maxLevel(2).cost(Cost.STANDARD).applicableTo(ItemPredicates::isShield));
        DODGE = register("dodge", ModEnchantment::new, Properties.of(Rarity.RARE, EnchantmentCategory.ARMOR_LEGS, LEGS)
                .maxLevel(2).cost(Cost.STANDARD));
        DROPPER = register("dropper", DropperEnchantment::new, Properties.of(Rarity.VERY_RARE, EnchantmentCategory.ARMOR_CHEST, CHEST)
                .maxLevel(2).cost(Cost.SCALING).incompatibleWith(() -> Enchantments.THORNS));
        ENDURING = register("enduring", ModEnchantment::new, Properties.of(Rarity.RARE, EnchantmentCategory.BREAKABLE, ALL)
                .cost(Cost.FIXED).applicableTo(ItemPredicates::isGear).incompatibleWith(() -> DETONATION.get()));
        // Not with Infinity: one arrow that is never used up would give endless block-breaking explosions.
        EXPLOSIVE_TIP = register("explosive_tip", ModEnchantment::new, Properties.of(Rarity.RARE, EnchantmentCategory.BOW, MAINHAND)
                .cost(Cost.FIXED).applicableTo(ItemPredicates::isRangedWeapon).incompatibleWith(() -> Enchantments.INFINITY_ARROWS));
        FREEZE = register("freeze", ModEnchantment::new, Properties.of(Rarity.UNCOMMON, EnchantmentCategory.BOW, MAINHAND)
                .cost(Cost.FIXED).applicableTo(ItemPredicates::isRangedWeapon));
        MAGIC_PROTECTION = register("magic_protection", MagicProtectionEnchantment::new, Properties.of(Rarity.UNCOMMON, EnchantmentCategory.ARMOR, ARMOR)
                .maxLevel(4).cost(new Cost(level -> 1 + (level - 1) * 10, level -> 50)));
        PARALYSIS = register("paralysis", ParalysisEnchantment::new, Properties.of(Rarity.UNCOMMON, EnchantmentCategory.WEAPON, MAINHAND)
                .cost(Cost.FIXED).applicableTo(ItemPredicates::isSwordOrTrident));
        REFLECTION = register("reflection", ModEnchantment::new, Properties.of(Rarity.UNCOMMON, EnchantmentCategory.ARMOR, ARMOR)
                .maxLevel(2).cost(Cost.SCALING));
        SCARED = register("scared", ModEnchantment::new, Properties.of(Rarity.COMMON, EnchantmentCategory.ARMOR_LEGS, LEGS)
                .maxLevel(2).cost(Cost.STANDARD));
        SENSE = register("sense", ModEnchantment::new, Properties.of(Rarity.UNCOMMON, EnchantmentCategory.ARMOR_HEAD, HEAD)
                .maxLevel(2).cost(Cost.STANDARD));
        // Vanilla has no category for a single kind of tool, so the table offers these for digging tools
        // and the filter in EnchantingTableHandler narrows them down to the right ones.
        SICKLE = register("sickle", ModEnchantment::new, Properties.of(Rarity.UNCOMMON, EnchantmentCategory.DIGGER, MAINHAND)
                .maxLevel(3).cost(new Cost(level -> 15 + (level - 1) * 9, level -> 65 + (level - 1) * 9)).applicableTo(ItemPredicates::isHoe));
        SMELTING = register("smelting", ModEnchantment::new, Properties.of(Rarity.RARE, EnchantmentCategory.DIGGER, MAINHAND)
                .cost(Cost.FIXED).applicableTo(ItemPredicates::isPickaxeOrShovel).incompatibleWith(() -> Enchantments.SILK_TOUCH, () -> MIDAS.get()));
        SUREFOOTED = register("surefooted", ModEnchantment::new, Properties.of(Rarity.UNCOMMON, EnchantmentCategory.ARMOR_FEET, FEET)
                .maxLevel(2).cost(Cost.STANDARD));
        TIMBER = register("timber", ModEnchantment::new, Properties.of(Rarity.RARE, EnchantmentCategory.DIGGER, MAINHAND)
                .cost(Cost.FIXED).applicableTo(ItemPredicates::isAxe));

        BUTTERFINGERS = register("butterfingers", ModEnchantment::new, Properties.of(Rarity.VERY_RARE, EnchantmentCategory.BREAKABLE, MAINHAND)
                .cost(Cost.FIXED).curse().applicableTo(ItemPredicates::isToolOrMeleeWeapon));
        DETONATION = register("detonation", ModEnchantment::new, Properties.of(Rarity.VERY_RARE, EnchantmentCategory.BREAKABLE, MAINHAND)
                .maxLevel(3).cost(Cost.STANDARD).curse().applicableTo(ItemPredicates::isToolOrMeleeWeapon));
        FADING = register("fading", FadingEnchantment::new, Properties.of(Rarity.VERY_RARE, EnchantmentCategory.WEAPON, MAINHAND)
                .maxLevel(2).cost(Cost.SCALING).curse().applicableTo(ItemPredicates::isMeleeWeapon));
        IGNITION = register("ignition", IgnitionEnchantment::new, Properties.of(Rarity.VERY_RARE, EnchantmentCategory.ARMOR, ARMOR)
                .maxLevel(3).cost(Cost.STANDARD).curse().incompatibleWith(() -> Enchantments.FIRE_PROTECTION));
        MIDAS = register("midas", ModEnchantment::new, Properties.of(Rarity.VERY_RARE, EnchantmentCategory.DIGGER, MAINHAND)
                .cost(Cost.FIXED).curse().applicableTo(ItemPredicates::isPickaxe));
        NOTORIETY = register("notoriety", ModEnchantment::new, Properties.of(Rarity.VERY_RARE, EnchantmentCategory.ARMOR_HEAD, HEAD)
                .cost(Cost.FIXED).curse());
        RUSTING = register("rusting", ModEnchantment::new, Properties.of(Rarity.VERY_RARE, EnchantmentCategory.BREAKABLE, ALL)
                .cost(Cost.FIXED).curse());
        WEIGHING = register("weighing", ModEnchantment::new, Properties.of(Rarity.VERY_RARE, EnchantmentCategory.ARMOR_FEET, FEET)
                .cost(Cost.FIXED).curse());
    }

    private static DeferredObject<Enchantment> register(String name, Function<Properties, ? extends Enchantment> factory, Properties properties) {
        return Balm.getRegistries().register(BuiltInRegistries.ENCHANTMENT, id -> factory.apply(properties), EnchantmentEnhancements.id(name));
    }

    /** Level of the enchantment on a single item, 0 if absent. */
    public static int level(DeferredObject<Enchantment> enchantment, ItemStack stack) {
        return stack.isEmpty() ? 0 : EnchantmentHelper.getItemEnchantmentLevel(enchantment.get(), stack);
    }

    /** Level of the enchantment on the item in the given slot of an entity. */
    public static int level(DeferredObject<Enchantment> enchantment, LivingEntity entity, EquipmentSlot slot) {
        return level(enchantment, entity.getItemBySlot(slot));
    }

    /** Highest level of the enchantment across every slot it applies to (like vanilla Frost Walker). */
    public static int highestLevel(DeferredObject<Enchantment> enchantment, LivingEntity entity) {
        return EnchantmentHelper.getEnchantmentLevel(enchantment.get(), entity);
    }
}
