package isensehostility.enchantment_enhancements.effect;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.enchantment.LevelBasedValue;

/**
 * Value of {@code enchantment_enhancements:attacker_drops} (Dropper). The loot comes from the
 * {@code enchantment_enhancements:dropper/<namespace>/<entity>} loot tables.
 *
 * @param cooldown seconds after a drop during which the wearer's attackers drop nothing
 */
public record AttackerDrops(LevelBasedValue cooldown) {
    public static final Codec<AttackerDrops> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            LevelBasedValue.CODEC.optionalFieldOf("cooldown", LevelBasedValue.constant(0.0F)).forGetter(AttackerDrops::cooldown)
    ).apply(instance, AttackerDrops::new));
}
