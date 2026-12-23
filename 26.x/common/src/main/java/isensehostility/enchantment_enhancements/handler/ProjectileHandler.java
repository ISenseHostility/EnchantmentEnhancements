package isensehostility.enchantment_enhancements.handler;

import com.mojang.datafixers.util.Pair;
import isensehostility.enchantment_enhancements.EnchantmentEnhancementsConfig;
import isensehostility.enchantment_enhancements.effect.ExplosionEffect;
import isensehostility.enchantment_enhancements.registry.ModEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;

/**
 * Explosive Tip. Freeze is data driven (see {@code freeze.json}).
 */
public final class ProjectileHandler {
    private ProjectileHandler() {
    }

    /**
     * Explosive Tip, arrow hits an entity: called after the normal hit, so the arrow's damage and
     * the bow's other enchantments (Power, Punch, Flame, Freeze) apply before it explodes.
     */
    public static void afterArrowHitEntity(AbstractArrow arrow) {
        float power = explosionPower(arrow);
        if (power > 0) {
            explode(arrow, power);
        }
    }

    /**
     * Explosive Tip, arrow hits a block: explodes instead of sticking in the block.
     *
     * @return {@code true} if the arrow exploded and the rest of the hit should be skipped.
     */
    public static boolean onArrowHitBlock(AbstractArrow arrow) {
        if (arrow.isRemoved()) {
            return false;
        }
        float power = explosionPower(arrow);
        if (power <= 0) {
            return false;
        }
        explode(arrow, power);
        return true;
    }

    /**
     * The power of the {@code projectile_explosion} effect on the bow or crossbow that fired the arrow
     * (the arrow remembers it), 0 if there is none.
     */
    private static float explosionPower(AbstractArrow arrow) {
        ItemStack weapon = arrow.getWeaponItem();
        if (arrow.level().isClientSide() || weapon == null || weapon.isEmpty()) {
            return 0;
        }
        Pair<ExplosionEffect, Integer> explosion = EnchantmentHelper.getHighestLevel(weapon, ModEffects.PROJECTILE_EXPLOSION);
        return explosion == null ? 0 : explosion.getFirst().power().calculate(explosion.getSecond());
    }

    private static void explode(AbstractArrow arrow, float power) {
        // Only players break blocks; mobs that spawn with the enchantment respect mobGriefing.
        Entity owner = arrow.getOwner();
        Level.ExplosionInteraction interaction;
        if (!EnchantmentEnhancementsConfig.explosiveTipBreaksBlocks()) {
            interaction = Level.ExplosionInteraction.NONE;
        } else {
            interaction = owner instanceof Player ? Level.ExplosionInteraction.TNT : Level.ExplosionInteraction.MOB;
        }
        arrow.level().explode(arrow, arrow.getX(), arrow.getY(), arrow.getZ(), power, interaction);
        arrow.discard();
    }
}
