package isensehostility.enchantment_enhancements.forge.gametest;

import isensehostility.enchantment_enhancements.EnchantmentEnhancements;
import isensehostility.enchantment_enhancements.registry.ModEnchantments;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.List;

/**
 * Start-up check for CI: {@code ./gradlew :forge:runGameTestServer} starts a dedicated server with
 * the mod, runs these tests and stops. A mixin that no longer applies stops the server before the
 * tests run; the tests check that the hooks work with Forge's own drop, loot and
 * shield handling.
 * <p>
 * Forge only runs game tests in development, and the jar leaves this package (and the empty
 * structure the tests use) out. The full test suite runs on Fabric.
 */
@GameTestHolder(EnchantmentEnhancements.MOD_ID)
@PrefixGameTestTemplate(false)
public class ForgeStartupGameTests {
    @GameTest(template = "empty")
    public void beheadingAndMidasWorkOnForge(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();

        // Beheading: the death loot hook, the loot tables, and Forge's drop capture.
        Player player = helper.makeMockPlayer();
        ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
        sword.enchant(ModEnchantments.BEHEADING.get(), 3);
        player.setItemInHand(InteractionHand.MAIN_HAND, sword);
        BlockPos pos = new BlockPos(1, 1, 1);
        // 60% per kill, so 30 kills without a head would be a bug, not bad luck.
        for (int i = 0; i < 30; i++) {
            helper.spawn(EntityType.ZOMBIE, pos).hurt(level.damageSources().playerAttack(player), 1000);
        }
        helper.assertItemEntityPresent(Items.ZOMBIE_HEAD, pos, 3);

        // The Ender Dragon's head drops at the killer's feet, also when Forge captures the drops. Always at level III.
        player.moveTo(helper.absoluteVec(new Vec3(1.5, 11, 1.5)));
        EnderDragon dragon = helper.spawn(EntityType.ENDER_DRAGON, new BlockPos(1, 41, 1));
        dragon.setNoAi(true);
        dragon.hurt(level.damageSources().playerAttack(player), 10000);
        dragon.discard();
        List<ItemEntity> heads = level.getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(1), drop -> drop.getItem().is(Items.DRAGON_HEAD));
        helper.assertTrue(heads.size() == 1, "The dragon's head should drop at the killer's feet, found " + heads.size());
        heads.forEach(ItemEntity::discard);

        // Curse of Midas: Balm's loot modifier, which Forge runs as a global loot modifier.
        ItemStack pickaxe = new ItemStack(Items.DIAMOND_PICKAXE);
        pickaxe.enchant(ModEnchantments.MIDAS.get(), 1);
        List<ItemStack> drops = Block.getDrops(Blocks.STONE.defaultBlockState(), level, helper.absolutePos(pos), null, null, pickaxe);
        helper.assertTrue(drops.size() == 1 && drops.get(0).is(Items.GOLD_NUGGET), "Midas should turn stone into a gold nugget, got " + drops);
        helper.succeed();
    }

    /**
     * The shots come from the west of the test. Tests start at random places, also right at the edge of a
     * chunk, and nothing moves in the next chunk unless it is loaded as well.
     */
    private static void keepWestTicking(GameTestHelper helper) {
        ChunkPos chunk = new ChunkPos(helper.absolutePos(new BlockPos(-4, 1, 1)));
        helper.getLevel().setChunkForced(chunk.x, chunk.z, true);
    }

    @GameTest(template = "empty", timeoutTicks = 60)
    public void deflectionWorksOnForge(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        keepWestTicking(helper);
        // Deflection on a fireball: Forge changes both how a shield blocks and how a projectile hits.
        // High up, away from the other test. Without AI the husk doesn't fall.
        Husk husk = helper.spawn(EntityType.HUSK, new BlockPos(1, 21, 1));
        husk.setNoAi(true);
        husk.setYRot(90);
        husk.setYHeadRot(90);
        husk.setYBodyRot(90);
        ItemStack shield = new ItemStack(Items.SHIELD);
        shield.enchant(ModEnchantments.DEFLECTION.get(), 2);
        husk.setItemInHand(InteractionHand.OFF_HAND, shield);
        husk.startUsingItem(InteractionHand.OFF_HAND);
        SmallFireball[] fireball = new SmallFireball[1];
        helper.startSequence()
                .thenExecuteAfter(8, () -> {
                    helper.assertTrue(husk.isBlocking(), "The husk should hold up its shield");
                    fireball[0] = new SmallFireball(level, husk.getX() - 2.5, husk.getY() + 1, husk.getZ(), 1, 0, 0);
                    fireball[0].setDeltaMovement(0.5, 0, 0);
                    level.addFreshEntity(fireball[0]);
                })
                .thenExecuteAfter(8, () -> {
                    helper.assertTrue(husk.getHealth() == husk.getMaxHealth(), "The shield should block the fireball, husk at " + husk.getHealth());
                    helper.assertTrue(!fireball[0].isRemoved() && fireball[0].getOwner() == husk && fireball[0].getDeltaMovement().x < 0, "The fireball should fly back");
                    fireball[0].discard();
                    husk.discard();
                })
                .thenSucceed();
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public void deflectionOfShulkerBulletsWorksOnForge(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        keepWestTicking(helper);
        // High up again, away from the other tests. That is underground in this server's world, and bullets
        // steer around blocks and water, so this test gets a room of its own.
        BlockPos from = new BlockPos(-4, 30, -1);
        BlockPos to = new BlockPos(3, 34, 3);
        for (BlockPos pos : BlockPos.betweenClosed(from, to)) {
            boolean wall = pos.getX() == from.getX() || pos.getX() == to.getX() || pos.getY() == from.getY()
                    || pos.getY() == to.getY() || pos.getZ() == from.getZ() || pos.getZ() == to.getZ();
            helper.setBlock(pos, wall ? Blocks.GLASS : Blocks.AIR);
        }
        Husk shooter = helper.spawn(EntityType.HUSK, new BlockPos(-2, 31, 1));
        shooter.setNoAi(true);
        Husk husk = helper.spawn(EntityType.HUSK, new BlockPos(1, 31, 1));
        husk.setNoAi(true);
        husk.setYRot(90);
        husk.setYHeadRot(90);
        husk.setYBodyRot(90);
        ItemStack shield = new ItemStack(Items.SHIELD);
        shield.enchant(ModEnchantments.DEFLECTION.get(), 2);
        husk.setItemInHand(InteractionHand.OFF_HAND, shield);
        husk.startUsingItem(InteractionHand.OFF_HAND);
        ShulkerBullet[] bullet = new ShulkerBullet[1];
        helper.startSequence()
                .thenExecuteAfter(8, () -> {
                    helper.assertTrue(husk.isBlocking(), "The husk should hold up its shield");
                    bullet[0] = new ShulkerBullet(level, shooter, husk, Direction.Axis.Y);
                    // Right in front of the husk. Farther away, bullets make random turns now and then.
                    bullet[0].setPos(husk.getX() - 1.3, husk.getY() + 0.8, husk.getZ());
                    bullet[0].setDeltaMovement(0.2, 0, 0);
                    level.addFreshEntity(bullet[0]);
                })
                .thenWaitUntil(() -> helper.assertTrue(bullet[0].isRemoved(), "The bullet is still flying"))
                .thenExecute(() -> {
                    helper.assertTrue(husk.getHealth() == husk.getMaxHealth(), "The shield should block the bullet, husk at " + husk.getHealth());
                    helper.assertTrue(shooter.getHealth() < shooter.getMaxHealth(), "The bullet should fly back and hit the one who shot it");
                    shooter.discard();
                    husk.discard();
                })
                .thenSucceed();
    }
}
