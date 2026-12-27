package isensehostility.enchantment_enhancements.handler;

import isensehostility.enchantment_enhancements.EnchantmentEnhancementsConfig;
import isensehostility.enchantment_enhancements.registry.ModEffects;
import isensehostility.enchantment_enhancements.registry.ModEnchantments;
import isensehostility.enchantment_enhancements.registry.ModTags;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Paralysis and Freeze: rooting a target in place, the cooldown between roots, and Freeze's frost.
 * Surefooted, which helps against roots and blocks that hold the wearer back, is here too.
 */
public final class RootHandler {
    /**
     * Within this many ticks of the end of a root, a Rooted effect that is gone is not given back,
     * so the effect running out on its own a tick before the timer is not mistaken for milk.
     */
    private static final int REAPPLY_MARGIN_TICKS = 5;
    /** How often particles show that an entity is rooted. */
    private static final int PARTICLE_INTERVAL_TICKS = 5;
    /**
     * Surefooted: the share of a cobweb's slowdown each level takes away. Not an option, as a player's
     * own game moves the player and doesn't know the server's options.
     */
    private static final double STUCK_RESISTANCE_PER_LEVEL = 0.25;

    private static final ParticleOptions ROOT_PARTICLES = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ROOTED_DIRT.defaultBlockState());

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
     * With {@code frost}, the target also freezes for as long as it is rooted. Surefooted on the
     * target makes all of this shorter.
     */
    public static void root(LivingEntity target, @Nullable Entity source, int durationTicks, int cooldownTicks, boolean frost) {
        int resistance = EnchantmentEnhancementsConfig.get().surefootedRootReductionPercentPerLevel * ModEnchantments.level(ModEnchantments.SUREFOOTED, target, EquipmentSlot.FEET);
        durationTicks = Math.round(durationTicks * (1.0F - Math.max(0, Math.min(100, resistance)) / 100.0F));
        if (durationTicks <= 0 || target.level().isClientSide || !target.isAlive()) {
            return;
        }
        long now = target.level().getGameTime();
        if (cooldownTicks > 0 && LAST_ROOTED.isWithin(target, now, cooldownTicks)) {
            return;
        }
        addRooted(target, source, durationTicks, now);
        LAST_ROOTED.set(target, now);
        if (target.getVehicle() instanceof LivingEntity mount && mount.isAlive() && !mount.getType().is(ModTags.IMMUNE_TO_ROOTING)) {
            addRooted(mount, source, durationTicks, now);
        }
        if (frost) {
            FROZEN_UNTIL.set(target, Math.max(FROZEN_UNTIL.get(target, now), now + durationTicks));
            holdFrozen(target);
        }
    }

    /** A longer root that is still running is kept, like any other effect. */
    private static void addRooted(LivingEntity entity, @Nullable Entity source, int durationTicks, long now) {
        entity.addEffect(new MobEffectInstance(ModEffects.ROOTED.get(), durationTicks), source);
        ROOTED_UNTIL.set(entity, Math.max(ROOTED_UNTIL.get(entity, now), now + durationTicks));
    }

    /** Whether the entity is rooted right now. Works on the client for the player's own entity. */
    public static boolean isRooted(Entity entity) {
        return ModEffects.ROOTED != null && entity instanceof LivingEntity living && living.hasEffect(ModEffects.ROOTED.get());
    }

    /**
     * Called at the start of {@code Entity.move}. A rooted entity can't move itself sideways or up,
     * whatever is moving it: walking, swimming, flying, gliding, climbing, being knocked back or
     * pushed by water. It can still fall. Pistons, shulkers and teleports still move it. A boat or
     * minecart with a rooted rider can't move sideways either, but still floats, sinks and falls.
     */
    public static Vec3 limitMovement(Entity entity, MoverType type, Vec3 movement) {
        if (type != MoverType.SELF) {
            return movement;
        }
        if (isHeldVehicle(entity)) {
            entity.setDeltaMovement(0.0, entity.getDeltaMovement().y, 0.0);
            return new Vec3(0.0, movement.y, 0.0);
        }
        if (!isRooted(entity)) {
            return movement;
        }
        // Also drop the stored velocity, so the entity does not shoot off when the root ends.
        Vec3 velocity = entity.getDeltaMovement();
        entity.setDeltaMovement(0.0, Math.min(velocity.y, 0.0), 0.0);
        return new Vec3(0.0, Math.min(movement.y, 0.0), 0.0);
    }

    /**
     * Whether a rooted rider holds this boat, minecart or other vehicle in place. A living mount is
     * rooted itself instead. Only the first rider counts: it steers a boat, and its own game, which
     * moves the boat, doesn't know the effects of the others in it.
     */
    private static boolean isHeldVehicle(Entity vehicle) {
        return !(vehicle instanceof LivingEntity) && vehicle.getFirstPassenger() instanceof LivingEntity rider && isRooted(rider)
                && !vehicle.getType().is(ModTags.IMMUNE_TO_ROOTING);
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
        if (entity.level().isClientSide) {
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
        } else if (!entity.hasEffect(ModEffects.ROOTED.get()) && !entity.addEffect(new MobEffectInstance(ModEffects.ROOTED.get(), (int) left))) {
            ROOTED_UNTIL.remove(entity);
        } else if (left % PARTICLE_INTERVAL_TICKS == 0 && entity.level() instanceof ServerLevel level) {
            showRoots(level, entity);
        }
    }

    /** Bits of earth and roots around the feet, and snowflakes around an entity that Freeze holds. */
    private static void showRoots(ServerLevel level, LivingEntity entity) {
        double spread = entity.getBbWidth() / 2.0;
        level.sendParticles(ROOT_PARTICLES, entity.getX(), entity.getY() + 0.1, entity.getZ(), 4, spread, 0.05, spread, 0.0);
        if (isFrozen(entity)) {
            level.sendParticles(ParticleTypes.SNOWFLAKE, entity.getX(), entity.getY() + entity.getBbHeight() / 2.0, entity.getZ(),
                    2, spread, entity.getBbHeight() / 4.0, spread, 0.0);
        }
    }

    /**
     * Surefooted: called when a block such as a cobweb or a sweet berry bush slows an entity down.
     * Returns the speed it has left in each direction, closer to normal than what the block says.
     */
    public static Vec3 loosen(Entity entity, Vec3 speed) {
        double resistance = entity instanceof LivingEntity living
                ? Math.min(1.0, STUCK_RESISTANCE_PER_LEVEL * ModEnchantments.level(ModEnchantments.SUREFOOTED, living, EquipmentSlot.FEET)) : 0.0;
        return resistance <= 0.0 ? speed : new Vec3(loosen(speed.x, resistance), loosen(speed.y, resistance), loosen(speed.z, resistance));
    }

    /** Powder snow makes jumps higher, so a factor above 1 is no slowdown and stays as it is. */
    private static double loosen(double factor, double resistance) {
        return factor < 1.0 ? factor + (1.0 - factor) * resistance : factor;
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
