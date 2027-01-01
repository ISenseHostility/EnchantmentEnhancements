//~ game_test_names
// The header above turns on the "game_test_names" replacements in stonecutter.gradle for this
// file: 26.4 moved the entity type constants to a new class and renamed the hurt cooldown field.
package isensehostility.enchantment_enhancements.gametest;

import com.mojang.authlib.GameProfile;
import isensehostility.enchantment_enhancements.EnchantmentEnhancements;
import isensehostility.enchantment_enhancements.EnchantmentEnhancementsConfig;
import isensehostility.enchantment_enhancements.handler.ButterfingersHandler;
import isensehostility.enchantment_enhancements.handler.CombatHandler;
import isensehostility.enchantment_enhancements.handler.MobLootHandler;
import isensehostility.enchantment_enhancements.handler.ProjectileHandler;
import isensehostility.enchantment_enhancements.handler.RootHandler;
import isensehostility.enchantment_enhancements.handler.ToolHandler;
import isensehostility.enchantment_enhancements.registry.ModEffects;
import isensehostility.enchantment_enhancements.registry.ModEnchantments;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.HashedStack;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.monster.illager.Vindicator;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.zombie.Husk;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerSynchronizer;
import net.minecraft.world.inventory.RemoteSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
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
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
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
import java.util.Optional;
import java.util.UUID;

/**
 * Development-only game tests, run with {@code ./gradlew :fabric:26.4:runGametest} (or 26.1). They exercise the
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

    /** The damage source of a melee hit with this weapon: spears use their own damage type. */
    private static DamageSource weaponDamage(GameTestHelper helper, ItemStack weapon, Player player) {
        //? if >=26.4 {
        return weapon.getDamageSource(player);
        //?} else {
        /*return weapon.getDamageSource(player, () -> playerAttack(helper, player));
        *///?}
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
        helper.assertTrue(ours == 25, "Expected 25 enchantments, found " + ours);
        List<ResourceKey<Enchantment>> curses = List.of(ModEnchantments.BUTTERFINGERS, ModEnchantments.DETONATION, ModEnchantments.FADING,
                ModEnchantments.IGNITION, ModEnchantments.MIDAS, ModEnchantments.NOTORIETY, ModEnchantments.RUSTING, ModEnchantments.WEIGHING);
        for (ResourceKey<Enchantment> curse : curses) {
            helper.assertTrue(holder(helper, curse).is(EnchantmentTags.CURSE), curse.identifier() + " should be a curse");
        }
        helper.assertTrue(!holder(helper, ModEnchantments.BEHEADING).is(EnchantmentTags.CURSE), "Beheading is not a curse");
        helper.assertTrue(holder(helper, ModEnchantments.BEHEADING).is(EnchantmentTags.IN_ENCHANTING_TABLE), "Enchantments should be in the enchanting table");
        helper.assertTrue(!Enchantment.areCompatible(holder(helper, ModEnchantments.DROPPER), registry.getOrThrow(Enchantments.THORNS)),
                "Dropper and Thorns are exclusive");
        helper.assertTrue(!Enchantment.areCompatible(holder(helper, ModEnchantments.DETONATION), holder(helper, ModEnchantments.ENDURING)),
                "Detonation and Enduring are exclusive");
        helper.assertTrue(!Enchantment.areCompatible(holder(helper, ModEnchantments.EXPLOSIVE_TIP), registry.getOrThrow(Enchantments.INFINITY)),
                "Explosive Tip and Infinity are exclusive");
        helper.assertTrue(!Enchantment.areCompatible(registry.getOrThrow(Enchantments.SILK_TOUCH), holder(helper, ModEnchantments.SMELTING))
                && !Enchantment.areCompatible(holder(helper, ModEnchantments.MIDAS), holder(helper, ModEnchantments.SMELTING)),
                "Smelting goes with neither Silk Touch nor Curse of Midas");
        helper.assertTrue(Enchantment.areCompatible(holder(helper, ModEnchantments.SMELTING), registry.getOrThrow(Enchantments.FORTUNE)),
                "Smelting goes with Fortune");
        for (ResourceKey<Enchantment> protection : List.of(Enchantments.PROTECTION, Enchantments.BLAST_PROTECTION,
                Enchantments.FIRE_PROTECTION, Enchantments.PROJECTILE_PROTECTION)) {
            helper.assertTrue(!Enchantment.areCompatible(holder(helper, ModEnchantments.MAGIC_PROTECTION), registry.getOrThrow(protection)),
                    "Magic Protection and " + protection.identifier() + " are exclusive");
        }
        helper.assertTrue(Enchantment.areCompatible(holder(helper, ModEnchantments.MAGIC_PROTECTION), registry.getOrThrow(Enchantments.UNBREAKING)),
                "Magic Protection still goes with Unbreaking");
        helper.succeed();
    }

    @GameTest
    public void strongEnchantmentsStayOffMobAndVillagerGear(GameTestHelper helper) {
        for (ResourceKey<Enchantment> strong : List.of(ModEnchantments.DODGE, ModEnchantments.EXPLOSIVE_TIP,
                ModEnchantments.FREEZE, ModEnchantments.PARALYSIS)) {
            Holder<Enchantment> enchantment = holder(helper, strong);
            helper.assertTrue(!enchantment.is(EnchantmentTags.ON_MOB_SPAWN_EQUIPMENT) && !enchantment.is(EnchantmentTags.ON_TRADED_EQUIPMENT),
                    strong.identifier() + " must not be on gear mobs spawn with or villagers sell");
            helper.assertTrue(enchantment.is(EnchantmentTags.IN_ENCHANTING_TABLE) && enchantment.is(EnchantmentTags.ON_RANDOM_LOOT)
                    && enchantment.is(EnchantmentTags.TRADEABLE), strong.identifier() + " should still come from the table, loot and books");
        }
        Holder<Enchantment> beheading = holder(helper, ModEnchantments.BEHEADING);
        helper.assertTrue(beheading.is(EnchantmentTags.ON_MOB_SPAWN_EQUIPMENT) && beheading.is(EnchantmentTags.ON_TRADED_EQUIPMENT),
                "The other enchantments can still be on mob and villager gear");
        helper.succeed();
    }

    @GameTest
    public void enchantingTableRespectsItemsAndBooks(GameTestHelper helper) {
        List<Holder<Enchantment>> curses = List.of(ModEnchantments.BUTTERFINGERS, ModEnchantments.DETONATION, ModEnchantments.FADING, ModEnchantments.IGNITION,
                ModEnchantments.MIDAS, ModEnchantments.NOTORIETY, ModEnchantments.RUSTING, ModEnchantments.WEIGHING).stream().map(key -> holder(helper, key)).toList();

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

        helper.assertTrue(pickaxe.contains(holder(helper, ModEnchantments.SMELTING)) && !pickaxe.contains(holder(helper, ModEnchantments.TIMBER)),
                "Pickaxes should get Smelting but not Timber");
        helper.assertTrue(table(helper, Items.DIAMOND_SHOVEL).contains(holder(helper, ModEnchantments.SMELTING)), "Smelting should be offered for shovels");
        List<Holder<Enchantment>> axe = table(helper, Items.DIAMOND_AXE);
        helper.assertTrue(axe.contains(holder(helper, ModEnchantments.TIMBER)) && !axe.contains(holder(helper, ModEnchantments.SMELTING)),
                "Axes should get Timber but not Smelting");
        List<Holder<Enchantment>> helmet = table(helper, 20, Items.DIAMOND_HELMET);
        helper.assertTrue(helmet.contains(holder(helper, ModEnchantments.SENSE)) && !helmet.contains(holder(helper, ModEnchantments.SUREFOOTED)),
                "Helmets should get Sense but not Surefooted");
        helper.assertTrue(table(helper, 20, Items.DIAMOND_BOOTS).contains(holder(helper, ModEnchantments.SUREFOOTED)), "Surefooted should be offered for boots");
        helper.assertTrue(table(helper, Items.DIAMOND_HELMET).contains(holder(helper, ModEnchantments.NOTORIETY)), "Curse of Notoriety should be offered for helmets");
        helper.assertTrue(table(helper, 20, Items.BOOK).contains(holder(helper, ModEnchantments.DEFLECTION)), "Deflection should be offered for books");
        ItemStack shield = new ItemStack(Items.SHIELD);
        helper.assertTrue(holder(helper, ModEnchantments.DEFLECTION).value().canEnchant(shield), "An anvil should put Deflection on a shield");
        helper.assertTrue(!holder(helper, ModEnchantments.DEFLECTION).value().canEnchant(new ItemStack(Items.IRON_SWORD)), "Deflection is only for shields");
        helper.succeed();
    }

    @GameTest
    public void enchantingTableOffersEverySickleLevel(GameTestHelper helper) {
        var possible = List.of(holder(helper, ModEnchantments.SICKLE));
        for (int[] powerAndLevel : new int[][]{{16, 1}, {25, 2}, {34, 3}}) {
            List<EnchantmentInstance> offers = EnchantmentHelper.getAvailableEnchantmentResults(powerAndLevel[0], new ItemStack(Items.IRON_HOE), possible.stream());
            helper.assertTrue(offers.size() == 1 && offers.get(0).level() == powerAndLevel[1],
                    "Power " + powerAndLevel[0] + " should give Sickle " + powerAndLevel[1] + ", got " + offers.stream().map(EnchantmentInstance::level).toList());
        }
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
        return table(helper, 30, item);
    }

    private static List<Holder<Enchantment>> table(GameTestHelper helper, int power, Item item) {
        var possible = enchantments(helper).get(EnchantmentTags.IN_ENCHANTING_TABLE).orElseThrow().stream();
        return EnchantmentHelper.getAvailableEnchantmentResults(power, new ItemStack(item), possible).stream()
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
    public void dragonHeadsDropAtTheKillersFeet(GameTestHelper helper) {
        // A dragon dies over the exit portal or the void, where its head would be lost.
        Player player = mockPlayer(helper);
        player.snapTo(helper.absoluteVec(new Vec3(1.5, 1, 1.5)));
        // Level III always drops the head.
        ItemStack sword = enchanted(helper, Items.DIAMOND_SWORD, ModEnchantments.BEHEADING, 3);
        ItemStack thrown = enchanted(helper, Items.TRIDENT, ModEnchantments.BEHEADING, 3);
        for (boolean melee : new boolean[]{true, false}) {
            player.setItemInHand(InteractionHand.MAIN_HAND, melee ? sword : ItemStack.EMPTY);
            DamageSource source = melee ? playerAttack(helper, player)
                    : helper.getLevel().damageSources().trident(new ThrownTrident(helper.getLevel(), player, thrown), player);
            EnderDragon dragon = helper.spawn(EntityTypes.ENDER_DRAGON, 6, 1, 6);
            dragon.setNoAi(true);
            hurt(helper, dragon, source, 10000);
            dragon.discard();
            List<ItemEntity> heads = helper.getEntities(EntityTypes.ITEM).stream().filter(drop -> drop.getItem().is(Items.DRAGON_HEAD)).toList();
            helper.assertTrue(heads.size() == 1, "The dragon should drop one head, got " + heads.size());
            helper.assertTrue(heads.get(0).position().distanceTo(player.position()) < 0.1, "The head should be at the killer's feet, not at " + heads.get(0).position());
            heads.forEach(ItemEntity::discard);
        }
        helper.succeed();
    }

    @GameTest
    public void thrownTridentsCountForBeheadingParalysisAndFading(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Player player = mockPlayer(helper);
        // The trident has left the player's hand.
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        ItemStack beheading = enchanted(helper, Items.TRIDENT, ModEnchantments.BEHEADING, 3);
        BlockPos pos = new BlockPos(3, 1, 3);
        // 60% per kill, so 30 kills without a head would be a bug, not bad luck.
        for (int i = 0; i < 30; i++) {
            ThrownTrident trident = new ThrownTrident(level, player, beheading);
            hurt(helper, helper.spawn(EntityTypes.ZOMBIE, pos), level.damageSources().trident(trident, player), 1000);
        }
        helper.assertItemEntityPresent(Items.ZOMBIE_HEAD, pos, 3);

        ItemStack paralysis = enchanted(helper, Items.TRIDENT, ModEnchantments.PARALYSIS, 1);
        Pig rooted = helper.spawn(EntityTypes.PIG, 1, 1, 6);
        EnchantmentHelper.doPostAttackEffectsWithItemSource(level, rooted,
                level.damageSources().trident(new ThrownTrident(level, player, paralysis), player), paralysis);
        helper.assertTrue(rooted.hasEffect(ModEffects.rooted()), "A thrown Paralysis trident should root the target");

        ItemStack fading = enchanted(helper, Items.TRIDENT, ModEnchantments.FADING, 1);
        Pig faded = helper.spawn(EntityTypes.PIG, 6, 1, 1);
        EnchantmentHelper.doPostAttackEffectsWithItemSource(level, faded,
                level.damageSources().trident(new ThrownTrident(level, player, fading), player), fading);
        helper.assertTrue(faded.hasEffect(MobEffects.INVISIBILITY), "A thrown Curse of Fading trident should make the target invisible");

        // Arrows still don't count: Paralysis and Fading are for melee weapons and tridents.
        ItemStack bow = enchanted(helper, Items.BOW, ModEnchantments.FREEZE, 1);
        Pig shot = helper.spawn(EntityTypes.PIG, 6, 1, 6);
        EnchantmentHelper.doPostAttackEffectsWithItemSource(level, shot,
                level.damageSources().arrow(new Arrow(level, player, new ItemStack(Items.ARROW), bow), player), paralysis);
        helper.assertTrue(!shot.hasEffect(ModEffects.rooted()), "Paralysis must not work through an arrow");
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
    public void dodgeSkipsHitsTheHurtCooldownIgnores(GameTestHelper helper) {
        Zombie zombie = helper.spawn(EntityTypes.ZOMBIE, 3, 1, 3);
        zombie.setNoAi(true);
        zombie.setItemSlot(EquipmentSlot.LEGS, enchanted(helper, Items.IRON_LEGGINGS, ModEnchantments.DODGE, 4));
        Player player = mockPlayer(helper);

        int dodgedWeak = 0;
        int dodgedHard = 0;
        for (int i = 0; i < 400; i++) {
            zombie.damageCooldownTime = 0;
            zombie.setHealth(zombie.getMaxHealth());
            // Fall damage can't be dodged. It starts the hurt cooldown, with 5 as the hit to beat.
            helper.assertTrue(hurt(helper, zombie, helper.getLevel().damageSources().fall(), 5), "Fall damage should land");
            // A weaker attack during the cooldown is ignored by vanilla, so it is never dodged.
            if (CombatHandler.tryDodge(zombie, helper.getLevel(), playerAttack(helper, player), 1)) {
                dodgedWeak++;
            }
            // A harder one deals the difference, so it can still be dodged.
            if (!hurt(helper, zombie, playerAttack(helper, player), 10)) {
                dodgedHard++;
            }
        }
        helper.assertTrue(dodgedWeak == 0, "Hits the hurt cooldown ignores must not be dodged, dodged " + dodgedWeak + "/400");
        // Dodge IV is 60%: expect ~240 of 400.
        helper.assertTrue(dodgedHard > 190 && dodgedHard < 290, "Harder hits during the cooldown should still be dodged, dodged " + dodgedHard + "/400");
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
    public void reflectionOnlyHealsWhenTheHitLands(GameTestHelper helper) {
        Player player = mockPlayer(helper);
        player.setItemSlot(EquipmentSlot.CHEST, enchanted(helper, Items.LEATHER_CHESTPLATE, ModEnchantments.REFLECTION, 2));
        // The reflected hit can't hurt an invulnerable attacker (as with creative mode or a dodge).
        Player attacker = mockPlayer(helper);
        //? if >=26.4 {
        attacker.setPermanentlyInvulnerable(true);
        //?} else {
        /*attacker.setInvulnerable(true);
        *///?}

        float before = player.getHealth();
        hurt(helper, player, playerAttack(helper, attacker), 4);
        helper.assertTrue(near(attacker.getHealth(), attacker.getMaxHealth()), "The invulnerable attacker should take no damage");
        helper.assertTrue(near(player.getHealth(), before - 4), "Reflection must not heal when the reflected hit does not land, health " + player.getHealth());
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
        helper.assertTrue(paralysisTarget.hasEffect(ModEffects.rooted()), "Paralysis should root the target");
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
    public void dropperCoversMoreMobs(GameTestHelper helper) {
        Player wearer = mockPlayer(helper);
        wearer.setItemSlot(EquipmentSlot.CHEST, enchanted(helper, Items.LEATHER_CHESTPLATE, ModEnchantments.DROPPER, 2));
        Witch witch = helper.spawn(EntityTypes.WITCH, 2, 1, 2);
        witch.setNoAi(true);
        helper.assertTrue(hurt(helper, wearer, wearer.damageSources().mobAttack(witch), 2), "The hit should land");
        helper.assertItemEntityPresent(Items.REDSTONE, new BlockPos(2, 1, 2), 2);
        helper.assertItemEntityPresent(Items.GLOWSTONE_DUST, new BlockPos(2, 1, 2), 2);
        helper.succeed();
    }

    @GameTest
    public void dropperCoversIllagersAndOthers(GameTestHelper helper) {
        record Expected(net.minecraft.world.entity.EntityType<? extends Mob> mob, List<Item> levelOne, List<Item> levelTwo) {
        }
        for (Expected expected : List.of(
                new Expected(EntityTypes.LLAMA, List.of(Items.LEATHER), List.of(Items.LEATHER)),
                new Expected(EntityTypes.TRADER_LLAMA, List.of(Items.LEATHER), List.of(Items.LEATHER)),
                new Expected(EntityTypes.PANDA, List.of(Items.BAMBOO), List.of(Items.BAMBOO)),
                new Expected(EntityTypes.DOLPHIN, List.of(Items.COD), List.of(Items.COD)),
                new Expected(EntityTypes.PUFFERFISH, List.of(Items.PUFFERFISH), List.of(Items.PUFFERFISH, Items.BONE_MEAL)),
                new Expected(EntityTypes.BEE, List.of(Items.HONEYCOMB), List.of(Items.HONEYCOMB)),
                new Expected(EntityTypes.CREAKING, List.of(Items.RESIN_CLUMP), List.of(Items.RESIN_CLUMP)),
                new Expected(EntityTypes.ZOMBIE_NAUTILUS, List.of(Items.ROTTEN_FLESH), List.of(Items.ROTTEN_FLESH)),
                new Expected(EntityTypes.SHULKER, List.of(), List.of(Items.SHULKER_SHELL)),
                new Expected(EntityTypes.PILLAGER, List.of(Items.ARROW), List.of(Items.ARROW)),
                new Expected(EntityTypes.VINDICATOR, List.of(Items.EMERALD), List.of(Items.EMERALD)),
                new Expected(EntityTypes.EVOKER, List.of(Items.EMERALD), List.of(Items.EMERALD)),
                new Expected(EntityTypes.RAVAGER, List.of(Items.LEATHER), List.of(Items.LEATHER, Items.SADDLE)),
                new Expected(EntityTypes.SILVERFISH, List.of(Items.COBBLESTONE), List.of(Items.COBBLESTONE, Items.IRON_NUGGET)),
                new Expected(EntityTypes.ENDERMITE, List.of(Items.CHORUS_FRUIT), List.of(Items.CHORUS_FRUIT, Items.ENDER_PEARL)),
                new Expected(EntityTypes.WARDEN, List.of(Items.SCULK), List.of(Items.SCULK, Items.SCULK_CATALYST)))) {
            for (int level = 1; level <= 2; level++) {
                Player wearer = mockPlayer(helper);
                wearer.setItemSlot(EquipmentSlot.CHEST, enchanted(helper, Items.LEATHER_CHESTPLATE, ModEnchantments.DROPPER, level));
                Mob mob = helper.spawn(expected.mob(), 3, 1, 3);
                mob.setNoAi(true);
                helper.assertTrue(hurt(helper, wearer, wearer.damageSources().mobAttack(mob), 2), "The hit should land");
                List<ItemEntity> drops = helper.getEntities(EntityTypes.ITEM);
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

    @GameTest
    public void sweepAttacksApplyParalysisAndFading(GameTestHelper helper) {
        FakePlayer player = fakePlayer(helper, "ee-sweep");
        player.snapTo(helper.absoluteVec(new Vec3(3.5, 1, 2.5)));
        player.setOnGround(true);
        // Attacks at full strength right away. Fake players don't tick, so the attack never charges.
        player.getAttribute(Attributes.ATTACK_SPEED).setBaseValue(1024);
        ItemStack sword = enchanted(helper, Items.IRON_SWORD, ModEnchantments.PARALYSIS, 1);
        sword.enchant(holder(helper, ModEnchantments.FADING), 1);
        player.setItemInHand(InteractionHand.MAIN_HAND, sword);
        Pig aimedAt = helper.spawn(EntityTypes.PIG, 3, 1, 4);
        Pig swept = helper.spawn(EntityTypes.PIG, 4, 1, 4);
        Pig farAway = helper.spawn(EntityTypes.PIG, 7, 1, 7);
        player.attack(aimedAt);
        for (Pig pig : List.of(aimedAt, swept)) {
            helper.assertTrue(pig.getHealth() < pig.getMaxHealth(), "The sweep should hit both pigs");
            helper.assertTrue(pig.hasEffect(ModEffects.rooted()), "Paralysis should root every mob the sweep hits");
            helper.assertTrue(pig.hasEffect(MobEffects.INVISIBILITY) && pig.getEffect(MobEffects.INVISIBILITY).getDuration() == 40, "Fading should hide every mob the sweep hits");
        }
        helper.assertTrue(farAway.getActiveEffects().isEmpty(), "The sweep doesn't reach that far");
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        helper.succeed();
    }

    @GameTest
    public void paralysisHasACooldown(GameTestHelper helper) {
        Zombie attacker = helper.spawn(EntityTypes.ZOMBIE, 1, 1, 1);
        attacker.setNoAi(true);
        attacker.setItemInHand(InteractionHand.MAIN_HAND, enchanted(helper, Items.IRON_SWORD, ModEnchantments.PARALYSIS, 1));
        Pig pig = helper.spawn(EntityTypes.PIG, 1, 1, 2);
        helper.assertTrue(attack(helper, attacker, pig), "Attack should land");
        helper.assertTrue(pig.hasEffect(ModEffects.rooted()), "Paralysis should root the pig");

        pig.removeEffect(ModEffects.rooted());
        pig.damageCooldownTime = 0;
        pig.setHealth(pig.getMaxHealth());
        helper.assertTrue(attack(helper, attacker, pig), "Attack should land");
        helper.assertTrue(!pig.hasEffect(ModEffects.rooted()), "Paralysis must not root the same target again within its cooldown");

        Pig other = helper.spawn(EntityTypes.PIG, 4, 1, 4);
        helper.assertTrue(attack(helper, attacker, other), "Attack should land");
        helper.assertTrue(other.hasEffect(ModEffects.rooted()), "The cooldown is per target");
        helper.succeed();
    }

    @GameTest
    public void dropperHasACooldown(GameTestHelper helper) {
        Player wearer = mockPlayer(helper);
        wearer.setItemSlot(EquipmentSlot.CHEST, enchanted(helper, Items.LEATHER_CHESTPLATE, ModEnchantments.DROPPER, 2));
        Spider first = helper.spawn(EntityTypes.SPIDER, 2, 1, 2);
        first.setNoAi(true);
        helper.assertTrue(attack(helper, first, wearer), "Attack should land");
        helper.assertItemEntityPresent(Items.STRING, new BlockPos(2, 1, 2), 2);

        wearer.damageCooldownTime = 0;
        Spider second = helper.spawn(EntityTypes.SPIDER, 6, 1, 6);
        second.setNoAi(true);
        helper.assertTrue(attack(helper, second, wearer), "Attack should land");
        helper.assertItemEntityCountIs(Items.STRING, new BlockPos(6, 1, 6), 2, 0);
        helper.succeed();
    }

    @GameTest
    public void dropperCooldownNeedsADrop(GameTestHelper helper) {
        Player wearer = mockPlayer(helper);
        wearer.setItemSlot(EquipmentSlot.CHEST, enchanted(helper, Items.LEATHER_CHESTPLATE, ModEnchantments.DROPPER, 1));
        // Wolves have no Dropper loot, and shulkers only from level II on.
        for (Mob empty : List.of(helper.spawn(EntityTypes.WOLF, 2, 1, 6), helper.spawn(EntityTypes.SHULKER, 6, 1, 2))) {
            empty.setNoAi(true);
            helper.assertTrue(hurt(helper, wearer, helper.getLevel().damageSources().mobAttack(empty), 1), "Attack should land");
            wearer.damageCooldownTime = 0;
        }
        Spider spider = helper.spawn(EntityTypes.SPIDER, 2, 1, 2);
        spider.setNoAi(true);
        helper.assertTrue(attack(helper, spider, wearer), "Attack should land");
        helper.assertItemEntityPresent(Items.STRING, new BlockPos(2, 1, 2), 2);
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

        // Every ripe crop was harvested and replanted; the unripe one at (1, 1) was left alone.
        for (int x = 1; x <= 3; x++) {
            for (int z = 1; z <= 3; z++) {
                helper.assertBlockProperty(new BlockPos(x, 2, z), CropBlock.AGE, 0);
            }
        }
        helper.assertItemEntityPresent(Items.WHEAT, new BlockPos(2, 2, 2), 3);
        helper.succeed();
    }

    @GameTest
    public void sickleReachesFartherWithEveryLevel(GameTestHelper helper) {
        BlockState ripe = Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, CropBlock.MAX_AGE);
        FakePlayer player = fakePlayer(helper, "ee-sickle-levels");
        // Levels above III only come from commands and other mods. They reach farther still.
        for (int sickle = 1; sickle <= 3; sickle++) {
            BlockPos.betweenClosed(0, 1, 0, 7, 1, 7).forEach(pos -> helper.setBlock(pos, Blocks.FARMLAND));
            BlockPos.betweenClosed(0, 2, 0, 7, 2, 7).forEach(pos -> helper.setBlock(pos, ripe));
            player.setItemInHand(InteractionHand.MAIN_HAND, enchanted(helper, Items.IRON_HOE, ModEnchantments.SICKLE, sickle));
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
        helper.getEntities(EntityTypes.ITEM).forEach(ItemEntity::discard);
        helper.succeed();
    }

    @GameTest
    public void smeltingSmeltsWhatBlocksDrop(GameTestHelper helper) {
        ItemStack pickaxe = enchanted(helper, Items.DIAMOND_PICKAXE, ModEnchantments.SMELTING, 1);
        ItemStack shovel = enchanted(helper, Items.DIAMOND_SHOVEL, ModEnchantments.SMELTING, 1);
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
        pickaxe.enchant(holder(helper, Enchantments.FORTUNE), 3);
        int ingots = 0;
        for (int i = 0; i < 100; i++) {
            List<ItemStack> drops = drops(helper, Blocks.IRON_ORE.defaultBlockState(), pickaxe);
            helper.assertTrue(drops.stream().allMatch(stack -> stack.is(Items.IRON_INGOT)), "Fortune should give more ingots, got " + drops);
            ingots += drops.stream().mapToInt(ItemStack::getCount).sum();
        }
        helper.assertTrue(ingots > 150, "Fortune should still count with Smelting, got " + ingots + " ingots from 100 ores");
        helper.succeed();
    }

    /** The loot of a block at a position, rolled like a player mining it, loot modifiers included. */
    private static List<ItemStack> dropsAt(GameTestHelper helper, BlockState state, BlockPos pos, ItemStack tool) {
        LootParams.Builder params = new LootParams.Builder(helper.getLevel())
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                .withParameter(LootContextParams.TOOL, tool);
        return state.getDrops(params);
    }

    @GameTest
    public void sickleTakesTheReplantSeedFromTheLoot(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockState ripe = Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, CropBlock.MAX_AGE);
        BlockPos relative = new BlockPos(2, 2, 2);
        BlockPos pos = helper.absolutePos(relative);
        helper.setBlock(2, 1, 2, Blocks.FARMLAND);
        FakePlayer player = fakePlayer(helper, "ee-sickle-seed");
        ItemStack hoe = enchanted(helper, Items.IRON_HOE, ModEnchantments.SICKLE, 1);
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
        return new LootContext.Builder(params).create(Optional.empty());
    }

    @GameTest
    public void sickleOnlyReplantsRipeCrops(GameTestHelper helper) {
        helper.setBlock(2, 1, 2, Blocks.FARMLAND);
        helper.setBlock(2, 2, 2, Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, 3));
        helper.setBlock(5, 1, 5, Blocks.FARMLAND);
        helper.setBlock(5, 2, 5, Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, CropBlock.MAX_AGE));

        FakePlayer player = fakePlayer(helper, "ee-sickle-unripe");
        player.setItemInHand(InteractionHand.MAIN_HAND, enchanted(helper, Items.IRON_HOE, ModEnchantments.SICKLE, 1));
        player.gameMode.destroyBlock(helper.absolutePos(new BlockPos(2, 2, 2)));
        helper.assertBlockNotPresent(Blocks.WHEAT, 2, 2, 2);

        // Without a Sickle, a ripe crop is not replanted either.
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_HOE));
        player.gameMode.destroyBlock(helper.absolutePos(new BlockPos(5, 2, 5)));
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        helper.assertBlockNotPresent(Blocks.WHEAT, 5, 2, 5);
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
        helper.succeedWhen(() -> {
            helper.assertTrue(zombie.hasEffect(ModEffects.rooted()), "Zombie should be rooted");
            helper.assertTrue(zombie.isFullyFrozen(), "Zombie should look frozen");
        });
    }

    @GameTest(maxTicks = 100)
    public void freezeFrostIsOnlyForShow(GameTestHelper helper) {
        helper.setBlock(3, 0, 3, Blocks.STONE);
        Pig pig = helper.spawn(EntityTypes.PIG, 3, 1, 3);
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

    @GameTest
    public void freezeHasACooldown(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Player shooter = mockPlayer(helper);
        ItemStack bow = enchanted(helper, Items.BOW, ModEnchantments.FREEZE, 1);
        // What an arrow from the bow does when it hits a target, without the flight.
        DamageSource hit = level.damageSources().arrow(new Arrow(level, shooter, new ItemStack(Items.ARROW), bow), shooter);
        Pig pig = helper.spawn(EntityTypes.PIG, 1, 1, 1);
        EnchantmentHelper.doPostAttackEffectsWithItemSource(level, pig, hit, bow);
        helper.assertTrue(pig.hasEffect(ModEffects.rooted()) && pig.isFullyFrozen(), "Freeze should freeze the pig");

        pig.removeEffect(ModEffects.rooted());
        EnchantmentHelper.doPostAttackEffectsWithItemSource(level, pig, hit, bow);
        helper.assertTrue(!pig.hasEffect(ModEffects.rooted()), "Freeze must not freeze the same target again within its cooldown");

        Pig other = helper.spawn(EntityTypes.PIG, 4, 1, 4);
        EnchantmentHelper.doPostAttackEffectsWithItemSource(level, other, hit, bow);
        helper.assertTrue(other.hasEffect(ModEffects.rooted()), "The cooldown is per target");
        helper.succeed();
    }

    @GameTest(maxTicks = 100)
    public void rootedHoldsFlyingMobsInPlace(GameTestHelper helper) {
        // Phantoms steer themselves and ignore their speed, which Slowness never held.
        Phantom phantom = helper.spawn(EntityTypes.PHANTOM, 3, 4, 3);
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

    @GameTest(maxTicks = 100)
    public void rootedStopsKnockbackButNotFalling(GameTestHelper helper) {
        // With its AI on: mobs without AI don't move at all, so they wouldn't fall either.
        Zombie zombie = helper.spawn(EntityTypes.ZOMBIE, 3, 5, 3);
        RootHandler.root(zombie, null, 60, 0, false);
        Vec3 start = zombie.position();
        zombie.setDeltaMovement(1.0, 0.6, 1.0);
        helper.startSequence()
                .thenExecuteAfter(5, () -> {
                    Vec3 now = zombie.position();
                    helper.assertTrue(Math.hypot(now.x - start.x, now.z - start.z) < 0.01, "A rooted zombie must not be knocked back, moved to " + now);
                    helper.assertTrue(now.y < start.y, "A rooted zombie should still fall, at " + now);
                    helper.assertTrue(zombie.getAttributeValue(Attributes.MOVEMENT_SPEED) == 0
                            && zombie.getAttributeValue(Attributes.JUMP_STRENGTH) == 0, "A rooted zombie can't walk or jump");
                })
                .thenSucceed();
    }

    @GameTest
    public void milkDoesNotEndARoot(GameTestHelper helper) {
        Pig pig = helper.spawn(EntityTypes.PIG, 2, 1, 2);
        RootHandler.root(pig, null, 100, 0, false);
        // What drinking milk does.
        pig.removeAllEffects();
        helper.startSequence()
                .thenExecuteAfter(2, () -> helper.assertTrue(pig.hasEffect(ModEffects.rooted()), "Milk must not end a root early"))
                .thenSucceed();
    }

    @GameTest
    public void rootingARiderRootsItsMount(GameTestHelper helper) {
        Pig pig = helper.spawn(EntityTypes.PIG, 2, 1, 2);
        Zombie rider = helper.spawn(EntityTypes.ZOMBIE, 2, 1, 2);
        helper.assertTrue(rider.startRiding(pig), "The zombie should ride the pig");
        RootHandler.root(rider, null, 40, 0, false);
        helper.assertTrue(rider.hasEffect(ModEffects.rooted()) && pig.hasEffect(ModEffects.rooted()), "The rider and its mount should both be rooted");
        helper.assertTrue(pig.getAttributeValue(Attributes.MOVEMENT_SPEED) == 0, "A rooted mount can't walk");
        helper.succeed();
    }

    @GameTest(maxTicks = 100)
    public void rootingARiderHoldsItsBoatOrMinecart(GameTestHelper helper) {
        for (int x = 0; x < 8; x++) {
            for (int z : new int[]{1, 3, 5, 7}) {
                helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
            }
            helper.setBlock(new BlockPos(x, 1, 5), Blocks.RAIL.defaultBlockState().setValue(RailBlock.SHAPE, RailShape.EAST_WEST));
            helper.setBlock(new BlockPos(x, 1, 7), Blocks.RAIL.defaultBlockState().setValue(RailBlock.SHAPE, RailShape.EAST_WEST));
        }
        Entity heldBoat = riddenVehicle(helper, EntityTypes.OAK_BOAT, 1, true);
        Entity freeBoat = riddenVehicle(helper, EntityTypes.OAK_BOAT, 3, false);
        Entity heldCart = riddenVehicle(helper, EntityTypes.MINECART, 5, true);
        Entity freeCart = riddenVehicle(helper, EntityTypes.MINECART, 7, false);
        double start = helper.absoluteVec(new Vec3(1.5, 1, 1)).x;
        helper.startSequence()
                .thenExecuteAfter(10, () -> {
                    helper.assertTrue(Math.abs(heldBoat.getX() - start) < 0.01, "A rooted rider's boat must not move, went " + (heldBoat.getX() - start));
                    helper.assertTrue(Math.abs(heldCart.getX() - start) < 0.01, "A rooted rider's minecart must not move, went " + (heldCart.getX() - start));
                    helper.assertTrue(freeBoat.getX() - start > 0.3, "Other boats should still move, went " + (freeBoat.getX() - start));
                    helper.assertTrue(freeCart.getX() - start > 0.3, "Other minecarts should still move, went " + (freeCart.getX() - start));
                })
                .thenExecuteAfter(20, () -> {
                    helper.assertTrue(!((LivingEntity) heldBoat.getFirstPassenger()).hasEffect(ModEffects.rooted()), "The root should be over");
                    heldBoat.setDeltaMovement(0.4, 0, 0);
                })
                .thenExecuteAfter(5, () -> helper.assertTrue(heldBoat.getX() - start > 0.3, "The boat should move again after the root"))
                .thenSucceed();
    }

    /** A boat or minecart at x = 1 that rides east with a pig in it, which is rooted for a second or not at all. */
    private static Entity riddenVehicle(GameTestHelper helper, net.minecraft.world.entity.EntityType<?> type, int z, boolean rooted) {
        Entity vehicle = helper.spawn(type, new Vec3(1.5, 1, z + 0.5));
        vehicle.setYRot(0);
        Pig rider = helper.spawn(EntityTypes.PIG, 1, 1, z);
        rider.setNoAi(true);
        helper.assertTrue(rider.startRiding(vehicle), "The pig should ride");
        if (rooted) {
            RootHandler.root(rider, null, 25, 0, false);
        }
        vehicle.setDeltaMovement(0.4, 0, 0);
        return vehicle;
    }

    @GameTest
    public void freezeIgnoresMeleeHitsWithTheBow(GameTestHelper helper) {
        Zombie attacker = helper.spawn(EntityTypes.ZOMBIE, 2, 1, 2);
        attacker.setNoAi(true);
        attacker.setItemInHand(InteractionHand.MAIN_HAND, enchanted(helper, Items.BOW, ModEnchantments.FREEZE, 1));
        Pig pig = helper.spawn(EntityTypes.PIG, 2, 1, 3);
        helper.assertTrue(attack(helper, attacker, pig), "Attack should land");
        helper.assertTrue(!pig.hasEffect(ModEffects.rooted()), "Hitting with a Freeze bow must not freeze");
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

    @GameTest
    public void enduringGoesOnEverythingWithDurability(GameTestHelper helper) {
        for (Item item : List.of(Items.ELYTRA, Items.SHIELD, Items.FISHING_ROD, Items.SHEARS, Items.FLINT_AND_STEEL, Items.BRUSH, Items.MACE,
                Items.DIAMOND_SWORD, Items.IRON_HOE, Items.TRIDENT, Items.CROSSBOW, Items.LEATHER_BOOTS, Items.TURTLE_HELMET)) {
            helper.assertTrue(holder(helper, ModEnchantments.ENDURING).value().canEnchant(new ItemStack(item)), "Enduring should go on " + item);
        }
        helper.assertTrue(!holder(helper, ModEnchantments.ENDURING).value().canEnchant(new ItemStack(Items.STICK)), "Enduring is only for items with durability");

        ItemEntity elytra = new ItemEntity(helper.getLevel(), 0, 0, 0, enchanted(helper, Items.ELYTRA, ModEnchantments.ENDURING, 1));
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

    @GameTest
    public void enduringTridentsStayWhereTheyLand(GameTestHelper helper) {
        Player player = mockPlayer(helper);
        ThrownTrident plain = oldTrident(helper, player, new ItemStack(Items.TRIDENT));
        helper.assertTrue(plain.isRemoved(), "A plain trident should despawn after a minute");
        ItemStack enduring = enchanted(helper, Items.TRIDENT, ModEnchantments.ENDURING, 1);
        helper.assertTrue(!oldTrident(helper, player, enduring).isRemoved(), "An Enduring trident should never despawn");
        // Nobody can pick up a trident that a mob threw, so those must not pile up.
        Husk husk = helper.spawn(EntityTypes.HUSK, 1, 1, 1);
        helper.assertTrue(oldTrident(helper, husk, enduring).isRemoved(), "A mob's trident should despawn");
        helper.succeed();
    }

    @GameTest
    public void detonationExplodesWhenAThrownTridentDespawns(GameTestHelper helper) {
        ItemStack cursed = enchanted(helper, Items.TRIDENT, ModEnchantments.DETONATION, 2);
        Husk husk = helper.spawn(EntityTypes.HUSK, 1, 1, 1);
        helper.assertTrue(oldTrident(helper, husk, cursed).isRemoved(), "A mob's trident should despawn");
        helper.assertBlockPresent(Blocks.DIRT, 3, 1, 3);
        helper.assertTrue(oldTrident(helper, mockPlayer(helper), cursed).isRemoved(), "The trident should despawn");
        helper.assertBlockNotPresent(Blocks.DIRT, 3, 1, 3);
        helper.succeed();
    }

    @GameTest
    public void enduringItemsSurviveFireAndLava(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var sources = level.damageSources();
        ItemEntity enduring = new ItemEntity(level, 0, 0, 0, enchanted(helper, Items.DIAMOND_SWORD, ModEnchantments.ENDURING, 1));
        helper.assertTrue(enduring.fireImmune(), "Enduring items should be fire immune");
        helper.assertTrue(!enduring.hurtServer(level, sources.lava(), 100) && !enduring.hurtServer(level, sources.inFire(), 100) && !enduring.isRemoved(),
                "Enduring items should survive fire and lava");
        ItemEntity plain = new ItemEntity(level, 0, 0, 0, new ItemStack(Items.DIAMOND_SWORD));
        helper.assertTrue(!plain.fireImmune(), "Plain items should burn");
        plain.hurtServer(level, sources.lava(), 100);
        helper.assertTrue(plain.isRemoved(), "Plain items should burn in lava");
        helper.succeed();
    }

    @GameTest
    public void enduringItemsSurviveExplosionsAndCacti(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var sources = level.damageSources();
        Vec3 pos = helper.absoluteVec(new Vec3(3.5, 2, 3.5));
        ItemEntity enduring = new ItemEntity(level, pos.x, pos.y, pos.z, enchanted(helper, Items.DIAMOND_SWORD, ModEnchantments.ENDURING, 1));
        ItemEntity plain = new ItemEntity(level, pos.x, pos.y, pos.z, new ItemStack(Items.DIAMOND_SWORD));
        level.addFreshEntity(enduring);
        level.addFreshEntity(plain);
        level.explode(null, pos.x + 1, pos.y, pos.z, 3, Level.ExplosionInteraction.NONE);
        helper.assertTrue(plain.isRemoved(), "A plain item should be destroyed by an explosion");
        helper.assertTrue(!enduring.isRemoved(), "An Enduring item should survive an explosion");
        helper.assertTrue(!enduring.hurtServer(level, sources.cactus(), 100) && !enduring.hurtServer(level, sources.lightningBolt(), 100) && !enduring.isRemoved(),
                "Enduring items should survive cacti and lightning");
        enduring.hurtServer(level, sources.genericKill(), 1000);
        helper.assertTrue(enduring.isRemoved(), "/kill should still remove Enduring items");
        helper.succeed();
    }

    /** A husk (they don't burn in daylight) on the east side of the test that holds up a shield towards the west. It takes 5 ticks until it blocks. */
    private static Husk shieldBearer(GameTestHelper helper, ItemStack shield) {
        Husk husk = helper.spawn(EntityTypes.HUSK, 6, 1, 3);
        husk.setNoAi(true);
        husk.setYRot(90);
        husk.setYHeadRot(90);
        husk.setYBodyRot(90);
        husk.setItemInHand(InteractionHand.OFF_HAND, shield);
        husk.startUsingItem(InteractionHand.OFF_HAND);
        return husk;
    }

    private static IronGolem shooter(GameTestHelper helper) {
        IronGolem shooter = helper.spawn(EntityTypes.IRON_GOLEM, 1, 1, 3);
        shooter.setNoAi(true);
        return shooter;
    }

    private static Arrow shootAtShield(GameTestHelper helper, @Nullable LivingEntity shooter, ItemStack bow) {
        Vec3 start = helper.absoluteVec(new Vec3(3.0, 2.4, 3.5));
        Arrow arrow = shooter == null ? new Arrow(helper.getLevel(), start.x, start.y, start.z, new ItemStack(Items.ARROW), bow)
                : new Arrow(helper.getLevel(), shooter, new ItemStack(Items.ARROW), bow);
        arrow.snapTo(start.x, start.y, start.z, -90, 0);
        arrow.setDeltaMovement(1.5, 0, 0);
        helper.getLevel().addFreshEntity(arrow);
        return arrow;
    }

    @GameTest(maxTicks = 100)
    public void deflectionSendsArrowsBack(GameTestHelper helper) {
        IronGolem shooter = shooter(helper);
        Husk husk = shieldBearer(helper, enchanted(helper, Items.SHIELD, ModEnchantments.DEFLECTION, 2));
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

    @GameTest(maxTicks = 100)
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

    @GameTest(maxTicks = 100)
    public void deflectionSpeedDependsOnTheLevel(GameTestHelper helper) {
        List<Husk> husks = List.of(shieldBearer(helper, enchanted(helper, Items.SHIELD, ModEnchantments.DEFLECTION, 1)),
                shieldBearer(helper, enchanted(helper, Items.SHIELD, ModEnchantments.DEFLECTION, 2)));
        helper.startSequence()
                .thenExecuteAfter(8, () -> {
                    for (int level = 1; level <= 2; level++) {
                        Husk husk = husks.get(level - 1);
                        // Nobody shot this arrow, like one from a dispenser, so it goes back the way it came.
                        Arrow arrow = shootAtShield(helper, null, new ItemStack(Items.BOW));
                        arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
                        ProjectileHandler.Hit hit = ProjectileHandler.beforeArrowHitEntity(arrow, husk);
                        helper.assertTrue(!hurt(helper, husk, helper.getLevel().damageSources().arrow(arrow, arrow), 3), "The shield should block the arrow");
                        ProjectileHandler.afterArrowHitEntity(arrow, hit);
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

    @GameTest(maxTicks = 100)
    public void deflectedArrowsKeepFreezeAndExplosiveTip(GameTestHelper helper) {
        IronGolem shooter = shooter(helper);
        Husk husk = shieldBearer(helper, enchanted(helper, Items.SHIELD, ModEnchantments.DEFLECTION, 2));
        ItemStack bow = enchanted(helper, Items.BOW, ModEnchantments.FREEZE, 1);
        bow.enchant(holder(helper, ModEnchantments.EXPLOSIVE_TIP), 1);
        Arrow[] arrow = new Arrow[1];
        helper.startSequence()
                .thenExecuteAfter(8, () -> arrow[0] = shootAtShield(helper, shooter, bow))
                .thenExecuteAfter(20, () -> {
                    helper.assertTrue(near(husk.getHealth(), husk.getMaxHealth()), "Neither the arrow nor its explosion should reach the husk, it is at " + husk.getHealth());
                    helper.assertTrue(arrow[0].isRemoved(), "The arrow should explode at the shooter");
                    helper.assertTrue(shooter.hasEffect(ModEffects.rooted()), "The arrow should freeze the shooter");
                    helper.assertTrue(shooter.getHealth() < shooter.getMaxHealth() - 10, "The arrow should explode at the shooter, golem at " + shooter.getHealth());
                })
                .thenSucceed();
    }

    @GameTest(maxTicks = 100)
    public void senseRevealsMobsThatStartHunting(GameTestHelper helper) {
        Player wearer = mockPlayer(helper);
        wearer.setItemSlot(EquipmentSlot.HEAD, enchanted(helper, Items.IRON_HELMET, ModEnchantments.SENSE, 2));
        Vec3 pos = helper.absoluteVec(new Vec3(6.5, 1, 6.5));
        wearer.snapTo(pos);
        Zombie zombie = helper.spawn(EntityTypes.ZOMBIE, 1, 1, 1);
        Piglin piglin = helper.spawn(EntityTypes.PIGLIN, 1, 1, 5);
        piglin.setImmuneToZombification(true);
        Zombie other = helper.spawn(EntityTypes.ZOMBIE, 5, 1, 1);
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

    @GameTest
    public void notorietyMakesMobsNoticeFromFartherAway(GameTestHelper helper) {
        Zombie zombie = helper.spawn(EntityTypes.ZOMBIE, 1, 1, 1);
        zombie.setNoAi(true);
        zombie.getAttribute(Attributes.FOLLOW_RANGE).setBaseValue(10);
        Player player = mockPlayer(helper);
        player.snapTo(zombie.position().add(13, 0, 0));
        TargetingConditions conditions = TargetingConditions.forCombat().range(10).ignoreLineOfSight();
        TargetGoal hunt = new NearestAttackableTargetGoal<>(zombie, Player.class, false);

        zombie.setTarget(player);
        helper.assertTrue(!conditions.test(helper.getLevel(), zombie, player), "A zombie shouldn't notice a player at 1.3 times its range");
        helper.assertTrue(!hunt.canContinueToUse(), "A zombie should lose a player at 1.3 times its range");

        player.setItemSlot(EquipmentSlot.HEAD, enchanted(helper, Items.IRON_HELMET, ModEnchantments.NOTORIETY, 1));
        zombie.setTarget(player);
        helper.assertTrue(conditions.test(helper.getLevel(), zombie, player), "With Curse of Notoriety it should notice the player");
        helper.assertTrue(hunt.canContinueToUse(), "With Curse of Notoriety it should keep hunting the player");

        player.snapTo(zombie.position().add(16, 0, 0));
        helper.assertTrue(!conditions.test(helper.getLevel(), zombie, player) && !hunt.canContinueToUse(), "50% farther is where it ends");
        helper.succeed();
    }

    @GameTest
    public void surefootedShortensRoots(GameTestHelper helper) {
        for (int level = 0; level <= 2; level++) {
            Zombie zombie = helper.spawn(EntityTypes.ZOMBIE, 2 * level + 1, 1, 3);
            zombie.setNoAi(true);
            if (level > 0) {
                zombie.setItemSlot(EquipmentSlot.FEET, enchanted(helper, Items.IRON_BOOTS, ModEnchantments.SUREFOOTED, level));
            }
            RootHandler.root(zombie, null, 100, 0, true);
            int duration = zombie.getEffect(ModEffects.rooted()).getDuration();
            helper.assertTrue(duration == 100 - 25 * level, "Surefooted " + level + " should leave " + (100 - 25 * level) + " of 100 ticks, got " + duration);
        }
        helper.succeed();
    }

    @GameTest(maxTicks = 100)
    public void surefootedHelpsInCobwebs(GameTestHelper helper) {
        List<Zombie> zombies = new ArrayList<>();
        for (int level = 0; level <= 2; level++) {
            BlockPos.betweenClosed(2 * level + 1, 1, 3, 2 * level + 1, 6, 3).forEach(pos -> helper.setBlock(pos, Blocks.COBWEB));
            Zombie zombie = helper.spawn(EntityTypes.ZOMBIE, 2 * level + 1, 6, 3);
            zombie.setSilent(true);
            if (level > 0) {
                zombie.setItemSlot(EquipmentSlot.FEET, enchanted(helper, Items.IRON_BOOTS, ModEnchantments.SUREFOOTED, level));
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

    @GameTest
    public void butterfingersDropsTheItemNowAndThen(GameTestHelper helper) {
        FakePlayer player = fakePlayer(helper, "ee-butterfingers");
        ItemStack cursed = enchanted(helper, Items.IRON_PICKAXE, ModEnchantments.BUTTERFINGERS, 1);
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

    @GameTest
    public void butterfingersCountsHitsAndMinedBlocks(GameTestHelper helper) {
        // The same curse with a chance of 100%, from the test data pack.
        ResourceKey<Enchantment> slippery = ResourceKey.create(Registries.ENCHANTMENT, Identifier.fromNamespaceAndPath("enchantment_enhancements_test", "slippery"));
        FakePlayer player = fakePlayer(helper, "ee-slippery");
        player.snapTo(helper.absoluteVec(new Vec3(3.5, 1, 3.5)));

        player.setItemInHand(InteractionHand.MAIN_HAND, enchanted(helper, Items.IRON_SWORD, slippery, 1));
        ButterfingersHandler.tick(player);
        helper.assertTrue(!player.getMainHandItem().isEmpty(), "Holding the item is safe");
        player.attack(helper.spawn(EntityTypes.PIG, 3, 1, 5));
        helper.assertTrue(!player.getMainHandItem().isEmpty(), "The hit itself should be over before the item drops");
        ButterfingersHandler.tick(player);
        helper.assertTrue(player.getMainHandItem().isEmpty(), "A hit should make the player drop the sword");
        helper.assertTrue(helper.getEntities(EntityTypes.ITEM).stream().anyMatch(item -> item.getItem().is(Items.IRON_SWORD)), "The sword should be on the ground");

        player.setItemInHand(InteractionHand.MAIN_HAND, enchanted(helper, Items.IRON_PICKAXE, slippery, 1));
        helper.setBlock(5, 1, 3, Blocks.STONE);
        player.gameMode.destroyBlock(helper.absolutePos(new BlockPos(5, 1, 3)));
        ButterfingersHandler.tick(player);
        helper.assertTrue(player.getMainHandItem().isEmpty(), "A mined block should make the player drop the pickaxe");
        helper.succeed();
    }

    /** What a player's client has been told about the slots of its inventory, as in the game. */
    private static final class ClientInventory implements ContainerSynchronizer {
        private final Map<Integer, ItemStack> slots = new HashMap<>();

        @Override
        public void sendInitialData(AbstractContainerMenu menu, List<ItemStack> items, ItemStack carried, int[] data) {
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

        @Override
        public RemoteSlot createSlot() {
            return new RemoteSlot() {
                private ItemStack known = ItemStack.EMPTY;

                @Override
                public void force(ItemStack stack) {
                    known = stack.copy();
                }

                @Override
                public void receive(HashedStack stack) {
                }

                @Override
                public boolean matches(ItemStack stack) {
                    return ItemStack.matches(known, stack);
                }
            };
        }
    }

    @GameTest
    public void butterfingersTellsTheClient(GameTestHelper helper) {
        ResourceKey<Enchantment> slippery = ResourceKey.create(Registries.ENCHANTMENT, Identifier.fromNamespaceAndPath("enchantment_enhancements_test", "slippery"));
        FakePlayer player = fakePlayer(helper, "ee-ghost-item");
        player.snapTo(helper.absoluteVec(new Vec3(3.5, 1, 3.5)));
        ClientInventory client = new ClientInventory();
        player.containerMenu.setSynchronizer(client);
        int slot = player.containerMenu.findSlot(player.getInventory(), player.getInventory().getSelectedSlot()).orElseThrow();

        player.setItemInHand(InteractionHand.MAIN_HAND, enchanted(helper, Items.IRON_SWORD, slippery, 1));
        player.containerMenu.broadcastChanges();
        helper.assertTrue(client.slots.get(slot).is(Items.IRON_SWORD), "The client should see the sword");
        ButterfingersHandler.onToolUsed(player);
        ButterfingersHandler.tick(player);
        player.containerMenu.broadcastChanges();
        helper.assertTrue(player.getMainHandItem().isEmpty(), "The player should drop the sword");
        helper.assertTrue(client.slots.get(slot).isEmpty(), "The client should see that the sword is gone, but still shows " + client.slots.get(slot));
        helper.succeed();
    }

    @GameTest
    public void dodgeSoundIsRegistered(GameTestHelper helper) {
        helper.assertTrue(BuiltInRegistries.SOUND_EVENT.getValue(EnchantmentEnhancements.id("enchantment.dodge")) == ModEffects.DODGE_SOUND, "The Dodge sound should be registered");
        helper.succeed();
    }

    @GameTest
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
        ServerLevel level = helper.getLevel();
        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, level.registryAccess());
        item.saveWithoutId(output);
        CompoundTag tag = output.buildResult();
        tag.putShort("Age", (short) 5995);
        item.load(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), tag));
        level.addFreshEntity(item);
        return item;
    }

    @GameTest(maxTicks = 100)
    public void detonationExplodesOnDespawn(GameTestHelper helper) {
        ItemEntity item = despawningItem(helper, enchanted(helper, Items.IRON_PICKAXE, ModEnchantments.DETONATION, 2));
        helper.succeedWhen(() -> {
            helper.assertTrue(item.isRemoved(), "Item should have despawned");
            helper.assertBlockNotPresent(Blocks.DIRT, 3, 1, 3);
        });
    }

    @GameTest
    public void detonationIgnoresTheItemShownByGive(GameTestHelper helper) {
        // The /give command drops a copy of the item that nobody can pick up and that despawns on the next tick.
        helper.setBlock(new BlockPos(3, 1, 3), Blocks.DIRT);
        Vec3 pos = helper.absoluteVec(new Vec3(3.5, 2, 3.5));
        ItemEntity item = new ItemEntity(helper.getLevel(), pos.x, pos.y, pos.z, enchanted(helper, Items.IRON_PICKAXE, ModEnchantments.DETONATION, 3));
        item.makeFakeItem();
        helper.getLevel().addFreshEntity(item);
        helper.startSequence()
                .thenExecuteAfter(5, () -> {
                    helper.assertTrue(item.isRemoved(), "The copy should be gone");
                    helper.assertBlockPresent(Blocks.DIRT, 3, 1, 3);
                })
                .thenSucceed();
    }

    @GameTest(maxTicks = 100, environment = "enchantment_enhancements_gametest:no_mob_griefing")
    public void detonationFollowsMobGriefing(GameTestHelper helper) {
        ItemEntity item = despawningItem(helper, enchanted(helper, Items.IRON_PICKAXE, ModEnchantments.DETONATION, 2));
        helper.succeedWhen(() -> {
            helper.assertTrue(item.isRemoved(), "Item should have despawned");
            helper.assertBlockPresent(Blocks.DIRT, 3, 1, 3);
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

    @GameTest
    public void mobLootTablesLoad(GameTestHelper helper) {
        var registries = helper.getLevel().getServer().reloadableRegistries();
        for (String mob : List.of("player", "zombie", "husk", "drowned", "skeleton", "bogged", "parched", "wither_skeleton",
                "piglin", "piglin_brute", "zombified_piglin", "creeper", "ender_dragon")) {
            ResourceKey<LootTable> key = MobLootHandler.key(MobLootHandler.BEHEADING, Identifier.withDefaultNamespace(mob));
            helper.assertTrue(registries.getLootTable(key) != LootTable.EMPTY, "Missing loot table " + key.identifier());
        }
        for (String mob : List.of("zombie", "zombified_piglin", "zoglin", "spider", "cave_spider", "skeleton", "wither_skeleton",
                "enderman", "slime", "magma_cube", "iron_golem", "polar_bear", "hoglin", "phantom",
                "blaze", "ghast", "guardian", "witch", "breeze", "creeper", "piglin", "shulker", "pillager", "vindicator", "evoker",
                "ravager", "silverfish", "endermite", "warden",
                "llama", "trader_llama", "panda", "dolphin", "pufferfish", "bee", "creaking", "zombie_nautilus")) {
            ResourceKey<LootTable> key = MobLootHandler.key(MobLootHandler.DROPPER, Identifier.withDefaultNamespace(mob));
            helper.assertTrue(registries.getLootTable(key) != LootTable.EMPTY, "Missing loot table " + key.identifier());
        }
        helper.succeed();
    }

    @GameTest
    public void beheadingAndBerserkerCoverSpearsAndMaces(GameTestHelper helper) {
        Player player = mockPlayer(helper);
        ItemStack spear = enchanted(helper, Items.IRON_SPEAR, ModEnchantments.BEHEADING, 3);
        player.setItemInHand(InteractionHand.MAIN_HAND, spear);
        DamageSource jab = weaponDamage(helper, spear, player);
        helper.assertTrue(jab.is(DamageTypes.SPEAR), "Spear hits should use the spear damage type");
        BlockPos pos = new BlockPos(3, 1, 3);
        for (int i = 0; i < 30; i++) {
            hurt(helper, helper.spawn(EntityTypes.ZOMBIE, pos), jab, 1000);
        }
        helper.assertItemEntityPresent(Items.ZOMBIE_HEAD, pos, 3);

        player.setHealth(5);
        ItemStack berserkerSpear = enchanted(helper, Items.IRON_SPEAR, ModEnchantments.BERSERKER, 3);
        player.setItemInHand(InteractionHand.MAIN_HAND, berserkerSpear);
        Pig speared = helper.spawn(EntityTypes.PIG, 6, 1, 1);
        hurt(helper, speared, weaponDamage(helper, berserkerSpear, player), 4);
        helper.assertTrue(near(speared.getHealth(), 10 - 4 * 1.8F), "Berserker should boost spear hits, pig at " + speared.getHealth());

        player.setItemInHand(InteractionHand.MAIN_HAND, enchanted(helper, Items.MACE, ModEnchantments.BERSERKER, 3));
        Pig smashed = helper.spawn(EntityTypes.PIG, 1, 1, 6);
        hurt(helper, smashed, helper.getLevel().damageSources().mace(player), 4);
        helper.assertTrue(near(smashed.getHealth(), 10 - 4 * 1.8F), "Berserker should boost mace smashes, pig at " + smashed.getHealth());
        helper.succeed();
    }

    @GameTest(environment = "enchantment_enhancements_gametest:no_mob_drops")
    public void beheadingFollowsTheMobDropsGameRule(GameTestHelper helper) {
        Player player = mockPlayer(helper);
        player.setItemInHand(InteractionHand.MAIN_HAND, enchanted(helper, Items.DIAMOND_SWORD, ModEnchantments.BEHEADING, 3));
        BlockPos pos = new BlockPos(3, 1, 3);
        for (int i = 0; i < 30; i++) {
            hurt(helper, helper.spawn(EntityTypes.ZOMBIE, pos), playerAttack(helper, player), 1000);
        }
        helper.assertItemEntityCountIs(Items.ZOMBIE_HEAD, pos, 3, 0);
        helper.succeed();
    }

    @GameTest
    public void beheadingReadsDataDrivenTables(GameTestHelper helper) {
        // The game tests add beheading/minecraft/cow.json, which always drops a bone block.
        Player player = mockPlayer(helper);
        player.setItemInHand(InteractionHand.MAIN_HAND, enchanted(helper, Items.DIAMOND_SWORD, ModEnchantments.BEHEADING, 1));
        BlockPos pos = new BlockPos(2, 1, 2);
        hurt(helper, helper.spawn(EntityTypes.COW, pos), playerAttack(helper, player), 1000);
        helper.assertItemEntityPresent(Items.BONE_BLOCK, pos, 2);

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND_SWORD));
        BlockPos other = new BlockPos(6, 1, 6);
        hurt(helper, helper.spawn(EntityTypes.COW, other), playerAttack(helper, player), 1000);
        helper.assertItemEntityCountIs(Items.BONE_BLOCK, other, 2, 0);
        helper.succeed();
    }

    @GameTest
    public void dodgeAndReflectionAreCapped(GameTestHelper helper) {
        Zombie zombie = helper.spawn(EntityTypes.ZOMBIE, 3, 1, 3);
        zombie.setNoAi(true);
        zombie.setItemSlot(EquipmentSlot.LEGS, enchanted(helper, Items.IRON_LEGGINGS, ModEnchantments.DODGE, 10));
        Player player = mockPlayer(helper);
        float chance = CombatHandler.dodgeChance(helper.getLevel(), zombie, playerAttack(helper, player));
        helper.assertTrue(near(chance, 0.6F), "Dodge should be capped at 60%, got " + chance);
        int dodged = 0;
        for (int i = 0; i < 400; i++) {
            zombie.damageCooldownTime = 0;
            zombie.setHealth(zombie.getMaxHealth());
            if (!hurt(helper, zombie, playerAttack(helper, player), 1)) {
                dodged++;
            }
        }
        // Capped at 60%: expect ~240 of 400, never all of them.
        helper.assertTrue(dodged > 190 && dodged < 290, "Dodge X should avoid about 60% of attacks, avoided " + dodged + "/400");

        Player reflecting = mockPlayer(helper);
        reflecting.setItemSlot(EquipmentSlot.CHEST, enchanted(helper, Items.LEATHER_CHESTPLATE, ModEnchantments.REFLECTION, 10));
        Player attacker = mockPlayer(helper);
        float before = reflecting.getHealth();
        hurt(helper, reflecting, playerAttack(helper, attacker), 4);
        float reflected = 4 * 0.75F;
        helper.assertTrue(near(reflecting.getHealth(), before - 4 + reflected), "Reflection X should heal 75%, health " + reflecting.getHealth());
        helper.assertTrue(near(attacker.getMaxHealth() - attacker.getHealth(), reflected), "Reflection X should send back 75%");
        helper.succeed();
    }

    @GameTest
    public void paralysisSkipsBosses(GameTestHelper helper) {
        ItemStack sword = enchanted(helper, Items.IRON_SWORD, ModEnchantments.PARALYSIS, 1);
        Vindicator attacker = helper.spawn(EntityTypes.VINDICATOR, 1, 1, 1);
        attacker.setNoAi(true);
        attacker.setItemInHand(InteractionHand.MAIN_HAND, sword);

        Pig pig = helper.spawn(EntityTypes.PIG, 1, 1, 2);
        helper.assertTrue(attack(helper, attacker, pig), "Attack should land");
        helper.assertTrue(pig.hasEffect(ModEffects.rooted()), "Paralysis should root a pig");

        WitherBoss wither = helper.spawn(EntityTypes.WITHER, 4, 1, 4);
        wither.setNoAi(true);
        helper.assertTrue(attack(helper, attacker, wither), "Attack should land");
        helper.assertTrue(!wither.hasEffect(ModEffects.rooted()), "Paralysis must not root bosses");
        helper.succeed();
    }

    @GameTest(maxTicks = 100)
    public void explosiveTipKeepsTheBowsOtherEnchantments(GameTestHelper helper) {
        IronGolem golem = helper.spawn(EntityTypes.IRON_GOLEM, 3, 1, 3);
        golem.setNoAi(true);
        ItemStack bow = enchanted(helper, Items.BOW, ModEnchantments.EXPLOSIVE_TIP, 1);
        bow.enchant(holder(helper, ModEnchantments.FREEZE), 1);
        Arrow arrow = fireDown(helper, mockPlayer(helper), bow, new Vec3(3.5, 6, 3.5));
        helper.succeedWhen(() -> {
            helper.assertTrue(arrow.isRemoved(), "Arrow should be consumed by the explosion");
            helper.assertTrue(golem.hasEffect(ModEffects.rooted()),
                    "Freeze should apply before the arrow explodes");
        });
    }

    @GameTest
    public void midasKeepsContainerContents(GameTestHelper helper) {
        ItemStack midas = enchanted(helper, Items.DIAMOND_PICKAXE, ModEnchantments.MIDAS, 1);
        ServerLevel level = helper.getLevel();

        // Shulker boxes are in #enchantment_enhancements:midas_immune.
        BlockPos pos = helper.absolutePos(new BlockPos(2, 1, 2));
        helper.setBlock(new BlockPos(2, 1, 2), Blocks.SHULKER_BOX);
        ShulkerBoxBlockEntity box = (ShulkerBoxBlockEntity) level.getBlockEntity(pos);
        box.setItem(0, new ItemStack(Items.DIAMOND, 5));
        List<ItemStack> boxDrops = Block.getDrops(level.getBlockState(pos), level, pos, box, null, midas);
        helper.assertTrue(boxDrops.size() == 1 && boxDrops.get(0).is(Items.SHULKER_BOX)
                && boxDrops.get(0).getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).nonEmptyItems().iterator().hasNext(),
                "A shulker box mined with Midas should keep its contents, got " + boxDrops);

        // Any other drop that holds items is left alone too.
        ItemStack backpack = new ItemStack(Items.CHEST);
        backpack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(new ItemStack(Items.DIAMOND))));
        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                .withParameter(LootContextParams.TOOL, midas)
                .withParameter(LootContextParams.BLOCK_STATE, Blocks.STONE.defaultBlockState())
                .create(LootContextParamSets.BLOCK);
        LootContext context = new LootContext.Builder(params).create(Optional.empty());
        List<ItemStack> drops = new ArrayList<>(List.of(backpack));
        ToolHandler.applyMidas(context, drops);
        helper.assertTrue(drops.size() == 1 && drops.get(0) == backpack, "Drops holding items should be left alone, got " + drops);

        // So is any drop with data of its own: a backpack that keeps its contents elsewhere under an
        // ID, or a named block. A plain drop in the same place still turns into gold.
        ItemStack linkedBackpack = new ItemStack(Items.CHEST);
        CompoundTag link = new CompoundTag();
        link.putString("storage_id", UUID.nameUUIDFromBytes("backpack".getBytes()).toString());
        linkedBackpack.set(DataComponents.CUSTOM_DATA, CustomData.of(link));
        ItemStack named = new ItemStack(Items.FURNACE);
        named.set(DataComponents.CUSTOM_NAME, Component.literal("Smeltery"));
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

    @GameTest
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
        player.setItemInHand(InteractionHand.MAIN_HAND, enchanted(helper, Items.IRON_HOE, ModEnchantments.SICKLE, 1));
        player.gameMode.destroyBlock(helper.absolutePos(new BlockPos(2, 2, 2)));
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        helper.assertBlockProperty(new BlockPos(1, 2, 2), CropBlock.AGE, 0);
        helper.assertBlockProperty(new BlockPos(3, 2, 2), BeetrootBlock.AGE, BeetrootBlock.MAX_AGE);
        helper.succeed();
    }

    @GameTest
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
        player.setItemInHand(InteractionHand.MAIN_HAND, enchanted(helper, Items.IRON_HOE, ModEnchantments.SICKLE, 1));
        player.gameMode.destroyBlock(helper.absolutePos(new BlockPos(2, 2, 2)));
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);

        for (int x = 1; x <= 3; x++) {
            for (int z = 1; z <= 3; z++) {
                helper.assertBlockProperty(new BlockPos(x, 2, z), NetherWartBlock.AGE, 0);
            }
        }
        helper.assertItemEntityPresent(Items.NETHER_WART, new BlockPos(2, 2, 2), 3);
        helper.succeed();
    }

    @GameTest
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
        player.setItemInHand(InteractionHand.MAIN_HAND, enchanted(helper, Items.IRON_HOE, ModEnchantments.SICKLE, 1));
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

    @GameTest
    public void sickleStopsWhenTheHoeBreaks(GameTestHelper helper) {
        // Unlike other crops, cocoa costs the hoe durability.
        for (int x = 1; x <= 3; x++) {
            helper.setBlock(x, 2, 1, Blocks.JUNGLE_LOG);
            helper.setBlock(x, 2, 2, Blocks.COCOA.defaultBlockState().setValue(CocoaBlock.FACING, Direction.NORTH).setValue(CocoaBlock.AGE, CocoaBlock.MAX_AGE));
        }
        FakePlayer player = fakePlayer(helper, "ee-sickle-breaks");
        ItemStack hoe = enchanted(helper, Items.IRON_HOE, ModEnchantments.SICKLE, 1);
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

    @GameTest
    public void strengthsComeFromTheEnchantmentFiles(GameTestHelper helper) {
        Player attacker = mockPlayer(helper);
        DamageSource attack = playerAttack(helper, attacker);
        Zombie zombie = helper.spawn(EntityTypes.ZOMBIE, 3, 1, 3);
        zombie.setNoAi(true);
        zombie.setItemSlot(EquipmentSlot.LEGS, enchanted(helper, Items.IRON_LEGGINGS, ModEnchantments.DODGE, 1));
        helper.assertTrue(near(CombatHandler.dodgeChance(helper.getLevel(), zombie, attack), 0.15F), "Dodge I should be 15%");

        Player wearer = mockPlayer(helper);
        wearer.setItemSlot(EquipmentSlot.HEAD, enchanted(helper, Items.LEATHER_HELMET, ModEnchantments.REFLECTION, 1));
        wearer.setItemSlot(EquipmentSlot.CHEST, enchanted(helper, Items.LEATHER_CHESTPLATE, ModEnchantments.REFLECTION, 2));
        helper.assertTrue(near(CombatHandler.reflectionShare(helper.getLevel(), wearer, attack), 0.5F), "The best Reflection item counts");

        // Dodge on a helmet does nothing: the slots come from the files too.
        Zombie helmet = helper.spawn(EntityTypes.ZOMBIE, 5, 1, 5);
        helmet.setNoAi(true);
        helmet.setItemSlot(EquipmentSlot.HEAD, enchanted(helper, Items.IRON_HELMET, ModEnchantments.DODGE, 2));
        helper.assertTrue(near(CombatHandler.dodgeChance(helper.getLevel(), helmet, attack), 0), "Dodge only works on leggings");
        helper.succeed();
    }

    /** An arrow from an Explosive Tip bow flying in the +x direction, fast enough to hit within its first tick. */
    private static Arrow fireSideways(GameTestHelper helper, Vec3 relativeStart) {
        Arrow arrow = new Arrow(helper.getLevel(), mockPlayer(helper), new ItemStack(Items.ARROW), enchanted(helper, Items.BOW, ModEnchantments.EXPLOSIVE_TIP, 1));
        Vec3 start = helper.absoluteVec(relativeStart);
        arrow.snapTo(start.x, start.y, start.z, -90, 0);
        arrow.setDeltaMovement(3, 0, 0);
        helper.getLevel().addFreshEntity(arrow);
        return arrow;
    }

    @GameTest(maxTicks = 100)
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
        Pig bystander = helper.spawn(EntityTypes.PIG, 2, 2, 3);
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

    @GameTest(environment = "enchantment_enhancements_gametest:no_mob_griefing")
    public void explosiveTipTriggersTargetBlocks(GameTestHelper helper) {
        BlockPos target = new BlockPos(6, 2, 3);
        helper.setBlock(target, Blocks.TARGET);
        // Without mobGriefing, a mob's arrow leaves the block standing.
        IronGolem shooter = shooter(helper);
        Arrow arrow = new Arrow(helper.getLevel(), shooter, new ItemStack(Items.ARROW), enchanted(helper, Items.BOW, ModEnchantments.EXPLOSIVE_TIP, 1));
        Vec3 start = helper.absoluteVec(new Vec3(4.4, 2.5, 3.5));
        arrow.snapTo(start.x, start.y, start.z, -90, 0);
        arrow.setDeltaMovement(3, 0, 0);
        // Flies into the block within its first tick.
        helper.getLevel().addFreshEntity(arrow);
        helper.startSequence()
                .thenExecuteAfter(3, () -> {
                    helper.assertTrue(arrow.isRemoved(), "Arrow should be consumed by the explosion");
                    helper.assertTrue(helper.getBlockState(target).getValue(BlockStateProperties.POWER) > 0, "The target block should notice the arrow");
                })
                .thenSucceed();
    }

    @GameTest(maxTicks = 100)
    public void explosiveTipExplodesAtTheEntityItHits(GameTestHelper helper) {
        IronGolem target = helper.spawn(EntityTypes.IRON_GOLEM, 6, 1, 3);
        target.setNoAi(true);
        Pig bystander = helper.spawn(EntityTypes.PIG, 2, 2, 3);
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

    @GameTest(maxTicks = 100)
    public void explosiveTipSparesTheLootOfItsKill(GameTestHelper helper) {
        for (int x = 1; x <= 6; x++) {
            for (int z = 1; z <= 6; z++) {
                helper.setBlock(x, 1, z, Blocks.OBSIDIAN);
            }
        }
        Pig pig = helper.spawn(EntityTypes.PIG, 3, 2, 3);
        pig.setNoAi(true);
        pig.setHealth(1);
        // The arrow alone kills the pig, so its drops are there before the explosion.
        Arrow arrow = fireDown(helper, mockPlayer(helper), enchanted(helper, Items.BOW, ModEnchantments.EXPLOSIVE_TIP, 1), new Vec3(3.5, 6, 3.5));
        helper.startSequence()
                .thenExecuteAfter(10, () -> {
                    helper.assertTrue(arrow.isRemoved() && !pig.isAlive(), "The arrow should kill the pig");
                    helper.assertItemEntityPresent(Items.PORKCHOP, new BlockPos(3, 2, 3), 3);
                    helper.assertTrue(!helper.getLevel().getEntitiesOfClass(ExperienceOrb.class, new AABB(helper.absolutePos(new BlockPos(3, 2, 3))).inflate(4)).isEmpty(),
                            "The pig's experience should survive the explosion");
                })
                .thenSucceed();
    }

    @GameTest
    public void scaredTriggersOnEveryAttack(GameTestHelper helper) {
        Creeper creeper = helper.spawn(EntityTypes.CREEPER, 1, 1, 1);
        creeper.setNoAi(true);
        Pig exploded = helper.spawn(EntityTypes.PIG, 3, 1, 3);
        exploded.setItemSlot(EquipmentSlot.LEGS, enchanted(helper, Items.IRON_LEGGINGS, ModEnchantments.SCARED, 1));
        helper.assertTrue(hurt(helper, exploded, helper.getLevel().damageSources().explosion(creeper, creeper), 1), "The explosion should hurt");
        helper.assertTrue(exploded.hasEffect(MobEffects.SPEED), "A creeper's explosion should trigger Scared");

        Witch witch = helper.spawn(EntityTypes.WITCH, 6, 1, 6);
        witch.setNoAi(true);
        Pig cursed = helper.spawn(EntityTypes.PIG, 5, 1, 3);
        cursed.setItemSlot(EquipmentSlot.LEGS, enchanted(helper, Items.IRON_LEGGINGS, ModEnchantments.SCARED, 1));
        helper.assertTrue(hurt(helper, cursed, helper.getLevel().damageSources().indirectMagic(witch, witch), 1), "The potion should hurt");
        helper.assertTrue(cursed.hasEffect(MobEffects.SPEED), "A witch's potion should trigger Scared");
        helper.succeed();
    }

    @GameTest
    public void paralysisAndFadingOnlyWorkFromTheMainHand(GameTestHelper helper) {
        ItemStack sword = enchanted(helper, Items.IRON_SWORD, ModEnchantments.PARALYSIS, 1);
        sword.enchant(holder(helper, ModEnchantments.FADING), 1);

        Zombie offHand = helper.spawn(EntityTypes.ZOMBIE, 1, 1, 1);
        offHand.setNoAi(true);
        offHand.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_AXE));
        offHand.setItemInHand(InteractionHand.OFF_HAND, sword.copy());
        Pig axed = helper.spawn(EntityTypes.PIG, 1, 1, 2);
        helper.assertTrue(attack(helper, offHand, axed), "Attack should land");
        helper.assertTrue(!axed.hasEffect(ModEffects.rooted()) && !axed.hasEffect(MobEffects.INVISIBILITY),
                "A sword in the off-hand must not root or hide what the main hand hits");

        Player player = mockPlayer(helper);
        player.setItemInHand(InteractionHand.MAIN_HAND, sword.copy());
        Pig slashed = helper.spawn(EntityTypes.PIG, 5, 1, 5);
        player.attack(slashed);
        helper.assertTrue(slashed.hasEffect(ModEffects.rooted()) && slashed.hasEffect(MobEffects.INVISIBILITY),
                "A player's melee hit with the sword should root and hide the target");
        helper.succeed();
    }

    @GameTest(maxTicks = 100)
    public void paralysisAndFadingIgnoreTheShootersArrows(GameTestHelper helper) {
        // Shooting a bow from the off-hand with the sword in the main hand.
        ItemStack sword = enchanted(helper, Items.IRON_SWORD, ModEnchantments.PARALYSIS, 1);
        sword.enchant(holder(helper, ModEnchantments.FADING), 1);
        Player shooter = mockPlayer(helper);
        shooter.setItemInHand(InteractionHand.MAIN_HAND, sword);
        shooter.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.BOW));
        Pig pig = helper.spawn(EntityTypes.PIG, 3, 1, 3);
        pig.setNoAi(true);
        Arrow arrow = fireDown(helper, shooter, shooter.getOffhandItem(), new Vec3(3.5, 5, 3.5));
        helper.startSequence()
                .thenExecuteAfter(10, () -> {
                    helper.assertTrue(arrow.isRemoved() && pig.getHealth() < pig.getMaxHealth(), "The arrow should hit the pig");
                    helper.assertTrue(!pig.hasEffect(ModEffects.rooted()) && !pig.hasEffect(MobEffects.INVISIBILITY),
                            "The sword the shooter holds must not act on its arrows");
                })
                .thenSucceed();
    }

    @GameTest
    public void reflectionWorksForMobs(GameTestHelper helper) {
        Zombie zombie = helper.spawn(EntityTypes.ZOMBIE, 3, 1, 3);
        zombie.setNoAi(true);
        zombie.setItemSlot(EquipmentSlot.CHEST, enchanted(helper, Items.LEATHER_CHESTPLATE, ModEnchantments.REFLECTION, 2));
        Player attacker = mockPlayer(helper);
        helper.assertTrue(hurt(helper, zombie, playerAttack(helper, attacker), 8), "Attack should land");
        // Half of the damage goes back and the zombie heals that half, so both are down by the same amount.
        float sentBack = attacker.getMaxHealth() - attacker.getHealth();
        helper.assertTrue(sentBack > 2, "A mob's Reflection II should send half of the damage back, attacker took " + sentBack);
        helper.assertTrue(near(zombie.getMaxHealth() - zombie.getHealth(), sentBack), "The mob should heal what it sends back, zombie at " + zombie.getHealth());
        helper.succeed();
    }
}
