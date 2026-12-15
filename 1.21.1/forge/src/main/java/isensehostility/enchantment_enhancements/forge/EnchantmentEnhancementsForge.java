package isensehostility.enchantment_enhancements.forge;

import isensehostility.enchantment_enhancements.EnchantmentEnhancements;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.forge.ForgeLoadContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(EnchantmentEnhancements.MOD_ID)
public class EnchantmentEnhancementsForge {
    public EnchantmentEnhancementsForge(FMLJavaModLoadingContext context) {
        Balm.initializeMod(EnchantmentEnhancements.MOD_ID, new ForgeLoadContext(context.getModEventBus()), registrars -> EnchantmentEnhancements.initialize());
    }
}
