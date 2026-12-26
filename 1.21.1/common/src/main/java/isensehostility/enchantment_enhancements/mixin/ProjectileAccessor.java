package isensehostility.enchantment_enhancements.mixin;

import net.minecraft.world.entity.projectile.Projectile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Whether a projectile has left its owner, before which it can't hit them. Deflection gives arrows a new owner. */
@Mixin(Projectile.class)
public interface ProjectileAccessor {
    @Accessor("leftOwner")
    void enchantmentEnhancements$setLeftOwner(boolean leftOwner);
}
