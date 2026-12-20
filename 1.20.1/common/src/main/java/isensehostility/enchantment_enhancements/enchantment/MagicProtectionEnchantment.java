package isensehostility.enchantment_enhancements.enchantment;

import isensehostility.enchantment_enhancements.registry.ModTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ProtectionEnchantment;

/**
 * Magic Protection: reduces damage from sources tagged {@code #enchantment_enhancements:is_magic}
 * (harming potions, evoker fangs, dragon's breath and other magic by default), except those in
 * {@code #enchantment_enhancements:bypasses_magic_protection} (thorns and wither, which some
 * loaders count as magic).
 * <p>
 * Uses the vanilla protection system, so it stacks with other protection enchantments across all
 * armor pieces up to the vanilla 80% cap. Each level is worth 2.5 protection points (10%).
 * Like the vanilla protection enchantments it excludes the others on the same piece, except
 * Feather Falling.
 */
public class MagicProtectionEnchantment extends ModEnchantment {
    public MagicProtectionEnchantment(Properties properties) {
        super(properties);
    }

    @Override
    protected boolean checkCompatibility(Enchantment other) {
        if (other instanceof ProtectionEnchantment protection) {
            return protection.type == ProtectionEnchantment.Type.FALL;
        }
        return super.checkCompatibility(other);
    }

    @Override
    public int getDamageProtection(int level, DamageSource source) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || !source.is(ModTags.IS_MAGIC)
                || source.is(ModTags.BYPASSES_MAGIC_PROTECTION)) {
            return 0;
        }
        // Protection points must be whole numbers here: 2, 5, 7, 10 (= 8%, 20%, 28%, 40%).
        return level * 5 / 2;
    }
}
