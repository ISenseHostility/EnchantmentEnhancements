package isensehostility.enchantment_enhancements.handler;

import isensehostility.enchantment_enhancements.registry.ModEnchantments;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.level.Level;

/**
 * Explosive Tip. Freeze is data driven (see {@code freeze.json}).
 */
public final class ProjectileHandler {
    public static final float EXPLOSIVE_TIP_POWER = 2.0F;

    private ProjectileHandler() {
    }

    /**
     * Explosive Tip, arrow hits an entity: called after the normal hit, so the arrow's damage and
     * the bow's other enchantments (Power, Punch, Flame, Freeze) apply before it explodes.
     */
    public static void afterArrowHitEntity(AbstractArrow arrow) {
        if (hasExplosiveTip(arrow)) {
            explode(arrow);
        }
    }

    /**
     * Explosive Tip, arrow hits a block: explodes instead of sticking in the block.
     *
     * @return {@code true} if the arrow exploded and the rest of the hit should be skipped.
     */
    public static boolean onArrowHitBlock(AbstractArrow arrow) {
        if (arrow.isRemoved() || !hasExplosiveTip(arrow)) {
            return false;
        }
        explode(arrow);
        return true;
    }

    /** The arrow remembers the bow or crossbow that fired it, so the enchantment is read from that weapon. */
    private static boolean hasExplosiveTip(AbstractArrow arrow) {
        Level level = arrow.level();
        return !level.isClientSide() && ModEnchantments.level(level, ModEnchantments.EXPLOSIVE_TIP, arrow.getWeaponItem()) > 0;
    }

    private static void explode(AbstractArrow arrow) {
        // Only players break blocks; mobs that spawn with the enchantment respect mobGriefing.
        Entity owner = arrow.getOwner();
        Level.ExplosionInteraction interaction = owner instanceof Player ? Level.ExplosionInteraction.TNT : Level.ExplosionInteraction.MOB;
        arrow.level().explode(arrow, arrow.getX(), arrow.getY(), arrow.getZ(), EXPLOSIVE_TIP_POWER, interaction);
        arrow.discard();
    }
}
