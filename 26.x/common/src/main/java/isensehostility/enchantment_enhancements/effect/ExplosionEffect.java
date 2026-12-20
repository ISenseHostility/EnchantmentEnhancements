package isensehostility.enchantment_enhancements.effect;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.enchantment.LevelBasedValue;

/**
 * Value of {@code enchantment_enhancements:projectile_explosion} (Explosive Tip) and
 * {@code enchantment_enhancements:despawn_explosion} (Curse of Detonation).
 *
 * @param power explosion power, as for TNT (4) or a creeper (3)
 */
public record ExplosionEffect(LevelBasedValue power) {
    public static final Codec<ExplosionEffect> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            LevelBasedValue.CODEC.fieldOf("power").forGetter(ExplosionEffect::power)
    ).apply(instance, ExplosionEffect::new));
}
