package isensehostility.enchantment_enhancements.enchantment;

import isensehostility.enchantment_enhancements.EnchantmentEnhancementsConfig;
import isensehostility.enchantment_enhancements.handler.CombatHandler;
import isensehostility.enchantment_enhancements.handler.RootHandler;
import isensehostility.enchantment_enhancements.registry.ModEnchantments;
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
        if (target instanceof LivingEntity victim && CombatHandler.meleeLevel(ModEnchantments.PARALYSIS, attacker, victim) > 0) {
            root(attacker, victim);
        }
    }

    /** What a melee hit or a thrown trident with Paralysis does to its target. */
    public static void root(LivingEntity attacker, LivingEntity victim) {
        if (!attacker.level().isClientSide && CombatHandler.canBeRooted(victim)) {
            EnchantmentEnhancementsConfig config = EnchantmentEnhancementsConfig.get();
            RootHandler.root(victim, attacker, config.paralysisTicks, config.paralysisCooldownTicks, false);
        }
    }
}
