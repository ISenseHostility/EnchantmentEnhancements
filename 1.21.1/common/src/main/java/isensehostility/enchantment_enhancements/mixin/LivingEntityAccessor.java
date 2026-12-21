package isensehostility.enchantment_enhancements.mixin;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The damage of the hit that started an entity's hurt cooldown, which Dodge compares against. */
@Mixin(LivingEntity.class)
public interface LivingEntityAccessor {
    @Accessor("lastHurt")
    float enchantmentEnhancements$getLastHurt();
}
