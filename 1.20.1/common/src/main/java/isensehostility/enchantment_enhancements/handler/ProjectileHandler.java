package isensehostility.enchantment_enhancements.handler;

import isensehostility.enchantment_enhancements.EnchantmentEnhancements;
import isensehostility.enchantment_enhancements.registry.ModEnchantments;
import net.blay09.mods.balm.api.Balm;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.level.Level;

/**
 * Freeze and Explosive Tip. Arrows remember which enchantments the weapon that fired them had,
 * because by the time an arrow lands the shooter may be holding something else.
 */
public final class ProjectileHandler {
    public static final float EXPLOSIVE_TIP_POWER = 2.0F;

    private static final String FREEZE_KEY = EnchantmentEnhancements.MOD_ID + ":freeze";
    private static final String EXPLOSIVE_TIP_KEY = EnchantmentEnhancements.MOD_ID + ":explosive_tip";

    private ProjectileHandler() {
    }

    /** Called at the end of the {@code AbstractArrow(EntityType, LivingEntity shooter, Level)} constructor. */
    public static void onArrowCreated(AbstractArrow arrow, LivingEntity shooter) {
        if (shooter == null || arrow instanceof ThrownTrident || shooter.level().isClientSide) {
            return;
        }
        ItemStack weapon = findFiringWeapon(shooter);
        if (weapon.isEmpty()) {
            return;
        }
        CompoundTag data = Balm.getHooks().getPersistentData(arrow);
        if (ModEnchantments.level(ModEnchantments.FREEZE, weapon) > 0) {
            data.putBoolean(FREEZE_KEY, true);
        }
        if (ModEnchantments.level(ModEnchantments.EXPLOSIVE_TIP, weapon) > 0) {
            data.putBoolean(EXPLOSIVE_TIP_KEY, true);
        }
    }

    /**
     * Explosive Tip: called when an arrow hits a block or an entity.
     *
     * @return {@code true} if the arrow exploded and the rest of the hit should be skipped.
     */
    public static boolean onArrowImpact(AbstractArrow arrow) {
        Level level = arrow.level();
        if (level.isClientSide || arrow.isRemoved() || !Balm.getHooks().getPersistentData(arrow).getBoolean(EXPLOSIVE_TIP_KEY)) {
            return false;
        }
        // Only players break blocks; mobs that spawn with the enchantment respect mobGriefing.
        Entity owner = arrow.getOwner();
        Level.ExplosionInteraction interaction = owner instanceof Player ? Level.ExplosionInteraction.TNT : Level.ExplosionInteraction.MOB;
        level.explode(arrow, arrow.getX(), arrow.getY(), arrow.getZ(), EXPLOSIVE_TIP_POWER, interaction);
        arrow.discard();
        return true;
    }

    public static boolean isFreezeArrow(AbstractArrow arrow) {
        return Balm.getHooks().getPersistentData(arrow).getBoolean(FREEZE_KEY);
    }

    /** The bow or crossbow that is firing right now: the one being drawn, else the one in hand. */
    private static ItemStack findFiringWeapon(LivingEntity shooter) {
        if (shooter.isUsingItem() && shooter.getUseItem().getItem() instanceof ProjectileWeaponItem) {
            return shooter.getUseItem();
        }
        if (shooter.getMainHandItem().getItem() instanceof ProjectileWeaponItem) {
            return shooter.getMainHandItem();
        }
        if (shooter.getOffhandItem().getItem() instanceof ProjectileWeaponItem) {
            return shooter.getOffhandItem();
        }
        return ItemStack.EMPTY;
    }
}
