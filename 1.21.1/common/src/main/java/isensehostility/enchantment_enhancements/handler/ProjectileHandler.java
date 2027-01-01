package isensehostility.enchantment_enhancements.handler;

import com.mojang.datafixers.util.Pair;
import isensehostility.enchantment_enhancements.EnchantmentEnhancementsConfig;
import isensehostility.enchantment_enhancements.effect.EquipmentEffects;
import isensehostility.enchantment_enhancements.effect.ExplosionEffect;
import isensehostility.enchantment_enhancements.mixin.ProjectileAccessor;
import isensehostility.enchantment_enhancements.registry.ModEffects;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Explosive Tip and Deflection. Freeze is data driven (see {@code freeze.json}).
 */
public final class ProjectileHandler {
    /** How far in front of a block an arrow explodes. Vanilla arrows stick in blocks at the same distance. */
    private static final double DISTANCE_TO_BLOCK = 0.05;
    /** How much bigger than its bounding box an entity is for arrows, as in {@code ProjectileUtil}. */
    private static final double ENTITY_MARGIN = 0.3;
    /** How fast arrows start to fall, in blocks per tick per tick. */
    private static final double ARROW_GRAVITY = 0.05;

    /**
     * An arrow, fireball or shulker bullet that is about to hit an entity and does something special afterwards.
     *
     * @param impact     where the arrow touches the entity. The game only moves an arrow at the end of
     *                   its tick, so during the hit it is still up to 3 blocks away.
     * @param velocity   the projectile's velocity before the hit
     * @param deflection share of the speed with which the entity's shield sends it back, 0 if it doesn't
     */
    public record Hit(Entity target, Vec3 impact, Vec3 velocity, float deflection) {
    }

    private ProjectileHandler() {
    }

    /**
     * Arrow is about to hit an entity: null if it is a normal hit, without Explosive Tip or Deflection.
     * Asked before the hit, as that can move the entity (an enderman teleports), break its shield and
     * slow down the arrow.
     */
    public static @Nullable Hit beforeArrowHitEntity(AbstractArrow arrow, Entity target) {
        if (arrow.level().isClientSide) {
            return null;
        }
        float deflection = deflection(arrow, target);
        if (deflection <= 0 && explosionPower(arrow) <= 0) {
            return null;
        }
        Vec3 start = arrow.position();
        Vec3 velocity = arrow.getDeltaMovement();
        Vec3 impact = target.getBoundingBox().inflate(ENTITY_MARGIN).clip(start, start.add(velocity)).orElse(start);
        return new Hit(target, impact, velocity, deflection);
    }

    /**
     * Called after the normal hit, so the arrow's damage and the bow's other enchantments (Power,
     * Punch, Flame, Freeze) apply before an Explosive Tip arrow explodes. An arrow that a Deflection
     * shield stopped flies back instead, and can still explode or freeze whoever it hits next.
     */
    public static void afterArrowHitEntity(AbstractArrow arrow, @Nullable Hit hit) {
        if (hit == null) {
            return;
        }
        // An arrow that got past the shield after all is used up.
        if (hit.deflection() > 0 && !arrow.isRemoved()) {
            deflect(arrow, hit);
            return;
        }
        float power = explosionPower(arrow);
        if (power > 0) {
            explode(arrow, hit.impact(), power);
        }
    }

    /**
     * Fireball, wither skull or shulker bullet is about to hit something: null if no Deflection shield
     * blocks it. Asked before the hit, as that can break the shield.
     */
    public static @Nullable Hit beforeFireballHit(Projectile fireball, HitResult result) {
        if (fireball.level().isClientSide || !(result instanceof EntityHitResult hit)) {
            return null;
        }
        float deflection = deflection(fireball, hit.getEntity());
        return deflection <= 0 ? null : new Hit(hit.getEntity(), fireball.position(), fireball.getDeltaMovement(), deflection);
    }

    /**
     * Called after a fireball or wither skull has hit, but before it explodes and is gone.
     *
     * @return {@code true} if a Deflection shield blocked it, so it flies back and must not explode here.
     */
    public static boolean afterFireballHit(AbstractHurtingProjectile fireball, @Nullable Hit hit) {
        if (hit == null || fireball.isRemoved()) {
            return false;
        }
        deflect(fireball, hit);
        return true;
    }

    /**
     * Called after a shulker bullet has hit, but before it is gone. Bullets steer themselves, so there has
     * to be somebody to fly back to.
     *
     * @return the one who shot it if a Deflection shield blocked it, so it must fly back to them, or null.
     */
    public static @Nullable Entity afterBulletHit(ShulkerBullet bullet, @Nullable Hit hit) {
        return hit == null || bullet.isRemoved() ? null : shooterToHit(bullet, hit);
    }

    /** Deflection: the share of its speed a projectile keeps when the target's shield blocks it, 0 if it doesn't. */
    private static float deflection(Projectile projectile, Entity target) {
        if (!(target instanceof LivingEntity living) || !living.isBlocking()) {
            return 0;
        }
        EquipmentSlot hand = living.getUsedItemHand() == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
        float share = EquipmentEffects.value(living, hand, ModEffects.ARROW_DEFLECTION);
        if (share <= 0) {
            return 0;
        }
        Entity shooter = projectile.getOwner();
        DamageSource source = projectile instanceof AbstractArrow arrow
                ? arrow.damageSources().arrow(arrow, shooter == null ? arrow : shooter)
                : projectile.damageSources().mobProjectile(projectile, shooter instanceof LivingEntity livingShooter ? livingShooter : null);
        boolean blocked = living.isDamageSourceBlocked(source);
        // Never faster than it came, or two shields could speed an arrow up without end.
        return blocked ? Math.min(share, 1.0F) : 0;
    }

    /**
     * Deflection: sends the arrow or fireball back to whoever shot it, or where it came from if there is
     * nobody. It now belongs to the one with the shield, who gets the credit for what it hits. What an
     * arrow does (Power, Flame, Freeze, Explosive Tip) comes from the bow that shot it, and stays the same.
     */
    private static void deflect(Projectile projectile, Hit hit) {
        Entity shooter = shooterToHit(projectile, hit);
        double speed = hit.velocity().length() * hit.deflection();
        Vec3 target = shooter == null ? null : shooter.getBoundingBox().getCenter();
        if (projectile instanceof AbstractArrow arrow) {
            Vec3 start = hit.impact();
            sendArrow(arrow, start, target == null ? hit.velocity().scale(-hit.deflection()) : aim(start, target, speed));
        } else if (projectile instanceof AbstractHurtingProjectile fireball) {
            Vec3 direction = target == null ? hit.velocity().scale(-1.0) : target.subtract(fireball.getBoundingBox().getCenter());
            sendFireball(fireball, direction.normalize(), speed, hit.deflection());
        }
        changeOwner(projectile, hit.target());
    }

    /** Who the projectile can be sent back to: the one who shot it, or null if they are gone. */
    private static @Nullable Entity shooterToHit(Projectile projectile, Hit hit) {
        Entity shooter = projectile.getOwner();
        return shooter != null && shooter != hit.target() && shooter.isAlive() && shooter.level() == projectile.level() ? shooter : null;
    }

    /** Hands a projectile that flies back to the one with the shield. */
    public static void changeOwner(Projectile projectile, Entity owner) {
        if (projectile instanceof AbstractArrow arrow) {
            // Taking over an arrow can make it one that can be picked up. It stays what it was, so nobody
            // collects the arrows of skeletons or of Infinity bows this way.
            AbstractArrow.Pickup pickup = arrow.pickup;
            arrow.setOwner(owner);
            arrow.pickup = pickup;
        } else {
            projectile.setOwner(owner);
        }
        // Counts as freshly shot, so it can't hit its new owner on the way out.
        ((ProjectileAccessor) projectile).enchantmentEnhancements$setLeftOwner(false);
    }

    private static void sendArrow(AbstractArrow arrow, Vec3 start, Vec3 velocity) {
        arrow.setPos(start);
        arrow.setDeltaMovement(velocity);
        arrow.setYRot((float) (Mth.atan2(velocity.x, velocity.z) * Mth.RAD_TO_DEG));
        arrow.setXRot((float) (Mth.atan2(velocity.y, velocity.horizontalDistance()) * Mth.RAD_TO_DEG));
        arrow.yRotO = arrow.getYRot();
        arrow.xRotO = arrow.getXRot();
        arrow.hasImpulse = true;
    }

    /** A fireball flies straight and keeps accelerating, so a slower one also has to accelerate less. */
    private static void sendFireball(AbstractHurtingProjectile fireball, Vec3 direction, double speed, float deflection) {
        fireball.setDeltaMovement(direction.scale(speed));
        fireball.accelerationPower *= deflection;
        fireball.hasImpulse = true;
    }

    /** The velocity that brings an arrow with this speed to the target, as far as it gets if the target is out of reach. */
    private static Vec3 aim(Vec3 from, Vec3 target, double speed) {
        Vec3 path = target.subtract(from);
        double distance = path.horizontalDistance();
        if (distance < 0.1) {
            return path.normalize().scale(speed);
        }
        double speedSquared = speed * speed;
        double reach = speedSquared * speedSquared - ARROW_GRAVITY * (ARROW_GRAVITY * distance * distance + 2.0 * path.y * speedSquared);
        double slope = reach < 0.0 ? 1.0 : (speedSquared - Math.sqrt(reach)) / (ARROW_GRAVITY * distance);
        return new Vec3(path.x, distance * slope, path.z).normalize().scale(speed);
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
        // The block still notices the arrow, as with any other: a target block gives a signal, for example.
        Level level = arrow.level();
        BlockState state = level.getBlockState(hit.getBlockPos());
        state.onProjectileHit(level, state, hit, arrow);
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
