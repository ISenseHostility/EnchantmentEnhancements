package isensehostility.enchantment_enhancements.effect;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import isensehostility.enchantment_enhancements.handler.RootHandler;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;

/**
 * {@code enchantment_enhancements:root} (Paralysis and Freeze): stops the target from moving.
 *
 * @param duration seconds the target can't move
 * @param cooldown seconds, counted from the moment a target was last rooted, during which this
 *                 effect does nothing to it. Stops a target from being kept rooted hit after hit.
 * @param frost    the target also freezes, as in powder snow: it shakes, and a player sees the
 *                 frost overlay. It takes no freezing damage from it.
 */
public record RootEffect(LevelBasedValue duration, LevelBasedValue cooldown, boolean frost) implements EnchantmentEntityEffect {
    public static final MapCodec<RootEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            LevelBasedValue.CODEC.fieldOf("duration").forGetter(RootEffect::duration),
            LevelBasedValue.CODEC.optionalFieldOf("cooldown", LevelBasedValue.constant(0.0F)).forGetter(RootEffect::cooldown),
            Codec.BOOL.optionalFieldOf("frost", false).forGetter(RootEffect::frost)
    ).apply(instance, RootEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 position) {
        if (entity instanceof LivingEntity target) {
            RootHandler.root(target, item.owner(), ticks(duration, enchantmentLevel), ticks(cooldown, enchantmentLevel), frost);
        }
    }

    private static int ticks(LevelBasedValue seconds, int level) {
        return Math.max(0, Math.round(seconds.calculate(level) * 20.0F));
    }

    @Override
    public MapCodec<RootEffect> codec() {
        return CODEC;
    }
}
