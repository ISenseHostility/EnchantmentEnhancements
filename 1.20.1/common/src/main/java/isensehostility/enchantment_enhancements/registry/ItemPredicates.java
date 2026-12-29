package isensehostility.enchantment_enhancements.registry;

import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TridentItem;

/**
 * Which items each enchantment can be applied to: the vanilla item classes, plus the items in the
 * matching {@code #enchantment_enhancements:enchantable/...} tag, so modded weapons and tools that
 * don't extend the vanilla classes can be added with a tag.
 */
public final class ItemPredicates {
    private ItemPredicates() {
    }

    public static boolean isMeleeWeapon(ItemStack stack) {
        Item item = stack.getItem();
        return item instanceof SwordItem || item instanceof AxeItem || item instanceof TridentItem || stack.is(ModTags.MELEE_WEAPON);
    }

    public static boolean isSwordOrTrident(ItemStack stack) {
        Item item = stack.getItem();
        return item instanceof SwordItem || item instanceof TridentItem || stack.is(ModTags.SWORD_OR_TRIDENT);
    }

    public static boolean isToolOrMeleeWeapon(ItemStack stack) {
        Item item = stack.getItem();
        return item instanceof DiggerItem || item instanceof SwordItem || item instanceof TridentItem || stack.is(ModTags.TOOL_OR_MELEE);
    }

    public static boolean isRangedWeapon(ItemStack stack) {
        Item item = stack.getItem();
        return item instanceof BowItem || item instanceof CrossbowItem || stack.is(ModTags.RANGED_WEAPON);
    }

    /** Everything with durability, such as elytra and shields, and whatever the tags add to it. */
    public static boolean isGear(ItemStack stack) {
        return stack.getItem().canBeDepleted() || isToolOrMeleeWeapon(stack) || isRangedWeapon(stack)
                || stack.getItem() instanceof ArmorItem || stack.is(ModTags.GEAR);
    }

    public static boolean isPickaxe(ItemStack stack) {
        return stack.getItem() instanceof PickaxeItem || stack.is(ModTags.PICKAXE);
    }

    public static boolean isPickaxeOrShovel(ItemStack stack) {
        return isPickaxe(stack) || stack.getItem() instanceof ShovelItem || stack.is(ModTags.PICKAXE_OR_SHOVEL);
    }

    public static boolean isAxe(ItemStack stack) {
        return stack.getItem() instanceof AxeItem || stack.is(ModTags.AXE);
    }

    public static boolean isShield(ItemStack stack) {
        return stack.getItem() instanceof ShieldItem || stack.is(ModTags.SHIELD);
    }

    public static boolean isHoe(ItemStack stack) {
        return stack.getItem() instanceof HoeItem || stack.is(ModTags.HOE);
    }
}
