package isensehostility.enchantment_enhancements.handler;

import isensehostility.enchantment_enhancements.registry.ModEnchantments;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.WitherSkeleton;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Damage related enchantments. Called from {@code LivingEntityMixin} and {@code PlayerMixin} so the
 * behaviour is identical on every loader.
 */
public final class CombatHandler {
    public static final int DODGE_CHANCE_PER_LEVEL = 15;
    public static final float BERSERKER_BASE_MULTIPLIER = 0.9F;
    public static final float BERSERKER_MULTIPLIER_PER_LEVEL = 0.3F;
    public static final float REFLECTION_PER_LEVEL = 0.25F;
    public static final int SCARED_SPEED_TICKS = 160;
    public static final int FREEZE_TICKS = 100;
    public static final int FREEZE_SLOWNESS_AMPLIFIER = 30;
    public static final int BEHEADING_HEAD_CHANCE_PER_LEVEL = 20;
    public static final int BEHEADING_WITHER_SKULL_CHANCE_PER_LEVEL = 3;
    public static final int BEHEADING_DRAGON_HEAD_BASE_CHANCE = 25;
    public static final int BEHEADING_DRAGON_HEAD_CHANCE_PER_LEVEL = 25;

    private CombatHandler() {
    }

    /**
     * Dodge: called at the very start of {@code LivingEntity#hurt}. Returning {@code true} cancels
     * the hit completely, so there is no knockback, red flash or invulnerability frames.
     * Only attacks from an entity can be dodged; falling, fire, the void and /kill cannot.
     */
    public static boolean tryDodge(LivingEntity victim, DamageSource source) {
        if (!(victim.level() instanceof ServerLevel level) || source.getEntity() == null
                || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || victim.isInvulnerableTo(source) || victim.isDeadOrDying()) {
            return false;
        }
        int dodge = ModEnchantments.level(ModEnchantments.DODGE, victim, EquipmentSlot.LEGS);
        if (dodge <= 0 || victim.getRandom().nextInt(100) >= DODGE_CHANCE_PER_LEVEL * dodge) {
            return false;
        }
        level.sendParticles(ParticleTypes.CLOUD, victim.getX(), victim.getY() + victim.getBbHeight() / 2, victim.getZ(), 20, 0.4, 0.5, 0.4, 0.05);
        level.playSound(null, victim.getX(), victim.getY(), victim.getZ(), SoundEvents.PLAYER_ATTACK_NODAMAGE, victim.getSoundSource(), 1.0F, 1.4F);
        return true;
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

        // Freeze: arrows shot from a Freeze bow root the target.
        if (source.getDirectEntity() instanceof AbstractArrow arrow && ProjectileHandler.isFreezeArrow(arrow)) {
            victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, FREEZE_TICKS, FREEZE_SLOWNESS_AMPLIFIER), arrow.getOwner());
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
                float reflected = amount * REFLECTION_PER_LEVEL * reflection;
                attacker.hurt(player.damageSources().thorns(player), reflected);
                player.heal(reflected);
            }
        }
    }

    /**
     * Beheading: called when a living entity drops its death loot (after totems had their chance).
     */
    public static void onDropDeathLoot(LivingEntity victim, DamageSource source) {
        if (victim.level().isClientSide || !source.is(DamageTypes.PLAYER_ATTACK) || !(source.getEntity() instanceof Player player)) {
            return;
        }
        int beheading = ModEnchantments.level(ModEnchantments.BEHEADING, player.getMainHandItem());
        if (beheading <= 0) {
            return;
        }
        ItemStack head = headOf(victim);
        if (!head.isEmpty() && victim.getRandom().nextInt(100) < headChance(victim, beheading)) {
            victim.spawnAtLocation(head);
        }
    }

    private static int headChance(LivingEntity victim, int level) {
        if (victim instanceof WitherSkeleton) {
            return BEHEADING_WITHER_SKULL_CHANCE_PER_LEVEL * level;
        }
        if (victim instanceof EnderDragon) {
            return BEHEADING_DRAGON_HEAD_BASE_CHANCE + BEHEADING_DRAGON_HEAD_CHANCE_PER_LEVEL * level;
        }
        return BEHEADING_HEAD_CHANCE_PER_LEVEL * level;
    }

    private static ItemStack headOf(LivingEntity victim) {
        if (victim instanceof Player player) {
            ItemStack head = new ItemStack(Items.PLAYER_HEAD);
            head.getOrCreateTag().put("SkullOwner", NbtUtils.writeGameProfile(new CompoundTag(), player.getGameProfile()));
            return head;
        }
        if (victim instanceof WitherSkeleton) {
            return new ItemStack(Items.WITHER_SKELETON_SKULL);
        }
        if (victim instanceof AbstractSkeleton) {
            return new ItemStack(Items.SKELETON_SKULL);
        }
        if (victim instanceof ZombifiedPiglin || victim instanceof AbstractPiglin) {
            return new ItemStack(Items.PIGLIN_HEAD);
        }
        if (victim instanceof Zombie) {
            return new ItemStack(Items.ZOMBIE_HEAD);
        }
        if (victim instanceof Creeper) {
            return new ItemStack(Items.CREEPER_HEAD);
        }
        if (victim instanceof EnderDragon) {
            return new ItemStack(Items.DRAGON_HEAD);
        }
        return ItemStack.EMPTY;
    }
}
