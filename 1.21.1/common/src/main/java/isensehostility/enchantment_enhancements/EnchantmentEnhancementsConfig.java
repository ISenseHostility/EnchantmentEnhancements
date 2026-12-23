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
    @Comment("Whether this mod's explosions may break blocks at all. When false, Explosive Tip arrows and Curse of Detonation never break blocks, whatever the two options below say; the explosions still hurt entities.")
    public boolean explosionsBreakBlocks = true;

    @Comment("Whether Explosive Tip arrows break blocks. Players' arrows break blocks like TNT, and mobs' arrows follow the mobGriefing game rule. When false, the explosions still hurt entities.")
    public boolean explosiveTipBreaksBlocks = true;

    @Comment("Whether Curse of Detonation breaks blocks when the cursed item explodes. Follows the mobGriefing game rule. When false, the explosion still hurts entities.")
    public boolean detonationBreaksBlocks = true;

    static void register() {
        Balm.getConfig().registerConfig(EnchantmentEnhancementsConfig.class);
    }

    private static EnchantmentEnhancementsConfig active() {
        return Balm.getConfig().getActiveConfig(EnchantmentEnhancementsConfig.class);
    }

    /** Whether Explosive Tip arrows may break blocks: both the master switch and its own option. */
    public static boolean explosiveTipBreaksBlocks() {
        EnchantmentEnhancementsConfig config = active();
        return config.explosionsBreakBlocks && config.explosiveTipBreaksBlocks;
    }

    /** Whether Curse of Detonation may break blocks: both the master switch and its own option. */
    public static boolean detonationBreaksBlocks() {
        EnchantmentEnhancementsConfig config = active();
        return config.explosionsBreakBlocks && config.detonationBreaksBlocks;
    }
}
