package isensehostility.enchantment_enhancements.handler;

import com.mojang.datafixers.util.Pair;
import isensehostility.enchantment_enhancements.EnchantmentEnhancementsConfig;
import isensehostility.enchantment_enhancements.effect.ExplosionEffect;
import isensehostility.enchantment_enhancements.registry.ModEffects;
import isensehostility.enchantment_enhancements.registry.ModEnchantments;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/**
 * Enduring and Curse of Detonation, both of which act on dropped items and on thrown tridents.
 */
public final class ItemEntityHandler {
    private ItemEntityHandler() {
    }

    /** Enduring: called whenever an item entity's stack is set (spawn and load from disk). */
    public static void onItemSet(ItemEntity itemEntity, ItemStack stack) {
        if (ModEnchantments.level(itemEntity.level(), ModEnchantments.ENDURING, stack) > 0) {
            itemEntity.setUnlimitedLifetime();
        }
    }

    /** Enduring: dropped items with it do not burn in fire or lava, like netherite. */
    public static boolean isFireproof(ItemEntity itemEntity) {
        return isEnduring(itemEntity);
    }

    /**
     * Enduring: nothing destroys a dropped item with it, such as an explosion, a cactus or lightning.
     * Only the void and {@code /kill} still do.
     */
    public static boolean isImmuneTo(ItemEntity itemEntity, DamageSource source) {
        return !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && isEnduring(itemEntity);
    }

    private static boolean isEnduring(ItemEntity itemEntity) {
        return ModEnchantments.level(itemEntity.level(), ModEnchantments.ENDURING, itemEntity.getItem()) > 0;
    }

    /** Curse of Detonation: called right before a dropped item despawns. */
    public static void beforeDespawn(ItemEntity itemEntity) {
        explode(itemEntity, itemEntity.getItem(), itemEntity.getOwner());
    }

    /**
     * Enduring: called on every tick that brings a trident stuck in a block closer to despawning.
     * Only for tridents that can be picked up, so the ones thrown by drowned don't pile up.
     */
    public static boolean neverDespawns(ThrownTrident trident) {
        return trident.pickup == AbstractArrow.Pickup.ALLOWED && ModEnchantments.level(trident.level(), ModEnchantments.ENDURING, trident.getWeaponItem()) > 0;
    }

    /** Curse of Detonation: called right before a trident stuck in a block despawns. */
    public static void beforeDespawn(ThrownTrident trident) {
        if (trident.pickup == AbstractArrow.Pickup.ALLOWED) {
            explode(trident, trident.getWeaponItem(), trident.getOwner());
        }
    }

    private static void explode(Entity entity, ItemStack stack, @Nullable Entity owner) {
        if (!(entity.level() instanceof ServerLevel level) || stack.isEmpty()) {
            return;
        }
        Pair<ExplosionEffect, Integer> explosion = EnchantmentHelper.getHighestLevel(stack, ModEffects.DESPAWN_EXPLOSION);
        if (explosion == null) {
            return;
        }
        float power = explosion.getFirst().power().calculate(explosion.getSecond());
        if (power > 0) {
            // The player who dropped or threw the item is the explosion's attacker, so protection mods can
            // tell whose explosion it is. Like a creeper, it only breaks blocks while mobGriefing is on.
            DamageSource source = level.damageSources().explosion(entity, owner);
            Level.ExplosionInteraction interaction = EnchantmentEnhancementsConfig.detonationBreaksBlocks()
                    ? Level.ExplosionInteraction.MOB : Level.ExplosionInteraction.NONE;
            level.explode(entity, source, null, entity.getX(), entity.getY(), entity.getZ(), power, false, interaction);
        }
    }
}
