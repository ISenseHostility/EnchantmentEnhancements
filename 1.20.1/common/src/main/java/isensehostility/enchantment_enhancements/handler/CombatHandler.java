package isensehostility.enchantment_enhancements.handler;

import isensehostility.enchantment_enhancements.EnchantmentEnhancementsConfig;
import isensehostility.enchantment_enhancements.enchantment.FadingEnchantment;
import isensehostility.enchantment_enhancements.enchantment.ParalysisEnchantment;
import isensehostility.enchantment_enhancements.mixin.LivingEntityAccessor;
import isensehostility.enchantment_enhancements.mixin.ThrownTridentAccessor;
import isensehostility.enchantment_enhancements.registry.ModEffects;
import isensehostility.enchantment_enhancements.registry.ModEnchantments;
import isensehostility.enchantment_enhancements.registry.ModTags;
import net.blay09.mods.balm.api.DeferredObject;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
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
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import org.jetbrains.annotations.Nullable;

/**
 * Damage related enchantments. Called from {@code LivingEntityMixin} and {@code PlayerMixin} so the
 * behaviour is identical on every loader. Their strengths are options in
 * {@link EnchantmentEnhancementsConfig}.
 */
public final class CombatHandler {
    /** When each Dropper wearer last made an attacker drop loot. */
    private static final EntityTimers DROPPER_COOLDOWN = new EntityTimers();

    private CombatHandler() {
    }

    /** Dodge's chance to avoid an attack, in percent: never more than the configured maximum. */
    public static int dodgeChance(int level) {
        EnchantmentEnhancementsConfig config = EnchantmentEnhancementsConfig.get();
        return Math.max(0, Math.min(config.dodgeMaxChance, config.dodgeChancePerLevel * level));
    }

    /** The share of the damage Reflection sends back and heals: never more than the configured maximum. */
    public static float reflectionShare(int level) {
        EnchantmentEnhancementsConfig config = EnchantmentEnhancementsConfig.get();
        return Math.max(0, Math.min(config.reflectionMaxPercent, config.reflectionPercentPerLevel * level)) / 100.0F;
    }

    /**
     * The level of a weapon enchantment for the melee hit the attacker just landed on the victim, 0 if
     * the hit was something else. For {@code Enchantment#doPostAttack}, which the game calls for
     * everything the attacker holds or wears, and also when its arrows, tridents and fireballs hit.
     * Only the weapon in the main hand counts, and only for a direct hit, as on 1.21 and later.
     */
    public static int meleeLevel(DeferredObject<Enchantment> enchantment, LivingEntity attacker, LivingEntity victim) {
        DamageSource source = victim.getLastDamageSource();
        if (source == null || source.getEntity() != attacker || source.getDirectEntity() != attacker) {
            return 0;
        }
        return ModEnchantments.level(enchantment, attacker.getMainHandItem());
    }

    /** Freeze and Paralysis never root bosses ({@code #enchantment_enhancements:immune_to_rooting}). */
    public static boolean canBeRooted(LivingEntity entity) {
        return !entity.getType().is(ModTags.IMMUNE_TO_ROOTING);
    }

    /**
     * Dodge: 15% chance per level by default, from the leggings, to avoid an attack (at most 60%). Called at the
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
        level.playSound(null, victim.getX(), victim.getY(), victim.getZ(), ModEffects.DODGE_SOUND.get(), victim.getSoundSource(), 1.0F, 1.0F);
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
     * Berserker: melee hits from a player at or below half health deal 1.2x / 1.5x / 1.8x damage by default.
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
        EnchantmentEnhancementsConfig config = EnchantmentEnhancementsConfig.get();
        return amount * (float) Math.max(0.0, config.berserkerBaseMultiplier + config.berserkerMultiplierPerLevel * berserker);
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
            EnchantmentEnhancementsConfig config = EnchantmentEnhancementsConfig.get();
            RootHandler.root(victim, arrow.getOwner(), config.freezeTicks, config.freezeCooldownTicks, true);
        }

        if (!(source.getEntity() instanceof LivingEntity attacker) || attacker == victim) {
            return;
        }

        if (source.is(DamageTypes.PLAYER_ATTACK) && attacker instanceof Player player) {
            ButterfingersHandler.onToolUsed(player);
            // The game only tells the enchantments about the mob the player aimed at, not about the
            // others a sweep hits. For that first mob this changes nothing the second time.
            applyParalysisAndFading(player, victim, player.getMainHandItem());
        }

        // Dropper: any hit from an attacker counts (melee, arrows, fireballs, potions, explosions),
        // as on 1.21 and later.
        if (ModEnchantments.level(ModEnchantments.DROPPER, victim, EquipmentSlot.CHEST) > 0) {
            dropAttackerLoot(victim, attacker);
        }

        // A thrown trident's Paralysis and Curse of Fading work as they do when it hits in melee.
        if (source.getDirectEntity() instanceof ThrownTrident trident) {
            applyParalysisAndFading(attacker, victim, ((ThrownTridentAccessor) trident).enchantmentEnhancements$getTridentItem());
        }

        // Scared: being attacked grants a burst of speed.
        int scared = ModEnchantments.level(ModEnchantments.SCARED, victim, EquipmentSlot.LEGS);
        if (scared > 0) {
            int ticks = EnchantmentEnhancementsConfig.get().scaredSpeedTicks;
            if (ticks > 0) {
                victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, ticks, scared - 1));
            }
        }

        // Reflection: send part of the damage back and heal for the same amount. Uses the highest
        // level worn (not the sum), and never reflects thorns damage so two wearers can't ping-pong.
        if (!source.is(DamageTypes.THORNS)) {
            int reflection = ModEnchantments.highestLevel(ModEnchantments.REFLECTION, victim);
            if (reflection > 0) {
                float reflected = amount * reflectionShare(reflection);
                // Only heal when the hit lands: not when the attacker is invulnerable, in creative
                // mode or dodges it.
                if (attacker.hurt(victim.damageSources().thorns(victim), reflected)) {
                    victim.heal(reflected);
                }
            }
        }
    }

    /** What Paralysis and Curse of Fading on the weapon do to whoever it hits. */
    private static void applyParalysisAndFading(LivingEntity attacker, LivingEntity victim, ItemStack weapon) {
        if (ModEnchantments.level(ModEnchantments.PARALYSIS, weapon) > 0) {
            ParalysisEnchantment.root(attacker, victim);
        }
        FadingEnchantment.hide(attacker, victim, ModEnchantments.level(ModEnchantments.FADING, weapon));
    }

    /**
     * Dropper: the wearer was hurt by an attacker. The attacker drops some of its loot, then the
     * wearer's attackers drop nothing until the cooldown is over, so it can't be farmed.
     */
    private static void dropAttackerLoot(LivingEntity wearer, @Nullable Entity attacker) {
        if (attacker == null || attacker == wearer || !(wearer.level() instanceof ServerLevel level)) {
            return;
        }
        long now = level.getGameTime();
        if (DROPPER_COOLDOWN.isWithin(wearer, now, EnchantmentEnhancementsConfig.get().dropperCooldownTicks)) {
            return;
        }
        // An attacker without loot doesn't use up the cooldown.
        if (MobLootHandler.dropDropperLoot(level, attacker, wearer.getItemBySlot(EquipmentSlot.CHEST))) {
            DROPPER_COOLDOWN.set(wearer, now);
        }
    }

    /**
     * Beheading: called where the victim drops its loot table, so it follows the same rules as the
     * normal loot (the mob drops game rule, mobs that never drop loot, and Forge's drop event).
     * Counts melee kills with the weapon in the main hand and kills with a thrown trident.
     */
    public static void onDropDeathLoot(LivingEntity victim, DamageSource source) {
        if (!(victim.level() instanceof ServerLevel level) || !(source.getEntity() instanceof Player player)) {
            return;
        }
        ItemStack weapon = killingWeapon(source, player);
        if (weapon != null && ModEnchantments.level(ModEnchantments.BEHEADING, weapon) > 0) {
            MobLootHandler.dropBeheadingLoot(victim, level, source, player, weapon);
        }
    }

    /** The weapon a player's kill was made with: the main hand item for a melee hit, or the thrown trident. */
    private static @Nullable ItemStack killingWeapon(DamageSource source, Player player) {
        if (source.is(DamageTypes.PLAYER_ATTACK)) {
            return player.getMainHandItem();
        }
        if (source.getDirectEntity() instanceof ThrownTrident trident) {
            return ((ThrownTridentAccessor) trident).enchantmentEnhancements$getTridentItem();
        }
        return null;
    }
}
