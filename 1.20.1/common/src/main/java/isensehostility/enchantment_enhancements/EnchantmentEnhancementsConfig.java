package isensehostility.enchantment_enhancements;

import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.config.BalmConfigData;
import net.blay09.mods.balm.api.config.Comment;
import net.blay09.mods.balm.api.config.Config;

/**
 * The server config, {@code config/enchantment_enhancements-common.toml}. Every option defaults to
 * the mod's normal behaviour, so the file can be left alone.
 */
// The config API that every Balm 7 release has. Newer releases deprecate it but still read it.
@SuppressWarnings("deprecation")
@Config(EnchantmentEnhancements.MOD_ID)
public class EnchantmentEnhancementsConfig implements BalmConfigData {
    @Comment("Whether Explosive Tip arrows and Curse of Detonation break blocks. When true, players' Explosive Tip arrows break blocks like TNT, and mobs' arrows and Curse of Detonation follow the mobGriefing game rule. When false, the explosions still hurt entities but never break blocks.")
    public boolean explosionsBreakBlocks = true;

    static void register() {
        Balm.getConfig().registerConfig(EnchantmentEnhancementsConfig.class, null);
    }

    private static EnchantmentEnhancementsConfig active() {
        return Balm.getConfig().getActive(EnchantmentEnhancementsConfig.class);
    }

    public static boolean explosionsBreakBlocks() {
        return active().explosionsBreakBlocks;
    }
}
