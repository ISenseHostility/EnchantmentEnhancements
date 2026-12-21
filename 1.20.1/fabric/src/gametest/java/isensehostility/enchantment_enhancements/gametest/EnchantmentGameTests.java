package isensehostility.enchantment_enhancements.gametest;

import com.mojang.authlib.GameProfile;
import isensehostility.enchantment_enhancements.EnchantmentEnhancementsConfig;
import isensehostility.enchantment_enhancements.handler.CombatHandler;
import isensehostility.enchantment_enhancements.handler.EquipmentHandler;
import isensehostility.enchantment_enhancements.handler.ItemEntityHandler;
import isensehostility.enchantment_enhancements.handler.MobLootHandler;
import isensehostility.enchantment_enhancements.handler.ProjectileHandler;
import isensehostility.enchantment_enhancements.handler.RootHandler;
import isensehostility.enchantment_enhancements.handler.ToolHandler;
import isensehostility.enchantment_enhancements.registry.ModEnchantments;
import net.blay09.mods.balm.api.DeferredObject;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.MixinEnvironment;

import java.util.ArrayList;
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

    /**
     * Runs the action with a game rule switched off. 1.20.1 game tests have no test environments,
     * so the rule is set and restored around code that runs within this tick.
     */
    private static void withRuleOff(GameTestHelper helper, GameRules.Key<GameRules.BooleanValue> rule, Runnable action) {
        GameRules.BooleanValue value = helper.getLevel().getGameRules().getRule(rule);
        boolean before = value.get();
        value.set(false, helper.getLevel().getServer());
        try {
            action.run();
        } finally {
            value.set(before, helper.getLevel().getServer());
        }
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
    public void dodgeSkipsHitsTheHurtCooldownIgnores(GameTestHelper helper) {
        Zombie zombie = helper.spawn(EntityType.ZOMBIE, 3, 1, 3);
        zombie.setNoAi(true);
        zombie.setItemSlot(EquipmentSlot.LEGS, enchanted(Items.IRON_LEGGINGS, ModEnchantments.DODGE, 4));
        Player player = helper.makeMockPlayer();

        int dodgedWeak = 0;
        int dodgedHard = 0;
        for (int i = 0; i < 400; i++) {
            zombie.invulnerableTime = 0;
            zombie.setHealth(zombie.getMaxHealth());
            // Fall damage can't be dodged. It starts the hurt cooldown, with 5 as the hit to beat.
            helper.assertTrue(zombie.hurt(helper.getLevel().damageSources().fall(), 5), "Fall damage should land");
            // A weaker attack during the cooldown is ignored by vanilla, so it is never dodged.
            if (CombatHandler.tryDodge(zombie, playerAttack(helper, player), 1)) {
                dodgedWeak++;
            }
            // A harder one deals the difference, so it can still be dodged.
            if (!zombie.hurt(playerAttack(helper, player), 10)) {
                dodgedHard++;
            }
        }
        helper.assertTrue(dodgedWeak == 0, "Hits the hurt cooldown ignores must not be dodged, dodged " + dodgedWeak + "/400");
        // Dodge IV is 60%: expect ~240 of 400.
        helper.assertTrue(dodgedHard > 190 && dodgedHard < 290, "Harder hits during the cooldown should still be dodged, dodged " + dodgedHard + "/400");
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
    public void reflectionOnlyHealsWhenTheHitLands(GameTestHelper helper) {
        Player player = helper.makeMockPlayer();
        player.setItemSlot(EquipmentSlot.CHEST, enchanted(Items.LEATHER_CHESTPLATE, ModEnchantments.REFLECTION, 2));
        // The reflected hit can't hurt an invulnerable attacker (as with creative mode or a dodge).
        Player attacker = helper.makeMockPlayer();
        attacker.setInvulnerable(true);

        float before = player.getHealth();
        player.hurt(playerAttack(helper, attacker), 4);
        helper.assertTrue(near(attacker.getHealth(), attacker.getMaxHealth()), "The invulnerable attacker should take no damage");
        helper.assertTrue(near(player.getHealth(), before - 4), "Reflection must not heal when the reflected hit does not land, health " + player.getHealth());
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
    public void paralysisHasACooldown(GameTestHelper helper) {
        Zombie attacker = helper.spawn(EntityType.ZOMBIE, 1, 1, 1);
        attacker.setNoAi(true);
        attacker.setItemInHand(InteractionHand.MAIN_HAND, enchanted(Items.IRON_SWORD, ModEnchantments.PARALYSIS, 1));
        Pig pig = helper.spawn(EntityType.PIG, 1, 1, 2);
        helper.assertTrue(attacker.doHurtTarget(pig), "Attack should land");
        helper.assertTrue(pig.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "Paralysis should root the pig");

        pig.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
        pig.invulnerableTime = 0;
        pig.setHealth(pig.getMaxHealth());
        helper.assertTrue(attacker.doHurtTarget(pig), "Attack should land");
        helper.assertTrue(!pig.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "Paralysis must not root the same target again within its cooldown");

        Pig other = helper.spawn(EntityType.PIG, 4, 1, 4);
        helper.assertTrue(attacker.doHurtTarget(other), "Attack should land");
        helper.assertTrue(other.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "The cooldown is per target");
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void dropperHasACooldown(GameTestHelper helper) {
        Player wearer = helper.makeMockPlayer();
        wearer.setItemSlot(EquipmentSlot.CHEST, enchanted(Items.LEATHER_CHESTPLATE, ModEnchantments.DROPPER, 2));
        Spider first = helper.spawn(EntityType.SPIDER, 2, 1, 2);
        first.setNoAi(true);
        helper.assertTrue(first.doHurtTarget(wearer), "Attack should land");
        helper.assertItemEntityPresent(Items.STRING, new BlockPos(2, 1, 2), 2);

        wearer.invulnerableTime = 0;
        Spider second = helper.spawn(EntityType.SPIDER, 6, 1, 6);
        second.setNoAi(true);
        helper.assertTrue(second.doHurtTarget(wearer), "Attack should land");
        helper.assertItemEntityCountIs(Items.STRING, new BlockPos(6, 1, 6), 2, 0);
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
    public void exclusiveEnchantments(GameTestHelper helper) {
        Enchantment explosiveTip = ModEnchantments.EXPLOSIVE_TIP.get();
        helper.assertTrue(!explosiveTip.isCompatibleWith(Enchantments.INFINITY_ARROWS) && !Enchantments.INFINITY_ARROWS.isCompatibleWith(explosiveTip),
                "Explosive Tip and Infinity are exclusive");
        Enchantment magicProtection = ModEnchantments.MAGIC_PROTECTION.get();
        for (Enchantment protection : List.of(Enchantments.ALL_DAMAGE_PROTECTION, Enchantments.BLAST_PROTECTION,
                Enchantments.FIRE_PROTECTION, Enchantments.PROJECTILE_PROTECTION)) {
            helper.assertTrue(!magicProtection.isCompatibleWith(protection) && !protection.isCompatibleWith(magicProtection),
                    "Magic Protection and " + BuiltInRegistries.ENCHANTMENT.getKey(protection) + " are exclusive");
        }
        helper.assertTrue(magicProtection.isCompatibleWith(Enchantments.FALL_PROTECTION) && magicProtection.isCompatibleWith(Enchantments.UNBREAKING),
                "Magic Protection still goes with Feather Falling and Unbreaking");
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

        // Every ripe crop was harvested and replanted; the unripe one at (1, 1) was left alone.
        for (int x = 1; x <= 3; x++) {
            for (int z = 1; z <= 3; z++) {
                helper.assertBlockProperty(new BlockPos(x, 2, z), CropBlock.AGE, 0);
            }
        }
        helper.assertItemEntityPresent(Items.WHEAT, new BlockPos(2, 2, 2), 3);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void sickleReplantsWithASeedFromTheDrops(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockState ripe = Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, CropBlock.MAX_AGE);
        BlockPos relative = new BlockPos(2, 2, 2);
        BlockPos pos = helper.absolutePos(relative);
        helper.setBlock(2, 1, 2, Blocks.FARMLAND);
        FakePlayer player = fakePlayer(helper, "ee-sickle-seed");
        player.setItemInHand(InteractionHand.MAIN_HAND, enchanted(Items.IRON_HOE, ModEnchantments.SICKLE, 1));

        // The crop breaks and drops exactly one seed: that seed is planted.
        helper.setBlock(relative, ripe);
        ToolHandler.beforePlayerBreaksBlock(level, player, pos);
        helper.setBlock(relative, Blocks.AIR);
        Vec3 center = Vec3.atCenterOf(pos);
        ItemEntity seed = new ItemEntity(level, center.x, center.y, center.z, new ItemStack(Items.WHEAT_SEEDS));
        level.addFreshEntity(seed);
        ToolHandler.afterPlayerBreaksBlock(level, pos);
        helper.assertTrue(seed.isRemoved(), "The replanted seed should come out of the drops");
        helper.assertBlockProperty(relative, CropBlock.AGE, 0);

        // No seed in the drops, no replanting.
        helper.setBlock(relative, ripe);
        ToolHandler.beforePlayerBreaksBlock(level, player, pos);
        helper.setBlock(relative, Blocks.AIR);
        ToolHandler.afterPlayerBreaksBlock(level, pos);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        helper.assertBlockNotPresent(Blocks.WHEAT, relative);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void sickleOnlyReplantsRipeCrops(GameTestHelper helper) {
        helper.setBlock(2, 1, 2, Blocks.FARMLAND);
        helper.setBlock(2, 2, 2, Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, 3));
        helper.setBlock(5, 1, 5, Blocks.FARMLAND);
        helper.setBlock(5, 2, 5, Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, CropBlock.MAX_AGE));

        FakePlayer player = fakePlayer(helper, "ee-sickle-unripe");
        player.setItemInHand(InteractionHand.MAIN_HAND, enchanted(Items.IRON_HOE, ModEnchantments.SICKLE, 1));
        player.gameMode.destroyBlock(helper.absolutePos(new BlockPos(2, 2, 2)));
        helper.assertBlockNotPresent(Blocks.WHEAT, 2, 2, 2);

        // Without a Sickle, a ripe crop is not replanted either.
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_HOE));
        player.gameMode.destroyBlock(helper.absolutePos(new BlockPos(5, 2, 5)));
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        helper.assertBlockNotPresent(Blocks.WHEAT, 5, 2, 5);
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
        helper.succeedWhen(() -> {
            helper.assertTrue(zombie.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)
                    && zombie.getEffect(MobEffects.MOVEMENT_SLOWDOWN).getAmplifier() == 30, "Zombie should be rooted");
            helper.assertTrue(zombie.isFullyFrozen(), "Zombie should look frozen");
        });
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
    public void freezeFrostIsOnlyForShow(GameTestHelper helper) {
        helper.setBlock(3, 0, 3, Blocks.STONE);
        Pig pig = helper.spawn(EntityType.PIG, 3, 1, 3);
        pig.setNoAi(true);
        float health = pig.getHealth();
        RootHandler.root(pig, null, 50, 0, true);
        helper.startSequence()
                .thenExecuteAfter(45, () -> {
                    // Fully frozen entities take freezing damage every 40 ticks.
                    helper.assertTrue(pig.isFullyFrozen(), "The pig should stay frozen while rooted");
                    helper.assertTrue(near(pig.getHealth(), health), "Freeze's frost must not deal freezing damage, pig at " + pig.getHealth());
                })
                .thenExecuteAfter(10, () -> helper.assertTrue(pig.getTicksFrozen() == 0, "The pig should thaw when the root ends"))
                .thenSucceed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void freezeHasACooldown(GameTestHelper helper) {
        Player shooter = helper.makeMockPlayer();
        shooter.setItemInHand(InteractionHand.MAIN_HAND, enchanted(Items.BOW, ModEnchantments.FREEZE, 1));
        // What an arrow from the bow does when it hits a target, without the flight.
        DamageSource hit = helper.getLevel().damageSources().arrow(new Arrow(helper.getLevel(), shooter), shooter);
        Pig pig = helper.spawn(EntityType.PIG, 1, 1, 1);
        helper.assertTrue(pig.hurt(hit, 1), "The arrow should hit");
        helper.assertTrue(pig.hasEffect(MobEffects.MOVEMENT_SLOWDOWN) && pig.isFullyFrozen(), "Freeze should freeze the pig");

        pig.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
        pig.invulnerableTime = 0;
        helper.assertTrue(pig.hurt(hit, 1), "The arrow should hit");
        helper.assertTrue(!pig.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "Freeze must not freeze the same target again within its cooldown");

        Pig other = helper.spawn(EntityType.PIG, 4, 1, 4);
        helper.assertTrue(other.hurt(hit, 1), "The arrow should hit");
        helper.assertTrue(other.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "The cooldown is per target");
        helper.succeed();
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

    @GameTest(template = EMPTY_STRUCTURE)
    public void enduringItemsSurviveFireAndLava(GameTestHelper helper) {
        var sources = helper.getLevel().damageSources();
        ItemEntity enduring = new ItemEntity(helper.getLevel(), 0, 0, 0, enchanted(Items.DIAMOND_SWORD, ModEnchantments.ENDURING, 1));
        helper.assertTrue(enduring.fireImmune(), "Enduring items should be fire immune");
        helper.assertTrue(!enduring.hurt(sources.lava(), 100) && !enduring.hurt(sources.inFire(), 100) && !enduring.isRemoved(),
                "Enduring items should survive fire and lava");
        ItemEntity plain = new ItemEntity(helper.getLevel(), 0, 0, 0, new ItemStack(Items.DIAMOND_SWORD));
        helper.assertTrue(!plain.fireImmune(), "Plain items should burn");
        plain.hurt(sources.lava(), 100);
        helper.assertTrue(plain.isRemoved(), "Plain items should burn in lava");
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void configDefaultsKeepTheNormalBehaviour(GameTestHelper helper) {
        helper.assertTrue(EnchantmentEnhancementsConfig.explosionsBreakBlocks(), "Explosions should break blocks by default");
        helper.succeed();
    }

    /** An item entity a few ticks away from despawning, above a dirt block. */
    private static ItemEntity despawningItem(GameTestHelper helper, ItemStack stack) {
        helper.setBlock(3, 1, 3, Blocks.DIRT);
        Vec3 pos = helper.absoluteVec(new Vec3(3.5, 2, 3.5));
        ItemEntity item = new ItemEntity(helper.getLevel(), pos.x, pos.y, pos.z, stack);
        CompoundTag tag = item.saveWithoutId(new CompoundTag());
        tag.putShort("Age", (short) 5995);
        item.load(tag);
        return item;
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
    public void detonationExplodesOnDespawn(GameTestHelper helper) {
        ItemEntity item = despawningItem(helper, enchanted(Items.IRON_PICKAXE, ModEnchantments.DETONATION, 2));
        helper.getLevel().addFreshEntity(item);
        helper.succeedWhen(() -> {
            helper.assertTrue(item.isRemoved(), "Item should have despawned");
            helper.assertBlockNotPresent(Blocks.DIRT, 3, 1, 3);
        });
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void detonationFollowsMobGriefing(GameTestHelper helper) {
        ItemEntity item = despawningItem(helper, enchanted(Items.IRON_PICKAXE, ModEnchantments.DETONATION, 2));
        // The despawn hook itself is covered above; here the explosion runs at once, while the rule is off.
        withRuleOff(helper, GameRules.RULE_MOBGRIEFING, () -> ItemEntityHandler.beforeDespawn(item));
        helper.assertBlockPresent(Blocks.DIRT, 3, 1, 3);
        helper.succeed();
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

    @GameTest(template = EMPTY_STRUCTURE)
    public void mobLootTablesLoad(GameTestHelper helper) {
        var lootData = helper.getLevel().getServer().getLootData();
        for (String mob : List.of("player", "zombie", "husk", "drowned", "skeleton", "stray", "wither_skeleton",
                "piglin", "piglin_brute", "zombified_piglin", "creeper", "ender_dragon")) {
            ResourceLocation id = MobLootHandler.id(MobLootHandler.BEHEADING, new ResourceLocation(mob));
            helper.assertTrue(lootData.getLootTable(id) != LootTable.EMPTY, "Missing loot table " + id);
        }
        for (String mob : List.of("zombie", "zombified_piglin", "zoglin", "spider", "cave_spider", "skeleton", "wither_skeleton",
                "enderman", "slime", "magma_cube", "iron_golem", "polar_bear", "hoglin", "phantom")) {
            ResourceLocation id = MobLootHandler.id(MobLootHandler.DROPPER, new ResourceLocation(mob));
            helper.assertTrue(lootData.getLootTable(id) != LootTable.EMPTY, "Missing loot table " + id);
        }
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void beheadingFollowsTheMobDropsGameRule(GameTestHelper helper) {
        Player player = helper.makeMockPlayer();
        player.setItemInHand(InteractionHand.MAIN_HAND, enchanted(Items.DIAMOND_SWORD, ModEnchantments.BEHEADING, 3));
        BlockPos pos = new BlockPos(3, 1, 3);
        withRuleOff(helper, GameRules.RULE_DOMOBLOOT, () -> {
            for (int i = 0; i < 30; i++) {
                helper.spawn(EntityType.ZOMBIE, pos).hurt(playerAttack(helper, player), 1000);
            }
        });
        helper.assertItemEntityCountIs(Items.ZOMBIE_HEAD, pos, 3, 0);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void beheadingReadsDataDrivenTables(GameTestHelper helper) {
        // The game tests add beheading/minecraft/cow.json, which always drops a bone block.
        Player player = helper.makeMockPlayer();
        player.setItemInHand(InteractionHand.MAIN_HAND, enchanted(Items.DIAMOND_SWORD, ModEnchantments.BEHEADING, 1));
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.spawn(EntityType.COW, pos).hurt(playerAttack(helper, player), 1000);
        helper.assertItemEntityPresent(Items.BONE_BLOCK, pos, 2);

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND_SWORD));
        BlockPos other = new BlockPos(6, 1, 6);
        helper.spawn(EntityType.COW, other).hurt(playerAttack(helper, player), 1000);
        helper.assertItemEntityCountIs(Items.BONE_BLOCK, other, 2, 0);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void dodgeAndReflectionAreCapped(GameTestHelper helper) {
        helper.assertTrue(CombatHandler.dodgeChance(10) == CombatHandler.DODGE_MAX_CHANCE, "Dodge should be capped");
        Zombie zombie = helper.spawn(EntityType.ZOMBIE, 3, 1, 3);
        zombie.setNoAi(true);
        zombie.setItemSlot(EquipmentSlot.LEGS, enchanted(Items.IRON_LEGGINGS, ModEnchantments.DODGE, 10));
        Player player = helper.makeMockPlayer();
        int dodged = 0;
        for (int i = 0; i < 400; i++) {
            zombie.invulnerableTime = 0;
            zombie.setHealth(zombie.getMaxHealth());
            if (!zombie.hurt(playerAttack(helper, player), 1)) {
                dodged++;
            }
        }
        // Capped at 60%: expect ~240 of 400, never all of them.
        helper.assertTrue(dodged > 190 && dodged < 290, "Dodge X should avoid about 60% of attacks, avoided " + dodged + "/400");

        Player reflecting = helper.makeMockPlayer();
        reflecting.setItemSlot(EquipmentSlot.CHEST, enchanted(Items.LEATHER_CHESTPLATE, ModEnchantments.REFLECTION, 10));
        Player attacker = helper.makeMockPlayer();
        float before = reflecting.getHealth();
        reflecting.hurt(playerAttack(helper, attacker), 4);
        float reflected = 4 * CombatHandler.REFLECTION_MAX;
        helper.assertTrue(near(reflecting.getHealth(), before - 4 + reflected), "Reflection X should heal 75%, health " + reflecting.getHealth());
        helper.assertTrue(near(attacker.getMaxHealth() - attacker.getHealth(), reflected), "Reflection X should send back 75%");
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void paralysisSkipsBosses(GameTestHelper helper) {
        Vindicator attacker = helper.spawn(EntityType.VINDICATOR, 1, 1, 1);
        attacker.setNoAi(true);
        attacker.setItemInHand(InteractionHand.MAIN_HAND, enchanted(Items.IRON_SWORD, ModEnchantments.PARALYSIS, 1));

        Pig pig = helper.spawn(EntityType.PIG, 1, 1, 2);
        helper.assertTrue(attacker.doHurtTarget(pig), "Attack should land");
        helper.assertTrue(pig.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "Paralysis should root a pig");

        WitherBoss wither = helper.spawn(EntityType.WITHER, 4, 1, 4);
        wither.setNoAi(true);
        helper.assertTrue(attacker.doHurtTarget(wither), "Attack should land");
        helper.assertTrue(!wither.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "Paralysis must not root bosses");
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
    public void explosiveTipKeepsTheBowsOtherEnchantments(GameTestHelper helper) {
        IronGolem golem = helper.spawn(EntityType.IRON_GOLEM, 3, 1, 3);
        golem.setNoAi(true);
        ItemStack bow = enchanted(Items.BOW, ModEnchantments.EXPLOSIVE_TIP, 1);
        bow.enchant(ModEnchantments.FREEZE.get(), 1);
        Player player = helper.makeMockPlayer();
        player.setItemInHand(InteractionHand.MAIN_HAND, bow);
        Arrow arrow = new Arrow(helper.getLevel(), player);
        Vec3 start = helper.absoluteVec(new Vec3(3.5, 6, 3.5));
        arrow.moveTo(start.x, start.y, start.z, 0, 90);
        arrow.setDeltaMovement(0, -1.5, 0);
        helper.getLevel().addFreshEntity(arrow);
        helper.succeedWhen(() -> {
            helper.assertTrue(arrow.isRemoved(), "Arrow should be consumed by the explosion");
            helper.assertTrue(golem.hasEffect(MobEffects.MOVEMENT_SLOWDOWN) && golem.getEffect(MobEffects.MOVEMENT_SLOWDOWN).getAmplifier() == 30,
                    "Freeze should apply before the arrow explodes");
        });
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void midasKeepsContainerContents(GameTestHelper helper) {
        ItemStack midas = enchanted(Items.DIAMOND_PICKAXE, ModEnchantments.MIDAS, 1);
        ServerLevel level = helper.getLevel();

        // Shulker boxes are in #enchantment_enhancements:midas_immune.
        BlockPos pos = helper.absolutePos(new BlockPos(2, 1, 2));
        helper.setBlock(new BlockPos(2, 1, 2), Blocks.SHULKER_BOX);
        ShulkerBoxBlockEntity box = (ShulkerBoxBlockEntity) level.getBlockEntity(pos);
        box.setItem(0, new ItemStack(Items.DIAMOND, 5));
        List<ItemStack> boxDrops = Block.getDrops(level.getBlockState(pos), level, pos, box, null, midas);
        helper.assertTrue(boxDrops.size() == 1 && boxDrops.get(0).is(Items.SHULKER_BOX)
                && boxDrops.get(0).getTagElement("BlockEntityTag") != null,
                "A shulker box mined with Midas should keep its contents, got " + boxDrops);

        // Any other drop that holds items (here a stand-in for a modded backpack) is left alone too.
        ItemStack backpack = new ItemStack(Items.CHEST);
        ListTag items = new ListTag();
        items.add(new ItemStack(Items.DIAMOND).save(new CompoundTag()));
        backpack.getOrCreateTag().put("Items", items);
        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                .withParameter(LootContextParams.TOOL, midas)
                .withParameter(LootContextParams.BLOCK_STATE, Blocks.STONE.defaultBlockState())
                .create(LootContextParamSets.BLOCK);
        LootContext context = new LootContext.Builder(params).create(null);
        List<ItemStack> drops = new ArrayList<>(List.of(backpack));
        ToolHandler.applyMidas(context, drops);
        helper.assertTrue(drops.size() == 1 && drops.get(0) == backpack, "Drops holding items should be left alone, got " + drops);

        // So is any drop with data of its own: a backpack that keeps its contents elsewhere under an
        // ID, or a named block. A plain drop in the same place still turns into gold.
        ItemStack linkedBackpack = new ItemStack(Items.CHEST);
        linkedBackpack.getOrCreateTag().putUUID("storage_id", UUID.nameUUIDFromBytes("backpack".getBytes()));
        ItemStack named = new ItemStack(Items.FURNACE);
        named.setHoverName(Component.literal("Smeltery"));
        for (ItemStack kept : List.of(linkedBackpack, named)) {
            List<ItemStack> keptDrops = new ArrayList<>(List.of(kept));
            ToolHandler.applyMidas(context, keptDrops);
            helper.assertTrue(keptDrops.size() == 1 && keptDrops.get(0) == kept, "Drops with data of their own should be left alone, got " + keptDrops);
        }
        List<ItemStack> plainDrops = new ArrayList<>(List.of(new ItemStack(Items.COBBLESTONE)));
        ToolHandler.applyMidas(context, plainDrops);
        helper.assertTrue(plainDrops.size() == 1 && plainDrops.get(0).is(Items.GOLD_NUGGET), "Plain drops should still turn into gold, got " + plainDrops);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void sickleHarvestsTaggedCrops(GameTestHelper helper) {
        BlockState ripe = Blocks.NETHER_WART.defaultBlockState().setValue(NetherWartBlock.AGE, NetherWartBlock.MAX_AGE);
        for (int x = 1; x <= 3; x++) {
            for (int z = 1; z <= 3; z++) {
                helper.setBlock(x, 1, z, Blocks.SOUL_SAND);
                helper.setBlock(x, 2, z, ripe);
            }
        }
        helper.setBlock(1, 2, 1, Blocks.NETHER_WART.defaultBlockState());

        FakePlayer player = fakePlayer(helper, "ee-sickle-wart");
        player.setItemInHand(InteractionHand.MAIN_HAND, enchanted(Items.IRON_HOE, ModEnchantments.SICKLE, 1));
        player.gameMode.destroyBlock(helper.absolutePos(new BlockPos(2, 2, 2)));
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);

        // Every ripe wart was harvested and replanted; the unripe one at (1, 1) was left alone.
        for (int x = 1; x <= 3; x++) {
            for (int z = 1; z <= 3; z++) {
                helper.assertBlockProperty(new BlockPos(x, 2, z), NetherWartBlock.AGE, 0);
            }
        }
        helper.assertItemEntityPresent(Items.NETHER_WART, new BlockPos(2, 2, 2), 3);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void taggedModdedWeaponsAcceptTheEnchantments(GameTestHelper helper) {
        // The game tests add sticks to #enchantment_enhancements:enchantable/melee_weapon, standing
        // in for a modded weapon that doesn't extend SwordItem.
        ItemStack stick = new ItemStack(Items.STICK);
        helper.assertTrue(ModEnchantments.BEHEADING.get().canEnchant(stick), "Tagged items should accept Beheading at the anvil");
        helper.assertTrue(!ModEnchantments.PARALYSIS.get().canEnchant(stick), "Paralysis uses its own tag");
        List<Enchantment> table = enchantments(EnchantmentHelper.getAvailableEnchantmentResults(30, stick, false));
        helper.assertTrue(table.contains(ModEnchantments.BEHEADING.get()), "The table should offer Beheading for tagged items, got " + table);
        helper.assertTrue(!table.contains(ModEnchantments.PARALYSIS.get()), "The table must not offer Paralysis for them, got " + table);
        helper.succeed();
    }
}
