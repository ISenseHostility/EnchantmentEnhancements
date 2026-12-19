package isensehostility.enchantment_enhancements;

import isensehostility.enchantment_enhancements.handler.ModEventHandlers;
import isensehostility.enchantment_enhancements.registry.ModEffects;
import net.blay09.mods.balm.core.BalmRegistrars;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Common entry point, called by each loader through Balm.
 * <p>
 * Enchantments are data driven: their definitions, item support and effects live in
 * {@code data/enchantment_enhancements/enchantment}. The Java code adds the effect types that the
 * vanilla enchantment effect system does not have (see {@link ModEffects}).
 */
public final class EnchantmentEnhancements {
    public static final String MOD_ID = "enchantment_enhancements";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private EnchantmentEnhancements() {
    }

    public static void initialize(BalmRegistrars registrars) {
        ModEffects.register(registrars);
        EnchantmentEnhancementsConfig.register();
        ModEventHandlers.initialize();
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
