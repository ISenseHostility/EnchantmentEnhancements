package isensehostility.enchantment_enhancements.registry;

import com.mojang.serialization.Codec;
import isensehostility.enchantment_enhancements.effect.AttackerDrops;
import isensehostility.enchantment_enhancements.effect.ExplosionEffect;
import isensehostility.enchantment_enhancements.effect.LowHealthDamage;
import isensehostility.enchantment_enhancements.effect.RootEffect;
import net.blay09.mods.balm.core.BalmRegistrars;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.enchantment.ConditionalEffect;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;
import net.minecraft.world.level.storage.loot.Validatable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

import java.util.List;

/**
 * The mod's enchantment effect component types and entity effect types, used in the
 * {@code effects} of the enchantment JSON files like the vanilla ones. They move the strengths
 * that used to be hard-coded (Dodge chance, Reflection share, Berserker multiplier, explosion power)
 * into the data, so a datapack can change them.
 * <p>
 * Conditional components are evaluated with the {@code minecraft:enchanted_damage} loot context,
 * like {@code minecraft:damage_protection}: {@code this} is the entity that is hurt, and
 * {@code attacker} and {@code direct_attacker} are the entities that hurt it.
 */
public final class ModEffects {
    /**
     * {@code enchantment_enhancements:dodge_chance}: chance (0 to 1) to avoid an attack from an
     * entity. The values of every worn enchantment are added up, like damage protection.
     */
    public static final DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>> DODGE_CHANCE = conditional(EnchantmentValueEffect.CODEC);

    /**
     * {@code enchantment_enhancements:damage_reflection}: share (0 to 1) of the damage a player
     * takes that is dealt back to the attacker as thorns damage and healed. Only the highest item counts.
     */
    public static final DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>> DAMAGE_REFLECTION = conditional(EnchantmentValueEffect.CODEC);

    /** {@code enchantment_enhancements:low_health_damage}: changes the damage of player melee hits while the attacker is low on health. */
    public static final DataComponentType<List<ConditionalEffect<LowHealthDamage>>> LOW_HEALTH_DAMAGE = conditional(LowHealthDamage.CODEC);

    /** {@code enchantment_enhancements:attacker_drops}: entities that hurt the wearer drop loot from their Dropper loot table. */
    public static final DataComponentType<List<ConditionalEffect<AttackerDrops>>> ATTACKER_DROPS = conditional(AttackerDrops.CODEC);

    /** {@code enchantment_enhancements:projectile_explosion}: arrows shot from the item explode when they hit something. */
    public static final DataComponentType<ExplosionEffect> PROJECTILE_EXPLOSION = DataComponentType.<ExplosionEffect>builder().persistent(ExplosionEffect.CODEC).build();

    /** {@code enchantment_enhancements:despawn_explosion}: the item explodes when it despawns as a dropped item. */
    public static final DataComponentType<ExplosionEffect> DESPAWN_EXPLOSION = DataComponentType.<ExplosionEffect>builder().persistent(ExplosionEffect.CODEC).build();

    private ModEffects() {
    }

    private static <T> DataComponentType<List<ConditionalEffect<T>>> conditional(Codec<T> codec) {
        return DataComponentType.<List<ConditionalEffect<T>>>builder()
                .persistent(ConditionalEffect.codec(codec).listOf().validate(Validatable.listValidatorForContext(LootContextParamSets.ENCHANTED_DAMAGE)))
                .build();
    }

    public static void register(BalmRegistrars registrars) {
        registrars.registrar(Registries.ENCHANTMENT_EFFECT_COMPONENT_TYPE, registrar -> {
            registrar.register("dodge_chance", id -> DODGE_CHANCE);
            registrar.register("damage_reflection", id -> DAMAGE_REFLECTION);
            registrar.register("low_health_damage", id -> LOW_HEALTH_DAMAGE);
            registrar.register("attacker_drops", id -> ATTACKER_DROPS);
            registrar.register("projectile_explosion", id -> PROJECTILE_EXPLOSION);
            registrar.register("despawn_explosion", id -> DESPAWN_EXPLOSION);
        });
        registrars.registrar(Registries.ENCHANTMENT_ENTITY_EFFECT_TYPE, registrar -> registrar.register("root", id -> RootEffect.CODEC));
    }
}
