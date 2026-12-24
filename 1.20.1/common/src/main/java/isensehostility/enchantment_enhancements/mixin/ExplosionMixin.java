package isensehostility.enchantment_enhancements.mixin;

import isensehostility.enchantment_enhancements.handler.ExplosiveTipDamage;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.List;

@Mixin(Explosion.class)
public abstract class ExplosionMixin {
    @Shadow
    @Final
    private ExplosionDamageCalculator damageCalculator;

    // The entities the explosion is about to hurt and blow away. Explosive Tip leaves the drops alone.
    @ModifyVariable(method = "explode", at = @At("STORE"), ordinal = 0)
    private List<Entity> enchantmentEnhancements$spareLoot(List<Entity> entities) {
        if (damageCalculator instanceof ExplosiveTipDamage) {
            entities.removeIf(ExplosiveTipDamage::isLoot);
        }
        return entities;
    }
}
