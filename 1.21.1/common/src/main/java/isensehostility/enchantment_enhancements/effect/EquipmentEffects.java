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
import net.minecraft.world.level.storage.loot.LootContext;

import java.util.List;

/**
 * Reads the mod's conditional effect components from an entity's equipment, the way vanilla reads
 * {@code minecraft:damage_protection}: every enchanted item counts, but only in the slots its
 * enchantment is active in, and only the effects whose requirements match.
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
}
