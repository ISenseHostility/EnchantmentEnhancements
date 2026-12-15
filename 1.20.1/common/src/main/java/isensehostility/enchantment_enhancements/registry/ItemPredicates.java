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
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TridentItem;

/** Which items each enchantment can be applied to. */
public final class ItemPredicates {
    private ItemPredicates() {
    }

    public static boolean isMeleeWeapon(ItemStack stack) {
        Item item = stack.getItem();
        return item instanceof SwordItem || item instanceof AxeItem || item instanceof TridentItem;
    }

    public static boolean isSwordOrTrident(ItemStack stack) {
        Item item = stack.getItem();
        return item instanceof SwordItem || item instanceof TridentItem;
    }

    public static boolean isToolOrMeleeWeapon(ItemStack stack) {
        Item item = stack.getItem();
        return item instanceof DiggerItem || item instanceof SwordItem || item instanceof TridentItem;
    }

    public static boolean isRangedWeapon(ItemStack stack) {
        Item item = stack.getItem();
        return item instanceof BowItem || item instanceof CrossbowItem;
    }

    public static boolean isGear(ItemStack stack) {
        Item item = stack.getItem();
        return isToolOrMeleeWeapon(stack) || isRangedWeapon(stack) || item instanceof ArmorItem;
    }

    public static boolean isPickaxe(ItemStack stack) {
        return stack.getItem() instanceof PickaxeItem;
    }

    public static boolean isHoe(ItemStack stack) {
        return stack.getItem() instanceof HoeItem;
    }
}
