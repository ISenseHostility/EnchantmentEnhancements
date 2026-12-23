package isensehostility.enchantment_enhancements.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * {@code enchantment_enhancements:rooted}, from Paralysis and Freeze: the entity can't move
 * itself. Walking and flying speed drop to zero. Everything else that moves an entity on its own
 * (jumping, swimming, gliding, knockback, mobs that steer themselves such as phantoms and ghasts,
 * a mount a player rides) is held back in {@code EntityMixin}. Falling still works. Drinking milk
 * does not end it early (see {@code RootHandler}).
 */
public class RootedMobEffect extends MobEffect {
    /** Brown, like roots. */
    private static final int COLOR = 0x6B4A2B;

    public RootedMobEffect() {
        super(MobEffectCategory.HARMFUL, COLOR);
        // Fixed ids: UUID.nameUUIDFromBytes of "enchantment_enhancements:effect.rooted.<attribute>".
        addAttributeModifier(Attributes.MOVEMENT_SPEED, "d2e13ea7-20d4-3df7-9471-dc6f032f3f09",
                -1.0, AttributeModifier.Operation.MULTIPLY_TOTAL);
        addAttributeModifier(Attributes.FLYING_SPEED, "eaa4b247-bdf5-3df9-9164-f825ca491fe2",
                -1.0, AttributeModifier.Operation.MULTIPLY_TOTAL);
    }
}
