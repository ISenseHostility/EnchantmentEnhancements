package isensehostility.enchantment_enhancements.effect;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;

/**
 * Value of {@code enchantment_enhancements:low_health_damage} (Berserker).
 *
 * @param healthThreshold the effect applies while the attacker's health is at or below this share of its maximum health
 * @param damage          changes the damage of the hit, for example {@code minecraft:multiply}
 */
public record LowHealthDamage(float healthThreshold, EnchantmentValueEffect damage) {
    public static final Codec<LowHealthDamage> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.floatRange(0.0F, 1.0F).optionalFieldOf("health_threshold", 0.5F).forGetter(LowHealthDamage::healthThreshold),
            EnchantmentValueEffect.CODEC.fieldOf("damage").forGetter(LowHealthDamage::damage)
    ).apply(instance, LowHealthDamage::new));
}
