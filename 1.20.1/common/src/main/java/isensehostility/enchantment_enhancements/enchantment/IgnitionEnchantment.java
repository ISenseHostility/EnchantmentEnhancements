package isensehostility.enchantment_enhancements.enchantment;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/**
 * Curse of Ignition: when the wearer is hit, both the wearer and the attacker catch fire
 * for 2/3/4 seconds.
 */
public class IgnitionEnchantment extends ModEnchantment {
    public IgnitionEnchantment(Properties properties) {
        super(properties);
    }

    public static int fireTicks(int level) {
        return 20 + 20 * level;
    }

    @Override
    public void doPostHurt(LivingEntity user, Entity attacker, int level) {
        if (user.level().isClientSide) {
            return;
        }
        int ticks = fireTicks(level);
        igniteAtLeast(user, ticks);
        if (attacker != null && attacker != user) {
            igniteAtLeast(attacker, ticks);
        }
    }

    /** Never shortens fire that is already burning longer. */
    private static void igniteAtLeast(Entity entity, int ticks) {
        if (entity.getRemainingFireTicks() < ticks) {
            entity.setRemainingFireTicks(ticks);
        }
    }
}
