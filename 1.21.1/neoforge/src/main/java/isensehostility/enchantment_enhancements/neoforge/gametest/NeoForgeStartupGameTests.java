package isensehostility.enchantment_enhancements.neoforge.gametest;

import isensehostility.enchantment_enhancements.EnchantmentEnhancements;
import isensehostility.enchantment_enhancements.registry.ModEnchantments;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

/**
 * Start-up check for CI: {@code ./gradlew :neoforge:runGameTestServer} starts a dedicated server with
 * the mod, runs this test and stops. A mixin that no longer applies stops the server before the
 * test runs; the test checks that the hooks work with NeoForge's own drop and loot handling.
 * <p>
 * NeoForge only runs game tests in development, and the jar leaves this package (and the empty
 * structure the test uses) out. The full test suite runs on Fabric.
 */
@GameTestHolder(EnchantmentEnhancements.MOD_ID)
@PrefixGameTestTemplate(false)
public class NeoForgeStartupGameTests {
    private static ItemStack enchanted(ServerLevel level, Item item, ResourceKey<Enchantment> enchantment, int enchantmentLevel) {
        ItemStack stack = new ItemStack(item);
        stack.enchant(level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(enchantment), enchantmentLevel);
        return stack;
    }

    @GameTest(template = "empty")
    public void beheadingAndMidasWorkOnNeoForge(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();

        // Beheading: the death loot hook, the loot tables, and NeoForge's drop capture.
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, enchanted(level, Items.DIAMOND_SWORD, ModEnchantments.BEHEADING, 3));
        BlockPos pos = new BlockPos(1, 1, 1);
        // 60% per kill, so 30 kills without a head would be a bug, not bad luck.
        for (int i = 0; i < 30; i++) {
            helper.spawn(EntityType.ZOMBIE, pos).hurt(level.damageSources().playerAttack(player), 1000);
        }
        helper.assertItemEntityPresent(Items.ZOMBIE_HEAD, pos, 3);

        // Curse of Midas: Balm's loot modifier, which NeoForge runs as a global loot modifier.
        ItemStack pickaxe = enchanted(level, Items.DIAMOND_PICKAXE, ModEnchantments.MIDAS, 1);
        List<ItemStack> drops = Block.getDrops(Blocks.STONE.defaultBlockState(), level, helper.absolutePos(pos), null, null, pickaxe);
        helper.assertTrue(drops.size() == 1 && drops.get(0).is(Items.GOLD_NUGGET), "Midas should turn stone into a gold nugget, got " + drops);
        helper.succeed();
    }
}
