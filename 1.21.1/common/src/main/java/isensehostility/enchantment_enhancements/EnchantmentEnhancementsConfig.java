package isensehostility.enchantment_enhancements;

import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.config.reflection.Comment;
import net.blay09.mods.balm.api.config.reflection.Config;

/**
 * The server config, {@code config/enchantment_enhancements-common.toml}. Every option defaults to
 * the mod's normal behaviour, so the file can be left alone.
 */
@Config(EnchantmentEnhancements.MOD_ID)
public class EnchantmentEnhancementsConfig {
    @Comment("Whether Explosive Tip arrows and Curse of Detonation break blocks. When true, players' Explosive Tip arrows break blocks like TNT, and mobs' arrows and Curse of Detonation follow the mobGriefing game rule. When false, the explosions still hurt entities but never break blocks.")
    public boolean explosionsBreakBlocks = true;

    static void register() {
        Balm.getConfig().registerConfig(EnchantmentEnhancementsConfig.class);
    }

    private static EnchantmentEnhancementsConfig active() {
        return Balm.getConfig().getActiveConfig(EnchantmentEnhancementsConfig.class);
    }

    public static boolean explosionsBreakBlocks() {
        return active().explosionsBreakBlocks;
    }
}
