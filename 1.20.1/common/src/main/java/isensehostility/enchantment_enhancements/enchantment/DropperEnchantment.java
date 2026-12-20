package isensehostility.enchantment_enhancements.enchantment;

import isensehostility.enchantment_enhancements.handler.CombatHandler;
import isensehostility.enchantment_enhancements.handler.MobLootHandler;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/**
 * Dropper: mobs that hit the wearer drop some of their loot, at most once every 10 seconds per
 * wearer. Level II adds extra items. The drops come from the attacker's Dropper loot table, see
 * {@link MobLootHandler}.
 */
public class DropperEnchantment extends ModEnchantment {
    public DropperEnchantment(Properties properties) {
        super(properties);
    }

    @Override
    public void doPostHurt(LivingEntity user, Entity attacker, int level) {
        CombatHandler.dropAttackerLoot(user, attacker);
    }
}
