package isensehostility.enchantment_enhancements.handler;

import isensehostility.enchantment_enhancements.mixin.LivingEntityAccessor;
import isensehostility.enchantment_enhancements.registry.ModEnchantments;
import isensehostility.enchantment_enhancements.registry.ModTags;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import org.jetbrains.annotations.Nullable;

/**
 * Damage related enchantments. Called from {@code LivingEntityMixin} and {@code PlayerMixin} so the
 * behaviour is identical on every loader.
 */
public final class CombatHandler {
    public static final int DODGE_CHANCE_PER_LEVEL = 15;
    /** Dodge never avoids more than this share of attacks, whatever level a command or mod gives. */
    public static final int DODGE_MAX_CHANCE = 60;
    public static final float BERSERKER_BASE_MULTIPLIER = 0.9F;
    public static final float BERSERKER_MULTIPLIER_PER_LEVEL = 0.3F;
    public static final float REFLECTION_PER_LEVEL = 0.25F;
    /** Reflection never sends back (and heals) more than this share of the damage. */
    public static final float REFLECTION_MAX = 0.75F;
    public static final int SCARED_SPEED_TICKS = 160;
    public static final int FREEZE_TICKS = 100;
    /** Freeze can only freeze a target again this long after it was last rooted. */
    public static final int FREEZE_COOLDOWN_TICKS = 200;
    /** After a Dropper wearer's attacker drops loot, their attackers drop nothing for this long. */
    public static final int DROPPER_COOLDOWN_TICKS = 200;

    /** When each Dropper wearer last made an attacker drop loot. */
    private static final EntityTimers DROPPER_COOLDOWN = new EntityTimers();

    private CombatHandler() {
    }

    public static int dodgeChance(int level) {
        return Math.min(DODGE_MAX_CHANCE, DODGE_CHANCE_PER_LEVEL * level);
    }

    public static float reflectionShare(int level) {
        return Math.min(REFLECTION_MAX, REFLECTION_PER_LEVEL * level);
    }

    /** Freeze and Paralysis never root bosses ({@code #enchantment_enhancements:immune_to_rooting}). */
    public static boolean canBeRooted(LivingEntity entity) {
        return !entity.getType().is(ModTags.IMMUNE_TO_ROOTING);
    }

    /**
     * Dodge: 15% chance per level, from the leggings, to avoid an attack (at most 60%). Called at the
     * very start of {@code LivingEntity#hurt}. Returning {@code true} cancels the hit completely, so
     * there is no knockback, red flash or invulnerability frames.
     * Only attacks from an entity can be dodged; falling, fire, the void and /kill cannot, and
     * neither can a hit the hurt cooldown is about to ignore.
     */
    public static boolean tryDodge(LivingEntity victim, DamageSource source, float amount) {
        if (!(victim.level() instanceof ServerLevel level) || source.getEntity() == null
                || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || victim.isInvulnerableTo(source) || victim.isDeadOrDying()
                || ignoredByHurtCooldown(victim, source, amount)) {
            return false;
        }
        int dodge = ModEnchantments.level(ModEnchantments.DODGE, victim, EquipmentSlot.LEGS);
        if (dodge <= 0 || victim.getRandom().nextInt(100) >= dodgeChance(dodge)) {
            return false;
        }
        level.sendParticles(ParticleTypes.CLOUD, victim.getX(), victim.getY() + victim.getBbHeight() / 2, victim.getZ(), 20, 0.4, 0.5, 0.4, 0.05);
        level.playSound(null, victim.getX(), victim.getY(), victim.getZ(), SoundEvents.PLAYER_ATTACK_NODAMAGE, victim.getSoundSource(), 1.0F, 1.4F);
        return true;
    }

    /**
     * Whether vanilla is about to ignore this hit: for half a second after a hit, an entity only
     * takes damage from harder hits. Such a hit misses anyway, so there is nothing to dodge.
     */
    private static boolean ignoredByHurtCooldown(LivingEntity victim, DamageSource source, float amount) {
        return victim.invulnerableTime > 10 && !source.is(DamageTypeTags.BYPASSES_COOLDOWN)
                && modifyIncomingDamage(victim, source, amount) <= ((LivingEntityAccessor) victim).enchantmentEnhancements$getLastHurt();
    }

    /**
     * Berserker: melee hits from a player at or below half health deal 1.2x / 1.5x / 1.8x damage.
     */
    public static float modifyIncomingDamage(LivingEntity victim, DamageSource source, float amount) {
        if (amount <= 0 || victim.level().isClientSide || !source.is(DamageTypes.PLAYER_ATTACK)
                || !(source.getEntity() instanceof Player player) || player.getHealth() > player.getMaxHealth() / 2) {
            return amount;
        }
        int berserker = ModEnchantments.level(ModEnchantments.BERSERKER, player.getMainHandItem());
        if (berserker <= 0) {
            return amount;
        }
        return amount * (BERSERKER_BASE_MULTIPLIER + BERSERKER_MULTIPLIER_PER_LEVEL * berserker);
    }

    /**
     * Runs after damage has been applied ({@code actuallyHurt}). {@code amount} is the damage before absorption hearts
     * after armor and protection.
     */
    public static void afterDamageTaken(LivingEntity victim, DamageSource source, float amount) {
        if (amount <= 0 || victim.level().isClientSide || victim.isInvulnerableTo(source)) {
            return;
        }

        // Freeze: arrows shot from a Freeze bow root the target and frost it over while it is rooted.
        if (source.getDirectEntity() instanceof AbstractArrow arrow && ProjectileHandler.isFreezeArrow(arrow) && canBeRooted(victim)) {
            RootHandler.root(victim, arrow.getOwner(), FREEZE_TICKS, FREEZE_COOLDOWN_TICKS, true);
        }

        if (!(source.getEntity() instanceof LivingEntity attacker) || attacker == victim) {
            return;
        }

        // Scared: being attacked grants a burst of speed.
        int scared = ModEnchantments.level(ModEnchantments.SCARED, victim, EquipmentSlot.LEGS);
        if (scared > 0) {
            victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, SCARED_SPEED_TICKS, scared - 1));
        }

        // Reflection: send part of the damage back and heal for the same amount. Uses the highest
        // level worn (not the sum), and never reflects thorns damage so two wearers can't ping-pong.
        if (victim instanceof Player player && !source.is(DamageTypes.THORNS)) {
            int reflection = ModEnchantments.highestLevel(ModEnchantments.REFLECTION, player);
            if (reflection > 0) {
                float reflected = amount * reflectionShare(reflection);
                // Only heal when the hit lands: not when the attacker is invulnerable, in creative
                // mode or dodges it.
                if (attacker.hurt(player.damageSources().thorns(player), reflected)) {
                    player.heal(reflected);
                }
            }
        }
    }

    /**
     * Dropper: called from the enchantment when the wearer is hurt by an attacker. The attacker drops
     * some of its loot, then the wearer's attackers drop nothing until the cooldown is over, so it
     * can't be farmed.
     */
    public static void dropAttackerLoot(LivingEntity wearer, @Nullable Entity attacker) {
        if (attacker == null || attacker == wearer || !(wearer.level() instanceof ServerLevel level)) {
            return;
        }
        long now = level.getGameTime();
        if (DROPPER_COOLDOWN.isWithin(wearer, now, DROPPER_COOLDOWN_TICKS)) {
            return;
        }
        DROPPER_COOLDOWN.set(wearer, now);
        MobLootHandler.dropDropperLoot(level, attacker, wearer.getItemBySlot(EquipmentSlot.CHEST));
    }

    /**
     * Beheading: called where the victim drops its loot table, so it follows the same rules as the
     * normal loot (the mob drops game rule, mobs that never drop loot, and Forge's drop event).
     */
    public static void onDropDeathLoot(LivingEntity victim, DamageSource source) {
        if (!(victim.level() instanceof ServerLevel level) || !source.is(DamageTypes.PLAYER_ATTACK)
                || !(source.getEntity() instanceof Player player)) {
            return;
        }
        if (ModEnchantments.level(ModEnchantments.BEHEADING, player.getMainHandItem()) > 0) {
            MobLootHandler.dropBeheadingLoot(victim, level, source, player);
        }
    }
}
