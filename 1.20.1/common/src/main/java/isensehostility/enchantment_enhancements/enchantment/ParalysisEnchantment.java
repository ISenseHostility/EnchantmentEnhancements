package isensehostility.enchantment_enhancements.enchantment;

import isensehostility.enchantment_enhancements.EnchantmentEnhancementsConfig;
import isensehostility.enchantment_enhancements.handler.CombatHandler;
import isensehostility.enchantment_enhancements.handler.RootHandler;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/**
 * Paralysis: hits root the target in place for 1.5 seconds, at most once every 5 seconds per
 * target, so it can't stun-lock. Bosses can't be rooted.
 */
public class ParalysisEnchantment extends ModEnchantment {
    public ParalysisEnchantment(Properties properties) {
        super(properties);
    }

    @Override
    public void doPostAttack(LivingEntity attacker, Entity target, int level) {
        if (!attacker.level().isClientSide && target instanceof LivingEntity living && CombatHandler.canBeRooted(living)) {
            EnchantmentEnhancementsConfig config = EnchantmentEnhancementsConfig.get();
            RootHandler.root(living, attacker, config.paralysisTicks, config.paralysisCooldownTicks, false);
        }
    }
}
