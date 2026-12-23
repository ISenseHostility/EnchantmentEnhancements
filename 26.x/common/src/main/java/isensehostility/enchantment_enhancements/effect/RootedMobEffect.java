package isensehostility.enchantment_enhancements.effect;

import isensehostility.enchantment_enhancements.EnchantmentEnhancements;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * {@code enchantment_enhancements:rooted}, from Paralysis and Freeze: the entity can't move
 * itself. Walking, flying and jumping speed drop to zero, which also stops a mount it rides from a
 * player's controls. Everything else that moves an entity on its own (swimming, gliding, knockback,
 * mobs that steer themselves such as phantoms and ghasts) is held back in {@code EntityMixin}.
 * Falling still works. Drinking milk does not end it early (see {@code RootHandler}).
 */
public class RootedMobEffect extends MobEffect {
    /** Brown, like roots. */
    private static final int COLOR = 0x6B4A2B;

    public RootedMobEffect() {
        super(MobEffectCategory.HARMFUL, COLOR);
        addAttributeModifier(Attributes.MOVEMENT_SPEED, EnchantmentEnhancements.id("effect.rooted.movement_speed"),
                -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        addAttributeModifier(Attributes.FLYING_SPEED, EnchantmentEnhancements.id("effect.rooted.flying_speed"),
                -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        addAttributeModifier(Attributes.JUMP_STRENGTH, EnchantmentEnhancements.id("effect.rooted.jump_strength"),
                -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }
}
