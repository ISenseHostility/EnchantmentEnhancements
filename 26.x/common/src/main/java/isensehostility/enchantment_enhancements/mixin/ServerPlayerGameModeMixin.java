package isensehostility.enchantment_enhancements.mixin;

import isensehostility.enchantment_enhancements.handler.ToolHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Around every block a player breaks: Sickle replanting, so the crop and its drops can be checked
 * after, and Curse of Butterfingers.
 */
@Mixin(ServerPlayerGameMode.class)
public abstract class ServerPlayerGameModeMixin {
    @Shadow
    protected ServerLevel level;

    @Shadow
    @Final
    protected ServerPlayer player;

    @Inject(method = "destroyBlock", at = @At("HEAD"))
    private void enchantmentEnhancements$beforeDestroyBlock(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        ToolHandler.beforePlayerBreaksBlock(level, player, pos);
    }

    @Inject(method = "destroyBlock", at = @At("RETURN"))
    private void enchantmentEnhancements$afterDestroyBlock(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        ToolHandler.afterPlayerBreaksBlock(level, pos);
        if (cir.getReturnValueZ()) {
            ToolHandler.onBlockMined(player);
        }
    }
}
