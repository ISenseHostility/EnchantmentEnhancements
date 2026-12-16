package isensehostility.enchantment_enhancements.mixin;

import isensehostility.enchantment_enhancements.handler.CombatHandler;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Player overrides actuallyHurt without calling super, so it needs its own hooks. See {@link LivingEntityMixin}. */
@Mixin(Player.class)
public abstract class PlayerMixin {
    @Unique
    private float enchantmentEnhancements$playerHealthBeforeDamage;

    @Inject(method = "actuallyHurt", at = @At("HEAD"))
    private void enchantmentEnhancements$beforeDamage(ServerLevel level, DamageSource source, float amount, CallbackInfo ci) {
        Player self = (Player) (Object) this;
        enchantmentEnhancements$playerHealthBeforeDamage = self.getHealth() + self.getAbsorptionAmount();
    }

    @Inject(method = "actuallyHurt", at = @At("RETURN"))
    private void enchantmentEnhancements$afterDamage(ServerLevel level, DamageSource source, float amount, CallbackInfo ci) {
        Player self = (Player) (Object) this;
        float dealt = enchantmentEnhancements$playerHealthBeforeDamage - (self.getHealth() + self.getAbsorptionAmount());
        CombatHandler.afterDamageTaken(self, level, source, dealt);
    }
}
