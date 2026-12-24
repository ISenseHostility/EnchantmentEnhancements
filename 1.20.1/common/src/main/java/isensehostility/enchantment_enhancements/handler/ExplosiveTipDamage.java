package isensehostility.enchantment_enhancements.handler;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.EntityBasedExplosionDamageCalculator;

/**
 * What an Explosive Tip explosion hurts: everything a normal explosion does, except dropped items and
 * experience. The arrow hits before it explodes, so the drops of whatever it killed are already there.
 * <p>
 * 1.20.1 damage calculators can't skip entities, so {@code ExplosionMixin} does it for this one.
 */
public final class ExplosiveTipDamage extends EntityBasedExplosionDamageCalculator {
    ExplosiveTipDamage(AbstractArrow arrow) {
        super(arrow);
    }

    public static boolean isLoot(Entity entity) {
        return entity instanceof ItemEntity || entity instanceof ExperienceOrb;
    }
}
