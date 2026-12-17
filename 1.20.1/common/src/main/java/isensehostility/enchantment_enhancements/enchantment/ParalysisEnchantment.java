package isensehostility.enchantment_enhancements.enchantment;

import isensehostility.enchantment_enhancements.handler.CombatHandler;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/**
 * Paralysis: hits root the target in place for 1.5 seconds. Bosses can't be rooted.
 */
public class ParalysisEnchantment extends ModEnchantment {
    public static final int DURATION_TICKS = 30;
    public static final int SLOWNESS_AMPLIFIER = 30;

    public ParalysisEnchantment(Properties properties) {
        super(properties);
    }

    @Override
    public void doPostAttack(LivingEntity attacker, Entity target, int level) {
        if (!attacker.level().isClientSide && target instanceof LivingEntity living && CombatHandler.canBeRooted(living)) {
            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, DURATION_TICKS, SLOWNESS_AMPLIFIER), attacker);
        }
    }
}
