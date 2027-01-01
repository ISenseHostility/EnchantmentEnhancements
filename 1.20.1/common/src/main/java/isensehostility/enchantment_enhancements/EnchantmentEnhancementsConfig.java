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
    @Comment("Whether this mod's explosions may break blocks at all. When false, Explosive Tip arrows and Curse of Detonation never break blocks, whatever the two options below say; the explosions still hurt entities.")
    public boolean explosionsBreakBlocks = true;

    @Comment("Whether Explosive Tip arrows break blocks. Players' arrows break blocks like TNT, and mobs' arrows follow the mobGriefing game rule. When false, the explosions still hurt entities.")
    public boolean explosiveTipBreaksBlocks = true;

    @Comment("Whether Curse of Detonation breaks blocks when the cursed item explodes. Follows the mobGriefing game rule. When false, the explosion still hurts entities.")
    public boolean detonationBreaksBlocks = true;

    @Comment("Dodge: chance, in percent per level, to avoid an attack from an entity.")
    public int dodgeChancePerLevel = 15;

    @Comment("Dodge: the highest chance to avoid an attack, in percent, whatever the level.")
    public int dodgeMaxChance = 60;

    @Comment("Reflection: share of the damage taken that is sent back to the attacker and healed, in percent per level. Uses the highest level worn.")
    public int reflectionPercentPerLevel = 25;

    @Comment("Reflection: the highest share sent back, in percent, whatever the level.")
    public int reflectionMaxPercent = 75;

    @Comment("Berserker: at or below half health, melee damage is multiplied by this base plus the per-level value times the level (1.2x, 1.5x and 1.8x by default).")
    public double berserkerBaseMultiplier = 0.9;

    @Comment("Berserker: added to the damage multiplier per level.")
    public double berserkerMultiplierPerLevel = 0.3;

    @Comment("Scared: how long the speed boost lasts after being attacked, in ticks (20 ticks = 1 second).")
    public int scaredSpeedTicks = 160;

    @Comment("Freeze: how long an arrow from a Freeze bow roots and freezes its target, in ticks.")
    public int freezeTicks = 100;

    @Comment("Freeze: how long until the same target can be frozen again, in ticks, counted from when it was last rooted.")
    public int freezeCooldownTicks = 200;

    @Comment("Paralysis: how long a hit roots its target, in ticks.")
    public int paralysisTicks = 30;

    @Comment("Paralysis: how long until the same target can be rooted again, in ticks, counted from when it was last rooted.")
    public int paralysisCooldownTicks = 100;

    @Comment("Dropper: after an attacker drops loot, how long the wearer's attackers drop nothing, in ticks.")
    public int dropperCooldownTicks = 200;

    @Comment("Explosive Tip: explosion power of the arrows, at most 16. A creeper is 3, TNT is 4.")
    public double explosiveTipPower = 2.0;

    @Comment("Curse of Detonation: explosion power is this base plus the per-level value times the level (2, 3 and 4 by default), at most 16.")
    public double detonationBasePower = 1.0;

    @Comment("Curse of Detonation: added to the explosion power per level.")
    public double detonationPowerPerLevel = 1.0;

    @Comment("Curse of Fading: how long hit targets turn invisible, in ticks per level.")
    public int fadingTicksPerLevel = 40;

    @Comment("Curse of Rusting: how often equipped cursed items lose durability, in ticks.")
    public int rustingIntervalTicks = 200;

    @Comment("Curse of Rusting: durability each equipped cursed item loses each time.")
    public int rustingDamage = 1;

    @Comment("Curse of Weighing: movement speed lost while the cursed boots are worn, in percent. 15 is as strong as Slowness I.")
    public int weighingSlowdownPercent = 15;

    @Comment("Sickle: how many blocks around the broken crop are harvested, per level (3x3, 5x5 and 7x7 by default), at most 8.")
    public int sickleRadiusPerLevel = 1;

    @Comment("Timber: how many logs of a tree fall at most, the chopped one included. Looks at 512 logs at most.")
    public int timberMaxLogs = 128;

    @Comment("Deflection: how much of its speed a blocked arrow, fireball or shulker bullet keeps when it flies back, in percent per level, at most 100.")
    public int deflectionSpeedPercentPerLevel = 50;

    @Comment("Sense: how long a mob glows when it starts hunting the wearer, in ticks per level.")
    public int senseGlowTicksPerLevel = 60;

    @Comment("Surefooted: how much shorter Paralysis and Freeze root the wearer, in percent per level.")
    public int surefootedRootReductionPercentPerLevel = 25;

    @Comment("Curse of Butterfingers: chance to drop the cursed item on each hit or mined block, in percent.")
    public double butterfingersDropChancePercent = 1.0;

    @Comment("Curse of Notoriety: how much farther away mobs notice the wearer, in percent.")
    public int notorietyDetectionRangePercent = 50;

    static void register() {
        Balm.getConfig().registerConfig(EnchantmentEnhancementsConfig.class, null);
    }

    /** The options in effect right now. */
    public static EnchantmentEnhancementsConfig get() {
        return Balm.getConfig().getActive(EnchantmentEnhancementsConfig.class);
    }

    /** Whether Explosive Tip arrows may break blocks: both the master switch and its own option. */
    public static boolean explosiveTipBreaksBlocks() {
        EnchantmentEnhancementsConfig config = get();
        return config.explosionsBreakBlocks && config.explosiveTipBreaksBlocks;
    }

    /** Whether Curse of Detonation may break blocks: both the master switch and its own option. */
    public static boolean detonationBreaksBlocks() {
        EnchantmentEnhancementsConfig config = get();
        return config.explosionsBreakBlocks && config.detonationBreaksBlocks;
    }

    /** An explosion power from the options, kept between 0 and 16 so a typo can't level the world. */
    public static float explosionPower(double power) {
        return (float) Math.max(0.0, Math.min(16.0, power));
    }
}
