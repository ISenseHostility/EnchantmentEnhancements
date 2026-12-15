package isensehostility.enchantment_enhancements.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

import java.util.List;
import java.util.function.IntUnaryOperator;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Base class for every enchantment and curse in the mod. The behaviour that is shared by all of
 * them (levels, costs, which items accept them, curse flag, incompatibilities) is described by
 * {@link Properties}; subclasses only exist where a vanilla hook needs to be overridden.
 */
public class ModEnchantment extends Enchantment {
    private final Properties properties;

    public ModEnchantment(Properties properties) {
        super(properties.rarity, properties.category, properties.slots);
        this.properties = properties;
    }

    @Override
    public int getMaxLevel() {
        return properties.maxLevel;
    }

    @Override
    public int getMinCost(int level) {
        return properties.cost.min(level);
    }

    @Override
    public int getMaxCost(int level) {
        return properties.cost.max(level);
    }

    @Override
    public boolean isCurse() {
        return properties.curse;
    }

    @Override
    public boolean canEnchant(ItemStack stack) {
        return properties.applicableTo != null ? properties.applicableTo.test(stack) : super.canEnchant(stack);
    }

    @Override
    protected boolean checkCompatibility(Enchantment other) {
        if (!super.checkCompatibility(other)) {
            return false;
        }
        for (Supplier<? extends Enchantment> incompatible : properties.incompatibleWith) {
            if (incompatible.get() == other) {
                return false;
            }
        }
        return true;
    }

    /** Enchanting costs, matching the formulas used since the 1.16 release. */
    public record Cost(IntUnaryOperator min, IntUnaryOperator max) {
        /** Min 10 per level, window of 15. */
        public static final Cost STANDARD = new Cost(level -> level * 10, level -> level * 10 + 15);
        /** Min 10, +20 per level, window of 50. */
        public static final Cost SCALING = new Cost(level -> 10 + 20 * (level - 1), level -> 10 + 20 * (level - 1) + 50);
        /** Fixed 25 to 50, used by single-level enchantments. */
        public static final Cost FIXED = new Cost(level -> 25, level -> 50);

        public int min(int level) {
            return min.applyAsInt(level);
        }

        public int max(int level) {
            return max.applyAsInt(level);
        }
    }

    public static final class Properties {
        private final Rarity rarity;
        private final EnchantmentCategory category;
        private final EquipmentSlot[] slots;
        private int maxLevel = 1;
        private Cost cost = Cost.FIXED;
        private boolean curse;
        private Predicate<ItemStack> applicableTo;
        private List<Supplier<? extends Enchantment>> incompatibleWith = List.of();

        private Properties(Rarity rarity, EnchantmentCategory category, EquipmentSlot... slots) {
            this.rarity = rarity;
            this.category = category;
            this.slots = slots;
        }

        public static Properties of(Rarity rarity, EnchantmentCategory category, EquipmentSlot... slots) {
            return new Properties(rarity, category, slots);
        }

        public Properties maxLevel(int maxLevel) {
            this.maxLevel = maxLevel;
            return this;
        }

        public Properties cost(Cost cost) {
            this.cost = cost;
            return this;
        }

        public Properties curse() {
            this.curse = true;
            return this;
        }

        /** Restricts which items accept the enchantment (anvil, loot, and the enchanting table filter). */
        public Properties applicableTo(Predicate<ItemStack> applicableTo) {
            this.applicableTo = applicableTo;
            return this;
        }

        @SafeVarargs
        public final Properties incompatibleWith(Supplier<? extends Enchantment>... enchantments) {
            this.incompatibleWith = List.of(enchantments);
            return this;
        }
    }
}
