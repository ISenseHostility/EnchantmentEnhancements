package isensehostility.enchantment_enhancements.mixin;

import isensehostility.enchantment_enhancements.handler.ButterfingersHandler;
import isensehostility.enchantment_enhancements.handler.CombatHandler;
import isensehostility.enchantment_enhancements.handler.MobTargetHandler;
import isensehostility.enchantment_enhancements.handler.ProjectileHandler;
import isensehostility.enchantment_enhancements.handler.RootHandler;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//? if >=26.4 {

import java.util.Optional;
//?}

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    /** Health plus absorption when the current actuallyHurt call started. */
    @Unique
    private float enchantmentEnhancements$healthBeforeDamage;

    @Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true)
    private void enchantmentEnhancements$dodge(ServerLevel level, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (CombatHandler.tryDodge((LivingEntity) (Object) this, level, source, amount)) {
            cir.setReturnValue(false);
        }
    }

    // Freeze's frost is for show and deals no freezing damage.
    @Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true)
    private void enchantmentEnhancements$frost(ServerLevel level, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (RootHandler.blocksFreezeDamage((LivingEntity) (Object) this, source)) {
            cir.setReturnValue(false);
        }
    }

    // Before vanilla thaws the entity, so Freeze can keep it frozen.
    @Inject(method = "aiStep", at = @At("HEAD"))
    private void enchantmentEnhancements$tickFrost(CallbackInfo ci) {
        RootHandler.tick((LivingEntity) (Object) this);
        ButterfingersHandler.tick((LivingEntity) (Object) this);
    }

    // Curse of Notoriety: mobs multiply the distance they can see by this.
    @Inject(method = "getVisibilityPercent", at = @At("RETURN"), cancellable = true)
    private void enchantmentEnhancements$notoriety(CallbackInfoReturnable<Double> cir) {
        double range = MobTargetHandler.detectionRange((LivingEntity) (Object) this);
        if (range != 1.0) {
            cir.setReturnValue(cir.getReturnValueD() * range);
        }
    }

    // Deflection: whether a shield stopped the arrow that is hitting the entity.
    @Inject(method = "applyItemBlocking", at = @At("RETURN"))
    //? if >=26.4 {
    private void enchantmentEnhancements$blocked(ServerLevel level, DamageSource source, float damage, CallbackInfoReturnable<Optional<Float>> cir) {
        boolean blocked = cir.getReturnValue().isPresent();
    //?} else {
    /*private void enchantmentEnhancements$blocked(ServerLevel level, DamageSource source, float damage, CallbackInfoReturnable<Float> cir) {
        boolean blocked = cir.getReturnValueF() > 0;
    *///?}
        if (blocked) {
            ProjectileHandler.onItemBlocked(source);
        }
    }

    @ModifyVariable(method = "hurtServer", at = @At("HEAD"), argsOnly = true)
    private float enchantmentEnhancements$modifyDamage(float amount, ServerLevel level, DamageSource source) {
        return CombatHandler.modifyIncomingDamage((LivingEntity) (Object) this, source, amount);
    }

    // Vanilla, Forge and NeoForge each pass the damage through actuallyHurt differently, so measure
    // what the victim actually lost instead of reading the damage from the method.
    @Inject(method = "actuallyHurt", at = @At("HEAD"))
    private void enchantmentEnhancements$beforeDamage(ServerLevel level, DamageSource source, float amount, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        enchantmentEnhancements$healthBeforeDamage = self.getHealth() + self.getAbsorptionAmount();
    }

    @Inject(method = "actuallyHurt", at = @At("RETURN"))
    private void enchantmentEnhancements$afterDamage(ServerLevel level, DamageSource source, float amount, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        float dealt = enchantmentEnhancements$healthBeforeDamage - (self.getHealth() + self.getAbsorptionAmount());
        CombatHandler.afterDamageTaken(self, level, source, dealt);
    }

    // Next to the normal loot table, so Beheading follows the same rules: the mob drops game rule,
    // mobs that never drop loot, and the loaders' drop events.
    @Inject(method = "dropAllDeathLoot", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;dropFromLootTable(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;Z)V"))
    private void enchantmentEnhancements$dropDeathLoot(ServerLevel level, DamageSource source, CallbackInfo ci) {
        CombatHandler.onDropDeathLoot((LivingEntity) (Object) this, level, source);
    }
}
