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
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Explosive Tip and Deflection. Freeze is data driven (see {@code freeze.json}).
 */
public final class ProjectileHandler {
    /** How far in front of a block an arrow explodes. Vanilla arrows stick in blocks at the same distance. */
    private static final double DISTANCE_TO_BLOCK = 0.05;
    /** How fast arrows start to fall, in blocks per tick per tick. */
    private static final double ARROW_GRAVITY = 0.05;

    /** The last projectile that an entity blocked with a shield. Only looked at right after the hit, so it can't be an old one. */
    private static @Nullable Projectile blockedProjectile;

    /**
     * An arrow, fireball or shulker bullet that is about to hit an entity with a Deflection shield.
     *
     * @param velocity   the projectile's velocity before the hit
     * @param deflection share of the speed with which the shield sends it back if it blocks it
     */
    public record Hit(LivingEntity target, Vec3 velocity, float deflection) {
    }

    private ProjectileHandler() {
    }

    /**
     * Arrow is about to hit an entity: null if that entity isn't holding up a Deflection shield. Asked
     * before the hit, as that can break the shield and slows down the arrow.
     */
    public static @Nullable Hit beforeArrowHitEntity(AbstractArrow arrow, Entity target) {
        return beforeHit(arrow, target);
    }

    private static @Nullable Hit beforeHit(Projectile projectile, Entity target) {
        blockedProjectile = null;
        if (projectile.level().isClientSide() || !(target instanceof LivingEntity living) || !living.isBlocking()) {
            return null;
        }
        EquipmentSlot hand = living.getUsedItemHand() == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
        // Never faster than it came, or two shields could speed an arrow up without end.
        float deflection = Math.min(1.0F, EquipmentEffects.value(living, hand, ModEffects.ARROW_DEFLECTION));
        return deflection <= 0 ? null : new Hit(living, projectile.getDeltaMovement(), deflection);
    }

    /**
     * Called after the normal hit, so the arrow's damage and the bow's other enchantments (Power,
     * Punch, Flame, Freeze) apply before an Explosive Tip arrow explodes. The game has already moved
     * the arrow to where it touched the entity. An arrow that a Deflection shield stopped flies back
     * instead, and can still explode or freeze whoever it hits next.
     */
    public static void afterArrowHitEntity(AbstractArrow arrow, @Nullable Hit hit) {
        boolean blocked = blockedProjectile == arrow;
        blockedProjectile = null;
        // An arrow that got past the shield after all is used up.
        if (hit != null && blocked && !arrow.isRemoved()) {
            deflect(arrow, hit);
            return;
        }
        float power = explosionPower(arrow);
        if (power > 0) {
            explode(arrow, arrow.position(), power);
        }
    }

    /**
     * Fireball, wither skull or shulker bullet is about to hit something: null if it isn't an entity that
     * holds up a Deflection shield. Asked before the hit, as that can break the shield.
     */
    public static @Nullable Hit beforeFireballHit(Projectile fireball, HitResult result) {
        return result instanceof EntityHitResult hit ? beforeHit(fireball, hit.getEntity()) : null;
    }

    /**
     * Called after a fireball or wither skull has hit, but before it explodes and is gone.
     *
     * @return {@code true} if a Deflection shield blocked it, so it flies back and must not explode here.
     */
    public static boolean afterFireballHit(AbstractHurtingProjectile fireball, @Nullable Hit hit) {
        boolean blocked = blockedProjectile == fireball;
        blockedProjectile = null;
        if (hit == null || !blocked || fireball.isRemoved()) {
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
        boolean blocked = blockedProjectile == bullet;
        blockedProjectile = null;
        return hit == null || !blocked || bullet.isRemoved() ? null : shooterToHit(bullet, hit);
    }

    /** Called when an entity's shield blocks something. */
    public static void onItemBlocked(DamageSource source) {
        if (source.getDirectEntity() instanceof Projectile projectile) {
            blockedProjectile = projectile;
        }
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
            sendArrow(arrow, target == null ? hit.velocity().scale(-hit.deflection()) : aim(arrow.position(), target, speed));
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
    public static void changeOwner(Projectile projectile, LivingEntity owner) {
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

    private static void sendArrow(AbstractArrow arrow, Vec3 velocity) {
        arrow.setDeltaMovement(velocity);
        arrow.setYRot((float) (Mth.atan2(velocity.x, velocity.z) * Mth.RAD_TO_DEG));
        arrow.setXRot((float) (Mth.atan2(velocity.y, velocity.horizontalDistance()) * Mth.RAD_TO_DEG));
        arrow.yRotO = arrow.getYRot();
        arrow.xRotO = arrow.getXRot();
        arrow.needsSync = true;
    }

    /** A fireball flies straight and keeps accelerating, so a slower one also has to accelerate less. */
    private static void sendFireball(AbstractHurtingProjectile fireball, Vec3 direction, double speed, float deflection) {
        fireball.setDeltaMovement(direction.scale(speed));
        fireball.accelerationPower *= deflection;
        fireball.needsSync = true;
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
        if (arrow.level().isClientSide() || weapon == null || weapon.isEmpty()) {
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
