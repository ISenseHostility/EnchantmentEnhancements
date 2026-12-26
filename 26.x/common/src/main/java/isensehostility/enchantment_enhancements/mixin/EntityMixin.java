package isensehostility.enchantment_enhancements.mixin;

import isensehostility.enchantment_enhancements.handler.RootHandler;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Entity.class)
public abstract class EntityMixin {
    // Rooted: every way an entity moves itself ends up here, on the server for mobs and on the
    // client for the player's own character, so this holds walking, flying, swimming and gliding alike.
    @ModifyVariable(method = "move", at = @At("HEAD"), argsOnly = true)
    private Vec3 enchantmentEnhancements$root(Vec3 movement, MoverType type) {
        return RootHandler.limitMovement((Entity) (Object) this, type, movement);
    }

    // Surefooted: cobwebs and berry bushes. Runs on both sides, as a player's client moves the player.
    @ModifyVariable(method = "makeStuckInBlock", at = @At("HEAD"), argsOnly = true)
    private Vec3 enchantmentEnhancements$loosen(Vec3 speed) {
        return RootHandler.loosen((Entity) (Object) this, speed);
    }
}
