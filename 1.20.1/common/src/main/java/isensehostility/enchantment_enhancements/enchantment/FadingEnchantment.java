package isensehostility.enchantment_enhancements.enchantment;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/**
 * Curse of Fading: targets you hit turn invisible for 2 seconds per level.
 */
public class FadingEnchantment extends ModEnchantment {
    public static final int INVISIBILITY_TICKS_PER_LEVEL = 40;

    public FadingEnchantment(Properties properties) {
        super(properties);
    }

    @Override
    public void doPostAttack(LivingEntity attacker, Entity target, int level) {
        if (!attacker.level().isClientSide && target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, INVISIBILITY_TICKS_PER_LEVEL * level, 0), attacker);
        }
    }
}
