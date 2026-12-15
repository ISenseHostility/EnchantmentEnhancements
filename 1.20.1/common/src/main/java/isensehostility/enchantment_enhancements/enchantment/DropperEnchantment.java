package isensehostility.enchantment_enhancements.enchantment;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.PolarBear;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.MagmaCube;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.monster.WitherSkeleton;
import net.minecraft.world.entity.monster.Zoglin;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.function.Predicate;

/**
 * Dropper: mobs that hit the wearer drop some of their loot. Level II adds extra items.
 */
public class DropperEnchantment extends ModEnchantment {
    /** Checked in order, first match wins, so subclasses (zombified piglin, magma cube, ...) come first. */
    private static final List<DropRule> RULES = List.of(
            new DropRule(ZombifiedPiglin.class::isInstance, List.of(Items.ROTTEN_FLESH), List.of(Items.ROTTEN_FLESH, Items.GOLD_NUGGET)),
            new DropRule(Zombie.class::isInstance, List.of(Items.ROTTEN_FLESH), List.of(Items.ROTTEN_FLESH)),
            new DropRule(Zoglin.class::isInstance, List.of(Items.ROTTEN_FLESH), List.of(Items.ROTTEN_FLESH, Items.LEATHER)),
            new DropRule(Spider.class::isInstance, List.of(Items.STRING), List.of(Items.STRING, Items.SPIDER_EYE)),
            new DropRule(WitherSkeleton.class::isInstance, List.of(), List.of(Items.COAL)),
            new DropRule(AbstractSkeleton.class::isInstance, List.of(Items.BONE), List.of(Items.BONE, Items.ARROW)),
            new DropRule(EnderMan.class::isInstance, List.of(Items.ENDER_PEARL), List.of(Items.ENDER_PEARL)),
            new DropRule(MagmaCube.class::isInstance, List.of(Items.MAGMA_CREAM), List.of(Items.MAGMA_CREAM)),
            new DropRule(Slime.class::isInstance, List.of(Items.SLIME_BALL), List.of(Items.SLIME_BALL)),
            new DropRule(IronGolem.class::isInstance, List.of(Items.POPPY), List.of(Items.IRON_INGOT, Items.POPPY)),
            new DropRule(PolarBear.class::isInstance, List.of(Items.COD), List.of(Items.COD)),
            new DropRule(Hoglin.class::isInstance, List.of(Items.PORKCHOP), List.of(Items.PORKCHOP, Items.LEATHER)),
            new DropRule(Phantom.class::isInstance, List.of(Items.PHANTOM_MEMBRANE), List.of(Items.PHANTOM_MEMBRANE))
    );

    public DropperEnchantment(Properties properties) {
        super(properties);
    }

    @Override
    public void doPostHurt(LivingEntity user, Entity attacker, int level) {
        if (attacker == null || attacker.level().isClientSide) {
            return;
        }
        for (DropRule rule : RULES) {
            if (rule.matches().test(attacker)) {
                for (Item item : level >= 2 ? rule.levelTwo() : rule.levelOne()) {
                    attacker.spawnAtLocation(new ItemStack(item));
                }
                return;
            }
        }
    }

    private record DropRule(Predicate<Entity> matches, List<Item> levelOne, List<Item> levelTwo) {
    }
}
