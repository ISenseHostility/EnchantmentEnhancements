package isensehostility.enchantment_enhancements.mixin;

import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

// The trident item a thrown trident carries, for Beheading, Paralysis and Curse of Fading.
@Mixin(ThrownTrident.class)
public interface ThrownTridentAccessor {
    @Accessor("tridentItem")
    ItemStack enchantmentEnhancements$getTridentItem();
}
