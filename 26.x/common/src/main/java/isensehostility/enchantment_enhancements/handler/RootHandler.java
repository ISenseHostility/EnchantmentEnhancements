package isensehostility.enchantment_enhancements.handler;

import isensehostility.enchantment_enhancements.registry.ModEffects;
import isensehostility.enchantment_enhancements.registry.ModTags;
import net.minecraft.core.Holder;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Paralysis and Freeze: rooting a target in place, the cooldown between roots, and Freeze's frost.
 */
public final class RootHandler {
    /**
     * Within this many ticks of the end of a root, a Rooted effect that is gone is not given back,
     * so the effect running out on its own a tick before the timer is not mistaken for milk.
     */
    private static final int REAPPLY_MARGIN_TICKS = 5;

    /** When each entity was last rooted, for the cooldown. */
    private static final EntityTimers LAST_ROOTED = new EntityTimers();
    /** Until when each rooted entity stays rooted, so drinking milk can't end it early. */
    private static final EntityTimers ROOTED_UNTIL = new EntityTimers();
    /** Until when each frozen entity stays frozen. */
    private static final EntityTimers FROZEN_UNTIL = new EntityTimers();

    private RootHandler() {
    }

    /**
     * Roots the target for {@code durationTicks}, unless it was rooted less than
     * {@code cooldownTicks} ago. A living mount it rides is rooted with it, so it can't ride away.
     * With {@code frost}, the target also freezes for as long as it is rooted.
     */
    public static void root(LivingEntity target, @Nullable Entity source, int durationTicks, int cooldownTicks, boolean frost) {
        if (durationTicks <= 0 || target.level().isClientSide() || !target.isAlive()) {
            return;
        }
        long now = target.level().getGameTime();
        if (cooldownTicks > 0 && LAST_ROOTED.isWithin(target, now, cooldownTicks)) {
            return;
        }
        addRooted(target, source, durationTicks, now);
        LAST_ROOTED.set(target, now);
        if (target.getVehicle() instanceof LivingEntity mount && mount.isAlive() && !mount.typeHolder().is(ModTags.IMMUNE_TO_ROOTING)) {
            addRooted(mount, source, durationTicks, now);
        }
        if (frost) {
            FROZEN_UNTIL.set(target, Math.max(FROZEN_UNTIL.get(target, now), now + durationTicks));
            holdFrozen(target);
        }
    }

    /** A longer root that is still running is kept, like any other effect. */
    private static void addRooted(LivingEntity entity, @Nullable Entity source, int durationTicks, long now) {
        entity.addEffect(new MobEffectInstance(ModEffects.rooted(), durationTicks), source);
        ROOTED_UNTIL.set(entity, Math.max(ROOTED_UNTIL.get(entity, now), now + durationTicks));
    }

    /** Whether the entity is rooted right now. Works on the client for the player's own entity. */
    public static boolean isRooted(Entity entity) {
        Holder<MobEffect> rooted = ModEffects.rooted();
        return rooted != null && entity instanceof LivingEntity living && living.hasEffect(rooted);
    }

    /**
     * Called at the start of {@code Entity.move}. A rooted entity can't move itself sideways or up,
     * whatever is moving it: walking, swimming, flying, gliding, climbing, being knocked back or
     * pushed by water. It can still fall. Pistons, shulkers and teleports still move it.
     */
    public static Vec3 limitMovement(Entity entity, MoverType type, Vec3 movement) {
        if (type != MoverType.SELF || !isRooted(entity)) {
            return movement;
        }
        // Also drop the stored velocity, so the entity does not shoot off when the root ends.
        Vec3 velocity = entity.getDeltaMovement();
        entity.setDeltaMovement(0.0, Math.min(velocity.y, 0.0), 0.0);
        return new Vec3(0.0, Math.min(movement.y, 0.0), 0.0);
    }

    /** Whether the entity is frozen by Freeze right now. */
    public static boolean isFrozen(LivingEntity entity) {
        return entity.level().getGameTime() < FROZEN_UNTIL.get(entity, Long.MIN_VALUE);
    }

    /**
     * Called at the start of every {@code aiStep}. Gives the Rooted effect back if milk (or anything
     * else) took it away before the root is over. Keeps a frozen entity fully frozen, so it shakes
     * and a player sees the frost overlay, and thaws it at once when the root ends, so the powder
     * snow slowdown does not outlast it.
     */
    public static void tick(LivingEntity entity) {
        if (entity.level().isClientSide()) {
            return;
        }
        if (!ROOTED_UNTIL.isEmpty()) {
            keepRooted(entity);
        }
        if (entity.getTicksFrozen() > 0) {
            keepFrozen(entity);
        }
    }

    private static void keepRooted(LivingEntity entity) {
        long until = ROOTED_UNTIL.get(entity, Long.MIN_VALUE);
        if (until == Long.MIN_VALUE) {
            return;
        }
        long left = until - entity.level().getGameTime();
        if (!entity.isAlive() || left <= REAPPLY_MARGIN_TICKS) {
            ROOTED_UNTIL.remove(entity);
        } else if (!entity.hasEffect(ModEffects.rooted()) && !entity.addEffect(new MobEffectInstance(ModEffects.rooted(), (int) left))) {
            ROOTED_UNTIL.remove(entity);
        }
    }

    private static void keepFrozen(LivingEntity entity) {
        long until = FROZEN_UNTIL.get(entity, Long.MIN_VALUE);
        if (until == Long.MIN_VALUE) {
            return;
        }
        if (entity.isAlive() && entity.level().getGameTime() < until) {
            holdFrozen(entity);
        } else {
            FROZEN_UNTIL.remove(entity);
            if (!entity.isInPowderSnow) {
                entity.setTicksFrozen(0);
            }
        }
    }

    /** {@code aiStep} takes 2 off the frozen ticks outside powder snow, so this stays fully frozen. */
    private static void holdFrozen(LivingEntity entity) {
        entity.setTicksFrozen(Math.max(entity.getTicksFrozen(), entity.getTicksRequiredToFreeze() + 2));
    }

    /** Freeze's frost is for show: it deals no freezing damage. Standing in powder snow still does. */
    public static boolean blocksFreezeDamage(LivingEntity entity, DamageSource source) {
        return source.is(DamageTypeTags.IS_FREEZING) && !entity.isInPowderSnow && isFrozen(entity);
    }
}
