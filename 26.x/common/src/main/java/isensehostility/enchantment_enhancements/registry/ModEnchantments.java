package isensehostility.enchantment_enhancements.registry;

import isensehostility.enchantment_enhancements.EnchantmentEnhancements;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;

import org.jspecify.annotations.Nullable;

import java.util.Optional;

/**
 * Keys of the data-driven enchantments in {@code data/enchantment_enhancements/enchantment}, plus
 * level lookups for the effects implemented in code.
 */
public final class ModEnchantments {
    // Enchantments
    public static final ResourceKey<Enchantment> BEHEADING = key("beheading");
    public static final ResourceKey<Enchantment> BERSERKER = key("berserker");
    public static final ResourceKey<Enchantment> DEFLECTION = key("deflection");
    public static final ResourceKey<Enchantment> DODGE = key("dodge");
    public static final ResourceKey<Enchantment> DROPPER = key("dropper");
    public static final ResourceKey<Enchantment> ENDURING = key("enduring");
    public static final ResourceKey<Enchantment> EXPLOSIVE_TIP = key("explosive_tip");
    public static final ResourceKey<Enchantment> FREEZE = key("freeze");
    public static final ResourceKey<Enchantment> MAGIC_PROTECTION = key("magic_protection");
    public static final ResourceKey<Enchantment> PARALYSIS = key("paralysis");
    public static final ResourceKey<Enchantment> REFLECTION = key("reflection");
    public static final ResourceKey<Enchantment> SCARED = key("scared");
    public static final ResourceKey<Enchantment> SENSE = key("sense");
    public static final ResourceKey<Enchantment> SICKLE = key("sickle");
    public static final ResourceKey<Enchantment> SMELTING = key("smelting");
    public static final ResourceKey<Enchantment> SUREFOOTED = key("surefooted");
    public static final ResourceKey<Enchantment> TIMBER = key("timber");

    // Curses
    public static final ResourceKey<Enchantment> BUTTERFINGERS = key("butterfingers");
    public static final ResourceKey<Enchantment> DETONATION = key("detonation");
    public static final ResourceKey<Enchantment> FADING = key("fading");
    public static final ResourceKey<Enchantment> IGNITION = key("ignition");
    public static final ResourceKey<Enchantment> MIDAS = key("midas");
    public static final ResourceKey<Enchantment> NOTORIETY = key("notoriety");
    public static final ResourceKey<Enchantment> RUSTING = key("rusting");
    public static final ResourceKey<Enchantment> WEIGHING = key("weighing");

    private ModEnchantments() {
    }

    private static ResourceKey<Enchantment> key(String name) {
        return ResourceKey.create(Registries.ENCHANTMENT, EnchantmentEnhancements.id(name));
    }

    /** The enchantment's holder, empty if a datapack removed it. */
    public static Optional<Holder.Reference<Enchantment>> holder(Level level, ResourceKey<Enchantment> enchantment) {
        return level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(enchantment);
    }

    /** Level of the enchantment on a single item, 0 if absent. */
    public static int level(Level level, ResourceKey<Enchantment> enchantment, @Nullable ItemInstance stack) {
        if (stack == null || stack.count() <= 0) {
            return 0;
        }
        return holder(level, enchantment).map(holder -> EnchantmentHelper.getItemEnchantmentLevel(holder, stack)).orElse(0);
    }

    /** Level of the enchantment on the item in the given slot of an entity. */
    public static int level(ResourceKey<Enchantment> enchantment, LivingEntity entity, EquipmentSlot slot) {
        return level(entity.level(), enchantment, entity.getItemBySlot(slot));
    }

    /** Highest level of the enchantment across the slots it is active in (like vanilla Frost Walker). */
    public static int highestLevel(ResourceKey<Enchantment> enchantment, LivingEntity entity) {
        return holder(entity.level(), enchantment).map(holder -> EnchantmentHelper.getEnchantmentLevel(holder, entity)).orElse(0);
    }
}
