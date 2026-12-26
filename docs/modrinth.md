<center>

<p>
<img src="https://raw.githubusercontent.com/ISenseHostility/EnchantmentEnhancements/master/docs/images/banner.png" alt="Enchantment Enhancements: 25 new enchantments and curses for Fabric, Forge and NeoForge" width="100%">
</p>

<p>
<a href="https://fabricmc.net/"><img src="https://raw.githubusercontent.com/ISenseHostility/EnchantmentEnhancements/master/docs/images/badges/runs_on_fabric.png" alt="Runs on Fabric" width="130" height="44"></a>
<a href="https://files.minecraftforge.net/"><img src="https://raw.githubusercontent.com/ISenseHostility/EnchantmentEnhancements/master/docs/images/badges/runs_on_forge.png" alt="Runs on Forge" width="122" height="44"></a>
<a href="https://neoforged.net/"><img src="https://raw.githubusercontent.com/ISenseHostility/EnchantmentEnhancements/master/docs/images/badges/runs_on_neoforge.png" alt="Runs on NeoForge" width="158" height="44"></a>
<a href="https://modrinth.com/mod/balm"><img src="https://raw.githubusercontent.com/ISenseHostility/EnchantmentEnhancements/master/docs/images/badges/requires_balm.png" alt="Requires Balm" width="126" height="44"></a>
<a href="https://modrinth.com/mod/fabric-api"><img src="https://raw.githubusercontent.com/ISenseHostility/EnchantmentEnhancements/master/docs/images/badges/requires_fabric_api.png" alt="Requires Fabric API on Fabric" width="204" height="44"></a>
<a href="https://github.com/ISenseHostility/EnchantmentEnhancements"><img src="https://raw.githubusercontent.com/ISenseHostility/EnchantmentEnhancements/master/docs/images/badges/source_github.png" alt="Source on GitHub" width="134" height="44"></a>
</p>

<p>
<img src="https://raw.githubusercontent.com/ISenseHostility/EnchantmentEnhancements/master/docs/images/badges/pill_minecraft.png" alt="Minecraft 1.20.1, 1.21.1 and 26.1 to 26.4.1" width="374" height="30">
<img src="https://raw.githubusercontent.com/ISenseHostility/EnchantmentEnhancements/master/docs/images/badges/pill_lts.png" alt="LTS: 1.20.1, 1.21.1, 26.1 and 26.4" width="306" height="30">
<img src="https://raw.githubusercontent.com/ISenseHostility/EnchantmentEnhancements/master/docs/images/badges/pill_loaders.png" alt="Loaders: Fabric, Forge, NeoForge" width="390" height="30">
<img src="https://raw.githubusercontent.com/ISenseHostility/EnchantmentEnhancements/master/docs/images/badges/pill_side.png" alt="Install on client and server" width="254" height="30">
<img src="https://raw.githubusercontent.com/ISenseHostility/EnchantmentEnhancements/master/docs/images/badges/pill_license.png" alt="License: GPL-3.0" width="194" height="30">
</p>

</center>

<img src="https://raw.githubusercontent.com/ISenseHostility/EnchantmentEnhancements/master/docs/images/headers/about.png" alt="About" width="100%">

**Enchantment Enhancements** adds **17 enchantments** and **8 curses** that slot right into
survival. They come from the enchanting table, villagers and loot like any vanilla enchantment,
combine in the anvil, and fill the gaps vanilla leaves open: collect mob heads, slip out of hits,
harvest a whole field at once, fell a tree with one swing or pin a target down with freezing arrows.

The curses are the price of a lucky roll at the table. A cursed pickaxe that turns every block into
a gold nugget, armor that sets you on fire, a sword that slips out of your hands: think twice
before you pick that third option.

<img src="https://raw.githubusercontent.com/ISenseHostility/EnchantmentEnhancements/master/docs/images/headers/features.png" alt="Features" width="100%">

- **25 new enchantments**: 17 to hunt for and 8 curses to avoid.
- **Plays like vanilla**: enchanting table, anvil, villager trades and loot all work as you'd expect,
  and each enchantment only goes on the items it makes sense for.
- **Fabric, Forge and NeoForge** from a single codebase, built on [Balm](https://modrinth.com/mod/balm).
- **Data-driven on 1.21.1 and 26.x**: levels, costs, weights, items and strengths (Dodge's chance,
  Berserker's damage, explosion power, cooldowns and more) live in JSON, so a data pack can
  rebalance anything. On 1.20.1 the strengths are config options.
- **Works with other mods**: heads and drops for modded mobs, modded crops, bosses and magic damage
  are all set through loot tables and tags.
- **Long-term support** for Minecraft 1.20.1, 1.21.1, 26.1 and 26.4.
- **No new blocks or items**: drop it in and play. An optional server config can stop the explosions
  from breaking blocks. Install the mod on both the client and the server.

<img src="https://raw.githubusercontent.com/ISenseHostility/EnchantmentEnhancements/master/docs/images/headers/enchantments.png" alt="Enchantments" width="100%">

| Enchantment | Max | Goes on | What it does |
|---|:-:|---|---|
| <img src="https://raw.githubusercontent.com/ISenseHostility/EnchantmentEnhancements/master/docs/images/enchantments/beheading.png" alt="" width="32" height="32" align="absmiddle"> **Beheading** | III | Swords, axes, tridents | Mobs and players you kill, in melee or with a thrown trident, have a 20% chance per level to drop their head. Wither skeletons get +3% per level on top of the normal skull chance, and the Ender Dragon drops its head 50% / 75% / 100% of the time. |
| <img src="https://raw.githubusercontent.com/ISenseHostility/EnchantmentEnhancements/master/docs/images/enchantments/berserker.png" alt="" width="32" height="32" align="absmiddle"> **Berserker** | III | Swords, axes, tridents | While you are at half health or less, your melee hits deal ×1.2 / ×1.5 / ×1.8 damage. |
| <img src="https://raw.githubusercontent.com/ISenseHostility/EnchantmentEnhancements/master/docs/images/enchantments/deflection.png" alt="" width="32" height="32" align="absmiddle"> **Deflection** | II | Shields | Arrows you block fly back at whoever shot them, at 50% / 100% of their speed. Explosive Tip and Freeze arrows keep their effect. No enchanting table takes shields, so put it on from a book in the anvil. |
| <img src="https://raw.githubusercontent.com/ISenseHostility/EnchantmentEnhancements/master/docs/images/enchantments/dodge.png" alt="" width="32" height="32" align="absmiddle"> **Dodge** | II | Leggings | 15% chance per level to dodge an attack completely: no damage and no knockback. Never more than 60%, even at levels raised by commands or other mods. |
| <img src="https://raw.githubusercontent.com/ISenseHostility/EnchantmentEnhancements/master/docs/images/enchantments/dropper.png" alt="" width="32" height="32" align="absmiddle"> **Dropper** | II | Chestplates | Mobs that hit you drop some of their loot: string from spiders, bones from skeletons, ender pearls from endermen, blaze powder from blazes, redstone from witches, emeralds from evokers and vindicators, and more. Level II drops extra items. At most once every 10 seconds. Can't be combined with Thorns. |
| <img src="https://raw.githubusercontent.com/ISenseHostility/EnchantmentEnhancements/master/docs/images/enchantments/enduring.png" alt="" width="32" height="32" align="absmiddle"> **Enduring** | I | Tools, weapons, armor | The item never despawns when dropped, and fire, lava, explosions, cacti and lightning don't destroy it. |
| <img src="https://raw.githubusercontent.com/ISenseHostility/EnchantmentEnhancements/master/docs/images/enchantments/explosive_tip.png" alt="" width="32" height="32" align="absmiddle"> **Explosive&nbsp;Tip** | I | Bows, crossbows | Arrows explode where they land, after their normal hit, so Power, Punch, Flame and Freeze still work. Can't be combined with Infinity. |
| <img src="https://raw.githubusercontent.com/ISenseHostility/EnchantmentEnhancements/master/docs/images/enchantments/freeze.png" alt="" width="32" height="32" align="absmiddle"> **Freeze** | I | Bows, crossbows | Arrows root their target for 5 seconds, covered in frost (for show: no freezing damage), at most once every 10 seconds per target. Bosses are immune. |
| <img src="https://raw.githubusercontent.com/ISenseHostility/EnchantmentEnhancements/master/docs/images/enchantments/magic_protection.png" alt="" width="32" height="32" align="absmiddle"> **Magic&nbsp;Protection** | IV | Armor | Reduces magic damage (potions, poison, evoker fangs, guardian beams, dragon's breath) by 10% per level, adding up across pieces to the vanilla 80% cap. Can't be combined with the other protection enchantments, except Feather Falling. |
| <img src="https://raw.githubusercontent.com/ISenseHostility/EnchantmentEnhancements/master/docs/images/enchantments/paralysis.png" alt="" width="32" height="32" align="absmiddle"> **Paralysis** | I | Swords, tridents | Melee hits and thrown tridents root the target for 1.5 seconds, at most once every 5 seconds per target. Bosses are immune. |
| <img src="https://raw.githubusercontent.com/ISenseHostility/EnchantmentEnhancements/master/docs/images/enchantments/reflection.png" alt="" width="32" height="32" align="absmiddle"> **Reflection** | II | Armor | Sends 25% of the damage you take per level back at the attacker and heals you for the same amount. Uses your highest level; pieces don't stack. Never more than 75%. |
| <img src="https://raw.githubusercontent.com/ISenseHostility/EnchantmentEnhancements/master/docs/images/enchantments/scared.png" alt="" width="32" height="32" align="absmiddle"> **Scared** | II | Leggings | Getting attacked gives you Speed I / II for 8 seconds. |
| <img src="https://raw.githubusercontent.com/ISenseHostility/EnchantmentEnhancements/master/docs/images/enchantments/sense.png" alt="" width="32" height="32" align="absmiddle"> **Sense** | II | Helmets | A mob that starts hunting you glows for 3 / 6 seconds, so you see it coming through walls. Other players see the glow too. |
| <img src="https://raw.githubusercontent.com/ISenseHostility/EnchantmentEnhancements/master/docs/images/enchantments/sickle.png" alt="" width="32" height="32" align="absmiddle"> **Sickle** | III | Hoes | Harvesting a crop also harvests every fully grown crop around it (3×3 / 5×5 / 7×7), nether wart and cocoa included, and replants them with a seed from their drops. Unripe crops are left alone and Fortune applies to all of them. |
| <img src="https://raw.githubusercontent.com/ISenseHostility/EnchantmentEnhancements/master/docs/images/enchantments/smelting.png" alt="" width="32" height="32" align="absmiddle"> **Smelting** | I | Pickaxes, shovels | Blocks drop their items already smelted: ingots from ores, glass from sand. It uses the game's smelting recipes, so modded ores work, and Fortune still applies. Only for blocks the tool is made for, and it gives no furnace experience. Can't be combined with Silk Touch or Curse of Midas. |
| <img src="https://raw.githubusercontent.com/ISenseHostility/EnchantmentEnhancements/master/docs/images/enchantments/surefooted.png" alt="" width="32" height="32" align="absmiddle"> **Surefooted** | II | Boots | Paralysis and Freeze hold you 25% / 50% shorter, and cobwebs, berry bushes and powder snow slow you down 25% / 50% less. |
| <img src="https://raw.githubusercontent.com/ISenseHostility/EnchantmentEnhancements/master/docs/images/enchantments/timber.png" alt="" width="32" height="32" align="absmiddle"> **Timber** | I | Axes | Chopping a log fells the rest of the tree, up to 128 logs. Every log costs durability. Only trees with leaves that grew there fall, so log cabins are safe. Sneak to chop a single log. |

<img src="https://raw.githubusercontent.com/ISenseHostility/EnchantmentEnhancements/master/docs/images/headers/curses.png" alt="Curses" width="100%">

| Curse | Max | Goes on | What it does |
|---|:-:|---|---|
| <img src="https://raw.githubusercontent.com/ISenseHostility/EnchantmentEnhancements/master/docs/images/enchantments/butterfingers.png" alt="" width="32" height="32" align="absmiddle"> **Curse&nbsp;of&nbsp;Butterfingers** | I | Tools, swords, tridents | Every hit and every block you mine has a 1% chance to make you drop the item. Nasty together with Curse of Detonation. |
| <img src="https://raw.githubusercontent.com/ISenseHostility/EnchantmentEnhancements/master/docs/images/enchantments/detonation.png" alt="" width="32" height="32" align="absmiddle"> **Curse&nbsp;of&nbsp;Detonation** | III | Tools, swords, tridents | When the item despawns on the ground, it explodes. Higher levels make a bigger blast, which only breaks blocks when `mobGriefing` is on (and the config allows it). Can't be combined with Enduring. |
| <img src="https://raw.githubusercontent.com/ISenseHostility/EnchantmentEnhancements/master/docs/images/enchantments/fading.png" alt="" width="32" height="32" align="absmiddle"> **Curse&nbsp;of&nbsp;Fading** | II | Swords, axes, tridents | Whatever you hit, in melee or with a thrown trident, turns invisible for 2 / 4 seconds. |
| <img src="https://raw.githubusercontent.com/ISenseHostility/EnchantmentEnhancements/master/docs/images/enchantments/ignition.png" alt="" width="32" height="32" align="absmiddle"> **Curse&nbsp;of&nbsp;Ignition** | III | Armor | When you are attacked, you and the attacker both catch fire for 2 / 3 / 4 seconds. Can't be combined with Fire Protection. |
| <img src="https://raw.githubusercontent.com/ISenseHostility/EnchantmentEnhancements/master/docs/images/enchantments/midas.png" alt="" width="32" height="32" align="absmiddle"> **Curse&nbsp;of&nbsp;Midas** | I | Pickaxes | Every block you mine drops a single gold nugget instead of its normal drops. Blocks whose drop remembers something, such as a filled shulker box, a named block or a modded backpack, drop normally. |
| <img src="https://raw.githubusercontent.com/ISenseHostility/EnchantmentEnhancements/master/docs/images/enchantments/notoriety.png" alt="" width="32" height="32" align="absmiddle"> **Curse&nbsp;of&nbsp;Notoriety** | I | Helmets | Mobs notice you from 50% farther away and keep hunting you that far. Piglins, hoglins and other mobs that only look around in a fixed area still don't see past it. |
| <img src="https://raw.githubusercontent.com/ISenseHostility/EnchantmentEnhancements/master/docs/images/enchantments/rusting.png" alt="" width="32" height="32" align="absmiddle"> **Curse&nbsp;of&nbsp;Rusting** | I | Anything with durability | While equipped, the item loses durability every 10 seconds. |
| <img src="https://raw.githubusercontent.com/ISenseHostility/EnchantmentEnhancements/master/docs/images/enchantments/weighing.png" alt="" width="32" height="32" align="absmiddle"> **Curse&nbsp;of&nbsp;Weighing** | I | Boots | You move 15% slower while wearing them. |

On Minecraft 26.1 and newer, everything that goes on swords also goes on spears.

**Rooted.** Paralysis and Freeze root their target: it can't walk, jump, fly, swim, glide or be
knocked back, but it still falls, and drinking milk doesn't end it early. A mount is rooted with its
rider.

**Mob and villager gear.** Mobs never spawn with Dodge, Explosive Tip, Freeze or Paralysis, and
villagers don't sell gear that has them. They still come from the enchanting table, loot and
enchanted books.

<img src="https://raw.githubusercontent.com/ISenseHostility/EnchantmentEnhancements/master/docs/images/headers/whats_new.png" alt="What's new" width="100%">

**1.12.0** adds seven enchantments for every long-term support version. Smelting smelts what you
mine, Timber fells whole trees, Deflection sends blocked arrows back, Sense shows you the mobs that
hunt you, and Surefooted is the first answer to Paralysis and Freeze. Curse of Butterfingers makes
you drop things and Curse of Notoriety draws mobs from farther away. Sickle now goes up to level III
(7×7), Enduring items survive explosions and cacti, Dropper has loot for illagers, shulkers, wardens
and more, and on 1.20.1 Paralysis and Curse of Fading also work on sweep attacks.

**1.11.1** fixes bugs on every long-term support version. Explosive Tip arrows explode where they
land instead of up to 3 blocks short, and no longer destroy the loot and experience of what they
kill. Scared triggers on every attack, including explosions and potions, and Reflection works for
mobs that wear it. On 1.20.1, Paralysis and Curse of Fading no longer work from the off-hand or
through arrows, and Curse of Weighing and Curse of Rusting also act on mobs.

**1.11.0** adds a Rooted effect for Paralysis and Freeze that also holds flying mobs, swimmers and
gliders and can't be drunk away with milk. Thrown tridents count for Beheading, Paralysis and Curse
of Fading, and Dropper has loot for blazes, ghasts, guardians, witches, breezes, creepers and
piglins. Mobs no longer spawn with Dodge, Explosive Tip, Freeze or Paralysis, and villagers no
longer sell gear with them. Sickle takes its replant seed from the loot, so it works with mods that
put drops straight into your inventory. On 1.20.1 the strength of every enchantment is a config
option. More mods work out of the box: the bosses of Cataclysm, Bosses of Mass Destruction, Mowzie's
Mobs and Twilight Forest, the spells of Iron's Spells 'n Spellbooks and Ars Nouveau, and
Sophisticated and Traveler's backpacks.

**1.10.2** fixes three bugs on every long-term support version. Reflection only heals you when the
damage it sends back lands, Curse of Midas leaves alone blocks whose drop remembers something (a
name, banner patterns, a modded backpack's contents), and Dodge no longer triggers on hits that
would have missed anyway.

**1.10.1** brings the mod to Minecraft 26.4.1 on Fabric, Forge and NeoForge. The 26.4 files now
cover both 26.4 and 26.4.1. Nothing else changes, so the other versions stay on 1.10.0.

**1.10.0** evens out the strongest combinations and makes the mod easier to tune. Explosive Tip no
longer goes with Infinity, Magic Protection no longer stacks with the other protection enchantments,
Paralysis and Freeze root the same target at most once every 5 and 10 seconds, and Dropper drops
loot at most once every 10 seconds. Sickle replants what it harvests, Enduring items survive fire
and lava, and Freeze covers its target in frost. On 1.21.1 and 26.x the strengths of the enchantments moved into the
enchantment files, so data packs can change them, and a server config can stop the explosions from
breaking blocks.

**1.9.0** is a long-term support release for Minecraft 1.20.1, 1.21.1, 26.1 and 26.4. It opens
the mod up to data packs and other mods: Beheading and Dropper read their drops from one loot table
per mob, Sickle harvests a tag of crops, modded bosses (`#c:bosses`) shrug off Freeze and
Paralysis, and Magic Protection covers spells from magic mods. Curse of Midas no longer deletes
shulker box contents, Explosive Tip arrows hit before they explode, Beheading follows the
`doMobLoot` game rule, Beheading and Berserker work with spears and the mace's smash attack on 26.x,
and Dodge and Reflection are capped. Sickle now breaks crops as the player, so land-claim mods can
protect fields.

**1.8.0** brought the mod to Minecraft 26.1, 26.1.1, 26.1.2, 26.2, 26.3 and 26.4, where the sword
enchantments also go on the new spears.

**1.7.0** brought the mod to Minecraft 1.20.1 and 1.21.1 on Fabric, Forge and NeoForge, and fixed a
long list of bugs from 1.6.1. Beheading and Curse of Weighing finally work, Reflection no longer
stacks to 200%, Dodge only dodges real attacks, and Explosive Tip and Freeze work with every arrow.
The full list is in the changelog of each version.

<img src="https://raw.githubusercontent.com/ISenseHostility/EnchantmentEnhancements/master/docs/images/headers/data_packs.png" alt="Data packs and mods" width="100%">

- **Heads and drops for any mob.** Beheading and Dropper roll one loot table per mob,
  `enchantment_enhancements:beheading/<namespace>/<mob>` and `enchantment_enhancements:dropper/<namespace>/<mob>`.
  A data pack can add them for modded mobs; a mob without one uses the table of the vanilla mob it
  is built on.
- **Tags** in the `enchantment_enhancements` namespace: `sickle_crops` (extra crops for Sickle),
  `sickle_ignores` (crops Sickle leaves alone; holds Farmer's Delight's tomato vines),
  `midas_immune` (blocks Curse of Midas leaves alone), `immune_to_rooting` (mobs Freeze and
  Paralysis can't hold; includes `#c:bosses`), `is_magic` and `bypasses_magic_protection` (damage
  for Magic Protection; includes `#neoforge:is_magic`), and `enchantable/...` item tags. On 1.20.1
  the item tags let modded weapons take the enchantments too, and `not_on_mob_or_traded_gear` lists
  the enchantments that never go on mob or villager gear.
- **Enchantment strengths** (1.21.1 and 26.x): Dodge's chance, Reflection's share, Berserker's
  damage, Dropper's cooldown, the explosion powers and the Paralysis and Freeze durations and
  cooldowns, along with the numbers of the enchantments new in 1.12.0, are effect components
  in the enchantment files, so a data pack can change them or add a `random_chance` requirement. On
  1.20.1 they are config options.
- **Config**: `config/enchantment_enhancements-common.toml`. `explosiveTipBreaksBlocks` and
  `detonationBreaksBlocks` (or `explosionsBreakBlocks` for both) stop the explosions from breaking
  blocks. On 1.20.1 it also holds the strength of every enchantment.
- **Protection mods**: Sickle and Timber break blocks as the player, so land claims stop them.
  Sickle takes its replant seed from the crop's loot, so it works with mods that put drops into your
  inventory. Curse of Detonation follows `mobGriefing`.

Examples and the full list are in the [README on GitHub](https://github.com/ISenseHostility/EnchantmentEnhancements#data-packs-and-mods).

<img src="https://raw.githubusercontent.com/ISenseHostility/EnchantmentEnhancements/master/docs/images/headers/download.png" alt="Download" width="100%">

Pick the file for your Minecraft version and loader from the **Versions** tab. You also need:

- [Balm](https://modrinth.com/mod/balm) for the same Minecraft version and loader.
- [Fabric API](https://modrinth.com/mod/fabric-api), on Fabric only.

Install the mod on the server **and** on every client that joins it.

<img src="https://raw.githubusercontent.com/ISenseHostility/EnchantmentEnhancements/master/docs/images/headers/versions.png" alt="Supported versions" width="100%">

| Minecraft | Mod version | Fabric | Forge | NeoForge |
|---|---|:-:|:-:|:-:|
| 26.4, 26.4.1 | **1.12.0 (LTS)** | ✅ | ✅ | ✅ |
| 26.3 | 1.8.0 (no longer updated) | ✅ | ✅ | ✅ |
| 26.2 | 1.8.0 (no longer updated) | ✅ | ❌ | ✅ |
| 26.1.1, 26.1.2 | **1.12.0 (LTS)** | ✅ | ✅ | ✅ |
| 26.1 | **1.12.0 (LTS)** | ✅ | ❌ | ✅ |
| 1.21.1 | **1.12.0 (LTS)** | ✅ | ✅ | ✅ |
| 1.20.1 | **1.12.0 (LTS)** | ✅ | ✅ | ❌ |
| 1.19.4 | 1.6.1 (no longer updated) | ❌ | ✅ | ❌ |

**LTS** (long-term support) versions get every new release: features, fixes and compatibility
work. They are 1.20.1, 1.21.1, 26.1 (with 26.1.1 and 26.1.2) and 26.4 (with 26.4.1). On 26.2 or
26.3, 1.8.0 keeps working, but move to 26.4 for anything newer.

NeoForge for 1.20.1 and Forge for 26.2 aren't supported because Balm has no build for them. Forge
for 26.1 isn't supported either: Balm's last build for it fails to start, and later ones need
26.1.1.

Found a bug or have an idea? Open an issue on [GitHub](https://github.com/ISenseHostility/EnchantmentEnhancements/issues).
