package isensehostility.enchantment_enhancements.fabric;

import isensehostility.enchantment_enhancements.EnchantmentEnhancements;
import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.fabric.platform.runtime.FabricLoadContext;
import net.fabricmc.api.ModInitializer;

public class EnchantmentEnhancementsFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        Balm.initializeMod(EnchantmentEnhancements.MOD_ID, FabricLoadContext.INSTANCE, registrars -> EnchantmentEnhancements.initialize());
    }
}
