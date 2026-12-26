package isensehostility.enchantment_enhancements.registry;

import isensehostility.enchantment_enhancements.EnchantmentEnhancements;
import isensehostility.enchantment_enhancements.effect.RootedMobEffect;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.DeferredObject;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;

public final class ModEffects {
    /**
     * The Rooted mob effect that Paralysis and Freeze give: the entity can't move itself (see
     * {@link RootedMobEffect}).
     */
    public static DeferredObject<MobEffect> ROOTED;

    /** Played when Dodge avoids an attack. See {@code sounds.json}. */
    public static DeferredObject<SoundEvent> DODGE_SOUND;

    private ModEffects() {
    }

    public static void initialize() {
        ROOTED = Balm.getRegistries().register(BuiltInRegistries.MOB_EFFECT, id -> new RootedMobEffect(), EnchantmentEnhancements.id("rooted"));
        DODGE_SOUND = Balm.getRegistries().register(BuiltInRegistries.SOUND_EVENT, SoundEvent::createVariableRangeEvent, EnchantmentEnhancements.id("enchantment.dodge"));
    }
}
