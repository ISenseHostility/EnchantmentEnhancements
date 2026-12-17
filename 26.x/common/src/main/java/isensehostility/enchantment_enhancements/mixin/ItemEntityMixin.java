package isensehostility.enchantment_enhancements.mixin;

import isensehostility.enchantment_enhancements.handler.ItemEntityHandler;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin {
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
        ItemEntityHandler.beforeDespawn((ItemEntity) (Object) this);
    }
}
