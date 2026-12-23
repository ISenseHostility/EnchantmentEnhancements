package isensehostility.enchantment_enhancements.enchantment;

import isensehostility.enchantment_enhancements.EnchantmentEnhancementsConfig;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/**
 * Curse of Fading: targets you hit turn invisible for 2 seconds per level (by default).
 */
public class FadingEnchantment extends ModEnchantment {
    public FadingEnchantment(Properties properties) {
        super(properties);
    }

    @Override
    public void doPostAttack(LivingEntity attacker, Entity target, int level) {
        int ticks = EnchantmentEnhancementsConfig.get().fadingTicksPerLevel * level;
        if (!attacker.level().isClientSide && target instanceof LivingEntity living && ticks > 0) {
            living.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, ticks, 0), attacker);
        }
    }
}
