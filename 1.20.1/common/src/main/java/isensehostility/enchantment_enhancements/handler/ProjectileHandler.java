package isensehostility.enchantment_enhancements.handler;

import isensehostility.enchantment_enhancements.EnchantmentEnhancements;
import isensehostility.enchantment_enhancements.EnchantmentEnhancementsConfig;
import isensehostility.enchantment_enhancements.registry.ItemPredicates;
import isensehostility.enchantment_enhancements.registry.ModEnchantments;
import net.blay09.mods.balm.api.Balm;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Freeze and Explosive Tip. Arrows remember which enchantments the weapon that fired them had,
 * because by the time an arrow lands the shooter may be holding something else.
 */
public final class ProjectileHandler {
    private static final String FREEZE_KEY = EnchantmentEnhancements.MOD_ID + ":freeze";
    private static final String EXPLOSIVE_TIP_KEY = EnchantmentEnhancements.MOD_ID + ":explosive_tip";

    /** How far in front of a block an arrow explodes. Vanilla arrows stick in blocks at the same distance. */
    private static final double DISTANCE_TO_BLOCK = 0.05;
    /** How much bigger than its bounding box an entity is for arrows, as in {@code ProjectileUtil}. */
    private static final double ENTITY_MARGIN = 0.3;

    private ProjectileHandler() {
    }

    /** Called at the end of the {@code AbstractArrow(EntityType, LivingEntity shooter, Level)} constructor. */
    public static void onArrowCreated(AbstractArrow arrow, LivingEntity shooter) {
        if (shooter == null || arrow instanceof ThrownTrident || shooter.level().isClientSide) {
            return;
        }
        ItemStack weapon = findFiringWeapon(shooter);
        if (weapon.isEmpty()) {
            return;
        }
        CompoundTag data = Balm.getHooks().getPersistentData(arrow);
        if (ModEnchantments.level(ModEnchantments.FREEZE, weapon) > 0) {
            data.putBoolean(FREEZE_KEY, true);
        }
        if (ModEnchantments.level(ModEnchantments.EXPLOSIVE_TIP, weapon) > 0) {
            data.putBoolean(EXPLOSIVE_TIP_KEY, true);
        }
    }

    /**
     * Explosive Tip, arrow is about to hit an entity: where it touches the entity, null if the arrow
     * won't explode. The game only moves an arrow at the end of its tick, so during the hit it is
     * still up to 3 blocks away. Asked before the hit, as that can move the entity (an enderman teleports).
     */
    public static @Nullable Vec3 impactPoint(AbstractArrow arrow, Entity target) {
        if (!hasExplosiveTip(arrow)) {
            return null;
        }
        Vec3 start = arrow.position();
        return target.getBoundingBox().inflate(ENTITY_MARGIN).clip(start, start.add(arrow.getDeltaMovement())).orElse(start);
    }

    /**
     * Explosive Tip, arrow hits an entity: called after the normal hit, so the arrow's damage and
     * the bow's other enchantments (Power, Punch, Flame, Freeze) apply before it explodes.
     *
     * @param impact the {@link #impactPoint} from before the hit
     */
    public static void afterArrowHitEntity(AbstractArrow arrow, @Nullable Vec3 impact) {
        if (impact != null) {
            explode(arrow, impact);
        }
    }

    /**
     * Explosive Tip, arrow hits a block: explodes instead of sticking in the block. It explodes just
     * in front of the block: inside it, a hard block would swallow the explosion.
     *
     * @return {@code true} if the arrow exploded and the rest of the hit should be skipped.
     */
    public static boolean onArrowHitBlock(AbstractArrow arrow, BlockHitResult hit) {
        if (arrow.isRemoved() || !hasExplosiveTip(arrow)) {
            return false;
        }
        Vec3 direction = arrow.getDeltaMovement().normalize();
        explode(arrow, hit.getLocation().subtract(direction.scale(DISTANCE_TO_BLOCK)));
        return true;
    }

    private static boolean hasExplosiveTip(AbstractArrow arrow) {
        return !arrow.level().isClientSide && Balm.getHooks().getPersistentData(arrow).getBoolean(EXPLOSIVE_TIP_KEY);
    }

    private static void explode(AbstractArrow arrow, Vec3 position) {
        // Only players break blocks; mobs that spawn with the enchantment respect mobGriefing.
        Entity owner = arrow.getOwner();
        Level.ExplosionInteraction interaction;
        if (!EnchantmentEnhancementsConfig.explosiveTipBreaksBlocks()) {
            interaction = Level.ExplosionInteraction.NONE;
        } else {
            interaction = owner instanceof Player ? Level.ExplosionInteraction.TNT : Level.ExplosionInteraction.MOB;
        }
        float power = EnchantmentEnhancementsConfig.explosionPower(EnchantmentEnhancementsConfig.get().explosiveTipPower);
        // The arrow is the source of the explosion, so shields block it from where the arrow is.
        arrow.setPos(position);
        arrow.level().explode(arrow, null, new ExplosiveTipDamage(arrow), position.x, position.y, position.z, power, false, interaction);
        arrow.discard();
    }

    public static boolean isFreezeArrow(AbstractArrow arrow) {
        return Balm.getHooks().getPersistentData(arrow).getBoolean(FREEZE_KEY);
    }

    /** The bow or crossbow that is firing right now: the one being drawn, else the one in hand. */
    private static ItemStack findFiringWeapon(LivingEntity shooter) {
        if (shooter.isUsingItem() && firesArrows(shooter.getUseItem())) {
            return shooter.getUseItem();
        }
        if (firesArrows(shooter.getMainHandItem())) {
            return shooter.getMainHandItem();
        }
        if (firesArrows(shooter.getOffhandItem())) {
            return shooter.getOffhandItem();
        }
        return ItemStack.EMPTY;
    }

    /** Any projectile weapon, plus modded launchers in {@code #enchantment_enhancements:enchantable/ranged_weapon}. */
    private static boolean firesArrows(ItemStack stack) {
        return stack.getItem() instanceof ProjectileWeaponItem || ItemPredicates.isRangedWeapon(stack);
    }
}
