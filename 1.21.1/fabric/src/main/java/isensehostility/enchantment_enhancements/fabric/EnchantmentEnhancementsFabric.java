package isensehostility.enchantment_enhancements.fabric;

import isensehostility.enchantment_enhancements.EnchantmentEnhancements;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.EmptyLoadContext;
import net.fabricmc.api.ModInitializer;

public class EnchantmentEnhancementsFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        Balm.initializeMod(EnchantmentEnhancements.MOD_ID, EmptyLoadContext.INSTANCE, registrars -> EnchantmentEnhancements.initialize());
    }
}
