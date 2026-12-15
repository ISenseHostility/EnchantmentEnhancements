package isensehostility.enchantment_enhancements.fabric;

import isensehostility.enchantment_enhancements.EnchantmentEnhancements;
import net.blay09.mods.balm.api.Balm;
import net.fabricmc.api.ModInitializer;

public class EnchantmentEnhancementsFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        Balm.initialize(EnchantmentEnhancements.MOD_ID, EnchantmentEnhancements::initialize);
    }
}
