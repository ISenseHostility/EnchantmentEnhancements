package isensehostility.enchantment_enhancements.handler;

import com.mojang.datafixers.util.Pair;
import isensehostility.enchantment_enhancements.EnchantmentEnhancementsConfig;
import isensehostility.enchantment_enhancements.effect.ExplosionEffect;
import isensehostility.enchantment_enhancements.registry.ModEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Explosive Tip. Freeze is data driven (see {@code freeze.json}).
 */
public final class ProjectileHandler {
    /** How far in front of a block an arrow explodes. Vanilla arrows stick in blocks at the same distance. */
    private static final double DISTANCE_TO_BLOCK = 0.05;
    /** How much bigger than its bounding box an entity is for arrows, as in {@code ProjectileUtil}. */
    private static final double ENTITY_MARGIN = 0.3;

    private ProjectileHandler() {
    }

    /**
     * Explosive Tip, arrow is about to hit an entity: where it touches the entity, null if the arrow
     * won't explode. The game only moves an arrow at the end of its tick, so during the hit it is
     * still up to 3 blocks away. Asked before the hit, as that can move the entity (an enderman teleports).
     */
    public static @Nullable Vec3 impactPoint(AbstractArrow arrow, Entity target) {
        if (explosionPower(arrow) <= 0) {
            return null;
        }
        Vec3 start = arrow.position();
        return target.getBoundingBox().inflate(ENTITY_MARGIN).clip(start, start.add(arrow.getDeltaMovement())).orElse(start);
    }

    /**
     * Explosive Tip, arrow hits an entity: called after the normal hit, so the arrow's damage and
     * the bow's other enchantments (Power, Punch, Flame, Freeze) apply before it explodes.
     *
     * @param impact the {@link #impactPoint} from before the hit
     */
    public static void afterArrowHitEntity(AbstractArrow arrow, @Nullable Vec3 impact) {
        if (impact != null) {
            explode(arrow, impact, explosionPower(arrow));
        }
    }

    /**
     * Explosive Tip, arrow hits a block: explodes instead of sticking in the block. It explodes just
     * in front of the block: inside it, a hard block would swallow the explosion.
     *
     * @return {@code true} if the arrow exploded and the rest of the hit should be skipped.
     */
    public static boolean onArrowHitBlock(AbstractArrow arrow, BlockHitResult hit) {
        if (arrow.isRemoved()) {
            return false;
        }
        float power = explosionPower(arrow);
        if (power <= 0) {
            return false;
        }
        Vec3 direction = arrow.getDeltaMovement().normalize();
        explode(arrow, hit.getLocation().subtract(direction.scale(DISTANCE_TO_BLOCK)), power);
        return true;
    }

    /**
     * The power of the {@code projectile_explosion} effect on the bow or crossbow that fired the arrow
     * (the arrow remembers it), 0 if there is none.
     */
    private static float explosionPower(AbstractArrow arrow) {
        ItemStack weapon = arrow.getWeaponItem();
        if (arrow.level().isClientSide || weapon == null || weapon.isEmpty()) {
            return 0;
        }
        Pair<ExplosionEffect, Integer> explosion = EnchantmentHelper.getHighestLevel(weapon, ModEffects.PROJECTILE_EXPLOSION);
        return explosion == null ? 0 : explosion.getFirst().power().calculate(explosion.getSecond());
    }

    private static void explode(AbstractArrow arrow, Vec3 position, float power) {
        // Only players break blocks; mobs that spawn with the enchantment respect mobGriefing.
        Entity owner = arrow.getOwner();
        Level.ExplosionInteraction interaction;
        if (!EnchantmentEnhancementsConfig.explosiveTipBreaksBlocks()) {
            interaction = Level.ExplosionInteraction.NONE;
        } else {
            interaction = owner instanceof Player ? Level.ExplosionInteraction.TNT : Level.ExplosionInteraction.MOB;
        }
        // The arrow is the source of the explosion, so shields block it from where the arrow is.
        arrow.setPos(position);
        Level level = arrow.level();
        level.explode(arrow, Explosion.getDefaultDamageSource(level, arrow), new ExplosiveTipDamage(arrow),
                position.x, position.y, position.z, power, false, interaction);
        arrow.discard();
    }
}
