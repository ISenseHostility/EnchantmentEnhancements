package isensehostility.enchantment_enhancements.forge;

import isensehostility.enchantment_enhancements.EnchantmentEnhancements;
import net.blay09.mods.balm.api.Balm;
import net.minecraftforge.fml.common.Mod;

@Mod(EnchantmentEnhancements.MOD_ID)
public class EnchantmentEnhancementsForge {
    public EnchantmentEnhancementsForge() {
        Balm.initialize(EnchantmentEnhancements.MOD_ID, EnchantmentEnhancements::initialize);
    }
}
