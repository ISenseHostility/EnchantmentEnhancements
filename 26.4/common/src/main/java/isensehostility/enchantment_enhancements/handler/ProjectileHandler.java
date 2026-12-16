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
     * Explosive Tip: called when an arrow hits a block or an entity. The arrow remembers the bow or
     * crossbow that fired it, so the enchantment is read from that weapon.
     *
     * @return {@code true} if the arrow exploded and the rest of the hit should be skipped.
     */
    public static boolean onArrowImpact(AbstractArrow arrow) {
        Level level = arrow.level();
        if (level.isClientSide() || arrow.isRemoved() || ModEnchantments.level(level, ModEnchantments.EXPLOSIVE_TIP, arrow.getWeaponItem()) <= 0) {
            return false;
        }
        // Only players break blocks; mobs that spawn with the enchantment respect mobGriefing.
        Entity owner = arrow.getOwner();
        Level.ExplosionInteraction interaction = owner instanceof Player ? Level.ExplosionInteraction.TNT : Level.ExplosionInteraction.MOB;
        level.explode(arrow, arrow.getX(), arrow.getY(), arrow.getZ(), EXPLOSIVE_TIP_POWER, interaction);
        arrow.discard();
        return true;
    }
}
