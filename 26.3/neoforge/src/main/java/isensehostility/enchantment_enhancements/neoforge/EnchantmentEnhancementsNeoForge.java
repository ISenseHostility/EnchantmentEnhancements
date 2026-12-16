package isensehostility.enchantment_enhancements.neoforge;

import isensehostility.enchantment_enhancements.EnchantmentEnhancements;
import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.neoforge.platform.runtime.NeoForgeLoadContext;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

@Mod(EnchantmentEnhancements.MOD_ID)
public class EnchantmentEnhancementsNeoForge {
    public EnchantmentEnhancementsNeoForge(ModContainer modContainer, IEventBus modEventBus) {
        Balm.initializeMod(EnchantmentEnhancements.MOD_ID, new NeoForgeLoadContext(modContainer, modEventBus), registrars -> EnchantmentEnhancements.initialize());
    }
}
