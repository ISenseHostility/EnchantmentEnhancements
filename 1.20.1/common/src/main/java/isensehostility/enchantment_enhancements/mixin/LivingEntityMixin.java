package isensehostility.enchantment_enhancements.mixin;

import isensehostility.enchantment_enhancements.handler.ButterfingersHandler;
import isensehostility.enchantment_enhancements.handler.CombatHandler;
import isensehostility.enchantment_enhancements.handler.EquipmentHandler;
import isensehostility.enchantment_enhancements.handler.MobTargetHandler;
import isensehostility.enchantment_enhancements.handler.RootHandler;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void enchantmentEnhancements$dodge(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (CombatHandler.tryDodge((LivingEntity) (Object) this, source, amount)) {
            cir.setReturnValue(false);
        }
    }

    // Freeze's frost is for show and deals no freezing damage.
    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void enchantmentEnhancements$frost(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (RootHandler.blocksFreezeDamage((LivingEntity) (Object) this, source)) {
            cir.setReturnValue(false);
        }
    }

    // Every tick, for players and mobs. Before vanilla thaws the entity, so Freeze can keep it frozen.
    @Inject(method = "aiStep", at = @At("HEAD"))
    private void enchantmentEnhancements$tick(CallbackInfo ci) {
        RootHandler.tick((LivingEntity) (Object) this);
        ButterfingersHandler.tick((LivingEntity) (Object) this);
        EquipmentHandler.tick((LivingEntity) (Object) this);
    }

    // Curse of Notoriety: mobs multiply the distance they can see by this.
    @Inject(method = "getVisibilityPercent", at = @At("RETURN"), cancellable = true)
    private void enchantmentEnhancements$notoriety(CallbackInfoReturnable<Double> cir) {
        double range = MobTargetHandler.detectionRange((LivingEntity) (Object) this);
        if (range != 1.0) {
            cir.setReturnValue(cir.getReturnValueD() * range);
        }
    }

    @ModifyVariable(method = "hurt", at = @At("HEAD"), argsOnly = true)
    private float enchantmentEnhancements$modifyDamage(float amount, DamageSource source) {
        return CombatHandler.modifyIncomingDamage((LivingEntity) (Object) this, source, amount);
    }

    /** Damage after armor and enchantments but before absorption hearts, for the current actuallyHurt call. */
    @Unique
    private float enchantmentEnhancements$damageTaken;

    @Inject(method = "actuallyHurt", at = @At("HEAD"))
    private void enchantmentEnhancements$resetDamage(DamageSource source, float amount, CallbackInfo ci) {
        enchantmentEnhancements$damageTaken = 0;
    }

    // Vanilla reassigns the damage parameter after absorption and Forge does not, so read it
    // right before absorption is applied to get the same value everywhere.
    @ModifyVariable(method = "actuallyHurt", argsOnly = true,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getAbsorptionAmount()F", ordinal = 0))
    private float enchantmentEnhancements$captureDamage(float amount) {
        enchantmentEnhancements$damageTaken = amount;
        return amount;
    }

    // Every return, so hits fully soaked by absorption hearts still count; returns taken before
    // the capture point (invulnerable, cancelled by the loader) see 0 and are ignored.
    @Inject(method = "actuallyHurt", at = @At("RETURN"))
    private void enchantmentEnhancements$afterDamage(DamageSource source, float amount, CallbackInfo ci) {
        CombatHandler.afterDamageTaken((LivingEntity) (Object) this, source, enchantmentEnhancements$damageTaken);
    }

    // Next to the normal loot table, so Beheading follows the same rules: the mob drops game rule,
    // mobs that never drop loot, and Forge's drop event.
    @Inject(method = "dropAllDeathLoot", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;dropFromLootTable(Lnet/minecraft/world/damagesource/DamageSource;Z)V"))
    private void enchantmentEnhancements$dropDeathLoot(DamageSource source, CallbackInfo ci) {
        CombatHandler.onDropDeathLoot((LivingEntity) (Object) this, source);
    }
}
