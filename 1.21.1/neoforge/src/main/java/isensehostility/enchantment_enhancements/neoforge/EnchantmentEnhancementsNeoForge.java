package isensehostility.enchantment_enhancements.neoforge;

import isensehostility.enchantment_enhancements.EnchantmentEnhancements;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.neoforge.NeoForgeLoadContext;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(EnchantmentEnhancements.MOD_ID)
public class EnchantmentEnhancementsNeoForge {
    public EnchantmentEnhancementsNeoForge(IEventBus modEventBus) {
        Balm.initializeMod(EnchantmentEnhancements.MOD_ID, new NeoForgeLoadContext(modEventBus), registrars -> EnchantmentEnhancements.initialize());
    }
}
