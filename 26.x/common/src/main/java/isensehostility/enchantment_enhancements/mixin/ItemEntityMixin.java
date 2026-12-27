package isensehostility.enchantment_enhancements.mixin;

import isensehostility.enchantment_enhancements.handler.ItemEntityHandler;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin {
    /** The pickup delay of an item that can never be picked up, see {@code ItemEntity.setNeverPickUp}. */
    @Unique
    private static final int enchantmentEnhancements$NEVER_PICK_UP = 32767;

    @Shadow
    private int pickupDelay;

    @Inject(method = "setItem", at = @At("TAIL"))
    private void enchantmentEnhancements$onSetItem(ItemStack stack, CallbackInfo ci) {
        ItemEntityHandler.onItemSet((ItemEntity) (Object) this, stack);
    }

    /**
     * {@code tick} only discards an item entity when its stack is empty or when it despawns
     * (Forge and NeoForge route the despawn through their expire events first). The handler
     * ignores empty stacks.
     */
    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/item/ItemEntity;discard()V"))
    private void enchantmentEnhancements$beforeDespawn(CallbackInfo ci) {
        // Not a real item: /give and some mods show one for a tick when an item lands in the inventory.
        if (pickupDelay != enchantmentEnhancements$NEVER_PICK_UP) {
            ItemEntityHandler.beforeDespawn((ItemEntity) (Object) this);
        }
    }

    // Enduring: like netherite, the item does not burn in fire or lava.
    @Inject(method = "fireImmune", at = @At("RETURN"), cancellable = true)
    private void enchantmentEnhancements$fireImmune(CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() && ItemEntityHandler.isFireproof((ItemEntity) (Object) this)) {
            cir.setReturnValue(true);
        }
    }

    // Enduring: nor does an explosion, a cactus or lightning destroy it.
    @Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true)
    private void enchantmentEnhancements$immune(ServerLevel level, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (ItemEntityHandler.isImmuneTo((ItemEntity) (Object) this, source)) {
            cir.setReturnValue(false);
        }
    }
}
