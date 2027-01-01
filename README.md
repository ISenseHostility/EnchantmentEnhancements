<div align="center">

<p>
<img src="docs/images/banner.gif" alt="Enchantment Enhancements: 25 new enchantments and curses for Fabric, Forge and NeoForge" width="100%">
</p>

<p>
<a href="https://www.curseforge.com/minecraft/mc-mods/enchantment-enhancements"><img src="docs/images/badges/download_curseforge.png" alt="Download on CurseForge" width="182" height="44"></a>
</p>

<p>
<a href="https://fabricmc.net/"><img src="docs/images/badges/runs_on_fabric.png" alt="Runs on Fabric" width="130" height="44"></a>
<a href="https://files.minecraftforge.net/"><img src="docs/images/badges/runs_on_forge.png" alt="Runs on Forge" width="122" height="44"></a>
<a href="https://neoforged.net/"><img src="docs/images/badges/runs_on_neoforge.png" alt="Runs on NeoForge" width="158" height="44"></a>
<a href="https://www.curseforge.com/minecraft/mc-mods/balm"><img src="docs/images/badges/requires_balm.png" alt="Requires Balm" width="126" height="44"></a>
<a href="https://www.curseforge.com/minecraft/mc-mods/fabric-api"><img src="docs/images/badges/requires_fabric_api.png" alt="Requires Fabric API on Fabric" width="204" height="44"></a>
</p>

<p>
<img src="docs/images/badges/pill_minecraft.png" alt="Minecraft 1.20.1, 1.21.1 and 26.1 to 26.4.1" width="374" height="30">
<img src="docs/images/badges/pill_lts.png" alt="LTS: 1.20.1, 1.21.1, 26.1 and 26.4" width="306" height="30">
<img src="docs/images/badges/pill_loaders.png" alt="Loaders: Fabric, Forge, NeoForge" width="390" height="30">
<img src="docs/images/badges/pill_side.png" alt="Install on client and server" width="254" height="30">
<img src="docs/images/badges/pill_license.png" alt="License: MIT" width="154" height="30">
</p>

</div>

<img src="docs/images/headers/about.gif" alt="About" width="100%">

**Enchantment Enhancements** adds **17 enchantments** and **8 curses** that slot right into
survival. They come from the enchanting table, villagers and loot like any vanilla enchantment,
combine in the anvil, and fill the gaps vanilla leaves open: collect mob heads, slip out of hits,
harvest a whole field at once, fell a tree with one swing or pin a target down with freezing arrows.

The curses are the price of a lucky roll at the table. A cursed pickaxe that turns every block into
a gold nugget, armor that sets you on fire, a sword that slips out of your hands: think twice
before you pick that third option.

<img src="docs/images/headers/features.gif" alt="Features" width="100%">

- **25 new enchantments**: 17 to hunt for and 8 curses to avoid.
- **Plays like vanilla**: enchanting table, anvil, villager trades and loot all work as you'd expect,
  and each enchantment only goes on the items it makes sense for.
- **Fabric, Forge and NeoForge** from a single codebase, built on [Balm](https://www.curseforge.com/minecraft/mc-mods/balm).
- **Data-driven on 1.21.1 and 26.x**: levels, costs, weights, items and strengths (Dodge's chance,
  Berserker's damage, explosion power, cooldowns and more) live in JSON, so a data pack can
  rebalance anything. On 1.20.1 the strengths are config options.
- **Works with other mods**: heads and drops for modded mobs, modded crops, bosses and magic damage
  are all set through loot tables and tags, with entries for popular mods built in. See
  [Data packs and mods](#data-packs-and-mods).
- **Long-term support** for Minecraft 1.20.1, 1.21.1, 26.1 and 26.4.
- **No new blocks or items**: drop it in and play. An optional server config can stop the explosions
  from breaking blocks. Install the mod on both the client and the server.

<img src="docs/images/headers/enchantments.gif" alt="Enchantments" width="100%">

| Enchantment | Max | Goes on | What it does |
|---|:-:|---|---|
| <img src="docs/images/enchantments/beheading.png" alt="" width="32" height="32" align="absmiddle"> **Beheading** | III | Swords, axes, tridents | Mobs and players you kill, in melee or with a thrown trident, have a 20% chance per level to drop their head. Wither skeletons get +3% per level on top of the normal skull chance, and the Ender Dragon drops its head at your feet 50% / 75% / 100% of the time. |
| <img src="docs/images/enchantments/berserker.png" alt="" width="32" height="32" align="absmiddle"> **Berserker** | III | Swords, axes, tridents | While you are at half health or less, your melee hits deal ×1.2 / ×1.5 / ×1.8 damage. |
| <img src="docs/images/enchantments/deflection.png" alt="" width="32" height="32" align="absmiddle"> **Deflection** | II | Shields | Arrows, ghast and blaze fireballs, wither skulls and shulker bullets you block fly back at whoever shot them, at 50% / 100% of their speed. Explosive Tip and Freeze arrows keep their effect. No enchanting table takes shields, so put it on from a book in the anvil. |
| <img src="docs/images/enchantments/dodge.png" alt="" width="32" height="32" align="absmiddle"> **Dodge** | II | Leggings | 15% chance per level to dodge an attack completely: no damage and no knockback. Never more than 60%, even at levels raised by commands or other mods. |
| <img src="docs/images/enchantments/dropper.png" alt="" width="32" height="32" align="absmiddle"> **Dropper** | II | Chestplates | Mobs that hit you drop some of their loot: string from spiders, bones from skeletons, ender pearls from endermen, blaze powder from blazes, redstone from witches, emeralds from evokers and vindicators, honeycomb from bees, and more. Level II drops extra items. At most once every 10 seconds. Can't be combined with Thorns. |
| <img src="docs/images/enchantments/enduring.png" alt="" width="32" height="32" align="absmiddle"> **Enduring** | I | Anything with durability: tools, weapons, armor, elytra, shields and more | The item never despawns when dropped, and fire, lava, explosions, cacti and lightning don't destroy it. A trident you throw doesn't vanish either. |
| <img src="docs/images/enchantments/explosive_tip.png" alt="" width="32" height="32" align="absmiddle"> **Explosive&nbsp;Tip** | I | Bows, crossbows | Arrows explode where they land, after their normal hit, so Power, Punch, Flame and Freeze still work. Can't be combined with Infinity. |
| <img src="docs/images/enchantments/freeze.png" alt="" width="32" height="32" align="absmiddle"> **Freeze** | I | Bows, crossbows | Arrows root their target for 5 seconds, covered in frost (for show: no freezing damage), at most once every 10 seconds per target. Bosses are immune. |
| <img src="docs/images/enchantments/magic_protection.png" alt="" width="32" height="32" align="absmiddle"> **Magic&nbsp;Protection** | IV | Armor | Reduces magic damage (potions, poison, evoker fangs, guardian beams, dragon's breath) by 10% per level, adding up across pieces to the vanilla 80% cap. Can't be combined with the other protection enchantments, except Feather Falling. |
| <img src="docs/images/enchantments/paralysis.png" alt="" width="32" height="32" align="absmiddle"> **Paralysis** | I | Swords, tridents | Melee hits and thrown tridents root the target for 1.5 seconds, at most once every 5 seconds per target. Bosses are immune. |
| <img src="docs/images/enchantments/reflection.png" alt="" width="32" height="32" align="absmiddle"> **Reflection** | II | Armor | Sends 25% of the damage you take per level back at the attacker and heals you for the same amount. Uses your highest level; pieces don't stack. Never more than 75%. |
| <img src="docs/images/enchantments/scared.png" alt="" width="32" height="32" align="absmiddle"> **Scared** | II | Leggings | Getting attacked gives you Speed I / II for 8 seconds. |
| <img src="docs/images/enchantments/sense.png" alt="" width="32" height="32" align="absmiddle"> **Sense** | II | Helmets | A mob that starts hunting you glows for 3 / 6 seconds, so you see it coming through walls. Other players see the glow too. |
| <img src="docs/images/enchantments/sickle.png" alt="" width="32" height="32" align="absmiddle"> **Sickle** | III | Hoes | Harvesting a crop also harvests every fully grown crop around it (3×3 / 5×5 / 7×7), nether wart, cocoa and sweet berries included, and replants them with a seed from their drops. Unripe crops are left alone and Fortune applies to all of them. |
| <img src="docs/images/enchantments/smelting.png" alt="" width="32" height="32" align="absmiddle"> **Smelting** | I | Pickaxes, shovels | Blocks drop their items already smelted: ingots from ores, glass from sand. It uses the game's smelting recipes, so modded ores work, and Fortune still applies. Only for blocks the tool is made for, and it gives no furnace experience. Can't be combined with Silk Touch or Curse of Midas. |
| <img src="docs/images/enchantments/surefooted.png" alt="" width="32" height="32" align="absmiddle"> **Surefooted** | II | Boots | Paralysis and Freeze hold you 25% / 50% shorter, and cobwebs, berry bushes and powder snow slow you down 25% / 50% less. |
| <img src="docs/images/enchantments/timber.png" alt="" width="32" height="32" align="absmiddle"> **Timber** | I | Axes | Chopping a log fells the rest of the tree, or the stem of a huge Nether fungus, up to 128 logs. Every log costs durability. Only trees with leaves that grew there and upright fungus stems on nylium or netherrack fall, so log cabins are safe. Sneak to chop a single log. |

<img src="docs/images/headers/curses.gif" alt="Curses" width="100%">

| Curse | Max | Goes on | What it does |
|---|:-:|---|---|
| <img src="docs/images/enchantments/butterfingers.png" alt="" width="32" height="32" align="absmiddle"> **Curse&nbsp;of&nbsp;Butterfingers** | I | Tools, swords, tridents | Every hit and every block you mine has a 1% chance to make you drop the item. Nasty together with Curse of Detonation. |
| <img src="docs/images/enchantments/detonation.png" alt="" width="32" height="32" align="absmiddle"> **Curse&nbsp;of&nbsp;Detonation** | III | Tools, swords, tridents | When the item despawns on the ground, or as a thrown trident stuck in a block, it explodes. Higher levels make a bigger blast, which only breaks blocks when `mobGriefing` is on (and the config allows it). Can't be combined with Enduring. |
| <img src="docs/images/enchantments/fading.png" alt="" width="32" height="32" align="absmiddle"> **Curse&nbsp;of&nbsp;Fading** | II | Swords, axes, tridents | Whatever you hit, in melee or with a thrown trident, turns invisible for 2 / 4 seconds. |
| <img src="docs/images/enchantments/ignition.png" alt="" width="32" height="32" align="absmiddle"> **Curse&nbsp;of&nbsp;Ignition** | III | Armor | When you are attacked, you and the attacker both catch fire for 2 / 3 / 4 seconds. Can't be combined with Fire Protection. |
| <img src="docs/images/enchantments/midas.png" alt="" width="32" height="32" align="absmiddle"> **Curse&nbsp;of&nbsp;Midas** | I | Pickaxes | Every block you mine drops a single gold nugget instead of its normal drops. Blocks whose drop remembers something, such as a filled shulker box, a named block or a modded backpack, drop normally. |
| <img src="docs/images/enchantments/notoriety.png" alt="" width="32" height="32" align="absmiddle"> **Curse&nbsp;of&nbsp;Notoriety** | I | Helmets | Mobs notice you from 50% farther away and keep hunting you that far. Piglins, hoglins and other mobs that only look around in a fixed area still don't see past it. |
| <img src="docs/images/enchantments/rusting.png" alt="" width="32" height="32" align="absmiddle"> **Curse&nbsp;of&nbsp;Rusting** | I | Anything with durability | While equipped, the item loses durability every 10 seconds. |
| <img src="docs/images/enchantments/weighing.png" alt="" width="32" height="32" align="absmiddle"> **Curse&nbsp;of&nbsp;Weighing** | I | Boots | You move 15% slower while wearing them. |

On Minecraft 26.1 and newer, everything that goes on swords also goes on spears.

**Rooted.** Paralysis and Freeze root their target: it can't walk, jump, fly, swim, glide or be
knocked back, but it still falls, and drinking milk doesn't end it early. A mount is rooted with its
rider, and a boat or minecart stays put. Bits of earth and roots around the feet show who is rooted.

**Mob and villager gear.** Mobs never spawn with Dodge, Explosive Tip, Freeze or Paralysis, and
villagers don't sell gear that has them. They still come from the enchanting table, loot and
enchanted books.

<img src="docs/images/headers/whats_new.gif" alt="What's new" width="100%">

**1.16.0** adds to Deflection and fixes Curse of Butterfingers on every long-term support version.
Deflection also sends shulker bullets back: they home in on the shulker that shot them and hurt it
even while it is closed. When Curse of Butterfingers makes you drop an item, it no longer seems to
stay in your hand. See the
[changelog](CHANGELOG.md#1160) for details.

**1.15.0** brings better loot on every long-term support version. The Ender Dragon's head now drops at
your feet instead of falling into the void or the exit portal, and Dropper has loot for llamas, pandas,
dolphins, pufferfish and bees, and on 26.1 and newer for creakings and zombie nautiluses. See the
[changelog](CHANGELOG.md#1150) for details.

**1.14.0** adds to two enchantments on every long-term support version, both handy in the Nether.
Deflection also sends back the fireballs of ghasts and blazes and the skulls of withers, instead of
letting them explode on your shield, and Timber also fells huge crimson and warped fungi. See the
[changelog](CHANGELOG.md#1140) for details.

**1.13.0** adds to two enchantments on every long-term support version. Enduring goes on everything with
durability, so your elytra, shield or fishing rod can survive a fall into lava too, and Sickle also
harvests and replants sweet berry bushes. Sickle also stops when the hoe breaks, instead of
harvesting the rest of the cocoa by hand. See the
[changelog](CHANGELOG.md#1130) for details.

**1.12.2** fixes three bugs on every long-term support version. A thrown Enduring trident no longer
vanishes after a minute stuck in a block, a trident with Curse of Detonation explodes when it does,
and Explosive Tip arrows set off target blocks. See the [changelog](CHANGELOG.md#1122) for details.

**1.12.1** fixes bugs on every long-term support version. Paralysis and Freeze also hold the boat or
minecart their target rides, Curse of Detonation no longer explodes on you when `/give` hands you a
cursed item, and an attacker with nothing to drop no longer uses up Dropper's cooldown. See the
[changelog](CHANGELOG.md#1121) for details.

**1.12.0** adds seven enchantments for every long-term support version. Smelting smelts what you
mine, Timber fells whole trees, Deflection sends blocked arrows back, Sense shows you the mobs that
hunt you, and Surefooted is the first answer to Paralysis and Freeze. Curse of Butterfingers makes
you drop things and Curse of Notoriety draws mobs from farther away. Sickle now goes up to level III
(7×7), Enduring items survive explosions and cacti, Dropper has loot for illagers, shulkers, wardens
and more, and on 1.20.1 Paralysis and Curse of Fading also work on sweep attacks. See the
[changelog](CHANGELOG.md#1120) for details.

**1.11.1** fixes bugs on every long-term support version. Explosive Tip arrows explode where they
land instead of up to 3 blocks short, and no longer destroy the loot and experience of what they
kill. Scared triggers on every attack, including explosions and potions, and Reflection works for
mobs that wear it. On 1.20.1, Paralysis and Curse of Fading no longer work from the off-hand or
through arrows, and Curse of Weighing and Curse of Rusting also act on mobs. See the
[changelog](CHANGELOG.md#1111) for details.

**1.11.0** adds a Rooted effect for Paralysis and Freeze that also holds flying mobs, swimmers and
gliders and can't be drunk away with milk. Thrown tridents count for Beheading, Paralysis and Curse
of Fading, and Dropper has loot for blazes, ghasts, guardians, witches, breezes, creepers and
piglins. Mobs no longer spawn with Dodge, Explosive Tip, Freeze or Paralysis, and villagers no
longer sell gear with them. Sickle takes its replant seed from the loot, so it works with mods that
put drops straight into your inventory. On 1.20.1 the strength of every enchantment is a config
option. More mods work out of the box: the bosses of Cataclysm, Bosses of Mass Destruction, Mowzie's
Mobs and Twilight Forest, the spells of Iron's Spells 'n Spellbooks and Ars Nouveau, and
Sophisticated and Traveler's backpacks. See the [changelog](CHANGELOG.md#1110) for details.

**1.10.2** fixes three bugs on every long-term support version. Reflection only heals you when the
damage it sends back lands, Curse of Midas leaves alone blocks whose drop remembers something (a
name, banner patterns, a modded backpack's contents), and Dodge no longer triggers on hits that
would have missed anyway. See the [changelog](CHANGELOG.md#1102) for details.

**1.10.1** brings the mod to Minecraft 26.4.1 on Fabric, Forge and NeoForge. The 26.4 files now
cover both 26.4 and 26.4.1. Nothing else changes, so the other versions stay on 1.10.0.

**1.10.0** evens out the strongest combinations and makes the mod easier to tune. Explosive Tip no
longer goes with Infinity, Magic Protection no longer stacks with the other protection enchantments,
Paralysis and Freeze root the same target at most once every 5 and 10 seconds, and Dropper drops
loot at most once every 10 seconds. Sickle replants what it harvests, Enduring items survive fire
and lava, and Freeze covers its target in frost. On 1.21.1 and 26.x the strengths of the enchantments moved into the
enchantment files, so data packs can change them, and a server config can stop the explosions from
breaking blocks. See the [changelog](CHANGELOG.md#1100) for the full list.

**1.9.0** is a long-term support release for Minecraft 1.20.1, 1.21.1, 26.1 and 26.4. It opens
the mod up to data packs and other mods: Beheading and Dropper read their drops from one loot table
per mob, Sickle harvests a tag of crops, modded bosses (`#c:bosses`) shrug off Freeze and
Paralysis, and Magic Protection covers spells from magic mods. Curse of Midas no longer deletes
shulker box contents, Explosive Tip arrows hit before they explode, Beheading follows the
`doMobLoot` game rule, Beheading and Berserker work with spears and the mace's smash attack on 26.x,
and Dodge and Reflection are capped. Sickle now breaks crops as the player, so land-claim mods can
protect fields. See the [changelog](CHANGELOG.md#190) for the full list.

**1.8.0** brought the mod to Minecraft 26.1, 26.1.1, 26.1.2, 26.2, 26.3 and 26.4, where the sword
enchantments also go on the new spears.

**1.7.0** brought the mod to Minecraft 1.20.1 and 1.21.1 on Fabric, Forge and NeoForge, and fixed a
long list of bugs from 1.6.1. Beheading and Curse of Weighing finally work, Reflection no longer
stacks to 200%, Dodge only dodges real attacks, and Explosive Tip and Freeze work with every arrow.
See the [changelog](CHANGELOG.md) for everything.

<img src="docs/images/headers/download.gif" alt="Download" width="100%">

Get the mod from [CurseForge](https://www.curseforge.com/minecraft/mc-mods/enchantment-enhancements)
and pick the file for your Minecraft version and loader. You also need:

- [Balm](https://www.curseforge.com/minecraft/mc-mods/balm) for the same Minecraft version and loader.
- [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api), on Fabric only.

Install the mod on the server **and** on every client that joins it.

<img src="docs/images/headers/versions.gif" alt="Supported versions" width="100%">

| Minecraft | Mod version | Fabric | Forge | NeoForge | Java |
|---|---|:-:|:-:|:-:|:-:|
| 26.4, 26.4.1 | **1.16.0 (LTS)** | ✅ | ✅ | ✅ | 25 |
| 26.3 | 1.8.0 (no longer updated) | ✅ | ✅ | ✅ | 25 |
| 26.2 | 1.8.0 (no longer updated) | ✅ | ❌ | ✅ | 25 |
| 26.1.1, 26.1.2 | **1.16.0 (LTS)** | ✅ | ✅ | ✅ | 25 |
| 26.1 | **1.16.0 (LTS)** | ✅ | ❌ | ✅ | 25 |
| 1.21.1 | **1.16.0 (LTS)** | ✅ | ✅ | ✅ | 21 |
| 1.20.1 | **1.16.0 (LTS)** | ✅ | ✅ | ❌ | 17 |
| 1.19.4 | 1.6.1 (no longer updated) | ❌ | ✅ | ❌ | 17 |

**LTS** (long-term support) versions get every new release: features, fixes and compatibility
work. They are 1.20.1, 1.21.1, 26.1 (with 26.1.1 and 26.1.2) and 26.4 (with 26.4.1). On 26.2 or
26.3, 1.8.0 keeps working, but move to 26.4 for anything newer.

NeoForge for 1.20.1 and Forge for 26.2 aren't supported because Balm has no build for them. Forge
for 26.1 isn't supported either: Balm's last build for it fails to start, and later ones need
26.1.1. The 26.1 files work on 26.1, 26.1.1 and 26.1.2 (on Forge, 26.1.1 and 26.1.2), and the 26.4
files on 26.4 and 26.4.1.

<img src="docs/images/headers/data_packs.gif" alt="Data packs and mods" width="100%">

<a id="data-packs-and-mods"></a>
Everything the mod decides about other mods' content comes from loot tables and tags, so a data pack
(or a mod's own data) can change it. Paths below use the 1.21.1 and 26.x folder names; on 1.20.1
they are plural (`loot_tables`, `tags/blocks`, `tags/entity_types`, `tags/items`).

**Beheading and Dropper loot tables.** Each mob has its own table:

```text
data/enchantment_enhancements/loot_table/beheading/<namespace>/<mob>.json   rolled when a Beheading weapon kills the mob
data/enchantment_enhancements/loot_table/dropper/<namespace>/<mob>.json     rolled when the mob hits a Dropper chestplate
```

A mob without a table of its own uses the one of the vanilla mob it is built on, so a modded
zombie drops zombie heads. To give a modded mob a head, add a table like this
(`beheading/examplemod/ghoul.json`):

```json
{
  "type": "minecraft:entity",
  "pools": [
    {
      "rolls": 1,
      "entries": [{ "type": "minecraft:item", "name": "examplemod:ghoul_head" }],
      "conditions": [
        {
          "condition": "minecraft:random_chance_with_enchanted_bonus",
          "enchantment": "enchantment_enhancements:beheading",
          "unenchanted_chance": 0.0,
          "enchanted_chance": { "type": "minecraft:linear", "base": 0.2, "per_level_above_first": 0.2 }
        }
      ]
    }
  ]
}
```

That is the 1.21.1 and 26.1 format. 26.4 writes conditions as `"condition": { "type": ... }`, and
1.20.1 uses a `minecraft:generic` table with a `minecraft:table_bonus` condition
(`"chances": [0.0, 0.2, 0.4, 0.6]`). [`tools/mob_loot.py`](tools/mob_loot.py) writes the vanilla
mobs' tables in each version's format, so the mod's own tables are the easiest place to copy from.
Heads only drop when the `doMobLoot` game rule is on.

**Tags** (all in the `enchantment_enhancements` namespace):

| Tag | Type | What it does | Holds by default |
|---|---|---|---|
| `sickle_crops` | Blocks | Extra crops Sickle harvests, once their `age` property is at its highest. Crops built on vanilla's crop block are harvested anyway. | Nether wart, cocoa, sweet berry bushes |
| `sickle_ignores` | Blocks | Crops Sickle never harvests or replants, even when they are built on vanilla's crop block. | Farmer's Delight's tomato vines |
| `fungus_caps` | Blocks | What the cap of a huge fungus is made of, by which Timber recognises one. | Nether wart blocks, warped wart blocks, shroomlights |
| `midas_immune` | Blocks | Blocks Curse of Midas leaves alone. A block whose drop carries data of its own, such as a filled shulker box, a name or a modded backpack's contents, is always left alone. | All shulker boxes, Sophisticated Backpacks, Traveler's Backpack |
| `immune_to_rooting` | Entity types | Mobs Freeze and Paralysis can't root. A rooted rider's mount or vehicle in this tag isn't held either. | Ender Dragon, Wither, `#c:bosses`, `#forge:bosses`, `#twilightforest:bosses`, and the bosses of L_Ender's Cataclysm, Bosses of Mass Destruction and Mowzie's Mobs |
| `is_magic` | Damage types | Damage Magic Protection reduces. | Magic, indirect magic, dragon's breath, `#neoforge:is_magic`, `#c:is_magic`, and the spells of Iron's Spells 'n Spellbooks and Ars Nouveau |
| `bypasses_magic_protection` | Damage types | Damage Magic Protection never reduces, even when it is in `is_magic`. | Thorns, Wither effect, wither skulls |
| `enchantable/...` | Items | Which items take which enchantments. | Vanilla's item tags, plus `c:` and `forge:` weapon tags on 1.20.1 |
| `not_on_mob_or_traded_gear` | Enchantments (1.20.1 only) | Enchantments mobs never spawn with and villagers never put on the gear they sell. The enchanting table, loot and enchanted books still have them. | Dodge, Explosive Tip, Freeze, Paralysis |

Entries for other mods are optional, so they do nothing when the mod isn't installed.

**Trees.** Timber takes blocks in `#minecraft:logs` that touch, diagonals included, and are of the
same wood (`x_log` and `x_wood` count as one). The top of the tree must touch at least three blocks
in `#minecraft:leaves` whose `persistent` property is `false`, as leaves that grew are and leaves
that a player placed aren't. Modded trees that follow these rules, as nearly all do, work without
data.

Huge Nether fungi have no such leaves, so other rules tell them from a building. The stem has to be
upright, at most 3 blocks wide and deep, and stand on `#minecraft:nylium` or netherrack, which nylium
turns into under a stem. Its top must touch at least three blocks in `fungus_caps`. Only the stem falls;
the cap stays.

**Mob and villager gear** (1.21.1 and 26.x). Vanilla's enchantment tags decide this:
`#minecraft:on_mob_spawn_equipment` and `#minecraft:on_traded_equipment` hold
`#minecraft:non_treasure`, and Dodge, Explosive Tip, Freeze and Paralysis are left out of it. They
are listed in `#minecraft:in_enchanting_table`, `#minecraft:on_random_loot` and
`#minecraft:tradeable` instead. To let mobs spawn with them again, add them to
`#minecraft:on_mob_spawn_equipment`.

`#neoforge:is_magic` is where magic mods on NeoForge put their spells. It also holds Thorns, poison
and the Wither effect, which is why `bypasses_magic_protection` exists.

**Item tags.** On 1.21.1 and 26.x each enchantment's `supported_items` is an item tag, as in
vanilla. On 1.20.1 the mod checks these item tags too: `enchantable/melee_weapon`,
`sword_or_trident`, `tool_or_melee`, `ranged_weapon`, `gear`, `pickaxe`, `pickaxe_or_shovel`, `axe`,
`hoe` and `shield`. Put a modded item in one and it takes the matching enchantments in the anvil and
at the enchanting table.

**Enchantment strengths** (1.21.1 and 26.x). Each enchantment's file in
`data/enchantment_enhancements/enchantment/` holds its numbers, in the mod's own effect components
next to vanilla's. They take level-based values (`minecraft:linear`, `minecraft:clamped`, ...) like
vanilla's, and the list components also take `requirements`. To make Dodge 10% per level, capped at
40%, override `dodge.json` and change its component:

```json
"effects": {
  "enchantment_enhancements:dodge_chance": [
    {
      "effect": {
        "type": "minecraft:add",
        "value": {
          "type": "minecraft:clamped",
          "value": { "type": "minecraft:linear", "base": 0.1, "per_level_above_first": 0.1 },
          "min": 0.0,
          "max": 0.4
        }
      }
    }
  ]
}
```

| Component | Used by | What it holds |
|---|---|---|
| `enchantment_enhancements:dodge_chance` | Dodge | Chance (0 to 1) to dodge an attack from an entity, as a value effect. Adds up across the items worn. |
| `enchantment_enhancements:damage_reflection` | Reflection | Share (0 to 1) of the damage sent back and healed, as a value effect. The best item counts. |
| `enchantment_enhancements:low_health_damage` | Berserker | `health_threshold` (share of max health, default 0.5) and `damage`, a value effect on a player's melee damage while their health is at or below it. |
| `enchantment_enhancements:attacker_drops` | Dropper | `cooldown` in seconds (level-based) before the wearer's attackers drop loot again. It starts when something drops. The drops come from the Dropper loot tables. |
| `enchantment_enhancements:when_attacked` | Scared | An entity effect, such as `minecraft:apply_mob_effect`, on the wearer whenever an entity hurts it. `minecraft:post_attack` only covers melee hits and projectiles; this also covers explosions, potions and beams. |
| `enchantment_enhancements:projectile_explosion` | Explosive Tip | `power` (level-based) of the explosion when an arrow fired by the weapon lands. |
| `enchantment_enhancements:despawn_explosion` | Curse of Detonation | `power` (level-based) of the explosion when the item, or a thrown trident, despawns. |
| `enchantment_enhancements:crop_harvest_radius` | Sickle | How many blocks around the broken crop are harvested, at most 8. |
| `enchantment_enhancements:max_felled_logs` | Timber | How many logs fall at most, the chopped one included. |
| `enchantment_enhancements:arrow_deflection` | Deflection | Share (0 to 1) of its speed a blocked arrow, fireball or shulker bullet keeps when it flies back. |
| `enchantment_enhancements:reveal_hunters` | Sense | How many seconds a mob glows when it starts hunting the wearer. |
| `enchantment_enhancements:root_resistance` | Surefooted | Share (0 to 1) taken off the time Paralysis and Freeze root the wearer. |
| `enchantment_enhancements:stuck_resistance` | Surefooted | Share (0 to 1) taken off the slowdown of cobwebs, berry bushes and the like. |
| `enchantment_enhancements:drop_chance` | Curse of Butterfingers | Chance (0 to 1) to drop the item on each hit or mined block. |
| `enchantment_enhancements:extra_detection_range` | Curse of Notoriety | How much farther away mobs notice the wearer: 0.5 is 50%. |

The last eight hold a single level-based value, so a plain number works too:
`"enchantment_enhancements:max_felled_logs": 64`. Smelting has no numbers of its own.

Paralysis and Freeze use the `enchantment_enhancements:root` entity effect in `minecraft:post_attack`:
`duration` and `cooldown` in seconds (level-based; the cooldown defaults to 0) and `frost` (`true`
for Freeze's frost). The cooldown is per target and counts from the last time Paralysis or Freeze
rooted it, so the two can't be chained into a lock either. Any requirement vanilla allows works here too; for example,
a `minecraft:random_chance` requirement makes Paralysis trigger only some of the time. On 1.20.1
these numbers are config options (see below).

**Rooted.** Paralysis and Freeze give the `enchantment_enhancements:rooted` effect. It sets walking
and flying speed to zero and stops everything else that moves an entity on its own: jumping,
swimming, gliding, knockback, water currents and mobs that steer themselves, such as phantoms. The
entity still falls, and pistons and teleports still move it. Milk doesn't end it early. When the
target rides something, its mount is rooted too, unless the mount is in `immune_to_rooting`. A boat,
minecart or other vehicle can't move sideways while its first rider is rooted, with the same exception.

**Config.** `config/enchantment_enhancements-common.toml` is made the first time the game or server
starts. Every option defaults to the mod's normal behaviour.

| Option | Default | What it does |
|---|:-:|---|
| `explosionsBreakBlocks` | `true` | When `false`, Explosive Tip arrows and Curse of Detonation still hurt entities but never break blocks, whatever the two options below say. |
| `explosiveTipBreaksBlocks` | `true` | Whether Explosive Tip arrows break blocks. Players' arrows break blocks like TNT; mobs' arrows follow `mobGriefing`. |
| `detonationBreaksBlocks` | `true` | Whether Curse of Detonation breaks blocks. Follows `mobGriefing`. |

On 1.20.1, where the enchantment files can't hold them, the strengths are options too. Times are in
ticks (20 ticks = 1 second).

| Option (1.20.1) | Default | What it does |
|---|:-:|---|
| `dodgeChancePerLevel`, `dodgeMaxChance` | `15`, `60` | Dodge's chance in percent per level, and its cap. |
| `reflectionPercentPerLevel`, `reflectionMaxPercent` | `25`, `75` | Reflection's share of the damage in percent per level, and its cap. |
| `berserkerBaseMultiplier`, `berserkerMultiplierPerLevel` | `0.9`, `0.3` | Berserker's damage multiplier: base plus per level times the level. |
| `scaredSpeedTicks` | `160` | How long Scared's Speed lasts. |
| `freezeTicks`, `freezeCooldownTicks` | `100`, `200` | How long Freeze roots, and how long until it can root the same target again. |
| `paralysisTicks`, `paralysisCooldownTicks` | `30`, `100` | How long Paralysis roots, and how long until it can root the same target again. |
| `dropperCooldownTicks` | `200` | How long after Dropper makes an attacker drop loot until it can again. |
| `explosiveTipPower` | `2.0` | Explosion power of Explosive Tip arrows (a creeper is 3, TNT is 4; at most 16). |
| `detonationBasePower`, `detonationPowerPerLevel` | `1.0`, `1.0` | Curse of Detonation's explosion power: base plus per level times the level (at most 16). |
| `fadingTicksPerLevel` | `40` | How long Curse of Fading's invisibility lasts, per level. |
| `rustingIntervalTicks`, `rustingDamage` | `200`, `1` | How often Curse of Rusting wears down equipped items, and by how much. |
| `weighingSlowdownPercent` | `15` | How much slower Curse of Weighing makes you, in percent. |
| `sickleRadiusPerLevel` | `1` | How many blocks around the broken crop Sickle harvests, per level (at most 8). |
| `timberMaxLogs` | `128` | How many logs Timber fells at most, the chopped one included. |
| `deflectionSpeedPercentPerLevel` | `50` | How much of its speed a deflected arrow, fireball or shulker bullet keeps, in percent per level (at most 100). |
| `senseGlowTicksPerLevel` | `60` | How long Sense makes a hunting mob glow, per level. |
| `surefootedRootReductionPercentPerLevel` | `25` | How much shorter Surefooted makes roots, in percent per level. |
| `butterfingersDropChancePercent` | `1.0` | Curse of Butterfingers' chance to drop the item on each hit or mined block, in percent. |
| `notorietyDetectionRangePercent` | `50` | How much farther away Curse of Notoriety lets mobs notice the wearer, in percent. |

**Protection mods.** Sickle breaks each extra crop as the player, and Timber each extra log, through
the same code as breaking it by hand, so land-claim and protection mods that stop players from
breaking blocks also stop them. The seed Sickle replants with comes out of that crop's own loot,
before anything drops, so it also replants when a mod puts the drops straight into your inventory.
Curse of Detonation, and Explosive Tip arrows shot by mobs, follow the `mobGriefing` rule. A
Detonation blast counts as caused by the player who dropped the item.

**Translations.** All of the mod's text is in `assets/enchantment_enhancements/lang/en_us.json`,
which is the same file in every version folder (`1.20.1`, `1.21.1` and `26.x`, under
`common/src/main/resources`). To add a language, copy it to the language's code (`de_de.json`,
`pt_br.json`, ...), translate the values, keep the keys, and open a pull request with the file in
all three folders.

<img src="docs/images/headers/building.gif" alt="Building" width="100%">

Each build uses the MultiLoader layout: shared code lives in `common`, and `fabric`, `forge` and
`neoforge` add the loader entry points.

```text
1.20.1/   common · fabric · forge              Java 17
1.21.1/   common · fabric · forge · neoforge   Java 21
26.x/     common · fabric · forge · neoforge   Java 25   (26.1 to 26.1.2, and 26.4 to 26.4.1)
tools/    generator for the Beheading and Dropper loot tables
docs/     CurseForge page source and the pixel-art generator
```

The 1.20.1 and 1.21.1 builds need a JDK 21 to run Gradle, plus a JDK 17 installed for 1.20.1. To
build all loaders for one of them and run the Fabric game tests, which cover every enchantment:

```bash
cd 1.21.1
./gradlew build :fabric:runGametest
```

The jars end up in `<loader>/build/libs/`.

`26.x` builds 26.1 and 26.4 from one source tree with [Stonecutter](https://stonecutter.kikugie.dev/).
It needs a JDK 25. Every loader has a Gradle project per Minecraft version, so tasks name both:

```bash
cd 26.x
./gradlew :fabric:26.4:build :forge:26.4:build :neoforge:26.4:build :fabric:26.4:runGametest
```

The jars end up in `<loader>/versions/<minecraft>/build/libs/`. Code that differs between versions
sits behind comments such as `//? if >=26.4 {`. The sources in git are switched to 26.4; to work on
26.1 in an IDE, run `./gradlew "Set active project to 26.1"`, and switch back to 26.4 before you
commit. The dependencies of each version are in `26.x/minecraft/<version>.properties`.

The Beheading and Dropper loot tables are generated: change `tools/mob_loot.py` and run
`python3 tools/mob_loot.py` from the repository root.

CI builds every version, runs the Fabric game tests and starts a game test server on Forge and
NeoForge, which fails if a mixin no longer applies there.

All artwork is drawn by `docs/art/generate.py` (needs Pillow). Run `python3 docs/art/generate.py`
after changing it to refresh `docs/images/` and the in-game mod icon.

The banner and the section headers are GIFs. Next to each of them is a PNG of its first frame. Don't
delete those, because older versions of the CurseForge page load them.

### Publishing

Releases go to CurseForge through the **Publish** GitHub Actions workflow, which runs
`./gradlew publishMods` for every Minecraft version and loader, uses the matching `## [x.y.z]`
section of [CHANGELOG.md](CHANGELOG.md) as the release notes and attaches the jars to the GitHub
release.

1. Add the repository secret `CURSEFORGE_TOKEN` (a CurseForge API token). Without it, the workflow
   only does a dry run.
2. Bump `mod_version` in every version's `gradle.properties` and add a section for it to `CHANGELOG.md`.
3. Publish a GitHub release whose tag is the new version (`1.10.0` or `v1.10.0`), or run the workflow
   by hand from the Actions tab.

The mod page text lives in [`docs/curseforge.html`](docs/curseforge.html). CurseForge has no API for
descriptions, so paste that file into the description editor's source view.

<img src="docs/images/headers/license.gif" alt="License" width="100%">

Enchantment Enhancements is licensed under the [MIT License](LICENSE).
