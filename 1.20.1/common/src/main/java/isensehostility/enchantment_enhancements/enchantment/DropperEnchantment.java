package isensehostility.enchantment_enhancements.enchantment;

import isensehostility.enchantment_enhancements.handler.MobLootHandler;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;

/**
 * Dropper: mobs that hit the wearer drop some of their loot. Level II adds extra items. The drops
 * come from the attacker's Dropper loot table, see {@link MobLootHandler}.
 */
public class DropperEnchantment extends ModEnchantment {
    public DropperEnchantment(Properties properties) {
        super(properties);
    }

    @Override
    public void doPostHurt(LivingEntity user, Entity attacker, int level) {
        if (attacker != null && attacker != user && user.level() instanceof ServerLevel serverLevel) {
            MobLootHandler.dropDropperLoot(serverLevel, attacker, user.getItemBySlot(EquipmentSlot.CHEST));
        }
    }
}
