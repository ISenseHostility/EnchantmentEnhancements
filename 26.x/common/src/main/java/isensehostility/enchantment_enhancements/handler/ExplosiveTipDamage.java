package isensehostility.enchantment_enhancements.handler;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.level.EntityBasedExplosionDamageCalculator;
import net.minecraft.world.level.Explosion;

/**
 * What an Explosive Tip explosion hurts: everything a normal explosion does, except dropped items and
 * experience. The arrow hits before it explodes, so the drops of whatever it killed are already there.
 */
final class ExplosiveTipDamage extends EntityBasedExplosionDamageCalculator {
    ExplosiveTipDamage(AbstractArrow arrow) {
        super(arrow);
    }

    private static boolean isLoot(Entity entity) {
        return entity instanceof ItemEntity || entity instanceof ExperienceOrb;
    }

    @Override
    public boolean shouldDamageEntity(Explosion explosion, Entity entity) {
        return !isLoot(entity) && super.shouldDamageEntity(explosion, entity);
    }

    /** The drops stay where they fell instead of being blown away. */
    @Override
    public float getKnockbackMultiplier(Entity entity) {
        return isLoot(entity) ? 0.0F : super.getKnockbackMultiplier(entity);
    }
}
