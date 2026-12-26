package isensehostility.enchantment_enhancements.mixin;

import isensehostility.enchantment_enhancements.handler.ItemEntityHandler;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin {
    @Inject(method = "setItem", at = @At("TAIL"))
    private void enchantmentEnhancements$onSetItem(ItemStack stack, CallbackInfo ci) {
        ItemEntityHandler.onItemSet((ItemEntity) (Object) this, stack);
    }

    /**
     * {@code tick} only discards an item entity when its stack is empty or when it despawns
     * (Forge routes the despawn through its expire event first). The handler ignores empty stacks.
     */
    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/item/ItemEntity;discard()V"))
    private void enchantmentEnhancements$beforeDespawn(CallbackInfo ci) {
        ItemEntityHandler.beforeDespawn((ItemEntity) (Object) this);
    }

    // Enduring: like netherite, the item does not burn in fire or lava.
    @Inject(method = "fireImmune", at = @At("RETURN"), cancellable = true)
    private void enchantmentEnhancements$fireImmune(CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() && ItemEntityHandler.isFireproof((ItemEntity) (Object) this)) {
            cir.setReturnValue(true);
        }
    }

    // Enduring: nor is it destroyed by explosions, cacti and lightning.
    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void enchantmentEnhancements$immune(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (ItemEntityHandler.isImmuneTo((ItemEntity) (Object) this, source)) {
            cir.setReturnValue(false);
        }
    }
}
