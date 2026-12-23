package isensehostility.enchantment_enhancements.enchantment;

import isensehostility.enchantment_enhancements.handler.CombatHandler;
import isensehostility.enchantment_enhancements.handler.MobLootHandler;

/**
 * Dropper: mobs that hit the wearer drop some of their loot, at most once every 10 seconds (by
 * default) per wearer. Level II adds extra items. The drops come from the attacker's Dropper loot table, see
 * {@link MobLootHandler}. Handled in {@link CombatHandler#afterDamageTaken}, so every hit from an
 * attacker counts, not only the melee hits and arrows {@code doPostHurt} sees.
 */
public class DropperEnchantment extends ModEnchantment {
    public DropperEnchantment(Properties properties) {
        super(properties);
    }
}
