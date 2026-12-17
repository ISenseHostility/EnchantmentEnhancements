package isensehostility.enchantment_enhancements.handler;

import isensehostility.enchantment_enhancements.registry.ModEnchantments;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Damage related enchantments that the vanilla enchantment effect system cannot express. Called
 * from {@code LivingEntityMixin} and {@code PlayerMixin} so the behaviour is identical on every loader.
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

    private CombatHandler() {
    }

    public static int dodgeChance(int level) {
        return Math.min(DODGE_MAX_CHANCE, DODGE_CHANCE_PER_LEVEL * level);
    }

    public static float reflectionShare(int level) {
        return Math.min(REFLECTION_MAX, REFLECTION_PER_LEVEL * level);
    }

    /**
     * Dodge: 15% chance per level, from the leggings, to avoid an attack (at most 60%). Runs at the
     * start of {@code hurt}, so a dodged hit has no knockback, red flash or invulnerability frames.
     * Only attacks from an entity can be dodged; falling, fire, the void and /kill cannot.
     */
    public static boolean tryDodge(LivingEntity victim, DamageSource source) {
        if (!(victim.level() instanceof ServerLevel level) || source.getEntity() == null
                || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || victim.isInvulnerableTo(source) || victim.isDeadOrDying()) {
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
     * Berserker: melee hits from a player at or below half health deal 1.2x / 1.5x / 1.8x damage.
     * Reads {@code #minecraft:is_player_attack}, so mods that add their own player melee damage
     * types to that tag are covered too.
     */
    public static float modifyIncomingDamage(LivingEntity victim, DamageSource source, float amount) {
        if (amount <= 0 || victim.level().isClientSide || !source.is(DamageTypeTags.IS_PLAYER_ATTACK)
                || !(source.getEntity() instanceof Player player) || player.getHealth() > player.getMaxHealth() / 2) {
            return amount;
        }
        int berserker = ModEnchantments.level(player.level(), ModEnchantments.BERSERKER, player.getMainHandItem());
        if (berserker <= 0) {
            return amount;
        }
        return amount * (BERSERKER_BASE_MULTIPLIER + BERSERKER_MULTIPLIER_PER_LEVEL * berserker);
    }

    /**
     * Runs after damage has been applied ({@code actuallyHurt}). {@code dealt} is the health and
     * absorption the victim lost, so it is the damage after armor and protection.
     */
    public static void afterDamageTaken(LivingEntity victim, DamageSource source, float dealt) {
        if (dealt <= 0 || !(victim.level() instanceof ServerLevel level)
                || !(source.getEntity() instanceof LivingEntity attacker) || attacker == victim) {
            return;
        }

        // Dropper: attackers drop some of their loot when they hit the wearer.
        ItemStack chestplate = victim.getItemBySlot(EquipmentSlot.CHEST);
        if (ModEnchantments.level(level, ModEnchantments.DROPPER, chestplate) > 0) {
            MobLootHandler.dropDropperLoot(level, attacker, chestplate);
        }

        // Reflection: send part of the damage back and heal for the same amount. Uses the highest
        // level worn (not the sum), and never reflects thorns damage so two wearers can't ping-pong.
        if (victim instanceof Player player && !source.is(DamageTypes.THORNS)) {
            int reflection = ModEnchantments.highestLevel(ModEnchantments.REFLECTION, player);
            if (reflection > 0) {
                float reflected = dealt * reflectionShare(reflection);
                attacker.hurt(player.damageSources().thorns(player), reflected);
                player.heal(reflected);
            }
        }
    }

    /**
     * Beheading: called where the victim drops its loot table, so it follows the same rules as the
     * normal loot (the mob drops game rule, mobs that never drop loot, and the loaders' drop events).
     */
    public static void onDropDeathLoot(LivingEntity victim, ServerLevel level, DamageSource source) {
        if (!source.is(DamageTypeTags.IS_PLAYER_ATTACK) || !(source.getEntity() instanceof Player player)) {
            return;
        }
        if (ModEnchantments.level(level, ModEnchantments.BEHEADING, player.getMainHandItem()) > 0) {
            MobLootHandler.dropBeheadingLoot(victim, level, source, player);
        }
    }
}
