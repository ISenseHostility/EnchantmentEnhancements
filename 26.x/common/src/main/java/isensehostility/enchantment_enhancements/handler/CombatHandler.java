package isensehostility.enchantment_enhancements.handler;

import isensehostility.enchantment_enhancements.effect.EquipmentEffects;
import isensehostility.enchantment_enhancements.mixin.LivingEntityAccessor;
import isensehostility.enchantment_enhancements.registry.ModEffects;
import isensehostility.enchantment_enhancements.registry.ModEnchantments;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import org.jspecify.annotations.Nullable;

/**
 * Damage related enchantments that the vanilla enchantment effect system cannot express. Called
 * from {@code LivingEntityMixin} and {@code PlayerMixin} so the behaviour is identical on every loader.
 * <p>
 * The strengths come from the mod's effect components in the enchantment JSON files (see
 * {@link ModEffects}), so a datapack can change them.
 */
public final class CombatHandler {
    /** When each Dropper wearer last made an attacker drop loot. */
    private static final EntityTimers DROPPER_COOLDOWN = new EntityTimers();

    private CombatHandler() {
    }

    /** Chance (0 to 1) that the victim dodges the attack: the sum of its {@code dodge_chance} effects. */
    public static float dodgeChance(ServerLevel level, LivingEntity victim, DamageSource source) {
        float[] chance = {0.0F};
        EquipmentEffects.forEach(level, victim, ModEffects.DODGE_CHANCE, victim, source,
                (effect, enchantmentLevel, slot, stack) -> chance[0] = effect.process(enchantmentLevel, victim.getRandom(), chance[0]));
        return Math.clamp(chance[0], 0.0F, 1.0F);
    }

    /**
     * Share (0 to 1) of the damage the victim sends back: the highest {@code damage_reflection} of a
     * single item, so wearing it on several pieces does not stack.
     */
    public static float reflectionShare(ServerLevel level, LivingEntity victim, DamageSource source) {
        float[] perSlot = new float[EquipmentSlot.values().length];
        EquipmentEffects.forEach(level, victim, ModEffects.DAMAGE_REFLECTION, victim, source,
                (effect, enchantmentLevel, slot, stack) -> perSlot[slot.ordinal()] = effect.process(enchantmentLevel, victim.getRandom(), perSlot[slot.ordinal()]));
        float share = 0.0F;
        for (float value : perSlot) {
            share = Math.max(share, value);
        }
        return Math.clamp(share, 0.0F, 1.0F);
    }

    /**
     * Dodge: a chance, from the leggings, to avoid an attack (15% per level, at most 60%). Runs at the
     * start of {@code hurtServer}, so a dodged hit has no knockback, red flash or invulnerability
     * frames. Only attacks from an entity can be dodged; falling, fire, the void and /kill cannot, and
     * neither can a hit the hurt cooldown is about to ignore.
     */
    public static boolean tryDodge(LivingEntity victim, ServerLevel level, DamageSource source, float amount) {
        if (source.getEntity() == null || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                || victim.isInvulnerableTo(level, source) || victim.isDeadOrDying()
                || ignoredByHurtCooldown(victim, source, amount)) {
            return false;
        }
        float chance = dodgeChance(level, victim, source);
        if (chance <= 0.0F || victim.getRandom().nextFloat() >= chance) {
            return false;
        }
        level.sendParticles(ParticleTypes.CLOUD, victim.getX(), victim.getY() + victim.getBbHeight() / 2, victim.getZ(), 20, 0.4, 0.5, 0.4, 0.05);
        level.playSound(null, victim.getX(), victim.getY(), victim.getZ(), ModEffects.DODGE_SOUND, victim.getSoundSource(), 1.0F, 1.0F);
        return true;
    }

    /**
     * Whether vanilla is about to ignore this hit: for half a second after a hit, an entity only
     * takes damage from harder hits. Such a hit misses anyway, so there is nothing to dodge.
     */
    private static boolean ignoredByHurtCooldown(LivingEntity victim, DamageSource source, float amount) {
        //? if >=26.4 {
        int cooldown = victim.damageCooldownTime;
        //?} else {
        /*int cooldown = victim.invulnerableTime;
        *///?}
        return cooldown > 10 && !source.is(DamageTypeTags.BYPASSES_COOLDOWN)
                && modifyIncomingDamage(victim, source, amount) <= ((LivingEntityAccessor) victim).enchantmentEnhancements$getLastHurt();
    }

    /**
     * Berserker: melee hits from a player at or below half health deal 1.2x / 1.5x / 1.8x damage.
     * Covers every kind of player melee hit: swings, spear jabs and charges, and mace smashes.
     */
    public static float modifyIncomingDamage(LivingEntity victim, DamageSource source, float amount) {
        if (amount <= 0 || !(victim.level() instanceof ServerLevel level) || !source.is(DamageTypeTags.IS_PLAYER_ATTACK)
                || !(source.getEntity() instanceof LivingEntity attacker)) {
            return amount;
        }
        float[] damage = {amount};
        EquipmentEffects.forEach(level, attacker, ModEffects.LOW_HEALTH_DAMAGE, victim, source, (effect, enchantmentLevel, slot, stack) -> {
            if (attacker.getHealth() <= attacker.getMaxHealth() * effect.healthThreshold()) {
                damage[0] = effect.damage().process(enchantmentLevel, attacker.getRandom(), damage[0]);
            }
        });
        return Math.max(0.0F, damage[0]);
    }

    /**
     * Runs after damage has been applied ({@code actuallyHurt}). {@code dealt} is the health and
     * absorption the victim lost, so it is the damage after armor and protection.
     */
    public static void afterDamageTaken(LivingEntity victim, ServerLevel level, DamageSource source, float dealt) {
        if (dealt <= 0 || !(source.getEntity() instanceof LivingEntity attacker) || attacker == victim) {
            return;
        }

        if (source.is(DamageTypeTags.IS_PLAYER_ATTACK) && attacker instanceof Player player) {
            ButterfingersHandler.onToolUsed(player);
        }
        dropAttackerLoot(level, victim, attacker, source);

        // Scared: any hit from an attacker counts, as for Dropper.
        EquipmentEffects.forEach(level, victim, ModEffects.WHEN_ATTACKED, victim, source, (effect, enchantmentLevel, slot, stack) ->
                effect.apply(level, enchantmentLevel, new EnchantedItemInUse(stack, slot, victim), victim, victim.position()));

        // Reflection: send part of the damage back and heal for the same amount. Never reflects
        // thorns damage, so two wearers can't ping-pong.
        if (!source.is(DamageTypes.THORNS)) {
            float share = reflectionShare(level, victim, source);
            if (share > 0.0F) {
                float reflected = dealt * share;
                // Only heal when the hit lands: not when the attacker is invulnerable, in creative
                // mode or dodges it.
                if (attacker.hurtServer(level, victim.damageSources().thorns(victim), reflected)) {
                    victim.heal(reflected);
                }
            }
        }
    }

    /**
     * Dropper: an attacker that hurts the wearer drops some of its loot, then the wearer's attackers
     * drop nothing until the cooldown is over (10 seconds by default), so it can't be farmed.
     */
    private static void dropAttackerLoot(ServerLevel level, LivingEntity wearer, LivingEntity attacker, DamageSource source) {
        long now = level.getGameTime();
        boolean[] dropped = {false};
        EquipmentEffects.forEach(level, wearer, ModEffects.ATTACKER_DROPS, wearer, source, (effect, enchantmentLevel, slot, stack) -> {
            int cooldown = Math.round(effect.cooldown().calculate(enchantmentLevel) * 20.0F);
            if (dropped[0] || (cooldown > 0 && DROPPER_COOLDOWN.isWithin(wearer, now, cooldown))) {
                return;
            }
            // An attacker without loot doesn't use up the cooldown.
            if (MobLootHandler.dropDropperLoot(level, attacker, stack)) {
                dropped[0] = true;
                DROPPER_COOLDOWN.set(wearer, now);
            }
        });
    }

    /**
     * Beheading: called where the victim drops its loot table, so it follows the same rules as the
     * normal loot (the mob drops game rule, babies, and the loaders' drop events). Counts melee
     * kills with the weapon in the main hand and kills with a thrown trident.
     */
    public static void onDropDeathLoot(LivingEntity victim, ServerLevel level, DamageSource source) {
        if (!(source.getEntity() instanceof Player player)) {
            return;
        }
        ItemStack weapon = killingWeapon(source, player);
        if (weapon != null && ModEnchantments.level(level, ModEnchantments.BEHEADING, weapon) > 0) {
            MobLootHandler.dropBeheadingLoot(victim, level, source, player, weapon);
        }
    }

    /** The weapon a player's kill was made with: the main hand item for a melee hit, or the thrown trident. */
    private static @Nullable ItemStack killingWeapon(DamageSource source, Player player) {
        if (source.is(DamageTypeTags.IS_PLAYER_ATTACK)) {
            return player.getMainHandItem();
        }
        if (source.getDirectEntity() instanceof ThrownTrident trident) {
            return trident.getWeaponItem();
        }
        return null;
    }
}
