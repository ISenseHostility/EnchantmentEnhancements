package isensehostility.enchantment_enhancements;

import isensehostility.enchantment_enhancements.handler.ModEventHandlers;
import isensehostility.enchantment_enhancements.registry.ModEffects;
import isensehostility.enchantment_enhancements.registry.ModEnchantments;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Loader-independent entry point. Each loader calls {@link #initialize()} through Balm.
 */
public final class EnchantmentEnhancements {
    public static final String MOD_ID = "enchantment_enhancements";
    public static final Logger LOGGER = LoggerFactory.getLogger("Enchantment Enhancements");

    private EnchantmentEnhancements() {
    }

    public static void initialize() {
        ModEnchantments.initialize();
        ModEffects.initialize();
        EnchantmentEnhancementsConfig.register();
        ModEventHandlers.initialize();
    }

    // Forge 47 deprecates this constructor in favour of a 1.21 backport that Fabric lacks.
    @SuppressWarnings("removal")
    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
