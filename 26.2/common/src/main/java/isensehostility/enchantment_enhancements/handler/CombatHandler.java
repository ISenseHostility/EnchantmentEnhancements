package isensehostility.enchantment_enhancements.handler;

import isensehostility.enchantment_enhancements.registry.ModEnchantments;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.polarbear.PolarBear;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.cubemob.MagmaCube;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.cubemob.Slime;
import net.minecraft.world.entity.monster.Zoglin;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ResolvableProfile;

import java.util.List;
import java.util.function.Predicate;

/**
 * Damage related enchantments that the vanilla enchantment effect system cannot express. Called
 * from {@code LivingEntityMixin} and {@code PlayerMixin} so the behaviour is identical on every loader.
 */
public final class CombatHandler {
    public static final int DODGE_CHANCE_PER_LEVEL = 15;
    public static final float BERSERKER_BASE_MULTIPLIER = 0.9F;
    public static final float BERSERKER_MULTIPLIER_PER_LEVEL = 0.3F;
    public static final float REFLECTION_PER_LEVEL = 0.25F;
    public static final int BEHEADING_HEAD_CHANCE_PER_LEVEL = 20;
    public static final int BEHEADING_WITHER_SKULL_CHANCE_PER_LEVEL = 3;
    public static final int BEHEADING_DRAGON_HEAD_BASE_CHANCE = 25;
    public static final int BEHEADING_DRAGON_HEAD_CHANCE_PER_LEVEL = 25;

    /** Dropper: checked in order, first match wins, so subclasses (zombified piglin, magma cube, ...) come first. */
    private static final List<DropRule> DROPPER_RULES = List.of(
            new DropRule(ZombifiedPiglin.class::isInstance, List.of(Items.ROTTEN_FLESH), List.of(Items.ROTTEN_FLESH, Items.GOLD_NUGGET)),
            new DropRule(Zombie.class::isInstance, List.of(Items.ROTTEN_FLESH), List.of(Items.ROTTEN_FLESH)),
            new DropRule(Zoglin.class::isInstance, List.of(Items.ROTTEN_FLESH), List.of(Items.ROTTEN_FLESH, Items.LEATHER)),
            new DropRule(Spider.class::isInstance, List.of(Items.STRING), List.of(Items.STRING, Items.SPIDER_EYE)),
            new DropRule(WitherSkeleton.class::isInstance, List.of(), List.of(Items.COAL)),
            new DropRule(AbstractSkeleton.class::isInstance, List.of(Items.BONE), List.of(Items.BONE, Items.ARROW)),
            new DropRule(EnderMan.class::isInstance, List.of(Items.ENDER_PEARL), List.of(Items.ENDER_PEARL)),
            new DropRule(MagmaCube.class::isInstance, List.of(Items.MAGMA_CREAM), List.of(Items.MAGMA_CREAM)),
            new DropRule(Slime.class::isInstance, List.of(Items.SLIME_BALL), List.of(Items.SLIME_BALL)),
            new DropRule(IronGolem.class::isInstance, List.of(Items.POPPY), List.of(Items.IRON_INGOT, Items.POPPY)),
            new DropRule(PolarBear.class::isInstance, List.of(Items.COD), List.of(Items.COD)),
            new DropRule(Hoglin.class::isInstance, List.of(Items.PORKCHOP), List.of(Items.PORKCHOP, Items.LEATHER)),
            new DropRule(Phantom.class::isInstance, List.of(Items.PHANTOM_MEMBRANE), List.of(Items.PHANTOM_MEMBRANE))
    );

    private CombatHandler() {
    }

    /**
     * Dodge: 15% chance per level, from the leggings, to avoid an attack. Runs at the start of
     * {@code hurtServer}, so a dodged hit has no knockback, red flash or invulnerability frames.
     * Only attacks from an entity can be dodged; falling, fire, the void and /kill cannot.
     */
    public static boolean tryDodge(LivingEntity victim, ServerLevel level, DamageSource source) {
        if (source.getEntity() == null || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                || victim.isInvulnerableTo(level, source) || victim.isDeadOrDying()) {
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
        if (amount <= 0 || !source.is(DamageTypes.PLAYER_ATTACK)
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
    public static void afterDamageTaken(LivingEntity victim, ServerLevel level, DamageSource source, float dealt) {
        if (dealt <= 0 || !(source.getEntity() instanceof LivingEntity attacker) || attacker == victim) {
            return;
        }

        // Dropper: attackers drop some of their loot when they hit the wearer.
        int dropper = ModEnchantments.level(ModEnchantments.DROPPER, victim, EquipmentSlot.CHEST);
        if (dropper > 0) {
            dropFromAttacker(level, attacker, dropper);
        }

        // Reflection: send part of the damage back and heal for the same amount. Uses the highest
        // level worn (not the sum), and never reflects thorns damage so two wearers can't ping-pong.
        if (victim instanceof Player player && !source.is(DamageTypes.THORNS)) {
            int reflection = ModEnchantments.highestLevel(ModEnchantments.REFLECTION, player);
            if (reflection > 0) {
                float reflected = dealt * REFLECTION_PER_LEVEL * reflection;
                attacker.hurtServer(level, player.damageSources().thorns(player), reflected);
                player.heal(reflected);
            }
        }
    }

    private static void dropFromAttacker(ServerLevel level, Entity attacker, int enchantmentLevel) {
        for (DropRule rule : DROPPER_RULES) {
            if (rule.matches().test(attacker)) {
                for (Item item : enchantmentLevel >= 2 ? rule.levelTwo() : rule.levelOne()) {
                    attacker.spawnAtLocation(level, new ItemStack(item));
                }
                return;
            }
        }
    }

    /**
     * Beheading: called when a living entity drops its death loot (after totems had their chance).
     */
    public static void onDropDeathLoot(LivingEntity victim, ServerLevel level, DamageSource source) {
        if (!source.is(DamageTypes.PLAYER_ATTACK) || !(source.getEntity() instanceof Player player)) {
            return;
        }
        int beheading = ModEnchantments.level(player.level(), ModEnchantments.BEHEADING, player.getMainHandItem());
        if (beheading <= 0) {
            return;
        }
        ItemStack head = headOf(victim);
        if (!head.isEmpty() && victim.getRandom().nextInt(100) < headChance(victim, beheading)) {
            victim.spawnAtLocation(level, head);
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
            head.set(DataComponents.PROFILE, ResolvableProfile.createResolved(player.getGameProfile()));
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

    private record DropRule(Predicate<Entity> matches, List<Item> levelOne, List<Item> levelTwo) {
    }
}
