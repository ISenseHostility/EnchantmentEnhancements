package isensehostility.enchantment_enhancements.effect;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.ConditionalEffect;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.level.storage.loot.LootContext;

import java.util.List;

/**
 * Reads the mod's effect components from an entity's equipment. Conditional ones are read the way
 * vanilla reads {@code minecraft:damage_protection}: every enchanted item counts, but only in the
 * slots its enchantment is active in, and only the effects whose requirements match.
 */
public final class EquipmentEffects {
    private EquipmentEffects() {
    }

    @FunctionalInterface
    public interface Visitor<T> {
        void visit(T effect, int enchantmentLevel, EquipmentSlot slot, ItemStack stack);
    }

    /**
     * Visits the matching effects of the given type on everything {@code wearer} has equipped.
     * Requirements are checked in the {@code minecraft:enchanted_damage} context, with {@code victim}
     * as {@code this} and the damage source's entities as the attackers.
     */
    public static <T> void forEach(ServerLevel level, LivingEntity wearer, DataComponentType<List<ConditionalEffect<T>>> type,
                                   LivingEntity victim, DamageSource source, Visitor<T> visitor) {
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = wearer.getItemBySlot(slot);
            if (stack.isEmpty()) {
                continue;
            }
            for (Object2IntMap.Entry<Holder<Enchantment>> entry : stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY).entrySet()) {
                Enchantment enchantment = entry.getKey().value();
                List<ConditionalEffect<T>> effects = enchantment.getEffects(type);
                if (effects.isEmpty() || !enchantment.matchingSlot(slot)) {
                    continue;
                }
                int enchantmentLevel = entry.getIntValue();
                LootContext context = Enchantment.damageContext(level, enchantmentLevel, victim, source);
                for (ConditionalEffect<T> effect : effects) {
                    if (effect.matches(context)) {
                        visitor.visit(effect.effect(), enchantmentLevel, slot, stack);
                    }
                }
            }
        }
    }

    /**
     * The number a {@link LevelBasedValue} component has on the item in the given slot: the highest if
     * several enchantments on it have the component, 0 if none of them does or is active in that slot.
     */
    public static float value(LivingEntity entity, EquipmentSlot slot, DataComponentType<LevelBasedValue> type) {
        float highest = 0.0F;
        for (Object2IntMap.Entry<Holder<Enchantment>> entry : entity.getItemBySlot(slot).getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY).entrySet()) {
            Enchantment enchantment = entry.getKey().value();
            LevelBasedValue value = enchantment.effects().get(type);
            if (value != null && enchantment.matchingSlot(slot)) {
                highest = Math.max(highest, value.calculate(entry.getIntValue()));
            }
        }
        return highest;
    }

    /** The highest {@link #value} of everything the entity has equipped. */
    public static float highestValue(LivingEntity entity, DataComponentType<LevelBasedValue> type) {
        float highest = 0.0F;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            highest = Math.max(highest, value(entity, slot, type));
        }
        return highest;
    }
}
