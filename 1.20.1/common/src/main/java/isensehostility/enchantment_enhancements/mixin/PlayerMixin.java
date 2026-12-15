package isensehostility.enchantment_enhancements.mixin;

import isensehostility.enchantment_enhancements.handler.CombatHandler;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Player overrides actuallyHurt without calling super, so it needs its own hooks. See {@link LivingEntityMixin}. */
@Mixin(Player.class)
public abstract class PlayerMixin {
    @Unique
    private float enchantmentEnhancements$playerDamageTaken;

    @Inject(method = "actuallyHurt", at = @At("HEAD"))
    private void enchantmentEnhancements$resetDamage(DamageSource source, float amount, CallbackInfo ci) {
        enchantmentEnhancements$playerDamageTaken = 0;
    }

    @ModifyVariable(method = "actuallyHurt", argsOnly = true,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getAbsorptionAmount()F", ordinal = 0))
    private float enchantmentEnhancements$captureDamage(float amount) {
        enchantmentEnhancements$playerDamageTaken = amount;
        return amount;
    }

    // Every return, so hits fully soaked by absorption hearts still count; returns taken before
    // the capture point (invulnerable, cancelled by the loader) see 0 and are ignored.
    @Inject(method = "actuallyHurt", at = @At("RETURN"))
    private void enchantmentEnhancements$afterDamage(DamageSource source, float amount, CallbackInfo ci) {
        CombatHandler.afterDamageTaken((Player) (Object) this, source, enchantmentEnhancements$playerDamageTaken);
    }
}
