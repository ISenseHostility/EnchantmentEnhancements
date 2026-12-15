package isensehostility.enchantment_enhancements.gametest;

import com.mojang.authlib.GameProfile;
import isensehostility.enchantment_enhancements.handler.EquipmentHandler;
import isensehostility.enchantment_enhancements.handler.ProjectileHandler;
import isensehostility.enchantment_enhancements.registry.ModEnchantments;
import net.blay09.mods.balm.api.DeferredObject;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.MixinEnvironment;

import java.util.List;
import java.util.UUID;

/**
 * Development-only game tests, run with {@code ./gradlew :fabric:runGametest}. They exercise the
 * common code, mixins and Balm wiring in a real server.
 */
public class EnchantmentGameTests implements FabricGameTest {

    private static ItemStack enchanted(Item item, DeferredObject<Enchantment> enchantment, int level) {
        ItemStack stack = new ItemStack(item);
        stack.enchant(enchantment.get(), level);
        return stack;
    }

    private static FakePlayer fakePlayer(GameTestHelper helper, String name) {
        return FakePlayer.get(helper.getLevel(), new GameProfile(UUID.nameUUIDFromBytes(name.getBytes()), name));
    }

    private static DamageSource playerAttack(GameTestHelper helper, Player player) {
        return helper.getLevel().damageSources().playerAttack(player);
    }

    private static boolean near(float actual, float expected) {
        return Math.abs(actual - expected) < 0.01F;
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void mixinsApply(GameTestHelper helper) {
        // Force-loads every mixin target; a mixin that fails to apply throws here.
        MixinEnvironment.getCurrentEnvironment().audit();
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void enchantingTableRespectsItemsAndBooks(GameTestHelper helper) {
        List<Enchantment> curses = List.of(ModEnchantments.DETONATION.get(), ModEnchantments.FADING.get(), ModEnchantments.IGNITION.get(),
                ModEnchantments.MIDAS.get(), ModEnchantments.RUSTING.get(), ModEnchantments.WEIGHING.get());

        List<Enchantment> book = enchantments(EnchantmentHelper.getAvailableEnchantmentResults(30, new ItemStack(Items.BOOK), false));
        helper.assertTrue(curses.stream().noneMatch(book::contains), "Curses must not be offered for books, got " + book);
        helper.assertTrue(book.contains(ModEnchantments.BEHEADING.get()), "Beheading should be offered for books, got " + book);

        List<Enchantment> pickaxe = enchantments(EnchantmentHelper.getAvailableEnchantmentResults(30, new ItemStack(Items.DIAMOND_PICKAXE), false));
        helper.assertTrue(!pickaxe.contains(ModEnchantments.SICKLE.get()), "Sickle must not be offered for pickaxes");
        helper.assertTrue(pickaxe.contains(ModEnchantments.MIDAS.get()), "Midas should be offered for pickaxes");

        List<Enchantment> hoe = enchantments(EnchantmentHelper.getAvailableEnchantmentResults(30, new ItemStack(Items.DIAMOND_HOE), false));
        helper.assertTrue(hoe.contains(ModEnchantments.SICKLE.get()), "Sickle should be offered for hoes");
        helper.assertTrue(!hoe.contains(ModEnchantments.MIDAS.get()), "Midas must not be offered for hoes");

        List<Enchantment> sword = enchantments(EnchantmentHelper.getAvailableEnchantmentResults(30, new ItemStack(Items.DIAMOND_SWORD), false));
        helper.assertTrue(sword.contains(ModEnchantments.ENDURING.get()), "Enduring should be offered for swords");
        helper.succeed();
    }

    private static List<Enchantment> enchantments(List<EnchantmentInstance> instances) {
        return instances.stream().map(instance -> instance.enchantment).toList();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void beheadingDropsHeads(GameTestHelper helper) {
        Player player = helper.makeMockPlayer();
        player.setItemInHand(InteractionHand.MAIN_HAND, enchanted(Items.DIAMOND_SWORD, ModEnchantments.BEHEADING, 3));
        BlockPos pos = new BlockPos(3, 1, 3);
        // 60% per kill, so 30 kills without a head would be a bug, not bad luck.
        for (int i = 0; i < 30; i++) {
            Zombie zombie = helper.spawn(EntityType.ZOMBIE, pos);
            zombie.hurt(playerAttack(helper, player), 1000);
        }
        helper.assertItemEntityPresent(Items.ZOMBIE_HEAD, pos, 3);

        // No Beheading, no heads.
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND_SWORD));
        BlockPos other = new BlockPos(6, 1, 6);
        for (int i = 0; i < 30; i++) {
            helper.spawn(EntityType.CREEPER, other).hurt(playerAttack(helper, player), 1000);
        }
        helper.assertItemEntityCountIs(Items.CREEPER_HEAD, other, 1, 0);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void berserkerScalesWithLowHealth(GameTestHelper helper) {
        Player player = helper.makeMockPlayer();
        player.setItemInHand(InteractionHand.MAIN_HAND, enchanted(Items.IRON_SWORD, ModEnchantments.BERSERKER, 3));

        Pig healthy = helper.spawn(EntityType.PIG, 2, 1, 2);
        healthy.hurt(playerAttack(helper, player), 4);
        helper.assertTrue(near(healthy.getHealth(), 6), "Full health attacker should deal normal damage, pig at " + healthy.getHealth());

        player.setHealth(5);
        Pig hurt = helper.spawn(EntityType.PIG, 5, 1, 5);
        hurt.hurt(playerAttack(helper, player), 4);
        helper.assertTrue(near(hurt.getHealth(), 10 - 4 * 1.8F), "Berserker III at low health should deal 1.8x, pig at " + hurt.getHealth());
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void dodgeOnlyAvoidsAttacks(GameTestHelper helper) {
        Zombie zombie = helper.spawn(EntityType.ZOMBIE, 3, 1, 3);
        zombie.setNoAi(true);
        zombie.setItemSlot(EquipmentSlot.LEGS, enchanted(Items.IRON_LEGGINGS, ModEnchantments.DODGE, 2));
        Player player = helper.makeMockPlayer();

        int dodged = 0;
        for (int i = 0; i < 400; i++) {
            zombie.invulnerableTime = 0;
            zombie.setHealth(zombie.getMaxHealth());
            if (!zombie.hurt(playerAttack(helper, player), 1)) {
                dodged++;
            }
        }
        // Dodge II is 30%: expect ~120 of 400.
        helper.assertTrue(dodged > 70 && dodged < 170, "Dodge II should avoid about 30% of attacks, avoided " + dodged + "/400");

        for (int i = 0; i < 100; i++) {
            zombie.invulnerableTime = 0;
            zombie.setHealth(zombie.getMaxHealth());
            helper.assertTrue(zombie.hurt(helper.getLevel().damageSources().fall(), 1), "Fall damage must never be dodged");
        }
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void reflectionUsesHighestLevel(GameTestHelper helper) {
        Player player = helper.makeMockPlayer();
        // Four pieces of Reflection II used to reflect 200% of the damage; now it is 50%.
        player.setItemSlot(EquipmentSlot.HEAD, enchanted(Items.LEATHER_HELMET, ModEnchantments.REFLECTION, 2));
        player.setItemSlot(EquipmentSlot.CHEST, enchanted(Items.LEATHER_CHESTPLATE, ModEnchantments.REFLECTION, 2));
        player.setItemSlot(EquipmentSlot.LEGS, enchanted(Items.LEATHER_LEGGINGS, ModEnchantments.REFLECTION, 2));
        player.setItemSlot(EquipmentSlot.FEET, enchanted(Items.LEATHER_BOOTS, ModEnchantments.REFLECTION, 2));
        // A player attacker, so the damage does not scale with difficulty.
        Player attacker = helper.makeMockPlayer();

        float before = player.getHealth();
        player.hurt(playerAttack(helper, attacker), 4);
        float taken = 4; // mock players never tick, so worn armor adds no armor points
        float reflected = taken * 0.5F;
        helper.assertTrue(near(player.getHealth(), before - taken + reflected), "Player should heal the reflected amount, health " + player.getHealth());
        helper.assertTrue(near(attacker.getMaxHealth() - attacker.getHealth(), reflected), "Attacker should take 50% back, took " + (attacker.getMaxHealth() - attacker.getHealth()));
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void scaredGrantsSpeedWhenAttacked(GameTestHelper helper) {
        Pig pig = helper.spawn(EntityType.PIG, 3, 1, 3);
        pig.setItemSlot(EquipmentSlot.LEGS, enchanted(Items.IRON_LEGGINGS, ModEnchantments.SCARED, 2));
        pig.hurt(helper.getLevel().damageSources().fall(), 1);
        helper.assertTrue(!pig.hasEffect(MobEffects.MOVEMENT_SPEED), "Fall damage must not trigger Scared");
        pig.invulnerableTime = 0;
        pig.hurt(playerAttack(helper, helper.makeMockPlayer()), 1);
        helper.assertTrue(pig.hasEffect(MobEffects.MOVEMENT_SPEED) && pig.getEffect(MobEffects.MOVEMENT_SPEED).getAmplifier() == 1,
                "Scared II should grant Speed II when attacked");

        // A hit fully soaked by absorption hearts still counts as being attacked.
        Pig absorbing = helper.spawn(EntityType.PIG, 6, 1, 6);
        absorbing.setItemSlot(EquipmentSlot.LEGS, enchanted(Items.IRON_LEGGINGS, ModEnchantments.SCARED, 1));
        absorbing.setAbsorptionAmount(10);
        absorbing.hurt(playerAttack(helper, helper.makeMockPlayer()), 1);
        helper.assertTrue(absorbing.getHealth() == absorbing.getMaxHealth() && absorbing.hasEffect(MobEffects.MOVEMENT_SPEED),
                "Scared should trigger when absorption takes the whole hit");
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void weaponCursesAndParalysisApplyOnHit(GameTestHelper helper) {
        Zombie fading = helper.spawn(EntityType.ZOMBIE, 1, 1, 1);
        fading.setNoAi(true);
        fading.setItemInHand(InteractionHand.MAIN_HAND, enchanted(Items.IRON_SWORD, ModEnchantments.FADING, 1));
        Pig fadingTarget = helper.spawn(EntityType.PIG, 1, 1, 2);
        helper.assertTrue(fading.doHurtTarget(fadingTarget), "Attack should land");
        helper.assertTrue(fadingTarget.hasEffect(MobEffects.INVISIBILITY), "Curse of Fading should make the target invisible");

        Zombie paralysis = helper.spawn(EntityType.ZOMBIE, 5, 1, 5);
        paralysis.setNoAi(true);
        paralysis.setItemInHand(InteractionHand.MAIN_HAND, enchanted(Items.IRON_SWORD, ModEnchantments.PARALYSIS, 1));
        Pig paralysisTarget = helper.spawn(EntityType.PIG, 5, 1, 6);
        helper.assertTrue(paralysis.doHurtTarget(paralysisTarget), "Attack should land");
        helper.assertTrue(paralysisTarget.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "Paralysis should slow the target");
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void armorEnchantmentsReactToAttackers(GameTestHelper helper) {
        Player ignited = helper.makeMockPlayer();
        ignited.setItemSlot(EquipmentSlot.CHEST, enchanted(Items.LEATHER_CHESTPLATE, ModEnchantments.IGNITION, 1));
        Zombie attacker = helper.spawn(EntityType.ZOMBIE, 2, 1, 2);
        attacker.setNoAi(true);
        helper.assertTrue(attacker.doHurtTarget(ignited), "Attack should land");
        helper.assertTrue(attacker.getRemainingFireTicks() > 0 && ignited.getRemainingFireTicks() > 0, "Curse of Ignition should set both on fire");

        Player dropper = helper.makeMockPlayer();
        dropper.setItemSlot(EquipmentSlot.CHEST, enchanted(Items.LEATHER_CHESTPLATE, ModEnchantments.DROPPER, 2));
        Spider spider = helper.spawn(EntityType.SPIDER, 5, 1, 5);
        spider.setNoAi(true);
        helper.assertTrue(spider.doHurtTarget(dropper), "Attack should land");
        helper.assertItemEntityPresent(Items.STRING, new BlockPos(5, 1, 5), 2);
        helper.assertItemEntityPresent(Items.SPIDER_EYE, new BlockPos(5, 1, 5), 2);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void magicProtectionOnlyReducesMagic(GameTestHelper helper) {
        List<ItemStack> armor = List.of(enchanted(Items.IRON_CHESTPLATE, ModEnchantments.MAGIC_PROTECTION, 4));
        var sources = helper.getLevel().damageSources();
        helper.assertTrue(EnchantmentHelper.getDamageProtection(armor, sources.magic()) == 10, "Magic Protection IV should give 10 against magic");
        helper.assertTrue(EnchantmentHelper.getDamageProtection(armor, sources.indirectMagic(null, null)) == 10, "Magic Protection should cover indirect magic");
        helper.assertTrue(EnchantmentHelper.getDamageProtection(armor, sources.generic()) == 0, "Magic Protection must not reduce generic damage");
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void midasTurnsDropsIntoGold(GameTestHelper helper) {
        ItemStack midas = enchanted(Items.DIAMOND_PICKAXE, ModEnchantments.MIDAS, 1);
        List<ItemStack> stone = drops(helper, Blocks.STONE.defaultBlockState(), midas);
        helper.assertTrue(stone.size() == 1 && stone.get(0).is(Items.GOLD_NUGGET) && stone.get(0).getCount() == 1, "Stone mined with Midas should drop one gold nugget, got " + stone);
        List<ItemStack> glass = drops(helper, Blocks.GLASS.defaultBlockState(), midas);
        helper.assertTrue(glass.isEmpty(), "Blocks without drops must stay without drops, got " + glass);
        List<ItemStack> plain = drops(helper, Blocks.STONE.defaultBlockState(), new ItemStack(Items.DIAMOND_PICKAXE));
        helper.assertTrue(plain.size() == 1 && plain.get(0).is(Items.COBBLESTONE), "Without Midas stone drops cobblestone, got " + plain);
        helper.succeed();
    }

    private static List<ItemStack> drops(GameTestHelper helper, BlockState state, ItemStack tool) {
        LootParams.Builder params = new LootParams.Builder(helper.getLevel())
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(helper.absolutePos(BlockPos.ZERO)))
                .withParameter(LootContextParams.TOOL, tool);
        return state.getDrops(params);
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void sickleHarvestsMatureNeighbours(GameTestHelper helper) {
        BlockState ripe = Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, CropBlock.MAX_AGE);
        for (int x = 1; x <= 3; x++) {
            for (int z = 1; z <= 3; z++) {
                helper.setBlock(x, 1, z, Blocks.FARMLAND);
                helper.setBlock(x, 2, z, ripe);
            }
        }
        helper.setBlock(1, 2, 1, Blocks.WHEAT.defaultBlockState());

        FakePlayer player = fakePlayer(helper, "ee-sickle");
        player.setItemInHand(InteractionHand.MAIN_HAND, enchanted(Items.IRON_HOE, ModEnchantments.SICKLE, 1));
        player.gameMode.destroyBlock(helper.absolutePos(new BlockPos(2, 2, 2)));
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);

        for (int x = 1; x <= 3; x++) {
            for (int z = 1; z <= 3; z++) {
                if (x == 1 && z == 1) {
                    helper.assertBlockPresent(Blocks.WHEAT, x, 2, z);
                } else {
                    helper.assertBlockNotPresent(Blocks.WHEAT, x, 2, z);
                }
            }
        }
        helper.assertItemEntityPresent(Items.WHEAT, new BlockPos(2, 2, 2), 3);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void bowEnchantmentsTagArrowsFromTheFiringBow(GameTestHelper helper) {
        Skeleton freeze = helper.spawn(EntityType.SKELETON, 1, 1, 1);
        freeze.setItemInHand(InteractionHand.MAIN_HAND, enchanted(Items.BOW, ModEnchantments.FREEZE, 1));
        helper.assertTrue(ProjectileHandler.isFreezeArrow(new Arrow(helper.getLevel(), freeze)), "Arrows from a Freeze bow should be tagged");

        Skeleton plain = helper.spawn(EntityType.SKELETON, 5, 1, 5);
        plain.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BOW));
        plain.setItemInHand(InteractionHand.OFF_HAND, enchanted(Items.BOW, ModEnchantments.FREEZE, 1));
        helper.assertTrue(!ProjectileHandler.isFreezeArrow(new Arrow(helper.getLevel(), plain)), "Only the firing bow counts, not the off hand");
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
    public void freezeArrowsRootTheTarget(GameTestHelper helper) {
        helper.setBlock(3, 0, 3, Blocks.STONE);
        Zombie zombie = helper.spawn(EntityType.ZOMBIE, 3, 1, 3);
        zombie.setNoAi(true);
        Player player = helper.makeMockPlayer();
        player.setItemInHand(InteractionHand.MAIN_HAND, enchanted(Items.BOW, ModEnchantments.FREEZE, 1));
        Arrow arrow = new Arrow(helper.getLevel(), player);
        Vec3 start = helper.absoluteVec(new Vec3(3.5, 5, 3.5));
        arrow.moveTo(start.x, start.y, start.z, 0, 90);
        arrow.setDeltaMovement(0, -1.5, 0);
        helper.getLevel().addFreshEntity(arrow);
        helper.succeedWhen(() -> helper.assertTrue(zombie.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)
                && zombie.getEffect(MobEffects.MOVEMENT_SLOWDOWN).getAmplifier() == 30, "Zombie should be frozen"));
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
    public void explosiveTipArrowsExplode(GameTestHelper helper) {
        for (int x = 1; x <= 5; x++) {
            for (int z = 1; z <= 5; z++) {
                helper.setBlock(x, 1, z, Blocks.DIRT);
            }
        }
        Player player = helper.makeMockPlayer();
        player.setItemInHand(InteractionHand.MAIN_HAND, enchanted(Items.BOW, ModEnchantments.EXPLOSIVE_TIP, 1));
        Arrow arrow = new Arrow(helper.getLevel(), player);
        Vec3 start = helper.absoluteVec(new Vec3(3.5, 5, 3.5));
        arrow.moveTo(start.x, start.y, start.z, 0, 90);
        arrow.setDeltaMovement(0, -1.5, 0);
        helper.getLevel().addFreshEntity(arrow);
        helper.succeedWhen(() -> {
            helper.assertTrue(arrow.isRemoved(), "Arrow should be consumed by the explosion");
            helper.assertBlockNotPresent(Blocks.DIRT, 3, 1, 3);
        });
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void enduringItemsNeverDespawn(GameTestHelper helper) {
        ItemEntity enduring = new ItemEntity(helper.getLevel(), 0, 0, 0, enchanted(Items.DIAMOND_SWORD, ModEnchantments.ENDURING, 1));
        ItemEntity plain = new ItemEntity(helper.getLevel(), 0, 0, 0, new ItemStack(Items.DIAMOND_SWORD));
        helper.assertTrue(enduring.saveWithoutId(new CompoundTag()).getShort("Age") == Short.MIN_VALUE, "Enduring items should have an unlimited lifetime");
        helper.assertTrue(plain.saveWithoutId(new CompoundTag()).getShort("Age") == 0, "Plain items should despawn normally");
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
    public void detonationExplodesOnDespawn(GameTestHelper helper) {
        helper.setBlock(3, 1, 3, Blocks.DIRT);
        Vec3 pos = helper.absoluteVec(new Vec3(3.5, 2, 3.5));
        ItemEntity item = new ItemEntity(helper.getLevel(), pos.x, pos.y, pos.z, enchanted(Items.IRON_PICKAXE, ModEnchantments.DETONATION, 2));
        CompoundTag tag = item.saveWithoutId(new CompoundTag());
        tag.putShort("Age", (short) 5995);
        item.load(tag);
        helper.getLevel().addFreshEntity(item);
        helper.succeedWhen(() -> {
            helper.assertTrue(item.isRemoved(), "Item should have despawned");
            helper.assertBlockNotPresent(Blocks.DIRT, 3, 1, 3);
        });
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void weighingAndRustingTickOnPlayers(GameTestHelper helper) {
        FakePlayer player = fakePlayer(helper, "ee-equipment");
        player.setItemSlot(EquipmentSlot.FEET, enchanted(Items.IRON_BOOTS, ModEnchantments.WEIGHING, 1));
        ItemStack helmet = enchanted(Items.IRON_HELMET, ModEnchantments.RUSTING, 1);
        player.setItemSlot(EquipmentSlot.HEAD, helmet);

        player.tickCount = EquipmentHandler.RUSTING_INTERVAL_TICKS;
        EquipmentHandler.onPlayerTick(player);
        double cursedSpeed = player.getAttributeValue(Attributes.MOVEMENT_SPEED);
        helper.assertTrue(cursedSpeed < player.getAttributeBaseValue(Attributes.MOVEMENT_SPEED), "Curse of Weighing should slow the wearer");
        helper.assertTrue(helmet.getDamageValue() == 1, "Curse of Rusting should damage the item every interval");

        player.tickCount++;
        EquipmentHandler.onPlayerTick(player);
        helper.assertTrue(helmet.getDamageValue() == 1, "Curse of Rusting should only act on the interval");

        player.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
        player.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
        EquipmentHandler.onPlayerTick(player);
        helper.assertTrue(player.getAttributeValue(Attributes.MOVEMENT_SPEED) == player.getAttributeBaseValue(Attributes.MOVEMENT_SPEED), "Removing the boots should lift Weighing");
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void everyEnchantmentIsRegistered(GameTestHelper helper) {
        long ours = BuiltInRegistries.ENCHANTMENT.keySet().stream().filter(id -> id.getNamespace().equals("enchantment_enhancements")).count();
        helper.assertTrue(ours == 18, "Expected 18 enchantments, found " + ours);
        helper.succeed();
    }
}
