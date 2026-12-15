package isensehostility.enchantment_enhancements.registry;

import isensehostility.enchantment_enhancements.EnchantmentEnhancements;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;

public final class ModTags {
    /** Damage types reduced by Magic Protection. Data packs can add to this tag. */
    public static final TagKey<DamageType> IS_MAGIC = TagKey.create(Registries.DAMAGE_TYPE, EnchantmentEnhancements.id("is_magic"));

    private ModTags() {
    }
}
