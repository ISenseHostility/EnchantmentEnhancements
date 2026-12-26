package isensehostility.enchantment_enhancements.handler;

import isensehostility.enchantment_enhancements.effect.EquipmentEffects;
import isensehostility.enchantment_enhancements.registry.ModEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

/**
 * Sense and Curse of Notoriety, both about the mobs that hunt a player.
 */
public final class MobTargetHandler {
    private MobTargetHandler() {
    }

    /** Sense: a mob that starts hunting a player who wears it glows for a few seconds. */
    public static void onNewTarget(Mob mob, LivingEntity target) {
        if (!(target instanceof Player)) {
            return;
        }
        int ticks = Math.round(EquipmentEffects.highestValue(target, ModEffects.REVEAL_HUNTERS) * 20.0F);
        if (ticks > 0) {
            mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, ticks, 0, false, false), target);
        }
    }

    /**
     * Curse of Notoriety: how much farther away mobs notice the target and keep hunting it, as a
     * factor for the distance. 1 without the curse.
     */
    public static double detectionRange(@Nullable LivingEntity target) {
        return target == null ? 1.0 : 1.0 + EquipmentEffects.highestValue(target, ModEffects.EXTRA_DETECTION_RANGE);
    }
}
