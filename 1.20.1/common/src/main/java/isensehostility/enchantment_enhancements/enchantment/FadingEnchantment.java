package isensehostility.enchantment_enhancements.enchantment;

import isensehostility.enchantment_enhancements.EnchantmentEnhancementsConfig;
import isensehostility.enchantment_enhancements.handler.CombatHandler;
import isensehostility.enchantment_enhancements.registry.ModEnchantments;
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
        if (target instanceof LivingEntity victim) {
            hide(attacker, victim, CombatHandler.meleeLevel(ModEnchantments.FADING, attacker, victim));
        }
    }

    /** What a melee hit or a thrown trident with Curse of Fading does to its target. */
    public static void hide(LivingEntity attacker, LivingEntity victim, int level) {
        int ticks = EnchantmentEnhancementsConfig.get().fadingTicksPerLevel * level;
        if (!attacker.level().isClientSide && ticks > 0) {
            victim.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, ticks, 0), attacker);
        }
    }
}
