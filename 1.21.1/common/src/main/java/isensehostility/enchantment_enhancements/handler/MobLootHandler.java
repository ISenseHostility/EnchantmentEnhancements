package isensehostility.enchantment_enhancements.handler;

import isensehostility.enchantment_enhancements.EnchantmentEnhancements;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.animal.Dolphin;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.Panda;
import net.minecraft.world.entity.animal.PolarBear;
import net.minecraft.world.entity.animal.Pufferfish;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.entity.monster.Evoker;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.monster.MagmaCube;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.monster.WitherSkeleton;
import net.minecraft.world.entity.monster.Zoglin;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraft.world.entity.monster.breeze.Breeze;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSet;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/**
 * Beheading and Dropper loot. Each mob has its own loot table, named after the mob:
 * {@code enchantment_enhancements:beheading/<namespace>/<mob>} and
 * {@code enchantment_enhancements:dropper/<namespace>/<mob>}. A datapack or another mod adds a
 * table to give its mobs a head or Dropper loot, or replaces one of ours to change it.
 * <p>
 * A mob without a table of its own that extends a vanilla mob (a modded zombie, say) uses the
 * table of that vanilla mob, so mods that reuse the vanilla classes keep working without data.
 */
public final class MobLootHandler {
    public static final String BEHEADING = "beheading";
    public static final String DROPPER = "dropper";

    /**
     * Dropper's parameters: where the attacker stands, the attacker, and the wearer's chestplate as
     * the tool. 1.21.1's {@code shearing} set has no tool, so the tables use the {@code generic} type.
     */
    private static final LootContextParamSet DROPPER_PARAMS = LootContextParamSet.builder()
            .required(LootContextParams.ORIGIN)
            .required(LootContextParams.TOOL)
            .optional(LootContextParams.THIS_ENTITY)
            .build();

    /** Checked in order, first match wins, so subclasses come before their parents. */
    private static final List<Fallback> BEHEADING_FALLBACKS = List.of(
            new Fallback(Player.class, "player"),
            new Fallback(WitherSkeleton.class, "wither_skeleton"),
            new Fallback(AbstractSkeleton.class, "skeleton"),
            new Fallback(ZombifiedPiglin.class, "zombified_piglin"),
            new Fallback(AbstractPiglin.class, "piglin"),
            new Fallback(Zombie.class, "zombie"),
            new Fallback(Creeper.class, "creeper"),
            new Fallback(EnderDragon.class, "ender_dragon")
    );

    private static final List<Fallback> DROPPER_FALLBACKS = List.of(
            new Fallback(ZombifiedPiglin.class, "zombified_piglin"),
            new Fallback(Zombie.class, "zombie"),
            new Fallback(Zoglin.class, "zoglin"),
            new Fallback(Spider.class, "spider"),
            new Fallback(WitherSkeleton.class, "wither_skeleton"),
            new Fallback(AbstractSkeleton.class, "skeleton"),
            new Fallback(EnderMan.class, "enderman"),
            new Fallback(MagmaCube.class, "magma_cube"),
            new Fallback(Slime.class, "slime"),
            new Fallback(IronGolem.class, "iron_golem"),
            new Fallback(PolarBear.class, "polar_bear"),
            new Fallback(Hoglin.class, "hoglin"),
            new Fallback(Phantom.class, "phantom"),
            new Fallback(Blaze.class, "blaze"),
            new Fallback(Ghast.class, "ghast"),
            new Fallback(Guardian.class, "guardian"),
            new Fallback(Witch.class, "witch"),
            new Fallback(Breeze.class, "breeze"),
            new Fallback(Creeper.class, "creeper"),
            new Fallback(AbstractPiglin.class, "piglin"),
            new Fallback(Shulker.class, "shulker"),
            new Fallback(Pillager.class, "pillager"),
            new Fallback(Vindicator.class, "vindicator"),
            new Fallback(Evoker.class, "evoker"),
            new Fallback(Ravager.class, "ravager"),
            new Fallback(Silverfish.class, "silverfish"),
            new Fallback(Endermite.class, "endermite"),
            new Fallback(Warden.class, "warden"),
            new Fallback(Llama.class, "llama"),
            new Fallback(Panda.class, "panda"),
            new Fallback(Dolphin.class, "dolphin"),
            new Fallback(Pufferfish.class, "pufferfish"),
            new Fallback(Bee.class, "bee")
    );

    private MobLootHandler() {
    }

    /**
     * The killer and the weapon of a Beheading roll for a thrown trident, while it lasts. The loot
     * table's chance reads Beheading from what the killer holds, and the trident is no longer in
     * its hand, so the killer counts as holding it.
     */
    private static @Nullable LivingEntity thrownWeaponHolder;
    private static ItemStack thrownWeapon = ItemStack.EMPTY;

    /**
     * Beheading: rolls the victim's Beheading table. The table's chance reads the level of Beheading
     * on the killer's weapon ({@code random_chance_with_enchanted_bonus}).
     */
    public static void dropBeheadingLoot(LivingEntity victim, ServerLevel level, DamageSource source, Player killer, ItemStack weapon) {
        table(level, victim, BEHEADING, BEHEADING_FALLBACKS).ifPresent(key -> {
            boolean thrown = weapon != killer.getMainHandItem();
            if (thrown) {
                thrownWeaponHolder = killer;
                thrownWeapon = weapon;
            }
            try {
                dropBeheadingLoot(victim, level, source, killer, key);
            } finally {
                thrownWeaponHolder = null;
                thrownWeapon = ItemStack.EMPTY;
            }
        });
    }

    /**
     * Called when vanilla reads the level of an enchantment on what an entity holds or wears: during
     * a Beheading roll for a thrown trident, the trident counts as held.
     */
    public static int heldLevel(Holder<Enchantment> enchantment, LivingEntity entity, int level) {
        if (entity != thrownWeaponHolder) {
            return level;
        }
        return Math.max(level, EnchantmentHelper.getItemEnchantmentLevel(enchantment, thrownWeapon));
    }

    /** Rolls the table with the same parameters as the victim's normal death loot. */
    private static void dropBeheadingLoot(LivingEntity victim, ServerLevel level, DamageSource source, Player killer, ResourceKey<LootTable> key) {
        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.THIS_ENTITY, victim)
                .withParameter(LootContextParams.ORIGIN, victim.position())
                .withParameter(LootContextParams.DAMAGE_SOURCE, source)
                .withOptionalParameter(LootContextParams.ATTACKING_ENTITY, source.getEntity())
                .withOptionalParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, source.getDirectEntity())
                .withParameter(LootContextParams.LAST_DAMAGE_PLAYER, killer)
                .withLuck(killer.getLuck())
                .create(LootContextParamSets.ENTITY);
        lootTable(level, key).getRandomItems(params, head -> dropHead(victim, killer, head));
    }

    /**
     * Drops a head where the victim is. The Ender Dragon's goes to the killer's feet instead: it dies above
     * the exit portal or the void, and its head would fall in.
     */
    private static void dropHead(LivingEntity victim, Player killer, ItemStack head) {
        // Through spawnAtLocation, so the loaders' drop events see the head like any other drop.
        ItemEntity drop = victim.spawnAtLocation(head);
        if (drop != null && victim instanceof EnderDragon && killer.isAlive() && killer.level() == victim.level()) {
            drop.setPos(killer.position());
            drop.setDeltaMovement(Vec3.ZERO);
        }
    }

    /**
     * Dropper: rolls the attacker's Dropper table. The chestplate is the loot context's tool, so a
     * {@code table_bonus} condition can read the level of Dropper on it.
     *
     * @return whether the attacker dropped anything
     */
    public static boolean dropDropperLoot(ServerLevel level, LivingEntity attacker, ItemStack chestplate) {
        Optional<ResourceKey<LootTable>> table = table(level, attacker, DROPPER, DROPPER_FALLBACKS);
        if (table.isEmpty()) {
            return false;
        }
        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.THIS_ENTITY, attacker)
                .withParameter(LootContextParams.ORIGIN, attacker.position())
                .withParameter(LootContextParams.TOOL, chestplate)
                .create(DROPPER_PARAMS);
        boolean[] dropped = {false};
        lootTable(level, table.get()).getRandomItems(params, stack -> {
            attacker.spawnAtLocation(stack);
            dropped[0] = true;
        });
        return dropped[0];
    }

    /** The loot table for this entity, its own or the one of the vanilla mob it extends. */
    private static Optional<ResourceKey<LootTable>> table(ServerLevel level, Entity entity, String kind, List<Fallback> fallbacks) {
        ResourceKey<LootTable> own = key(kind, EntityType.getKey(entity.getType()));
        if (exists(level, own)) {
            return Optional.of(own);
        }
        for (Fallback fallback : fallbacks) {
            if (fallback.type().isInstance(entity)) {
                ResourceKey<LootTable> vanilla = key(kind, ResourceLocation.withDefaultNamespace(fallback.mob()));
                return exists(level, vanilla) ? Optional.of(vanilla) : Optional.empty();
            }
        }
        return Optional.empty();
    }

    public static ResourceKey<LootTable> key(String kind, ResourceLocation entityType) {
        return ResourceKey.create(Registries.LOOT_TABLE,
                EnchantmentEnhancements.id(kind + "/" + entityType.getNamespace() + "/" + entityType.getPath()));
    }

    private static LootTable lootTable(ServerLevel level, ResourceKey<LootTable> key) {
        return level.getServer().reloadableRegistries().getLootTable(key);
    }

    private static boolean exists(ServerLevel level, ResourceKey<LootTable> key) {
        return lootTable(level, key) != LootTable.EMPTY;
    }

    private record Fallback(Class<? extends Entity> type, String mob) {
    }
}
