package isensehostility.enchantment_enhancements.gametest;

import isensehostility.enchantment_enhancements.handler.ProjectileHandler;
import isensehostility.enchantment_enhancements.registry.ModEnchantments;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.entity.projectile.WitherSkull;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Deflection on fireballs and wither skulls. The tests for arrows are in {@link EnchantmentGameTests}.
 */
public class FireballGameTests implements FabricGameTest {
    @FunctionalInterface
    private interface Shot {
        AbstractHurtingProjectile by(GameTestHelper helper, LivingEntity shooter);
    }

    private static final Shot BLAZE = (helper, shooter) -> new SmallFireball(helper.getLevel(), shooter, new Vec3(1, 0, 0));
    private static final Shot GHAST = (helper, shooter) -> new LargeFireball(helper.getLevel(), shooter, new Vec3(1, 0, 0), 1);
    private static final Shot WITHER = (helper, shooter) -> new WitherSkull(helper.getLevel(), shooter, new Vec3(1, 0, 0));

    /** A husk on the east side of the test that holds up a shield towards the west. It takes 5 ticks until it blocks. Level 0 is a plain shield. */
    private static Husk shieldBearer(GameTestHelper helper, int level) {
        Husk husk = helper.spawn(EntityType.HUSK, 6, 1, 3);
        husk.setNoAi(true);
        turn(husk, 90);
        ItemStack shield = new ItemStack(Items.SHIELD);
        if (level > 0) {
            shield.enchant(helper.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(ModEnchantments.DEFLECTION), level);
        }
        husk.setItemInHand(InteractionHand.OFF_HAND, shield);
        husk.startUsingItem(InteractionHand.OFF_HAND);
        return husk;
    }

    private static void turn(Husk husk, float yaw) {
        husk.setYRot(yaw);
        husk.setYHeadRot(yaw);
        husk.setYBodyRot(yaw);
    }

    private static IronGolem shooter(GameTestHelper helper) {
        IronGolem shooter = helper.spawn(EntityType.IRON_GOLEM, 1, 1, 3);
        shooter.setNoAi(true);
        return shooter;
    }

    private static AbstractHurtingProjectile shoot(GameTestHelper helper, Shot shot, IronGolem shooter) {
        AbstractHurtingProjectile fireball = shot.by(helper, shooter);
        Vec3 start = helper.absoluteVec(new Vec3(3.0, 2.0, 3.5));
        fireball.moveTo(start.x, start.y, start.z, -90, 0);
        fireball.setDeltaMovement(0.5, 0, 0);
        helper.getLevel().addFreshEntity(fireball);
        return fireball;
    }

    private static void fliesBack(GameTestHelper helper, Shot shot) {
        IronGolem shooter = shooter(helper);
        Husk husk = shieldBearer(helper, 2);
        AbstractHurtingProjectile[] fireball = new AbstractHurtingProjectile[1];
        helper.startSequence()
                .thenExecuteAfter(8, () -> {
                    helper.assertTrue(husk.isBlocking(), "The husk should hold up its shield");
                    fireball[0] = shoot(helper, shot, shooter);
                })
                .thenExecuteAfter(40, () -> {
                    helper.assertTrue(husk.getHealth() == husk.getMaxHealth() && !husk.isOnFire(), "The shield should block it, husk at " + husk.getHealth());
                    helper.assertTrue(fireball[0].isRemoved() && shooter.getHealth() < shooter.getMaxHealth(), "It should fly back and hit the shooter, golem at " + shooter.getHealth());
                    // Not its last damage source, which may be the fire or the wither effect by now.
                    helper.assertTrue(shooter.getLastHurtByMob() == husk, "The one with the shield should get the credit");
                })
                .thenSucceed();
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
    public void blazeFireballsFlyBack(GameTestHelper helper) {
        fliesBack(helper, BLAZE);
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
    public void ghastFireballsFlyBack(GameTestHelper helper) {
        fliesBack(helper, GHAST);
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
    public void witherSkullsFlyBack(GameTestHelper helper) {
        fliesBack(helper, WITHER);
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
    public void fireballsNeedTheEnchantment(GameTestHelper helper) {
        IronGolem shooter = shooter(helper);
        Husk husk = shieldBearer(helper, 0);
        AbstractHurtingProjectile[] fireball = new AbstractHurtingProjectile[1];
        helper.startSequence()
                .thenExecuteAfter(8, () -> fireball[0] = shoot(helper, BLAZE, shooter))
                .thenExecuteAfter(40, () -> {
                    helper.assertTrue(fireball[0].isRemoved(), "A plain shield should end the fireball");
                    helper.assertTrue(husk.getHealth() == husk.getMaxHealth(), "The shield should block the fireball");
                    helper.assertTrue(shooter.getHealth() == shooter.getMaxHealth(), "A plain shield must not send fireballs back");
                })
                .thenSucceed();
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
    public void fireballsFromBehindStillHit(GameTestHelper helper) {
        IronGolem shooter = shooter(helper);
        Husk husk = shieldBearer(helper, 2);
        turn(husk, -90);
        AbstractHurtingProjectile[] fireball = new AbstractHurtingProjectile[1];
        helper.startSequence()
                .thenExecuteAfter(8, () -> {
                    helper.assertTrue(husk.isBlocking(), "The husk should hold up its shield");
                    fireball[0] = shoot(helper, WITHER, shooter);
                })
                .thenExecuteAfter(40, () -> {
                    helper.assertTrue(fireball[0].isRemoved() && husk.getHealth() < husk.getMaxHealth(), "The skull should hit the husk in the back");
                    helper.assertTrue(shooter.getHealth() == shooter.getMaxHealth(), "Only blocked fireballs fly back");
                })
                .thenSucceed();
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
    public void fireballSpeedDependsOnTheLevel(GameTestHelper helper) {
        List<Husk> husks = List.of(shieldBearer(helper, 1), shieldBearer(helper, 2));
        helper.startSequence()
                .thenExecuteAfter(8, () -> {
                    for (int level = 1; level <= 2; level++) {
                        Husk husk = husks.get(level - 1);
                        // The one who shot it is gone, so it goes back the way it came.
                        IronGolem shooter = shooter(helper);
                        SmallFireball fireball = (SmallFireball) shoot(helper, BLAZE, shooter);
                        shooter.discard();
                        ProjectileHandler.Hit hit = ProjectileHandler.beforeFireballHit(fireball, new EntityHitResult(husk));
                        DamageSource source = helper.getLevel().damageSources().fireball(fireball, shooter);
                        helper.assertTrue(!husk.hurt(source, 5), "The shield should block the fireball");
                        helper.assertTrue(ProjectileHandler.afterFireballHit(fireball, hit), "The fireball should fly back");
                        Vec3 velocity = fireball.getDeltaMovement();
                        helper.assertTrue(Math.abs(velocity.x + 0.5 * 0.5 * level) < 0.01 && Math.abs(velocity.z) < 0.01,
                                "Deflection " + level + " should send the fireball back with " + 50 * level + "% of its speed, got " + velocity);
                        helper.assertTrue(Math.abs(fireball.accelerationPower - 0.1 * 0.5 * level) < 0.001, "It should also accelerate less, got " + fireball.accelerationPower);
                        helper.assertTrue(fireball.getOwner() == husk, "The fireball changes hands");
                        fireball.discard();
                    }
                })
                .thenSucceed();
    }
}
