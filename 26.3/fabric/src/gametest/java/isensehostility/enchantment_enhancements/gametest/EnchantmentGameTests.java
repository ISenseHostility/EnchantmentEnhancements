package isensehostility.enchantment_enhancements.gametest;

import com.mojang.authlib.GameProfile;
import isensehostility.enchantment_enhancements.EnchantmentEnhancements;
import isensehostility.enchantment_enhancements.registry.ModEnchantments;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.MixinEnvironment;

import java.util.List;
import java.util.UUID;

/**
 * Development-only game tests, run with {@code ./gradlew :fabric:runGametest}. They exercise the
 * enchantment data, the common code, the mixins and the Balm wiring in a real server.
 */
public class EnchantmentGameTests {

    private static Registry<Enchantment> enchantments(GameTestHelper helper) {
        return helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
    }

    private static Holder<Enchantment> holder(GameTestHelper helper, ResourceKey<Enchantment> key) {
        return enchantments(helper).getOrThrow(key);
    }

    private static ItemStack enchanted(GameTestHelper helper, Item item, ResourceKey<Enchantment> enchantment, int level) {
        ItemStack stack = new ItemStack(item);
        stack.enchant(holder(helper, enchantment), level);
        return stack;
    }

    private static Player mockPlayer(GameTestHelper helper) {
        return helper.makeMockPlayer(GameType.SURVIVAL);
    }

    private static FakePlayer fakePlayer(GameTestHelper helper, String name) {
        return FakePlayer.get(helper.getLevel(), new GameProfile(UUID.nameUUIDFromBytes(name.getBytes()), name));
    }

    private static DamageSource playerAttack(GameTestHelper helper, Player player) {
        return helper.getLevel().damageSources().playerAttack(player);
    }

    private static boolean hurt(GameTestHelper helper, LivingEntity victim, DamageSource source, float amount) {
        return victim.hurtServer(helper.getLevel(), source, amount);
    }

    private static boolean attack(GameTestHelper helper, Mob attacker, LivingEntity target) {
        return attacker.doHurtTarget(helper.getLevel(), target);
    }

    private static boolean near(float actual, float expected) {
        return Math.abs(actual - expected) < 0.01F;
    }

    @GameTest
    public void mixinsApply(GameTestHelper helper) {
        // Force-loads every mixin target; a mixin that fails to apply throws here.
        MixinEnvironment.getCurrentEnvironment().audit();
        helper.succeed();
    }

    @GameTest
    public void enchantmentsAndTagsLoad(GameTestHelper helper) {
        Registry<Enchantment> registry = enchantments(helper);
        long ours = registry.keySet().stream().filter(id -> id.getNamespace().equals(EnchantmentEnhancements.MOD_ID)).count();
        helper.assertTrue(ours == 18, "Expected 18 enchantments, found " + ours);
        List<ResourceKey<Enchantment>> curses = List.of(ModEnchantments.DETONATION, ModEnchantments.FADING, ModEnchantments.IGNITION,
                ModEnchantments.MIDAS, ModEnchantments.RUSTING, ModEnchantments.WEIGHING);
        for (ResourceKey<Enchantment> curse : curses) {
            helper.assertTrue(holder(helper, curse).is(EnchantmentTags.CURSE), curse.identifier() + " should be a curse");
        }
        helper.assertTrue(!holder(helper, ModEnchantments.BEHEADING).is(EnchantmentTags.CURSE), "Beheading is not a curse");
        helper.assertTrue(holder(helper, ModEnchantments.BEHEADING).is(EnchantmentTags.IN_ENCHANTING_TABLE), "Enchantments should be in the enchanting table");
        helper.assertTrue(!Enchantment.areCompatible(holder(helper, ModEnchantments.DROPPER), registry.getOrThrow(net.minecraft.world.item.enchantment.Enchantments.THORNS)),
                "Dropper and Thorns are exclusive");
        helper.assertTrue(!Enchantment.areCompatible(holder(helper, ModEnchantments.DETONATION), holder(helper, ModEnchantments.ENDURING)),
                "Detonation and Enduring are exclusive");
        helper.succeed();
    }

    @GameTest
    public void enchantingTableRespectsItemsAndBooks(GameTestHelper helper) {
        List<Holder<Enchantment>> curses = List.of(ModEnchantments.DETONATION, ModEnchantments.FADING, ModEnchantments.IGNITION,
                ModEnchantments.MIDAS, ModEnchantments.RUSTING, ModEnchantments.WEIGHING).stream().map(key -> holder(helper, key)).toList();

        List<Holder<Enchantment>> book = table(helper, Items.BOOK);
        helper.assertTrue(curses.stream().noneMatch(book::contains), "Curses must not be offered for books, got " + book);
        helper.assertTrue(book.contains(holder(helper, ModEnchantments.BEHEADING)), "Beheading should be offered for books");

        List<Holder<Enchantment>> pickaxe = table(helper, Items.DIAMOND_PICKAXE);
        helper.assertTrue(!pickaxe.contains(holder(helper, ModEnchantments.SICKLE)), "Sickle must not be offered for pickaxes");
        helper.assertTrue(pickaxe.contains(holder(helper, ModEnchantments.MIDAS)), "Midas should be offered for pickaxes");

        List<Holder<Enchantment>> hoe = table(helper, Items.DIAMOND_HOE);
        helper.assertTrue(hoe.contains(holder(helper, ModEnchantments.SICKLE)), "Sickle should be offered for hoes");
        helper.assertTrue(!hoe.contains(holder(helper, ModEnchantments.MIDAS)), "Midas must not be offered for hoes");

        List<Holder<Enchantment>> bow = table(helper, Items.BOW);
        helper.assertTrue(bow.contains(holder(helper, ModEnchantments.EXPLOSIVE_TIP)), "Explosive Tip should be offered for bows");
        helper.succeed();
    }

    @GameTest
    public void swordEnchantmentsAlsoFitSpears(GameTestHelper helper) {
        ItemStack spear = new ItemStack(Items.IRON_SPEAR);
        for (ResourceKey<Enchantment> key : List.of(ModEnchantments.BEHEADING, ModEnchantments.BERSERKER, ModEnchantments.PARALYSIS, ModEnchantments.FADING)) {
            helper.assertTrue(holder(helper, key).value().canEnchant(spear), key.identifier() + " should apply to spears");
        }
        helper.assertTrue(table(helper, Items.IRON_SPEAR).contains(holder(helper, ModEnchantments.BEHEADING)), "Beheading should be offered for spears");
        helper.assertTrue(!holder(helper, ModEnchantments.PARALYSIS).value().canEnchant(new ItemStack(Items.IRON_AXE)), "Paralysis must not apply to axes");
        helper.succeed();
    }

    private static List<Holder<Enchantment>> table(GameTestHelper helper, Item item) {
        var possible = enchantments(helper).get(EnchantmentTags.IN_ENCHANTING_TABLE).orElseThrow().stream();
        return EnchantmentHelper.getAvailableEnchantmentResults(30, new ItemStack(item), possible).stream()
                .map(EnchantmentInstance::enchantment).toList();
    }

    @GameTest
    public void beheadingDropsHeads(GameTestHelper helper) {
        Player player = mockPlayer(helper);
        player.setItemInHand(InteractionHand.MAIN_HAND, enchanted(helper, Items.DIAMOND_SWORD, ModEnchantments.BEHEADING, 3));
        BlockPos pos = new BlockPos(3, 1, 3);
        // 60% per kill, so 30 kills without a head would be a bug, not bad luck.
        for (int i = 0; i < 30; i++) {
            hurt(helper, helper.spawn(EntityTypes.ZOMBIE, pos), playerAttack(helper, player), 1000);
        }
        helper.assertItemEntityPresent(Items.ZOMBIE_HEAD, pos, 3);

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND_SWORD));
        BlockPos other = new BlockPos(6, 1, 6);
        for (int i = 0; i < 30; i++) {
            hurt(helper, helper.spawn(EntityTypes.CREEPER, other), playerAttack(helper, player), 1000);
        }
        helper.assertItemEntityCountIs(Items.CREEPER_HEAD, other, 1, 0);
        helper.succeed();
    }

    @GameTest
    public void berserkerScalesWithLowHealth(GameTestHelper helper) {
        Player player = mockPlayer(helper);
        player.setItemInHand(InteractionHand.MAIN_HAND, enchanted(helper, Items.IRON_SWORD, ModEnchantments.BERSERKER, 3));

        Pig healthy = helper.spawn(EntityTypes.PIG, 2, 1, 2);
        hurt(helper, healthy, playerAttack(helper, player), 4);
        helper.assertTrue(near(healthy.getHealth(), 6), "Full health attacker should deal normal damage, pig at " + healthy.getHealth());

        player.setHealth(5);
        Pig target = helper.spawn(EntityTypes.PIG, 5, 1, 5);
        hurt(helper, target, playerAttack(helper, player), 4);
        helper.assertTrue(near(target.getHealth(), 10 - 4 * 1.8F), "Berserker III at low health should deal 1.8x, pig at " + target.getHealth());
        helper.succeed();
    }

    @GameTest
    public void dodgeOnlyAvoidsAttacks(GameTestHelper helper) {
        Zombie zombie = helper.spawn(EntityTypes.ZOMBIE, 3, 1, 3);
        zombie.setNoAi(true);
        zombie.setItemSlot(EquipmentSlot.LEGS, enchanted(helper, Items.IRON_LEGGINGS, ModEnchantments.DODGE, 2));
        Player player = mockPlayer(helper);

        int dodged = 0;
        for (int i = 0; i < 400; i++) {
            zombie.damageCooldownTime = 0;
            zombie.setHealth(zombie.getMaxHealth());
            if (!hurt(helper, zombie, playerAttack(helper, player), 1)) {
                dodged++;
            }
        }
        // Dodge II is 30%: expect ~120 of 400.
        helper.assertTrue(dodged > 70 && dodged < 170, "Dodge II should avoid about 30% of attacks, avoided " + dodged + "/400");

        for (int i = 0; i < 100; i++) {
            zombie.damageCooldownTime = 0;
            zombie.setHealth(zombie.getMaxHealth());
            helper.assertTrue(hurt(helper, zombie, helper.getLevel().damageSources().fall(), 1), "Fall damage must never be dodged");
        }
        helper.succeed();
    }

    @GameTest
    public void reflectionUsesHighestLevel(GameTestHelper helper) {
        Player player = mockPlayer(helper);
        // Four pieces of Reflection II used to reflect 200% of the damage; now it is 50%.
        player.setItemSlot(EquipmentSlot.HEAD, enchanted(helper, Items.LEATHER_HELMET, ModEnchantments.REFLECTION, 2));
        player.setItemSlot(EquipmentSlot.CHEST, enchanted(helper, Items.LEATHER_CHESTPLATE, ModEnchantments.REFLECTION, 2));
        player.setItemSlot(EquipmentSlot.LEGS, enchanted(helper, Items.LEATHER_LEGGINGS, ModEnchantments.REFLECTION, 2));
        player.setItemSlot(EquipmentSlot.FEET, enchanted(helper, Items.LEATHER_BOOTS, ModEnchantments.REFLECTION, 2));
        // A player attacker, so the damage does not scale with difficulty.
        Player attacker = mockPlayer(helper);

        float before = player.getHealth();
        hurt(helper, player, playerAttack(helper, attacker), 4);
        float taken = 4; // mock players never tick, so worn armor adds no armor points
        float reflected = taken * 0.5F;
        helper.assertTrue(near(player.getHealth(), before - taken + reflected), "Player should heal the reflected amount, health " + player.getHealth());
        helper.assertTrue(near(attacker.getMaxHealth() - attacker.getHealth(), reflected), "Attacker should take 50% back, took " + (attacker.getMaxHealth() - attacker.getHealth()));

        // Hits fully soaked by absorption hearts still count.
        Player absorbing = mockPlayer(helper);
        absorbing.setItemSlot(EquipmentSlot.CHEST, enchanted(helper, Items.LEATHER_CHESTPLATE, ModEnchantments.REFLECTION, 1));
        absorbing.setAbsorptionAmount(10);
        Player attacker2 = mockPlayer(helper);
        hurt(helper, absorbing, playerAttack(helper, attacker2), 4);
        helper.assertTrue(near(attacker2.getMaxHealth() - attacker2.getHealth(), 1), "Absorbed hits should still be reflected");
        helper.succeed();
    }

    @GameTest
    public void scaredGrantsSpeedWhenAttacked(GameTestHelper helper) {
        Pig pig = helper.spawn(EntityTypes.PIG, 3, 1, 3);
        pig.setItemSlot(EquipmentSlot.LEGS, enchanted(helper, Items.IRON_LEGGINGS, ModEnchantments.SCARED, 2));
        hurt(helper, pig, helper.getLevel().damageSources().fall(), 1);
        helper.assertTrue(!pig.hasEffect(MobEffects.SPEED), "Fall damage must not trigger Scared");

        Zombie attacker = helper.spawn(EntityTypes.ZOMBIE, 3, 1, 4);
        attacker.setNoAi(true);
        pig.damageCooldownTime = 0;
        helper.assertTrue(attack(helper, attacker, pig), "Attack should land");
        helper.assertTrue(pig.hasEffect(MobEffects.SPEED) && pig.getEffect(MobEffects.SPEED).getAmplifier() == 1,
                "Scared II should grant Speed II when attacked");
        helper.succeed();
    }

    @GameTest
    public void weaponCursesAndParalysisApplyOnHit(GameTestHelper helper) {
        Zombie fading = helper.spawn(EntityTypes.ZOMBIE, 1, 1, 1);
        fading.setNoAi(true);
        fading.setItemInHand(InteractionHand.MAIN_HAND, enchanted(helper, Items.IRON_SWORD, ModEnchantments.FADING, 1));
        Pig fadingTarget = helper.spawn(EntityTypes.PIG, 1, 1, 2);
        helper.assertTrue(attack(helper, fading, fadingTarget), "Attack should land");
        helper.assertTrue(fadingTarget.hasEffect(MobEffects.INVISIBILITY), "Curse of Fading should make the target invisible");

        Zombie paralysis = helper.spawn(EntityTypes.ZOMBIE, 5, 1, 5);
        paralysis.setNoAi(true);
        paralysis.setItemInHand(InteractionHand.MAIN_HAND, enchanted(helper, Items.IRON_SWORD, ModEnchantments.PARALYSIS, 1));
        Pig paralysisTarget = helper.spawn(EntityTypes.PIG, 5, 1, 6);
        helper.assertTrue(attack(helper, paralysis, paralysisTarget), "Attack should land");
        helper.assertTrue(paralysisTarget.hasEffect(MobEffects.SLOWNESS)
                && paralysisTarget.getEffect(MobEffects.SLOWNESS).getAmplifier() == 30, "Paralysis should root the target");
        helper.succeed();
    }

    @GameTest
    public void armorEnchantmentsReactToAttackers(GameTestHelper helper) {
        Player ignited = mockPlayer(helper);
        ignited.setItemSlot(EquipmentSlot.CHEST, enchanted(helper, Items.LEATHER_CHESTPLATE, ModEnchantments.IGNITION, 1));
        Zombie attacker = helper.spawn(EntityTypes.ZOMBIE, 2, 1, 2);
        attacker.setNoAi(true);
        helper.assertTrue(attack(helper, attacker, ignited), "Attack should land");
        helper.assertTrue(attacker.getRemainingFireTicks() > 0 && ignited.getRemainingFireTicks() > 0, "Curse of Ignition should set both on fire");

        Player dropper = mockPlayer(helper);
        dropper.setItemSlot(EquipmentSlot.CHEST, enchanted(helper, Items.LEATHER_CHESTPLATE, ModEnchantments.DROPPER, 2));
        Spider spider = helper.spawn(EntityTypes.SPIDER, 5, 1, 5);
        spider.setNoAi(true);
        helper.assertTrue(attack(helper, spider, dropper), "Attack should land");
        helper.assertItemEntityPresent(Items.STRING, new BlockPos(5, 1, 5), 2);
        helper.assertItemEntityPresent(Items.SPIDER_EYE, new BlockPos(5, 1, 5), 2);
        helper.succeed();
    }

    @GameTest
    public void magicProtectionOnlyReducesMagic(GameTestHelper helper) {
        ArmorStand stand = helper.spawn(EntityTypes.ARMOR_STAND, 3, 1, 3);
        stand.setItemSlot(EquipmentSlot.CHEST, enchanted(helper, Items.IRON_CHESTPLATE, ModEnchantments.MAGIC_PROTECTION, 4));
        var sources = helper.getLevel().damageSources();
        helper.assertTrue(near(EnchantmentHelper.getDamageProtection(helper.getLevel(), stand, sources.magic()), 10), "Magic Protection IV should give 10 against magic");
        helper.assertTrue(near(EnchantmentHelper.getDamageProtection(helper.getLevel(), stand, sources.indirectMagic(null, null)), 10), "Magic Protection should cover indirect magic");
        helper.assertTrue(near(EnchantmentHelper.getDamageProtection(helper.getLevel(), stand, sources.generic()), 0), "Magic Protection must not reduce generic damage");
        helper.succeed();
    }

    @GameTest
    public void midasTurnsDropsIntoGold(GameTestHelper helper) {
        ItemStack midas = enchanted(helper, Items.DIAMOND_PICKAXE, ModEnchantments.MIDAS, 1);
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

    @GameTest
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
        player.setItemInHand(InteractionHand.MAIN_HAND, enchanted(helper, Items.IRON_HOE, ModEnchantments.SICKLE, 1));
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

    private static Arrow fireDown(GameTestHelper helper, Player shooter, ItemStack bow, Vec3 relativeStart) {
        Arrow arrow = new Arrow(helper.getLevel(), shooter, new ItemStack(Items.ARROW), bow);
        Vec3 start = helper.absoluteVec(relativeStart);
        arrow.snapTo(start.x, start.y, start.z, 0, 90);
        arrow.setDeltaMovement(0, -1.5, 0);
        helper.getLevel().addFreshEntity(arrow);
        return arrow;
    }

    @GameTest(maxTicks = 100)
    public void freezeArrowsRootTheTarget(GameTestHelper helper) {
        helper.setBlock(3, 0, 3, Blocks.STONE);
        Zombie zombie = helper.spawn(EntityTypes.ZOMBIE, 3, 1, 3);
        zombie.setNoAi(true);
        fireDown(helper, mockPlayer(helper), enchanted(helper, Items.BOW, ModEnchantments.FREEZE, 1), new Vec3(3.5, 5, 3.5));
        helper.succeedWhen(() -> helper.assertTrue(zombie.hasEffect(MobEffects.SLOWNESS)
                && zombie.getEffect(MobEffects.SLOWNESS).getAmplifier() == 30, "Zombie should be frozen"));
    }

    @GameTest
    public void freezeIgnoresMeleeHitsWithTheBow(GameTestHelper helper) {
        Zombie attacker = helper.spawn(EntityTypes.ZOMBIE, 2, 1, 2);
        attacker.setNoAi(true);
        attacker.setItemInHand(InteractionHand.MAIN_HAND, enchanted(helper, Items.BOW, ModEnchantments.FREEZE, 1));
        Pig pig = helper.spawn(EntityTypes.PIG, 2, 1, 3);
        helper.assertTrue(attack(helper, attacker, pig), "Attack should land");
        helper.assertTrue(!pig.hasEffect(MobEffects.SLOWNESS), "Hitting with a Freeze bow must not freeze");
        helper.succeed();
    }

    @GameTest(maxTicks = 100)
    public void explosiveTipArrowsExplode(GameTestHelper helper) {
        for (int x = 1; x <= 5; x++) {
            for (int z = 1; z <= 5; z++) {
                helper.setBlock(x, 1, z, Blocks.DIRT);
            }
        }
        Arrow arrow = fireDown(helper, mockPlayer(helper), enchanted(helper, Items.BOW, ModEnchantments.EXPLOSIVE_TIP, 1), new Vec3(3.5, 5, 3.5));
        helper.succeedWhen(() -> {
            helper.assertTrue(arrow.isRemoved(), "Arrow should be consumed by the explosion");
            helper.assertBlockNotPresent(Blocks.DIRT, 3, 1, 3);
        });
    }

    @GameTest
    public void enduringItemsNeverDespawn(GameTestHelper helper) {
        ItemEntity enduring = new ItemEntity(helper.getLevel(), 0, 0, 0, enchanted(helper, Items.DIAMOND_SWORD, ModEnchantments.ENDURING, 1));
        ItemEntity plain = new ItemEntity(helper.getLevel(), 0, 0, 0, new ItemStack(Items.DIAMOND_SWORD));
        helper.assertTrue(enduring.getAge() == Short.MIN_VALUE, "Enduring items should have an unlimited lifetime");
        helper.assertTrue(plain.getAge() == 0, "Plain items should despawn normally");
        helper.succeed();
    }

    @GameTest(maxTicks = 100)
    public void detonationExplodesOnDespawn(GameTestHelper helper) {
        helper.setBlock(3, 1, 3, Blocks.DIRT);
        Vec3 pos = helper.absoluteVec(new Vec3(3.5, 2, 3.5));
        ItemEntity item = new ItemEntity(helper.getLevel(), pos.x, pos.y, pos.z, enchanted(helper, Items.IRON_PICKAXE, ModEnchantments.DETONATION, 2));
        ServerLevel level = helper.getLevel();
        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, level.registryAccess());
        item.saveWithoutId(output);
        CompoundTag tag = output.buildResult();
        tag.putShort("Age", (short) 5995);
        item.load(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), tag));
        helper.getLevel().addFreshEntity(item);
        helper.succeedWhen(() -> {
            helper.assertTrue(item.isRemoved(), "Item should have despawned");
            helper.assertBlockNotPresent(Blocks.DIRT, 3, 1, 3);
        });
    }

    @GameTest(maxTicks = 300)
    public void weighingAndRustingActWhileWorn(GameTestHelper helper) {
        ArmorStand stand = helper.spawn(EntityTypes.ARMOR_STAND, 3, 1, 3);
        stand.setItemSlot(EquipmentSlot.FEET, enchanted(helper, Items.IRON_BOOTS, ModEnchantments.WEIGHING, 1));
        ItemStack chestplate = enchanted(helper, Items.IRON_CHESTPLATE, ModEnchantments.RUSTING, 1);
        stand.setItemSlot(EquipmentSlot.CHEST, chestplate);
        double base = stand.getAttributeBaseValue(Attributes.MOVEMENT_SPEED);
        // Rusting acts every 200 ticks of the wearer's life.
        helper.succeedWhen(() -> {
            helper.assertTrue(stand.getAttributeValue(Attributes.MOVEMENT_SPEED) < base, "Curse of Weighing should slow the wearer");
            helper.assertTrue(stand.getItemBySlot(EquipmentSlot.CHEST).getDamageValue() == 1, "Curse of Rusting should have damaged the chestplate once");
        });
    }
}
