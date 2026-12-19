package isensehostility.enchantment_enhancements.handler;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

/**
 * Paralysis and Freeze: rooting a target in place, the cooldown between roots, and Freeze's frost.
 */
public final class RootHandler {
    /** Slowness this strong stops a mob or player from walking. */
    public static final int ROOT_AMPLIFIER = 30;

    /** When each entity was last rooted, for the cooldown. */
    private static final EntityTimers LAST_ROOTED = new EntityTimers();
    /** Until when each frozen entity stays frozen. */
    private static final EntityTimers FROZEN_UNTIL = new EntityTimers();

    private RootHandler() {
    }

    /**
     * Roots the target for {@code durationTicks}, unless it was rooted less than
     * {@code cooldownTicks} ago. With {@code frost}, it also freezes for as long as it is rooted.
     */
    public static void root(LivingEntity target, @Nullable Entity source, int durationTicks, int cooldownTicks, boolean frost) {
        if (durationTicks <= 0 || target.level().isClientSide || !target.isAlive()) {
            return;
        }
        long now = target.level().getGameTime();
        if (cooldownTicks > 0 && LAST_ROOTED.isWithin(target, now, cooldownTicks)) {
            return;
        }
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, durationTicks, ROOT_AMPLIFIER), source);
        LAST_ROOTED.set(target, now);
        if (frost) {
            FROZEN_UNTIL.set(target, Math.max(FROZEN_UNTIL.get(target, now), now + durationTicks));
            holdFrozen(target);
        }
    }

    /** Whether the entity is frozen by Freeze right now. */
    public static boolean isFrozen(LivingEntity entity) {
        return entity.level().getGameTime() < FROZEN_UNTIL.get(entity, Long.MIN_VALUE);
    }

    /**
     * Called at the start of every {@code aiStep}. Keeps a frozen entity fully frozen, so it shakes
     * and a player sees the frost overlay, and thaws it at once when the root ends, so the powder
     * snow slowdown does not outlast it.
     */
    public static void tick(LivingEntity entity) {
        if (entity.getTicksFrozen() <= 0 || entity.level().isClientSide) {
            return;
        }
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
