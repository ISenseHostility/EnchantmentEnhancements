package isensehostility.enchantment_enhancements.gametest;

import com.mojang.authlib.GameProfile;
import isensehostility.enchantment_enhancements.EnchantmentEnhancements;
import isensehostility.enchantment_enhancements.EnchantmentEnhancementsConfig;
import isensehostility.enchantment_enhancements.handler.ButterfingersHandler;
import isensehostility.enchantment_enhancements.handler.CombatHandler;
import isensehostility.enchantment_enhancements.handler.EnchantingTableHandler;
import isensehostility.enchantment_enhancements.handler.EquipmentHandler;
import isensehostility.enchantment_enhancements.handler.ItemEntityHandler;
import isensehostility.enchantment_enhancements.handler.MobLootHandler;
import isensehostility.enchantment_enhancements.handler.MobTargetHandler;
import isensehostility.enchantment_enhancements.handler.ProjectileHandler;
import isensehostility.enchantment_enhancements.handler.RootHandler;
import isensehostility.enchantment_enhancements.handler.ToolHandler;
import isensehostility.enchantment_enhancements.registry.ModEffects;
import isensehostility.enchantment_enhancements.registry.ModEnchantments;
import net.blay09.mods.balm.api.DeferredObject;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerSynchronizer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BeetrootBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.RailBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.MixinEnvironment;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
    public void strongEnchantmentsStayOffMobAndVillagerGear(GameTestHelper helper) {
        List<Enchantment> strong = List.of(ModEnchantments.DODGE.get(), ModEnchantments.EXPLOSIVE_TIP.get(),
                ModEnchantments.FREEZE.get(), ModEnchantments.PARALYSIS.get());
        List<ItemStack> gear = List.of(new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.BOW), new ItemStack(Items.DIAMOND_LEGGINGS));
        // The enchanting table still offers them...
        List<Enchantment> table = new ArrayList<>();
        for (ItemStack stack : gear) {
            for (int power = 1; power <= 30; power++) {
                table.addAll(enchantments(EnchantmentHelper.getAvailableEnchantmentResults(power, stack, false)));
            }
        }
        helper.assertTrue(table.containsAll(strong), "The enchanting table should still offer " + strong);

        // ...but not while the game enchants the gear a mob spawns with or a villager sells.
        List<Enchantment> mobGear = new ArrayList<>();
        EnchantingTableHandler.startMobOrTradedGear();
        try {
            for (ItemStack stack : gear) {
                for (int power = 1; power <= 30; power++) {
                    mobGear.addAll(enchantments(EnchantmentHelper.getAvailableEnchantmentResults(power, stack, false)));
                }
            }
        } finally {
            EnchantingTableHandler.endMobOrTradedGear();
        }
        helper.assertTrue(strong.stream().noneMatch(mobGear::contains), "Mob gear must not get " + strong + ", got " + mobGear);
        helper.assertTrue(mobGear.contains(Enchantments.SHARPNESS) && mobGear.contains(ModEnchantments.BEHEADING.get()),
                "Mob gear should still get the other enchantments, got " + mobGear);

        // Through a real trade: Dodge is common enough on leggings that 300 offers without it
        // mean the trade goes through the filter.
        Villager villager = helper.spawn(EntityType.VILLAGER, 2, 1, 2);
        VillagerTrades.ItemListing leggings = new VillagerTrades.EnchantedItemForEmeralds(Items.DIAMOND_LEGGINGS, 16, 3, 15);
        RandomSource random = RandomSource.create();
        int enchanted = 0;
        for (int i = 0; i < 300; i++) {
            MerchantOffer offer = leggings.getOffer(villager, random);
            ItemStack sold = offer.getResult();
            helper.assertTrue(ModEnchantments.level(ModEnchantments.DODGE, sold) == 0, "Villagers must not sell Dodge leggings");
            if (sold.isEnchanted()) {
                enchanted++;
            }
        }
        helper.assertTrue(enchanted == 300, "Every offer should still be enchanted, " + enchanted + "/300 were");
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void enchantingTableRespectsItemsAndBooks(GameTestHelper helper) {
        List<Enchantment> curses = List.of(ModEnchantments.BUTTERFINGERS.get(), ModEnchantments.DETONATION.get(), ModEnchantments.FADING.get(), ModEnchantments.IGNITION.get(),
                ModEnchantments.MIDAS.get(), ModEnchantments.NOTORIETY.get(), ModEnchantments.RUSTING.get(), ModEnchantments.WEIGHING.get());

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
    public void dragonHeadsDropAtTheKillersFeet(GameTestHelper helper) {
        // A dragon dies over the exit portal or the void, where its head would be lost.
        Player player = helper.makeMockPlayer();
        player.moveTo(helper.absoluteVec(new Vec3(1.5, 1, 1.5)));
        // Level III always drops the head.
        ItemStack sword = enchanted(Items.DIAMOND_SWORD, ModEnchantments.BEHEADING, 3);
        ItemStack thrown = enchanted(Items.TRIDENT, ModEnchantments.BEHEADING, 3);
        for (boolean melee : new boolean[]{true, false}) {
            player.setItemInHand(InteractionHand.MAIN_HAND, melee ? sword : ItemStack.EMPTY);
            DamageSource source = melee ? playerAttack(helper, player)
                    : helper.getLevel().damageSources().trident(new ThrownTrident(helper.getLevel(), player, thrown), player);
            EnderDragon dragon = helper.spawn(EntityType.ENDER_DRAGON, 6, 1, 6);
            dragon.setNoAi(true);
            dragon.hurt(source, 10000);
            dragon.discard();
            List<ItemEntity> heads = helper.getEntities(EntityType.ITEM, new BlockPos(3, 2, 3), 12).stream().filter(drop -> drop.getItem().is(Items.DRAGON_HEAD)).toList();
            helper.assertTrue(heads.size() == 1, "The dragon should drop one head, got " + heads.size());
            helper.assertTrue(heads.get(0).position().distanceTo(player.position()) < 0.1, "The head should be at the killer's feet, not at " + heads.get(0).position());
            heads.forEach(ItemEntity::discard);
        }
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void thrownTridentsCountForBeheadingParalysisAndFading(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Player player = helper.makeMockPlayer();
        // The trident has left the player's hand.
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        ItemStack beheading = enchanted(Items.TRIDENT, ModEnchantments.BEHEADING, 3);
        BlockPos pos = new BlockPos(3, 1, 3);
        // 60% per kill, so 30 kills without a head would be a bug, not bad luck.
        for (int i = 0; i < 30; i++) {
            ThrownTrident trident = new ThrownTrident(level, player, beheading);
            helper.spawn(EntityType.ZOMBIE, pos).hurt(level.damageSources().trident(trident, player), 1000);
        }
        helper.assertItemEntityPresent(Items.ZOMBIE_HEAD, pos, 3);

        Pig rooted = helper.spawn(EntityType.PIG, 1, 1, 6);
        ThrownTrident paralysis = new ThrownTrident(level, player, enchanted(Items.TRIDENT, ModEnchantments.PARALYSIS, 1));
        helper.assertTrue(rooted.hurt(level.damageSources().trident(paralysis, player), 1), "The trident should hit");
        helper.assertTrue(rooted.hasEffect(ModEffects.ROOTED.get()), "A thrown Paralysis trident should root the target");

        Pig faded = helper.spawn(EntityType.PIG, 6, 1, 1);
        ThrownTrident fading = new ThrownTrident(level, player, enchanted(Items.TRIDENT, ModEnchantments.FADING, 1));
        helper.assertTrue(faded.hurt(level.damageSources().trident(fading, player), 1), "The trident should hit");
        helper.assertTrue(faded.hasEffect(MobEffects.INVISIBILITY), "A thrown Curse of Fading trident should make the target invisible");

        // Arrows still don't count: Paralysis and Fading are for melee weapons and tridents.
        Pig shot = helper.spawn(EntityType.PIG, 6, 1, 6);
        helper.assertTrue(shot.hurt(level.damageSources().arrow(new Arrow(level, player), player), 1), "The arrow should hit");
        helper.assertTrue(!shot.hasEffect(ModEffects.ROOTED.get()), "Only the trident counts, not the arrow");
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
        helper.assertTrue(paralysisTarget.hasEffect(ModEffects.ROOTED.get()), "Paralysis should root the target");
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
    public void dropperCoversMoreMobs(GameTestHelper helper) {
        Player wearer = helper.makeMockPlayer();
        wearer.setItemSlot(EquipmentSlot.CHEST, enchanted(Items.LEATHER_CHESTPLATE, ModEnchantments.DROPPER, 2));
        Witch witch = helper.spawn(EntityType.WITCH, 2, 1, 2);
        witch.setNoAi(true);
        helper.assertTrue(wearer.hurt(wearer.damageSources().mobAttack(witch), 2), "The hit should land");
        helper.assertItemEntityPresent(Items.REDSTONE, new BlockPos(2, 1, 2), 2);
        helper.assertItemEntityPresent(Items.GLOWSTONE_DUST, new BlockPos(2, 1, 2), 2);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void strengthOptionsChangeTheEnchantments(GameTestHelper helper) {
        EnchantmentEnhancementsConfig config = EnchantmentEnhancementsConfig.get();
        int dodgeMax = config.dodgeMaxChance;
        int paralysisTicks = config.paralysisTicks;
        int weighing = config.weighingSlowdownPercent;
        try {
            config.dodgeMaxChance = 100;
            helper.assertTrue(CombatHandler.dodgeChance(10) == 100, "The Dodge cap should follow the option");
            config.dodgeMaxChance = -5;
            helper.assertTrue(CombatHandler.dodgeChance(10) == 0, "A negative chance should count as none");

            config.paralysisTicks = 200;
            Zombie attacker = helper.spawn(EntityType.ZOMBIE, 1, 1, 1);
            attacker.setNoAi(true);
            attacker.setItemInHand(InteractionHand.MAIN_HAND, enchanted(Items.IRON_SWORD, ModEnchantments.PARALYSIS, 1));
            Pig pig = helper.spawn(EntityType.PIG, 1, 1, 2);
            helper.assertTrue(attacker.doHurtTarget(pig), "Attack should land");
            MobEffectInstance root = pig.getEffect(ModEffects.ROOTED.get());
            helper.assertTrue(root != null && root.getDuration() == 200, "Paralysis should root for the configured time, got " + root);

            config.weighingSlowdownPercent = 50;
            FakePlayer player = fakePlayer(helper, "ee-weighing-option");
            player.setItemSlot(EquipmentSlot.FEET, enchanted(Items.IRON_BOOTS, ModEnchantments.WEIGHING, 1));
            EquipmentHandler.tick(player);
            double base = player.getAttributeBaseValue(Attributes.MOVEMENT_SPEED);
            helper.assertTrue(Math.abs(player.getAttributeValue(Attributes.MOVEMENT_SPEED) - base * 0.5) < 1.0E-6, "Weighing should follow the option");
            // Changing the option while the boots are worn changes the slowdown too.
            config.weighingSlowdownPercent = 15;
            EquipmentHandler.tick(player);
            helper.assertTrue(Math.abs(player.getAttributeValue(Attributes.MOVEMENT_SPEED) - base * 0.85) < 1.0E-6, "Weighing should follow a changed option");
            player.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
            EquipmentHandler.tick(player);
        } finally {
            config.dodgeMaxChance = dodgeMax;
            config.paralysisTicks = paralysisTicks;
            config.weighingSlowdownPercent = weighing;
        }
        helper.assertTrue(EnchantmentEnhancementsConfig.explosionPower(100) == 16 && EnchantmentEnhancementsConfig.explosionPower(-1) == 0,
                "Explosion powers should stay between 0 and 16");
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void paralysisHasACooldown(GameTestHelper helper) {
        Zombie attacker = helper.spawn(EntityType.ZOMBIE, 1, 1, 1);
        attacker.setNoAi(true);
        attacker.setItemInHand(InteractionHand.MAIN_HAND, enchanted(Items.IRON_SWORD, ModEnchantments.PARALYSIS, 1));
        Pig pig = helper.spawn(EntityType.PIG, 1, 1, 2);
        helper.assertTrue(attacker.doHurtTarget(pig), "Attack should land");
        helper.assertTrue(pig.hasEffect(ModEffects.ROOTED.get()), "Paralysis should root the pig");

        pig.removeEffect(ModEffects.ROOTED.get());
        pig.invulnerableTime = 0;
        pig.setHealth(pig.getMaxHealth());
        helper.assertTrue(attacker.doHurtTarget(pig), "Attack should land");
        helper.assertTrue(!pig.hasEffect(ModEffects.ROOTED.get()), "Paralysis must not root the same target again within its cooldown");

        Pig other = helper.spawn(EntityType.PIG, 4, 1, 4);
        helper.assertTrue(attacker.doHurtTarget(other), "Attack should land");
        helper.assertTrue(other.hasEffect(ModEffects.ROOTED.get()), "The cooldown is per target");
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
    public void dropperCooldownNeedsADrop(GameTestHelper helper) {
        Player wearer = helper.makeMockPlayer();
        wearer.setItemSlot(EquipmentSlot.CHEST, enchanted(Items.LEATHER_CHESTPLATE, ModEnchantments.DROPPER, 1));
        // Wolves have no Dropper loot, and shulkers only from level II on.
        for (Mob empty : List.of(helper.spawn(EntityType.WOLF, 2, 1, 6), helper.spawn(EntityType.SHULKER, 6, 1, 2))) {
            empty.setNoAi(true);
            helper.assertTrue(wearer.hurt(helper.getLevel().damageSources().mobAttack(empty), 1), "Attack should land");
            wearer.invulnerableTime = 0;
        }
        Spider spider = helper.spawn(EntityType.SPIDER, 2, 1, 2);
        spider.setNoAi(true);
        helper.assertTrue(spider.doHurtTarget(wearer), "Attack should land");
        helper.assertItemEntityPresent(Items.STRING, new BlockPos(2, 1, 2), 2);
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
        Enchantment smelting = ModEnchantments.SMELTING.get();
        helper.assertTrue(!smelting.isCompatibleWith(Enchantments.SILK_TOUCH) && !smelting.isCompatibleWith(ModEnchantments.MIDAS.get()),
                "Smelting goes with neither Silk Touch nor Curse of Midas");
        helper.assertTrue(smelting.isCompatibleWith(Enchantments.BLOCK_FORTUNE), "Smelting goes with Fortune");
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

    /** The loot of a block at a position, rolled like a player mining it, loot modifiers included. */
    private static List<ItemStack> dropsAt(GameTestHelper helper, BlockState state, BlockPos pos, ItemStack tool) {
        LootParams.Builder params = new LootParams.Builder(helper.getLevel())
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                .withParameter(LootContextParams.TOOL, tool);
        return state.getDrops(params);
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void sickleTakesTheReplantSeedFromTheLoot(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockState ripe = Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, CropBlock.MAX_AGE);
        BlockPos relative = new BlockPos(2, 2, 2);
        BlockPos pos = helper.absolutePos(relative);
        helper.setBlock(2, 1, 2, Blocks.FARMLAND);
        FakePlayer player = fakePlayer(helper, "ee-sickle-seed");
        ItemStack hoe = enchanted(Items.IRON_HOE, ModEnchantments.SICKLE, 1);
        player.setItemInHand(InteractionHand.MAIN_HAND, hoe);

        // The seed comes out of the loot itself, so no drop has to reach the ground: this works
        // with mods that put drops straight into an inventory.
        helper.setBlock(relative, ripe);
        ToolHandler.beforePlayerBreaksBlock(level, player, pos);
        List<ItemStack> loot = dropsAt(helper, ripe, pos, hoe);
        helper.assertTrue(loot.stream().anyMatch(stack -> stack.is(Items.WHEAT)), "The wheat should still drop, got " + loot);
        helper.setBlock(relative, Blocks.AIR);
        ToolHandler.afterPlayerBreaksBlock(level, pos);
        helper.assertBlockProperty(relative, CropBlock.AGE, 0);

        // No loot rolled (creative mode), no seed, no replanting.
        helper.setBlock(relative, ripe);
        ToolHandler.beforePlayerBreaksBlock(level, player, pos);
        helper.setBlock(relative, Blocks.AIR);
        ToolHandler.afterPlayerBreaksBlock(level, pos);
        helper.assertBlockNotPresent(Blocks.WHEAT, relative);

        // A seed taken for a crop that can't grow there any more drops instead.
        helper.setBlock(relative, ripe);
        ToolHandler.beforePlayerBreaksBlock(level, player, pos);
        List<ItemStack> seedOnly = new ArrayList<>(List.of(new ItemStack(Items.WHEAT_SEEDS)));
        ToolHandler.takeReplantSeed(lootContext(helper, ripe, pos, hoe), seedOnly);
        helper.assertTrue(seedOnly.isEmpty(), "The seed should be taken from the loot, left " + seedOnly);
        helper.setBlock(relative, Blocks.AIR);
        helper.setBlock(2, 1, 2, Blocks.STONE);
        ToolHandler.afterPlayerBreaksBlock(level, pos);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        helper.assertBlockNotPresent(Blocks.WHEAT, relative);
        helper.assertItemEntityPresent(Items.WHEAT_SEEDS, relative, 1);
        helper.succeed();
    }

    private static LootContext lootContext(GameTestHelper helper, BlockState state, BlockPos pos, ItemStack tool) {
        LootParams params = new LootParams.Builder(helper.getLevel())
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                .withParameter(LootContextParams.BLOCK_STATE, state)
                .withParameter(LootContextParams.TOOL, tool)
                .create(LootContextParamSets.BLOCK);
        return new LootContext.Builder(params).create(null);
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
            helper.assertTrue(zombie.hasEffect(ModEffects.ROOTED.get()), "Zombie should be rooted");
            helper.assertTrue(zombie.isFullyFrozen(), "Zombie should look frozen");
        });
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
    public void rootedHoldsFlyingMobsInPlace(GameTestHelper helper) {
        // Phantoms steer themselves and ignore their speed, which Slowness never held.
        Phantom phantom = helper.spawn(EntityType.PHANTOM, 3, 4, 3);
        RootHandler.root(phantom, null, 60, 0, false);
        Vec3 start = phantom.position();
        phantom.setDeltaMovement(0.8, 0.5, 0.8);
        helper.startSequence()
                .thenExecuteAfter(20, () -> {
                    Vec3 now = phantom.position();
                    helper.assertTrue(Math.hypot(now.x - start.x, now.z - start.z) < 0.01, "A rooted phantom must not fly sideways, moved to " + now);
                    helper.assertTrue(now.y <= start.y + 0.01, "A rooted phantom must not fly up, moved to " + now);
                })
                .thenSucceed();
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
    public void rootedStopsKnockbackButNotFalling(GameTestHelper helper) {
        // With its AI on: mobs without AI don't move at all, so they wouldn't fall either.
        Zombie zombie = helper.spawn(EntityType.ZOMBIE, 3, 5, 3);
        RootHandler.root(zombie, null, 60, 0, false);
        Vec3 start = zombie.position();
        zombie.setDeltaMovement(1.0, 0.6, 1.0);
        helper.startSequence()
                .thenExecuteAfter(5, () -> {
                    Vec3 now = zombie.position();
                    helper.assertTrue(Math.hypot(now.x - start.x, now.z - start.z) < 0.01, "A rooted zombie must not be knocked back, moved to " + now);
                    helper.assertTrue(now.y < start.y, "A rooted zombie should still fall, at " + now);
                    helper.assertTrue(zombie.getAttributeValue(Attributes.MOVEMENT_SPEED) == 0, "A rooted zombie can't walk");
                })
                .thenSucceed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void milkDoesNotEndARoot(GameTestHelper helper) {
        Pig pig = helper.spawn(EntityType.PIG, 2, 1, 2);
        RootHandler.root(pig, null, 100, 0, false);
        // What drinking milk does.
        pig.removeAllEffects();
        helper.startSequence()
                .thenExecuteAfter(2, () -> helper.assertTrue(pig.hasEffect(ModEffects.ROOTED.get()), "Milk must not end a root early"))
                .thenSucceed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void rootingARiderRootsItsMount(GameTestHelper helper) {
        Pig pig = helper.spawn(EntityType.PIG, 2, 1, 2);
        Zombie rider = helper.spawn(EntityType.ZOMBIE, 2, 1, 2);
        helper.assertTrue(rider.startRiding(pig), "The zombie should ride the pig");
        RootHandler.root(rider, null, 40, 0, false);
        helper.assertTrue(rider.hasEffect(ModEffects.ROOTED.get()) && pig.hasEffect(ModEffects.ROOTED.get()), "The rider and its mount should both be rooted");
        helper.assertTrue(pig.getAttributeValue(Attributes.MOVEMENT_SPEED) == 0, "A rooted mount can't walk");
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void rootingARiderHoldsItsBoatOrMinecart(GameTestHelper helper) {
        for (int x = 0; x < 8; x++) {
            for (int z : new int[]{1, 3, 5, 7}) {
                helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
            }
            helper.setBlock(new BlockPos(x, 1, 5), Blocks.RAIL.defaultBlockState().setValue(RailBlock.SHAPE, RailShape.EAST_WEST));
            helper.setBlock(new BlockPos(x, 1, 7), Blocks.RAIL.defaultBlockState().setValue(RailBlock.SHAPE, RailShape.EAST_WEST));
        }
        Entity heldBoat = riddenVehicle(helper, EntityType.BOAT, 1, true);
        Entity freeBoat = riddenVehicle(helper, EntityType.BOAT, 3, false);
        Entity heldCart = riddenVehicle(helper, EntityType.MINECART, 5, true);
        Entity freeCart = riddenVehicle(helper, EntityType.MINECART, 7, false);
        double start = helper.absoluteVec(new Vec3(1.5, 1, 1)).x;
        helper.startSequence()
                .thenExecuteAfter(10, () -> {
                    helper.assertTrue(Math.abs(heldBoat.getX() - start) < 0.01, "A rooted rider's boat must not move, went " + (heldBoat.getX() - start));
                    helper.assertTrue(Math.abs(heldCart.getX() - start) < 0.01, "A rooted rider's minecart must not move, went " + (heldCart.getX() - start));
                    helper.assertTrue(freeBoat.getX() - start > 0.3, "Other boats should still move, went " + (freeBoat.getX() - start));
                    helper.assertTrue(freeCart.getX() - start > 0.3, "Other minecarts should still move, went " + (freeCart.getX() - start));
                })
                .thenExecuteAfter(20, () -> {
                    helper.assertTrue(!((LivingEntity) heldBoat.getFirstPassenger()).hasEffect(ModEffects.ROOTED.get()), "The root should be over");
                    heldBoat.setDeltaMovement(0.4, 0, 0);
                })
                .thenExecuteAfter(5, () -> helper.assertTrue(heldBoat.getX() - start > 0.3, "The boat should move again after the root"))
                .thenSucceed();
    }

    /** A boat or minecart at x = 1 that rides east with a pig in it, which is rooted for a second or not at all. */
    private static Entity riddenVehicle(GameTestHelper helper, EntityType<?> type, int z, boolean rooted) {
        Entity vehicle = helper.spawn(type, new Vec3(1.5, 1, z + 0.5));
        vehicle.setYRot(0);
        Pig rider = helper.spawn(EntityType.PIG, 1, 1, z);
        rider.setNoAi(true);
        helper.assertTrue(rider.startRiding(vehicle), "The pig should ride");
        if (rooted) {
            RootHandler.root(rider, null, 25, 0, false);
        }
        vehicle.setDeltaMovement(0.4, 0, 0);
        return vehicle;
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
        helper.assertTrue(pig.hasEffect(ModEffects.ROOTED.get()) && pig.isFullyFrozen(), "Freeze should freeze the pig");

        pig.removeEffect(ModEffects.ROOTED.get());
        pig.invulnerableTime = 0;
        helper.assertTrue(pig.hurt(hit, 1), "The arrow should hit");
        helper.assertTrue(!pig.hasEffect(ModEffects.ROOTED.get()), "Freeze must not freeze the same target again within its cooldown");

        Pig other = helper.spawn(EntityType.PIG, 4, 1, 4);
        helper.assertTrue(other.hurt(hit, 1), "The arrow should hit");
        helper.assertTrue(other.hasEffect(ModEffects.ROOTED.get()), "The cooldown is per target");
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
    public void enduringGoesOnEverythingWithDurability(GameTestHelper helper) {
        for (Item item : List.of(Items.ELYTRA, Items.SHIELD, Items.FISHING_ROD, Items.SHEARS, Items.FLINT_AND_STEEL, Items.BRUSH,
                Items.DIAMOND_SWORD, Items.IRON_HOE, Items.TRIDENT, Items.CROSSBOW, Items.LEATHER_BOOTS, Items.TURTLE_HELMET)) {
            helper.assertTrue(ModEnchantments.ENDURING.get().canEnchant(new ItemStack(item)), "Enduring should go on " + item);
        }
        helper.assertTrue(!ModEnchantments.ENDURING.get().canEnchant(new ItemStack(Items.DIAMOND)), "Enduring is only for items with durability");

        ItemEntity elytra = new ItemEntity(helper.getLevel(), 0, 0, 0, enchanted(Items.ELYTRA, ModEnchantments.ENDURING, 1));
        helper.assertTrue(elytra.getAge() == Short.MIN_VALUE && elytra.fireImmune(), "An Enduring elytra should neither despawn nor burn");
        helper.succeed();
    }

    /** A trident stuck in the ground, after more than the minute it takes one to despawn. */
    private static ThrownTrident oldTrident(GameTestHelper helper, LivingEntity thrower, ItemStack stack) {
        ThrownTrident trident = new ThrownTrident(helper.getLevel(), thrower, stack);
        trident.setPos(helper.absoluteVec(new Vec3(3.5, 2, 3.5)));
        helper.setBlock(new BlockPos(3, 1, 3), Blocks.DIRT);
        for (int i = 0; i < 1300 && !trident.isRemoved(); i++) {
            trident.tickDespawn();
        }
        return trident;
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void enduringTridentsStayWhereTheyLand(GameTestHelper helper) {
        Player player = helper.makeMockPlayer();
        ThrownTrident plain = oldTrident(helper, player, new ItemStack(Items.TRIDENT));
        helper.assertTrue(plain.isRemoved(), "A plain trident should despawn after a minute");
        ItemStack enduring = enchanted(Items.TRIDENT, ModEnchantments.ENDURING, 1);
        helper.assertTrue(!oldTrident(helper, player, enduring).isRemoved(), "An Enduring trident should never despawn");
        // Nobody can pick up a trident that a mob threw, so those must not pile up.
        Husk husk = helper.spawn(EntityType.HUSK, 1, 1, 1);
        helper.assertTrue(oldTrident(helper, husk, enduring).isRemoved(), "A mob's trident should despawn");
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void detonationExplodesWhenAThrownTridentDespawns(GameTestHelper helper) {
        ItemStack cursed = enchanted(Items.TRIDENT, ModEnchantments.DETONATION, 2);
        Husk husk = helper.spawn(EntityType.HUSK, 1, 1, 1);
        helper.assertTrue(oldTrident(helper, husk, cursed).isRemoved(), "A mob's trident should despawn");
        helper.assertBlockPresent(Blocks.DIRT, 3, 1, 3);
        helper.assertTrue(oldTrident(helper, helper.makeMockPlayer(), cursed).isRemoved(), "The trident should despawn");
        helper.assertBlockNotPresent(Blocks.DIRT, 3, 1, 3);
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
        helper.assertTrue(EnchantmentEnhancementsConfig.explosiveTipBreaksBlocks(), "Explosive Tip should break blocks by default");
        helper.assertTrue(EnchantmentEnhancementsConfig.detonationBreaksBlocks(), "Curse of Detonation should break blocks by default");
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
    public void detonationIgnoresTheItemShownByGive(GameTestHelper helper) {
        // The /give command drops a copy of the item that nobody can pick up and that despawns on the next tick.
        helper.setBlock(new BlockPos(3, 1, 3), Blocks.DIRT);
        Vec3 pos = helper.absoluteVec(new Vec3(3.5, 2, 3.5));
        ItemEntity item = new ItemEntity(helper.getLevel(), pos.x, pos.y, pos.z, enchanted(Items.IRON_PICKAXE, ModEnchantments.DETONATION, 3));
        item.makeFakeItem();
        helper.getLevel().addFreshEntity(item);
        helper.startSequence()
                .thenExecuteAfter(5, () -> {
                    helper.assertTrue(item.isRemoved(), "The copy should be gone");
                    helper.assertBlockPresent(Blocks.DIRT, 3, 1, 3);
                })
                .thenSucceed();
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

        player.tickCount = EquipmentHandler.rustingInterval();
        EquipmentHandler.tick(player);
        double cursedSpeed = player.getAttributeValue(Attributes.MOVEMENT_SPEED);
        helper.assertTrue(cursedSpeed < player.getAttributeBaseValue(Attributes.MOVEMENT_SPEED), "Curse of Weighing should slow the wearer");
        helper.assertTrue(helmet.getDamageValue() == 1, "Curse of Rusting should damage the item every interval");

        player.tickCount++;
        EquipmentHandler.tick(player);
        helper.assertTrue(helmet.getDamageValue() == 1, "Curse of Rusting should only act on the interval");

        player.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
        player.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
        EquipmentHandler.tick(player);
        helper.assertTrue(player.getAttributeValue(Attributes.MOVEMENT_SPEED) == player.getAttributeBaseValue(Attributes.MOVEMENT_SPEED), "Removing the boots should lift Weighing");
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void everyEnchantmentIsRegistered(GameTestHelper helper) {
        long ours = BuiltInRegistries.ENCHANTMENT.keySet().stream().filter(id -> id.getNamespace().equals("enchantment_enhancements")).count();
        helper.assertTrue(ours == 25, "Expected 25 enchantments, found " + ours);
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
                "enderman", "slime", "magma_cube", "iron_golem", "polar_bear", "hoglin", "phantom",
                "blaze", "ghast", "guardian", "witch", "creeper", "piglin", "shulker", "pillager", "vindicator", "evoker",
                "ravager", "silverfish", "endermite", "warden",
                "llama", "trader_llama", "panda", "dolphin", "pufferfish", "bee")) {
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
        helper.assertTrue(CombatHandler.dodgeChance(10) == 60, "Dodge should be capped at 60%");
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
        helper.assertTrue(near(CombatHandler.reflectionShare(10), 0.75F), "Reflection should be capped at 75%");
        float reflected = 4 * CombatHandler.reflectionShare(10);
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
        helper.assertTrue(pig.hasEffect(ModEffects.ROOTED.get()), "Paralysis should root a pig");

        WitherBoss wither = helper.spawn(EntityType.WITHER, 4, 1, 4);
        wither.setNoAi(true);
        helper.assertTrue(attacker.doHurtTarget(wither), "Attack should land");
        helper.assertTrue(!wither.hasEffect(ModEffects.ROOTED.get()), "Paralysis must not root bosses");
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
            helper.assertTrue(golem.hasEffect(ModEffects.ROOTED.get()),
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
    public void sickleSkipsIgnoredCrops(GameTestHelper helper) {
        // The test data puts beetroots in #enchantment_enhancements:sickle_ignores, standing in for
        // Farmer's Delight tomato vines.
        BlockState ripeBeetroots = Blocks.BEETROOTS.defaultBlockState().setValue(BeetrootBlock.AGE, BeetrootBlock.MAX_AGE);
        BlockState ripeWheat = Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, CropBlock.MAX_AGE);
        for (int x = 1; x <= 3; x++) {
            helper.setBlock(x, 1, 2, Blocks.FARMLAND);
            helper.setBlock(x, 2, 2, x == 3 ? ripeBeetroots : ripeWheat);
        }
        FakePlayer player = fakePlayer(helper, "ee-sickle-ignores");
        player.setItemInHand(InteractionHand.MAIN_HAND, enchanted(Items.IRON_HOE, ModEnchantments.SICKLE, 1));
        player.gameMode.destroyBlock(helper.absolutePos(new BlockPos(2, 2, 2)));
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        helper.assertBlockProperty(new BlockPos(1, 2, 2), CropBlock.AGE, 0);
        helper.assertBlockProperty(new BlockPos(3, 2, 2), BeetrootBlock.AGE, BeetrootBlock.MAX_AGE);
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
    public void sickleHarvestsSweetBerries(GameTestHelper helper) {
        for (int x = 1; x <= 3; x++) {
            for (int z = 1; z <= 3; z++) {
                helper.setBlock(x, 1, z, Blocks.GRASS_BLOCK);
                helper.setBlock(x, 2, z, Blocks.SWEET_BERRY_BUSH.defaultBlockState().setValue(SweetBerryBushBlock.AGE, SweetBerryBushBlock.MAX_AGE));
            }
        }
        // Has berries, but isn't fully grown.
        helper.setBlock(1, 2, 1, Blocks.SWEET_BERRY_BUSH.defaultBlockState().setValue(SweetBerryBushBlock.AGE, 2));

        FakePlayer player = fakePlayer(helper, "ee-sickle-berries");
        player.setItemInHand(InteractionHand.MAIN_HAND, enchanted(Items.IRON_HOE, ModEnchantments.SICKLE, 1));
        player.gameMode.destroyBlock(helper.absolutePos(new BlockPos(2, 2, 2)));
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);

        for (int x = 1; x <= 3; x++) {
            for (int z = 1; z <= 3; z++) {
                helper.assertBlockProperty(new BlockPos(x, 2, z), SweetBerryBushBlock.AGE, x == 1 && z == 1 ? 2 : 0);
            }
        }
        helper.assertItemEntityPresent(Items.SWEET_BERRIES, new BlockPos(2, 2, 2), 3);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void sickleStopsWhenTheHoeBreaks(GameTestHelper helper) {
        // Unlike other crops, cocoa costs the hoe durability.
        for (int x = 1; x <= 3; x++) {
            helper.setBlock(x, 2, 1, Blocks.JUNGLE_LOG);
            helper.setBlock(x, 2, 2, Blocks.COCOA.defaultBlockState().setValue(CocoaBlock.FACING, Direction.NORTH).setValue(CocoaBlock.AGE, CocoaBlock.MAX_AGE));
        }
        FakePlayer player = fakePlayer(helper, "ee-sickle-breaks");
        ItemStack hoe = enchanted(Items.IRON_HOE, ModEnchantments.SICKLE, 1);
        hoe.setDamageValue(hoe.getMaxDamage() - 1);
        player.setItemInHand(InteractionHand.MAIN_HAND, hoe);
        player.gameMode.destroyBlock(helper.absolutePos(new BlockPos(2, 2, 2)));
        helper.assertTrue(player.getMainHandItem().isEmpty(), "The hoe should have broken");

        helper.assertBlockProperty(new BlockPos(1, 2, 2), CocoaBlock.AGE, 0);
        helper.assertBlockProperty(new BlockPos(2, 2, 2), CocoaBlock.AGE, 0);
        // Without the hoe it would be broken by hand, and not replanted.
        helper.assertBlockProperty(new BlockPos(3, 2, 2), CocoaBlock.AGE, CocoaBlock.MAX_AGE);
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

    /** An arrow shot from an Explosive Tip bow. */
    private static Arrow explosiveArrow(GameTestHelper helper) {
        Player shooter = helper.makeMockPlayer();
        shooter.setItemInHand(InteractionHand.MAIN_HAND, enchanted(Items.BOW, ModEnchantments.EXPLOSIVE_TIP, 1));
        return new Arrow(helper.getLevel(), shooter);
    }

    private static Arrow fireDown(GameTestHelper helper, Arrow arrow, Vec3 relativeStart) {
        Vec3 start = helper.absoluteVec(relativeStart);
        arrow.moveTo(start.x, start.y, start.z, 0, 90);
        arrow.setDeltaMovement(0, -1.5, 0);
        helper.getLevel().addFreshEntity(arrow);
        return arrow;
    }

    /** An arrow from an Explosive Tip bow flying in the +x direction, fast enough to hit within its first tick. */
    private static Arrow fireSideways(GameTestHelper helper, Vec3 relativeStart) {
        Arrow arrow = explosiveArrow(helper);
        Vec3 start = helper.absoluteVec(relativeStart);
        arrow.moveTo(start.x, start.y, start.z, -90, 0);
        arrow.setDeltaMovement(3, 0, 0);
        helper.getLevel().addFreshEntity(arrow);
        return arrow;
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
    public void explosiveTipExplodesAtTheBlockItHits(GameTestHelper helper) {
        // Obsidian stops an explosion that starts inside it, so the dirt next to the wall only breaks
        // when the arrow explodes in front of the wall.
        for (int y = 1; y <= 4; y++) {
            for (int z = 2; z <= 5; z++) {
                helper.setBlock(6, y, z, Blocks.OBSIDIAN);
            }
        }
        BlockPos dirt = new BlockPos(5, 1, 3);
        helper.setBlock(dirt, Blocks.DIRT);
        // Behind the spot the arrow is shot from, 3 blocks from the wall.
        Pig bystander = helper.spawn(EntityType.PIG, 2, 2, 3);
        bystander.setNoAi(true);
        Arrow arrow = fireSideways(helper, new Vec3(3.4, 2.5, 3.5));
        helper.startSequence()
                .thenExecuteAfter(5, () -> {
                    helper.assertTrue(arrow.isRemoved(), "Arrow should be consumed by the explosion");
                    helper.assertTrue(bystander.isAlive(), "The arrow must explode at the wall, not where it was shot from");
                    helper.assertBlockNotPresent(Blocks.DIRT, dirt);
                })
                .thenSucceed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void explosiveTipTriggersTargetBlocks(GameTestHelper helper) {
        BlockPos target = new BlockPos(6, 2, 3);
        helper.setBlock(target, Blocks.TARGET);
        // Without mobGriefing, a mob's arrow leaves the block standing.
        IronGolem shooter = shooter(helper);
        Arrow arrow = explosiveArrow(helper);
        arrow.setOwner(shooter);
        Vec3 start = helper.absoluteVec(new Vec3(4.4, 2.5, 3.5));
        arrow.moveTo(start.x, start.y, start.z, -90, 0);
        arrow.setDeltaMovement(3, 0, 0);
        // Flies into the block within its first tick, while the rule is off.
        withRuleOff(helper, GameRules.RULE_MOBGRIEFING, arrow::tick);
        helper.assertTrue(arrow.isRemoved(), "Arrow should be consumed by the explosion");
        helper.assertTrue(helper.getBlockState(target).getValue(BlockStateProperties.POWER) > 0, "The target block should notice the arrow");
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
    public void explosiveTipExplodesAtTheEntityItHits(GameTestHelper helper) {
        IronGolem target = helper.spawn(EntityType.IRON_GOLEM, 6, 1, 3);
        target.setNoAi(true);
        Pig bystander = helper.spawn(EntityType.PIG, 2, 2, 3);
        bystander.setNoAi(true);
        Arrow arrow = fireSideways(helper, new Vec3(3.4, 2.5, 3.5));
        helper.startSequence()
                .thenExecuteAfter(5, () -> {
                    helper.assertTrue(arrow.isRemoved(), "Arrow should be consumed by the explosion");
                    helper.assertTrue(bystander.isAlive(), "The arrow must explode at its target, not where it was shot from");
                    helper.assertTrue(target.getHealth() < target.getMaxHealth() - 10, "The target should take the blast on top of the arrow, golem at " + target.getHealth());
                })
                .thenSucceed();
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
    public void explosiveTipSparesTheLootOfItsKill(GameTestHelper helper) {
        for (int x = 1; x <= 6; x++) {
            for (int z = 1; z <= 6; z++) {
                helper.setBlock(x, 1, z, Blocks.OBSIDIAN);
            }
        }
        Pig pig = helper.spawn(EntityType.PIG, 3, 2, 3);
        pig.setNoAi(true);
        pig.setHealth(1);
        // The arrow alone kills the pig, so its drops are there before the explosion.
        Arrow arrow = fireDown(helper, explosiveArrow(helper), new Vec3(3.5, 6, 3.5));
        helper.startSequence()
                .thenExecuteAfter(10, () -> {
                    helper.assertTrue(arrow.isRemoved() && !pig.isAlive(), "The arrow should kill the pig");
                    helper.assertItemEntityPresent(Items.PORKCHOP, new BlockPos(3, 2, 3), 3);
                    helper.assertTrue(!helper.getLevel().getEntitiesOfClass(ExperienceOrb.class, new AABB(helper.absolutePos(new BlockPos(3, 2, 3))).inflate(4)).isEmpty(),
                            "The pig's experience should survive the explosion");
                })
                .thenSucceed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void scaredTriggersOnEveryAttack(GameTestHelper helper) {
        Creeper creeper = helper.spawn(EntityType.CREEPER, 1, 1, 1);
        creeper.setNoAi(true);
        Pig exploded = helper.spawn(EntityType.PIG, 3, 1, 3);
        exploded.setItemSlot(EquipmentSlot.LEGS, enchanted(Items.IRON_LEGGINGS, ModEnchantments.SCARED, 1));
        helper.assertTrue(exploded.hurt(helper.getLevel().damageSources().explosion(creeper, creeper), 1), "The explosion should hurt");
        helper.assertTrue(exploded.hasEffect(MobEffects.MOVEMENT_SPEED), "A creeper's explosion should trigger Scared");

        Witch witch = helper.spawn(EntityType.WITCH, 6, 1, 6);
        witch.setNoAi(true);
        Pig cursed = helper.spawn(EntityType.PIG, 5, 1, 3);
        cursed.setItemSlot(EquipmentSlot.LEGS, enchanted(Items.IRON_LEGGINGS, ModEnchantments.SCARED, 1));
        helper.assertTrue(cursed.hurt(helper.getLevel().damageSources().indirectMagic(witch, witch), 1), "The potion should hurt");
        helper.assertTrue(cursed.hasEffect(MobEffects.MOVEMENT_SPEED), "A witch's potion should trigger Scared");
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void paralysisAndFadingOnlyWorkFromTheMainHand(GameTestHelper helper) {
        ItemStack sword = enchanted(Items.IRON_SWORD, ModEnchantments.PARALYSIS, 1);
        sword.enchant(ModEnchantments.FADING.get(), 1);

        Zombie offHand = helper.spawn(EntityType.ZOMBIE, 1, 1, 1);
        offHand.setNoAi(true);
        offHand.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_AXE));
        offHand.setItemInHand(InteractionHand.OFF_HAND, sword.copy());
        Pig axed = helper.spawn(EntityType.PIG, 1, 1, 2);
        helper.assertTrue(offHand.doHurtTarget(axed), "Attack should land");
        helper.assertTrue(!axed.hasEffect(ModEffects.ROOTED.get()) && !axed.hasEffect(MobEffects.INVISIBILITY),
                "A sword in the off-hand must not root or hide what the main hand hits");

        Player player = helper.makeMockPlayer();
        player.setItemInHand(InteractionHand.MAIN_HAND, sword.copy());
        Pig slashed = helper.spawn(EntityType.PIG, 5, 1, 5);
        player.attack(slashed);
        helper.assertTrue(slashed.hasEffect(ModEffects.ROOTED.get()) && slashed.hasEffect(MobEffects.INVISIBILITY),
                "A player's melee hit with the sword should root and hide the target");
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
    public void paralysisAndFadingIgnoreTheShootersArrows(GameTestHelper helper) {
        // Shooting a bow from the off-hand with the sword in the main hand.
        ItemStack sword = enchanted(Items.IRON_SWORD, ModEnchantments.PARALYSIS, 1);
        sword.enchant(ModEnchantments.FADING.get(), 1);
        Player shooter = helper.makeMockPlayer();
        shooter.setItemInHand(InteractionHand.MAIN_HAND, sword);
        shooter.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.BOW));
        Pig pig = helper.spawn(EntityType.PIG, 3, 1, 3);
        pig.setNoAi(true);
        Arrow arrow = fireDown(helper, new Arrow(helper.getLevel(), shooter), new Vec3(3.5, 5, 3.5));
        helper.startSequence()
                .thenExecuteAfter(10, () -> {
                    helper.assertTrue(arrow.isRemoved() && pig.getHealth() < pig.getMaxHealth(), "The arrow should hit the pig");
                    helper.assertTrue(!pig.hasEffect(ModEffects.ROOTED.get()) && !pig.hasEffect(MobEffects.INVISIBILITY),
                            "The sword the shooter holds must not act on its arrows");
                })
                .thenSucceed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void reflectionWorksForMobs(GameTestHelper helper) {
        Zombie zombie = helper.spawn(EntityType.ZOMBIE, 3, 1, 3);
        zombie.setNoAi(true);
        zombie.setItemSlot(EquipmentSlot.CHEST, enchanted(Items.LEATHER_CHESTPLATE, ModEnchantments.REFLECTION, 2));
        Player attacker = helper.makeMockPlayer();
        helper.assertTrue(zombie.hurt(playerAttack(helper, attacker), 8), "Attack should land");
        // Half of the damage goes back and the zombie heals that half, so both are down by the same amount.
        float sentBack = attacker.getMaxHealth() - attacker.getHealth();
        helper.assertTrue(sentBack > 2, "A mob's Reflection II should send half of the damage back, attacker took " + sentBack);
        helper.assertTrue(near(zombie.getMaxHealth() - zombie.getHealth(), sentBack), "The mob should heal what it sends back, zombie at " + zombie.getHealth());
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 300)
    public void weighingAndRustingActOnMobs(GameTestHelper helper) {
        ArmorStand stand = helper.spawn(EntityType.ARMOR_STAND, 3, 1, 3);
        stand.setItemSlot(EquipmentSlot.FEET, enchanted(Items.IRON_BOOTS, ModEnchantments.WEIGHING, 1));
        ItemStack chestplate = enchanted(Items.IRON_CHESTPLATE, ModEnchantments.RUSTING, 1);
        stand.setItemSlot(EquipmentSlot.CHEST, chestplate);
        double base = stand.getAttributeBaseValue(Attributes.MOVEMENT_SPEED);
        // Rusting acts every 200 ticks of the wearer's life.
        helper.succeedWhen(() -> {
            helper.assertTrue(stand.getAttributeValue(Attributes.MOVEMENT_SPEED) < base, "Curse of Weighing should slow a mob");
            helper.assertTrue(chestplate.getDamageValue() == 1, "Curse of Rusting should damage a mob's gear");
        });
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void sweepAttacksApplyParalysisAndFading(GameTestHelper helper) {
        FakePlayer player = fakePlayer(helper, "ee-sweep");
        player.moveTo(helper.absoluteVec(new Vec3(3.5, 1, 2.5)));
        player.setOnGround(true);
        // Attacks at full strength right away. Fake players don't tick, so the attack never charges.
        player.getAttribute(Attributes.ATTACK_SPEED).setBaseValue(1024);
        ItemStack sword = enchanted(Items.IRON_SWORD, ModEnchantments.PARALYSIS, 1);
        sword.enchant(ModEnchantments.FADING.get(), 1);
        player.setItemInHand(InteractionHand.MAIN_HAND, sword);
        Pig aimedAt = helper.spawn(EntityType.PIG, 3, 1, 4);
        Pig swept = helper.spawn(EntityType.PIG, 4, 1, 4);
        Pig farAway = helper.spawn(EntityType.PIG, 7, 1, 7);
        player.attack(aimedAt);
        for (Pig pig : List.of(aimedAt, swept)) {
            helper.assertTrue(pig.getHealth() < pig.getMaxHealth(), "The sweep should hit both pigs");
            helper.assertTrue(pig.hasEffect(ModEffects.ROOTED.get()), "Paralysis should root every mob the sweep hits");
            helper.assertTrue(pig.hasEffect(MobEffects.INVISIBILITY) && pig.getEffect(MobEffects.INVISIBILITY).getDuration() == 40, "Fading should hide every mob the sweep hits");
        }
        helper.assertTrue(farAway.getActiveEffects().isEmpty(), "The sweep doesn't reach that far");
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void newStrengthOptionsWork(GameTestHelper helper) {
        EnchantmentEnhancementsConfig config = EnchantmentEnhancementsConfig.get();
        Zombie wearer = helper.spawn(EntityType.ZOMBIE, 3, 1, 3);
        wearer.setNoAi(true);
        wearer.setItemSlot(EquipmentSlot.HEAD, enchanted(Items.IRON_HELMET, ModEnchantments.NOTORIETY, 1));
        wearer.setItemSlot(EquipmentSlot.FEET, enchanted(Items.IRON_BOOTS, ModEnchantments.SUREFOOTED, 2));
        config.notorietyDetectionRangePercent = 200;
        config.surefootedRootReductionPercentPerLevel = 50;
        try {
            helper.assertTrue(MobTargetHandler.detectionRange(wearer) == 3.0, "Curse of Notoriety should follow the option");
            RootHandler.root(wearer, null, 100, 0, false);
            helper.assertTrue(!wearer.hasEffect(ModEffects.ROOTED.get()), "A reduction of 100% should stop roots");
        } finally {
            config.notorietyDetectionRangePercent = 50;
            config.surefootedRootReductionPercentPerLevel = 25;
        }
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void enchantingTableOffersEverySickleLevel(GameTestHelper helper) {
        for (int[] powerAndLevel : new int[][]{{16, 1}, {25, 2}, {34, 3}}) {
            List<Integer> levels = EnchantmentHelper.getAvailableEnchantmentResults(powerAndLevel[0], new ItemStack(Items.IRON_HOE), false).stream()
                    .filter(offer -> offer.enchantment == ModEnchantments.SICKLE.get()).map(offer -> offer.level).toList();
            helper.assertTrue(levels.equals(List.of(powerAndLevel[1])), "Power " + powerAndLevel[0] + " should give Sickle " + powerAndLevel[1] + ", got " + levels);
        }
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void enchantingTableOffersTheNewEnchantments(GameTestHelper helper) {
        helper.assertTrue(table(30, Items.DIAMOND_PICKAXE).contains(ModEnchantments.SMELTING.get()) && !table(30, Items.DIAMOND_PICKAXE).contains(ModEnchantments.TIMBER.get()),
                "Pickaxes should get Smelting but not Timber");
        helper.assertTrue(table(30, Items.DIAMOND_SHOVEL).contains(ModEnchantments.SMELTING.get()), "Smelting should be offered for shovels");
        helper.assertTrue(table(30, Items.DIAMOND_AXE).contains(ModEnchantments.TIMBER.get()) && !table(30, Items.DIAMOND_AXE).contains(ModEnchantments.SMELTING.get()),
                "Axes should get Timber but not Smelting");
        helper.assertTrue(table(20, Items.DIAMOND_HELMET).contains(ModEnchantments.SENSE.get()) && !table(20, Items.DIAMOND_HELMET).contains(ModEnchantments.SUREFOOTED.get()),
                "Helmets should get Sense but not Surefooted");
        helper.assertTrue(table(20, Items.DIAMOND_BOOTS).contains(ModEnchantments.SUREFOOTED.get()), "Surefooted should be offered for boots");
        helper.assertTrue(table(30, Items.DIAMOND_HELMET).contains(ModEnchantments.NOTORIETY.get()), "Curse of Notoriety should be offered for helmets");
        helper.assertTrue(table(30, Items.IRON_SWORD).contains(ModEnchantments.BUTTERFINGERS.get()), "Curse of Butterfingers should be offered for swords");
        helper.assertTrue(table(20, Items.BOOK).contains(ModEnchantments.DEFLECTION.get()), "Deflection should be offered for books");
        helper.assertTrue(!table(20, Items.IRON_SWORD).contains(ModEnchantments.DEFLECTION.get()), "Deflection must not be offered for swords");
        helper.assertTrue(ModEnchantments.DEFLECTION.get().canEnchant(new ItemStack(Items.SHIELD)), "An anvil should put Deflection on a shield");
        helper.assertTrue(!ModEnchantments.DEFLECTION.get().canEnchant(new ItemStack(Items.IRON_SWORD)), "Deflection is only for shields");
        helper.succeed();
    }

    private static List<Enchantment> table(int power, Item item) {
        return enchantments(EnchantmentHelper.getAvailableEnchantmentResults(power, new ItemStack(item), false));
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void dropperCoversIllagersAndOthers(GameTestHelper helper) {
        record Expected(EntityType<? extends Mob> mob, List<Item> levelOne, List<Item> levelTwo) {
        }
        for (Expected expected : List.of(
                new Expected(EntityType.LLAMA, List.of(Items.LEATHER), List.of(Items.LEATHER)),
                new Expected(EntityType.TRADER_LLAMA, List.of(Items.LEATHER), List.of(Items.LEATHER)),
                new Expected(EntityType.PANDA, List.of(Items.BAMBOO), List.of(Items.BAMBOO)),
                new Expected(EntityType.DOLPHIN, List.of(Items.COD), List.of(Items.COD)),
                new Expected(EntityType.PUFFERFISH, List.of(Items.PUFFERFISH), List.of(Items.PUFFERFISH, Items.BONE_MEAL)),
                new Expected(EntityType.BEE, List.of(Items.HONEYCOMB), List.of(Items.HONEYCOMB)),
                new Expected(EntityType.SHULKER, List.of(), List.of(Items.SHULKER_SHELL)),
                new Expected(EntityType.PILLAGER, List.of(Items.ARROW), List.of(Items.ARROW)),
                new Expected(EntityType.VINDICATOR, List.of(Items.EMERALD), List.of(Items.EMERALD)),
                new Expected(EntityType.EVOKER, List.of(Items.EMERALD), List.of(Items.EMERALD)),
                new Expected(EntityType.RAVAGER, List.of(Items.LEATHER), List.of(Items.LEATHER, Items.SADDLE)),
                new Expected(EntityType.SILVERFISH, List.of(Items.COBBLESTONE), List.of(Items.COBBLESTONE, Items.IRON_NUGGET)),
                new Expected(EntityType.ENDERMITE, List.of(Items.CHORUS_FRUIT), List.of(Items.CHORUS_FRUIT, Items.ENDER_PEARL)),
                new Expected(EntityType.WARDEN, List.of(Items.SCULK), List.of(Items.SCULK, Items.SCULK_CATALYST)))) {
            for (int level = 1; level <= 2; level++) {
                Player wearer = helper.makeMockPlayer();
                wearer.setItemSlot(EquipmentSlot.CHEST, enchanted(Items.LEATHER_CHESTPLATE, ModEnchantments.DROPPER, level));
                Mob mob = helper.spawn(expected.mob(), 3, 1, 3);
                mob.setNoAi(true);
                helper.assertTrue(wearer.hurt(wearer.damageSources().mobAttack(mob), 2), "The hit should land");
                List<ItemEntity> drops = helper.getEntities(EntityType.ITEM, new BlockPos(3, 2, 3), 6);
                List<Item> items = drops.stream().map(drop -> drop.getItem().getItem()).toList();
                List<Item> wanted = level == 1 ? expected.levelOne() : expected.levelTwo();
                helper.assertTrue(items.size() == wanted.size() && items.containsAll(wanted),
                        "Dropper " + level + " should get " + wanted + " from " + expected.mob() + ", got " + items);
                drops.forEach(ItemEntity::discard);
                mob.discard();
            }
        }
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void sickleReachesFartherWithEveryLevel(GameTestHelper helper) {
        BlockState ripe = Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, CropBlock.MAX_AGE);
        FakePlayer player = fakePlayer(helper, "ee-sickle-levels");
        // Levels above III only come from commands and other mods. They reach farther still.
        for (int sickle = 1; sickle <= 3; sickle++) {
            BlockPos.betweenClosed(0, 1, 0, 7, 1, 7).forEach(pos -> helper.setBlock(pos, Blocks.FARMLAND));
            BlockPos.betweenClosed(0, 2, 0, 7, 2, 7).forEach(pos -> helper.setBlock(pos, ripe));
            player.setItemInHand(InteractionHand.MAIN_HAND, enchanted(Items.IRON_HOE, ModEnchantments.SICKLE, sickle));
            player.gameMode.destroyBlock(helper.absolutePos(new BlockPos(3, 2, 3)));
            int harvested = 0;
            for (BlockPos pos : BlockPos.betweenClosed(0, 2, 0, 7, 2, 7)) {
                boolean inReach = Math.max(Math.abs(pos.getX() - 3), Math.abs(pos.getZ() - 3)) <= sickle;
                boolean replanted = helper.getBlockState(pos).getValue(CropBlock.AGE) == 0;
                helper.assertTrue(replanted == inReach, "Sickle " + sickle + (replanted ? " should not reach " : " should reach ") + pos.toShortString());
                harvested += replanted ? 1 : 0;
            }
            helper.assertTrue(harvested == (2 * sickle + 1) * (2 * sickle + 1), "Sickle " + sickle + " harvested " + harvested + " crops");
        }
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        helper.getEntities(EntityType.ITEM, new BlockPos(3, 2, 3), 6).forEach(ItemEntity::discard);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void smeltingSmeltsWhatBlocksDrop(GameTestHelper helper) {
        ItemStack pickaxe = enchanted(Items.DIAMOND_PICKAXE, ModEnchantments.SMELTING, 1);
        ItemStack shovel = enchanted(Items.DIAMOND_SHOVEL, ModEnchantments.SMELTING, 1);
        record Expected(Block block, ItemStack tool, Item item) {
        }
        for (Expected expected : List.of(
                new Expected(Blocks.IRON_ORE, pickaxe, Items.IRON_INGOT),
                new Expected(Blocks.DEEPSLATE_GOLD_ORE, pickaxe, Items.GOLD_INGOT),
                new Expected(Blocks.COPPER_ORE, pickaxe, Items.COPPER_INGOT),
                new Expected(Blocks.ANCIENT_DEBRIS, pickaxe, Items.NETHERITE_SCRAP),
                new Expected(Blocks.STONE, pickaxe, Items.STONE),
                new Expected(Blocks.NETHERRACK, pickaxe, Items.NETHER_BRICK),
                new Expected(Blocks.SAND, shovel, Items.GLASS),
                new Expected(Blocks.CLAY, shovel, Items.BRICK),
                // No recipe for what they drop.
                new Expected(Blocks.COAL_ORE, pickaxe, Items.COAL),
                new Expected(Blocks.DIAMOND_ORE, pickaxe, Items.DIAMOND),
                new Expected(Blocks.DIRT, shovel, Items.DIRT),
                // Not what the tool is for.
                new Expected(Blocks.POTATOES, pickaxe, Items.POTATO),
                new Expected(Blocks.OAK_LOG, pickaxe, Items.OAK_LOG),
                new Expected(Blocks.SAND, pickaxe, Items.SAND))) {
            List<ItemStack> drops = drops(helper, expected.block().defaultBlockState(), expected.tool());
            helper.assertTrue(!drops.isEmpty() && drops.stream().allMatch(stack -> stack.is(expected.item())),
                    expected.block() + " should drop " + expected.item() + ", got " + drops);
        }
        List<ItemStack> clay = drops(helper, Blocks.CLAY.defaultBlockState(), shovel);
        helper.assertTrue(clay.stream().mapToInt(ItemStack::getCount).sum() == 4, "All four clay balls should be smelted, got " + clay);
        List<ItemStack> plain = drops(helper, Blocks.IRON_ORE.defaultBlockState(), new ItemStack(Items.DIAMOND_PICKAXE));
        helper.assertTrue(plain.stream().allMatch(stack -> stack.is(Items.RAW_IRON)), "Without Smelting iron ore drops raw iron, got " + plain);

        // Fortune III gives up to 4 per ore, 2.2 on average.
        pickaxe.enchant(Enchantments.BLOCK_FORTUNE, 3);
        int ingots = 0;
        for (int i = 0; i < 100; i++) {
            List<ItemStack> drops = drops(helper, Blocks.IRON_ORE.defaultBlockState(), pickaxe);
            helper.assertTrue(drops.stream().allMatch(stack -> stack.is(Items.IRON_INGOT)), "Fortune should give more ingots, got " + drops);
            ingots += drops.stream().mapToInt(ItemStack::getCount).sum();
        }
        helper.assertTrue(ingots > 150, "Fortune should still count with Smelting, got " + ingots + " ingots from 100 ores");
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void enduringItemsSurviveExplosionsAndCacti(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var sources = level.damageSources();
        Vec3 pos = helper.absoluteVec(new Vec3(3.5, 2, 3.5));
        ItemEntity enduring = new ItemEntity(level, pos.x, pos.y, pos.z, enchanted(Items.DIAMOND_SWORD, ModEnchantments.ENDURING, 1));
        ItemEntity plain = new ItemEntity(level, pos.x, pos.y, pos.z, new ItemStack(Items.DIAMOND_SWORD));
        level.addFreshEntity(enduring);
        level.addFreshEntity(plain);
        level.explode(null, pos.x + 1, pos.y, pos.z, 3, Level.ExplosionInteraction.NONE);
        helper.assertTrue(plain.isRemoved(), "A plain item should be destroyed by an explosion");
        helper.assertTrue(!enduring.isRemoved(), "An Enduring item should survive an explosion");
        helper.assertTrue(!enduring.hurt(sources.cactus(), 100) && !enduring.hurt(sources.lightningBolt(), 100) && !enduring.isRemoved(),
                "Enduring items should survive cacti and lightning");
        enduring.hurt(sources.genericKill(), 1000);
        helper.assertTrue(enduring.isRemoved(), "/kill should still remove Enduring items");
        helper.succeed();
    }

    /** A husk (they don't burn in daylight) on the east side of the test that holds up a shield towards the west. It takes 5 ticks until it blocks. */
    private static Husk shieldBearer(GameTestHelper helper, ItemStack shield) {
        Husk husk = helper.spawn(EntityType.HUSK, 6, 1, 3);
        husk.setNoAi(true);
        husk.setYRot(90);
        husk.setYHeadRot(90);
        husk.setYBodyRot(90);
        husk.setItemInHand(InteractionHand.OFF_HAND, shield);
        husk.startUsingItem(InteractionHand.OFF_HAND);
        return husk;
    }

    private static IronGolem shooter(GameTestHelper helper) {
        IronGolem shooter = helper.spawn(EntityType.IRON_GOLEM, 1, 1, 3);
        shooter.setNoAi(true);
        return shooter;
    }

    private static Arrow shootAtShield(GameTestHelper helper, @Nullable LivingEntity shooter, ItemStack bow) {
        Vec3 start = helper.absoluteVec(new Vec3(3.0, 2.4, 3.5));
        Arrow arrow;
        if (shooter == null) {
            arrow = new Arrow(helper.getLevel(), start.x, start.y, start.z);
        } else {
            shooter.setItemInHand(InteractionHand.MAIN_HAND, bow);
            arrow = new Arrow(helper.getLevel(), shooter);
        }
        arrow.moveTo(start.x, start.y, start.z, -90, 0);
        arrow.setDeltaMovement(1.5, 0, 0);
        helper.getLevel().addFreshEntity(arrow);
        return arrow;
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
    public void deflectionSendsArrowsBack(GameTestHelper helper) {
        IronGolem shooter = shooter(helper);
        Husk husk = shieldBearer(helper, enchanted(Items.SHIELD, ModEnchantments.DEFLECTION, 2));
        Arrow[] arrow = new Arrow[1];
        helper.startSequence()
                .thenExecuteAfter(8, () -> {
                    helper.assertTrue(husk.isBlocking(), "The husk should hold up its shield");
                    arrow[0] = shootAtShield(helper, shooter, new ItemStack(Items.BOW));
                })
                .thenExecuteAfter(20, () -> {
                    helper.assertTrue(near(husk.getHealth(), husk.getMaxHealth()), "The shield should block the arrow");
                    helper.assertTrue(arrow[0].isRemoved() && shooter.getHealth() < shooter.getMaxHealth(),
                            "The arrow should fly back and hit the shooter, golem at " + shooter.getHealth());
                    helper.assertTrue(shooter.getLastDamageSource() != null && shooter.getLastDamageSource().getEntity() == husk,
                            "The one with the shield should get the credit");
                })
                .thenSucceed();
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
    public void deflectionNeedsTheEnchantment(GameTestHelper helper) {
        IronGolem shooter = shooter(helper);
        Husk husk = shieldBearer(helper, new ItemStack(Items.SHIELD));
        helper.startSequence()
                .thenExecuteAfter(8, () -> shootAtShield(helper, shooter, new ItemStack(Items.BOW)))
                .thenExecuteAfter(20, () -> {
                    helper.assertTrue(near(husk.getHealth(), husk.getMaxHealth()), "The shield should block the arrow");
                    helper.assertTrue(near(shooter.getHealth(), shooter.getMaxHealth()), "A plain shield must not send arrows back, golem at " + shooter.getHealth());
                })
                .thenSucceed();
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
    public void deflectionSpeedDependsOnTheLevel(GameTestHelper helper) {
        List<Husk> husks = List.of(shieldBearer(helper, enchanted(Items.SHIELD, ModEnchantments.DEFLECTION, 1)),
                shieldBearer(helper, enchanted(Items.SHIELD, ModEnchantments.DEFLECTION, 2)));
        helper.startSequence()
                .thenExecuteAfter(8, () -> {
                    for (int level = 1; level <= 2; level++) {
                        Husk husk = husks.get(level - 1);
                        // Nobody shot this arrow, like one from a dispenser, so it goes back the way it came.
                        Arrow arrow = shootAtShield(helper, null, new ItemStack(Items.BOW));
                        arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
                        ProjectileHandler.afterArrowHitEntity(arrow, ProjectileHandler.beforeArrowHitEntity(arrow, husk));
                        Vec3 velocity = arrow.getDeltaMovement();
                        helper.assertTrue(Math.abs(velocity.x + 1.5 * 0.5 * level) < 0.01 && Math.abs(velocity.z) < 0.01,
                                "Deflection " + level + " should send the arrow back with " + 50 * level + "% of its speed, got " + velocity);
                        helper.assertTrue(arrow.getOwner() == husk && arrow.pickup == AbstractArrow.Pickup.DISALLOWED,
                                "The arrow changes hands, but still can't be picked up");
                        arrow.discard();
                    }
                })
                .thenSucceed();
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
    public void deflectedArrowsKeepFreezeAndExplosiveTip(GameTestHelper helper) {
        IronGolem shooter = shooter(helper);
        Husk husk = shieldBearer(helper, enchanted(Items.SHIELD, ModEnchantments.DEFLECTION, 2));
        ItemStack bow = enchanted(Items.BOW, ModEnchantments.FREEZE, 1);
        bow.enchant(ModEnchantments.EXPLOSIVE_TIP.get(), 1);
        Arrow[] arrow = new Arrow[1];
        helper.startSequence()
                .thenExecuteAfter(8, () -> arrow[0] = shootAtShield(helper, shooter, bow))
                .thenExecuteAfter(20, () -> {
                    helper.assertTrue(near(husk.getHealth(), husk.getMaxHealth()), "Neither the arrow nor its explosion should reach the husk, it is at " + husk.getHealth());
                    helper.assertTrue(arrow[0].isRemoved(), "The arrow should explode at the shooter");
                    helper.assertTrue(shooter.hasEffect(ModEffects.ROOTED.get()), "The arrow should freeze the shooter");
                    helper.assertTrue(shooter.getHealth() < shooter.getMaxHealth() - 10, "The arrow should explode at the shooter, golem at " + shooter.getHealth());
                })
                .thenSucceed();
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
    public void senseRevealsMobsThatStartHunting(GameTestHelper helper) {
        Player wearer = helper.makeMockPlayer();
        wearer.setItemSlot(EquipmentSlot.HEAD, enchanted(Items.IRON_HELMET, ModEnchantments.SENSE, 2));
        Vec3 pos = helper.absoluteVec(new Vec3(6.5, 1, 6.5));
        wearer.moveTo(pos);
        Zombie zombie = helper.spawn(EntityType.ZOMBIE, 1, 1, 1);
        Piglin piglin = helper.spawn(EntityType.PIGLIN, 1, 1, 5);
        piglin.setImmuneToZombification(true);
        Zombie other = helper.spawn(EntityType.ZOMBIE, 5, 1, 1);
        // So they don't go after the mobs of the tests next door.
        zombie.getAttribute(Attributes.FOLLOW_RANGE).setBaseValue(1);
        other.getAttribute(Attributes.FOLLOW_RANGE).setBaseValue(1);
        zombie.setTarget(wearer);
        // Piglins keep their target in their brain.
        piglin.getBrain().setMemory(MemoryModuleType.ATTACK_TARGET, wearer);
        helper.startSequence()
                .thenExecuteAfter(2, () -> {
                    MobEffectInstance glowing = zombie.getEffect(MobEffects.GLOWING);
                    helper.assertTrue(glowing != null && glowing.getDuration() > 110 && glowing.getDuration() <= 120, "Sense II should reveal the zombie for 6 seconds, got " + glowing);
                    helper.assertTrue(piglin.hasEffect(MobEffects.GLOWING), "Sense should reveal the piglin");
                    helper.assertTrue(!other.hasEffect(MobEffects.GLOWING), "A zombie that isn't hunting should stay hidden");
                    zombie.removeEffect(MobEffects.GLOWING);
                })
                // Still the same hunt.
                .thenExecuteAfter(2, () -> helper.assertTrue(!zombie.hasEffect(MobEffects.GLOWING) || zombie.getTarget() != wearer, "Only the start of the hunt counts"))
                .thenSucceed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void notorietyMakesMobsNoticeFromFartherAway(GameTestHelper helper) {
        Zombie zombie = helper.spawn(EntityType.ZOMBIE, 1, 1, 1);
        zombie.setNoAi(true);
        zombie.getAttribute(Attributes.FOLLOW_RANGE).setBaseValue(10);
        Player player = helper.makeMockPlayer();
        player.moveTo(zombie.position().add(13, 0, 0));
        TargetingConditions conditions = TargetingConditions.forCombat().range(10).ignoreLineOfSight();
        TargetGoal hunt = new NearestAttackableTargetGoal<>(zombie, Player.class, false);

        zombie.setTarget(player);
        helper.assertTrue(!conditions.test(zombie, player), "A zombie shouldn't notice a player at 1.3 times its range");
        helper.assertTrue(!hunt.canContinueToUse(), "A zombie should lose a player at 1.3 times its range");

        player.setItemSlot(EquipmentSlot.HEAD, enchanted(Items.IRON_HELMET, ModEnchantments.NOTORIETY, 1));
        zombie.setTarget(player);
        helper.assertTrue(conditions.test(zombie, player), "With Curse of Notoriety it should notice the player");
        helper.assertTrue(hunt.canContinueToUse(), "With Curse of Notoriety it should keep hunting the player");

        player.moveTo(zombie.position().add(16, 0, 0));
        helper.assertTrue(!conditions.test(zombie, player) && !hunt.canContinueToUse(), "50% farther is where it ends");
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void surefootedShortensRoots(GameTestHelper helper) {
        for (int level = 0; level <= 2; level++) {
            Zombie zombie = helper.spawn(EntityType.ZOMBIE, 2 * level + 1, 1, 3);
            zombie.setNoAi(true);
            if (level > 0) {
                zombie.setItemSlot(EquipmentSlot.FEET, enchanted(Items.IRON_BOOTS, ModEnchantments.SUREFOOTED, level));
            }
            RootHandler.root(zombie, null, 100, 0, true);
            int duration = zombie.getEffect(ModEffects.ROOTED.get()).getDuration();
            helper.assertTrue(duration == 100 - 25 * level, "Surefooted " + level + " should leave " + (100 - 25 * level) + " of 100 ticks, got " + duration);
        }
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
    public void surefootedHelpsInCobwebs(GameTestHelper helper) {
        List<Zombie> zombies = new ArrayList<>();
        for (int level = 0; level <= 2; level++) {
            BlockPos.betweenClosed(2 * level + 1, 1, 3, 2 * level + 1, 6, 3).forEach(pos -> helper.setBlock(pos, Blocks.COBWEB));
            Zombie zombie = helper.spawn(EntityType.ZOMBIE, 2 * level + 1, 6, 3);
            zombie.setSilent(true);
            if (level > 0) {
                zombie.setItemSlot(EquipmentSlot.FEET, enchanted(Items.IRON_BOOTS, ModEnchantments.SUREFOOTED, level));
            }
            zombies.add(zombie);
        }
        helper.startSequence()
                .thenExecuteAfter(12, () -> {
                    double none = zombies.get(0).getY();
                    double one = zombies.get(1).getY();
                    double two = zombies.get(2).getY();
                    helper.assertTrue(none > one + 0.05 && one > two + 0.05, "Each level should sink through cobwebs faster, at " + none + ", " + one + " and " + two);
                })
                .thenSucceed();
        Vec3 snow = new Vec3(0.9, 1.5, 0.9);
        helper.assertTrue(RootHandler.loosen(zombies.get(2), snow).y == 1.5, "Powder snow should not lift the wearer less");
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void butterfingersDropsTheItemNowAndThen(GameTestHelper helper) {
        FakePlayer player = fakePlayer(helper, "ee-butterfingers");
        ItemStack cursed = enchanted(Items.IRON_PICKAXE, ModEnchantments.BUTTERFINGERS, 1);
        int dropped = 0;
        for (int i = 0; i < 3000; i++) {
            player.setItemInHand(InteractionHand.MAIN_HAND, cursed.copy());
            ButterfingersHandler.onToolUsed(player);
            ButterfingersHandler.tick(player);
            dropped += player.getMainHandItem().isEmpty() ? 1 : 0;
        }
        helper.getLevel().getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(4)).forEach(ItemEntity::discard);
        // 1% of 3000 is 30.
        helper.assertTrue(dropped > 8 && dropped < 65, "Curse of Butterfingers should drop the item about 30 times, dropped it " + dropped + " times");
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void butterfingersCountsHitsAndMinedBlocks(GameTestHelper helper) {
        EnchantmentEnhancementsConfig config = EnchantmentEnhancementsConfig.get();
        double chance = config.butterfingersDropChancePercent;
        config.butterfingersDropChancePercent = 100;
        try {
            dropAfterHitsAndMinedBlocks(helper);
        } finally {
            config.butterfingersDropChancePercent = chance;
        }
        helper.succeed();
    }

    private static void dropAfterHitsAndMinedBlocks(GameTestHelper helper) {
        FakePlayer player = fakePlayer(helper, "ee-slippery");
        player.moveTo(helper.absoluteVec(new Vec3(3.5, 1, 3.5)));

        player.setItemInHand(InteractionHand.MAIN_HAND, enchanted(Items.IRON_SWORD, ModEnchantments.BUTTERFINGERS, 1));
        ButterfingersHandler.tick(player);
        helper.assertTrue(!player.getMainHandItem().isEmpty(), "Holding the item is safe");
        player.attack(helper.spawn(EntityType.PIG, 3, 1, 5));
        helper.assertTrue(!player.getMainHandItem().isEmpty(), "The hit itself should be over before the item drops");
        ButterfingersHandler.tick(player);
        helper.assertTrue(player.getMainHandItem().isEmpty(), "A hit should make the player drop the sword");
        helper.assertTrue(helper.getEntities(EntityType.ITEM, new BlockPos(3, 2, 3), 6).stream().anyMatch(item -> item.getItem().is(Items.IRON_SWORD)), "The sword should be on the ground");

        player.setItemInHand(InteractionHand.MAIN_HAND, enchanted(Items.IRON_PICKAXE, ModEnchantments.BUTTERFINGERS, 1));
        helper.setBlock(5, 1, 3, Blocks.STONE);
        player.gameMode.destroyBlock(helper.absolutePos(new BlockPos(5, 1, 3)));
        ButterfingersHandler.tick(player);
        helper.assertTrue(player.getMainHandItem().isEmpty(), "A mined block should make the player drop the pickaxe");
    }

    /** What a player's client has been told about the slots of its inventory, as in the game. */
    private static final class ClientInventory implements ContainerSynchronizer {
        private final Map<Integer, ItemStack> slots = new HashMap<>();

        @Override
        public void sendInitialData(AbstractContainerMenu menu, NonNullList<ItemStack> items, ItemStack carried, int[] data) {
            for (int slot = 0; slot < items.size(); slot++) {
                slots.put(slot, items.get(slot).copy());
            }
        }

        @Override
        public void sendSlotChange(AbstractContainerMenu menu, int slot, ItemStack stack) {
            slots.put(slot, stack.copy());
        }

        @Override
        public void sendCarriedChange(AbstractContainerMenu menu, ItemStack stack) {
        }

        @Override
        public void sendDataChange(AbstractContainerMenu menu, int id, int value) {
        }
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void butterfingersTellsTheClient(GameTestHelper helper) {
        FakePlayer player = fakePlayer(helper, "ee-ghost-item");
        player.moveTo(helper.absoluteVec(new Vec3(3.5, 1, 3.5)));
        ClientInventory client = new ClientInventory();
        player.containerMenu.setSynchronizer(client);
        int slot = player.containerMenu.findSlot(player.getInventory(), player.getInventory().selected).orElseThrow();

        player.setItemInHand(InteractionHand.MAIN_HAND, enchanted(Items.IRON_SWORD, ModEnchantments.BUTTERFINGERS, 1));
        player.containerMenu.broadcastChanges();
        helper.assertTrue(client.slots.get(slot).is(Items.IRON_SWORD), "The client should see the sword");
        ButterfingersHandler.onToolUsed(player);
        EnchantmentEnhancementsConfig config = EnchantmentEnhancementsConfig.get();
        double chance = config.butterfingersDropChancePercent;
        config.butterfingersDropChancePercent = 100;
        try {
            ButterfingersHandler.tick(player);
        } finally {
            config.butterfingersDropChancePercent = chance;
        }
        player.containerMenu.broadcastChanges();
        helper.assertTrue(player.getMainHandItem().isEmpty(), "The player should drop the sword");
        helper.assertTrue(client.slots.get(slot).isEmpty(), "The client should see that the sword is gone, but still shows " + client.slots.get(slot));
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void dodgeSoundIsRegistered(GameTestHelper helper) {
        helper.assertTrue(BuiltInRegistries.SOUND_EVENT.get(EnchantmentEnhancements.id("enchantment.dodge")) == ModEffects.DODGE_SOUND.get(), "The Dodge sound should be registered");
        helper.succeed();
    }
}
