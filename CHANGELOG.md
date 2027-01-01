# Changelog

All notable changes to Enchantment Enhancements. When a version is published, the publishing
workflow copies its section from this file into the CurseForge changelog.

## [1.16.0]

Deflection works against shulkers, and a fix for Curse of Butterfingers, for every LTS version:
Minecraft **1.20.1, 1.21.1, 26.1 (26.1 to 26.1.2) and 26.4 (with 26.4.1)**.

### Added

- **Deflection** also sends back the bullets of shulkers. When you block one, it turns around and homes
  in on the shulker that shot it, at 50% or 100% of its speed. Unlike arrows, bullets also hurt a closed
  shulker, and you get the credit. If that shulker is gone, the bullet just ends on your shield, as
  before.

### Fixed

- **Curse of Butterfingers** dropped the item, but your own game still showed it in your hand until
  something else updated that slot. The slot now empties right away.

## [1.15.0]

Better loot from two enchantments, for every LTS version: Minecraft **1.20.1, 1.21.1, 26.1 (26.1 to
26.1.2) and 26.4 (with 26.4.1)**.

### Added

- **Dropper** loot for more mobs: llamas and trader llamas (leather), pandas (bamboo), dolphins (cod),
  pufferfish (a pufferfish, and bone meal at level II) and bees (honeycomb). On 26.1 and newer also
  creakings (resin clumps) and zombie nautiluses (rotten flesh), which older versions don't have.

### Fixed

- **Beheading** dropped the Ender Dragon's head where the dragon was hit, so it could fall into the
  void or into the exit portal. The head now drops at the feet of whoever killed the dragon.

## [1.14.0]

Two enchantments get better in the Nether, for every LTS version: Minecraft **1.20.1, 1.21.1, 26.1
(26.1 to 26.1.2) and 26.4 (with 26.4.1)**.

### Added

- **Deflection** also sends back the fireballs of ghasts and blazes, and the skulls of withers. When
  you block one, it flies back at whoever shot it, at 50% or 100% of its speed, and hits or explodes
  there instead of on your shield. As with arrows, you get the credit for what it hits. Fireballs that
  you don't block, such as from behind, still hit you.
- **Timber** also fells huge crimson and warped fungi, up to 128 blocks of the stem. The cap stays.
  Only upright stems, at most 3 blocks wide, that stand on nylium or netherrack and have a cap fall, so
  walls, beams and pillars on a floor are safe. For data packs, the blocks of the cap are in the new
  `enchantment_enhancements:fungus_caps` block tag.

## [1.13.0]

More uses for two enchantments, for every LTS version: Minecraft **1.20.1, 1.21.1, 26.1 (26.1 to
26.1.2) and 26.4 (with 26.4.1)**.

### Added

- **Sickle** also harvests sweet berry bushes. As with other crops, only fully grown bushes count,
  Fortune applies, and one berry of each is planted again. For data packs, they are in the
  `enchantment_enhancements:sickle_crops` block tag.

### Changed

- **Enduring** goes on everything with durability, not only tools, weapons and armor. That adds
  elytra, shields, fishing rods, shears, flint and steel and brushes, and most items of other mods
  that wear out. The enchanting table can offer it for fishing rods. For the others, use an enchanted
  book in the anvil.

### Fixed

- **Sickle** kept going when the hoe broke halfway, which can happen with cocoa, as it costs
  durability. The rest was harvested by hand and not replanted. It now stops when the hoe breaks.

## [1.12.2]

A bug-fix release for every LTS version: Minecraft **1.20.1, 1.21.1, 26.1 (26.1 to 26.1.2) and
26.4 (with 26.4.1)**.

### Fixed

- **Enduring** didn't work on a thrown trident: without Loyalty, it still vanished after a minute
  stuck in a block. An Enduring trident now stays where it landed until you pick it up. Tridents
  thrown by drowned, which nobody can pick up, still vanish.
- **Curse of Detonation** did nothing on a thrown trident that vanished that way. It now explodes, as
  the item does when it despawns on the ground.
- **Explosive Tip** arrows skipped what a block does when an arrow hits it. They now set off target
  blocks, for example. You notice it most where explosions don't break blocks, such as with
  `explosiveTipBreaksBlocks` off.

## [1.12.1]

A bug-fix release for every LTS version: Minecraft **1.20.1, 1.21.1, 26.1 (26.1 to 26.1.2) and
26.4 (with 26.4.1)**. Update the server and its players together: the boat fix needs both.

### Changed

- The mod is now licensed under the MIT License.
- New versions are published on CurseForge only, and the homepage link in the mod's details goes there.

### Fixed

- **Paralysis** and **Freeze** didn't stop a target in a boat or minecart, which could just ride
  away. The boat or minecart now stays in place until the root ends. It still floats and falls. In
  a boat, only a target in the front seat counts.
- **Curse of Detonation** exploded on you when you were given a cursed item with the `/give` command.
  The command shows a copy of the item for a moment, and that copy blew up when it vanished.
- **Dropper** started its 10-second cooldown even when the attacker had nothing to drop, such as a
  wolf, another player, or a shulker at level I. The cooldown now only starts when something drops.

## [1.12.0]

Seven new enchantments for every LTS version: Minecraft **1.20.1, 1.21.1, 26.1 (26.1 to 26.1.2) and
26.4 (with 26.4.1)**. Update the server and its players together, as both need to know the new
enchantments. Existing items keep what they have.

### Added

- **Smelting** (pickaxes, shovels): blocks drop their items already smelted. It uses the game's own
  smelting recipes, so ores from other mods and data packs work, and Fortune still applies. Only
  blocks the tool is made for are smelted, and it gives no furnace experience. Can't be combined
  with Silk Touch or Curse of Midas.
- **Timber** (axes): chopping a log fells the rest of the tree, up to 128 logs. Every log costs
  durability and is broken as if you broke it, so protected land stays protected. It only works on
  trees with leaves that grew there, so log cabins are safe. Sneak to chop a single log.
- **Deflection** I and II (shields): arrows you block fly back at whoever shot them, at 50% or 100%
  of their speed. Explosive Tip and Freeze arrows keep their effect. Shields can't go on the
  enchanting table, so it comes from books: from the enchanting table, librarians and loot.
- **Sense** I and II (helmets): a mob that starts hunting you glows for 3 or 6 seconds.
- **Surefooted** I and II (boots): Paralysis and Freeze hold you 25% or 50% shorter, and cobwebs,
  berry bushes and powder snow slow you down less by the same amount.
- **Curse of Butterfingers** (tools, swords, tridents): every hit and every block you mine has a 1%
  chance to make you drop the item.
- **Curse of Notoriety** (helmets): mobs notice you from 50% farther away and keep hunting you that
  far. Mobs that only look around in a fixed area, such as piglins, hoglins and wardens, still don't
  see past it.
- **Dropper** loot for eight more mobs: shulkers (a shulker shell at level II), pillagers (arrows),
  vindicators and evokers (emeralds), ravagers (leather, and a saddle at level II), silverfish
  (cobblestone, and an iron nugget at level II), endermites (chorus fruit, and an ender pearl at
  level II) and wardens (sculk, and a sculk catalyst at level II).
- **Particles** around the feet of whoever is rooted, so you can see it.
- **A sound** of its own for Dodge, with the subtitle "Attack dodged".
- **For data packs**: the numbers of the new enchantments and of Sickle are effect components on
  1.21.1 and newer, and config options on 1.20.1. The README lists them.

### Changed

- **Sickle** goes up to level III: 3×3, 5×5 and 7×7 crops. A hoe that already has Sickle is level I
  and stays at 3×3; combine two in the anvil for the next level.
- **Enduring** items on the ground also survive explosions, cacti and lightning.

### Fixed

- **Paralysis** and **Curse of Fading** on 1.20.1 didn't affect the other mobs a sword's sweep attack
  hits. They do now, as on the other versions.

## [1.11.1]

A bug-fix release for every LTS version: Minecraft **1.20.1, 1.21.1, 26.1 (26.1 to 26.1.2) and
26.4 (with 26.4.1)**. On 1.21.1 and newer, update the server and its players together: Scared uses a
new enchantment effect component that 1.11.0 doesn't know.

### Fixed

- **Explosive Tip** on 1.20.1 and 1.21.1 exploded up to 3 blocks short of what the arrow hit, so a
  fast arrow could miss its target with the blast and hurt the one who shot it. It now explodes where
  the arrow lands.
- **Explosive Tip** arrows that hit a hard block such as obsidian could explode inside it, which
  swallowed the explosion. They now explode just in front of the block, on every version.
- **Explosive Tip** destroyed the loot and experience of whatever the arrow killed. Its explosion no
  longer hurts or blows away dropped items and experience orbs.
- **Paralysis** and **Curse of Fading** on 1.20.1 also worked from the off-hand, and when an arrow
  or fireball hit while its shooter held the weapon. As on the other versions, only melee hits with
  the weapon in the main hand and thrown tridents count now.
- **Scared** on 1.21.1 and newer only triggered on melee hits and projectiles. Every attack counts
  now, as on 1.20.1: also a creeper's explosion, a witch's potion, a guardian's beam or a warden's
  sonic boom. In the enchantment file it moved from `minecraft:post_attack` to the new
  `enchantment_enhancements:when_attacked` component.
- **Reflection** only worked for players, although mobs can spawn with it. It now works for every
  mob that wears it.
- **Curse of Weighing** and **Curse of Rusting** on 1.20.1 only acted on players. They now also act
  on mobs, as on the other versions.

## [1.11.0]

For every long-term support version: Minecraft **1.20.1, 1.21.1, 26.1 (26.1 to 26.1.2) and 26.4
(26.4 and 26.4.1)**.

### Added

- **Rooted**, a new effect from Paralysis and Freeze, replaces the Slowness XXXI they gave before.
  A rooted mob or player can't walk, jump, fly, swim, glide or be knocked back, but still falls.
  It holds phantoms, ghasts and other flying mobs in place, which Slowness never did. Drinking milk
  doesn't end it early. When the target rides something, its mount is rooted too, so it can't ride
  away. It shows in the effect list with its own icon.
- **Thrown tridents** count for Beheading, Paralysis and Curse of Fading, the same as a melee hit
  with the trident.
- **Dropper** loot for more mobs: blazes (blaze powder, and a blaze rod at level II), ghasts
  (gunpowder, ghast tear), guardians (prismarine shards, prismarine crystals), witches (redstone,
  glowstone dust), breezes on 1.21.1 and newer (wind charges, a breeze rod), creepers (gunpowder) and
  piglins (gold nuggets).
- **Config**: `explosiveTipBreaksBlocks` and `detonationBreaksBlocks` choose which explosions break
  blocks. `explosionsBreakBlocks` stays as the switch for both.
- **Config on 1.20.1**: the strengths of the enchantments are options now, as data packs can
  already change them on 1.21.1 and 26.x. That covers Dodge's chance and cap, Reflection's share and
  cap, Berserker's damage, Scared's speed boost, the Paralysis and Freeze durations and cooldowns,
  Dropper's cooldown, the explosion powers of Explosive Tip and Curse of Detonation, Curse of Fading's
  invisibility, Curse of Rusting's interval and damage, and Curse of Weighing's slowdown. Every
  option defaults to the old value.
- **Tag** `enchantment_enhancements:sickle_ignores`: crops Sickle never harvests or replants. It
  holds Farmer's Delight's tomato vines, which are picked by hand.
- **Compatibility** with more mods, through optional tag entries that do nothing without the mod.
  Bosses from L_Ender's Cataclysm, Bosses of Mass Destruction, Mowzie's Mobs and Twilight Forest
  can't be rooted. Magic Protection reduces the spells of Iron's Spells 'n Spellbooks and Ars
  Nouveau. Curse of Midas leaves Sophisticated Backpacks and Traveler's Backpack alone.

### Changed

- Mobs no longer spawn with **Dodge, Explosive Tip, Freeze or Paralysis**, and villagers no longer
  sell gear that has them. A skeleton with a Freeze bow could hold you in place over and over. They
  still come from the enchanting table, loot and enchanted books, the librarians' included. On
  1.21.1 and 26.x they are out of `#minecraft:non_treasure` and listed in `in_enchanting_table`,
  `on_random_loot` and `tradeable` instead; on 1.20.1 the new enchantment tag
  `enchantment_enhancements:not_on_mob_or_traded_gear` keeps them off mob and traded gear.
- **Sickle** takes the seed it replants with out of the crop's loot, before anything drops. It now
  also replants with mods that put drops straight into your inventory. When a crop can't be
  replanted, the seed drops instead of being lost.
- **Dropper** on 1.20.1 reacts to every hit from an attacker, as it does on 1.21.1 and 26.x. That
  includes fireballs, potions and explosions, not only melee hits and arrows.

## [1.10.2]

A bug fix release for every long-term support version: Minecraft **1.20.1, 1.21.1, 26.1 (26.1 to
26.1.2) and 26.4 (26.4 and 26.4.1)**.

### Fixed

- **Reflection** healed you even when the damage it sent back didn't land: when the attacker was
  invulnerable, in creative mode, or dodged it with Dodge. You now only heal when the attacker is hurt.
- **Curse of Midas** turned blocks that remember something into a gold nugget, and lost what they
  remembered: a name, banner patterns, the bees in a nest, or the contents of a modded backpack that
  keeps them elsewhere under an ID. A block whose drop carries data of its own now drops normally,
  like a shulker box. Plain drops, such as cobblestone and ores, still turn into gold.
- **Dodge** triggered on hits that would have missed anyway. For half a second after you are hurt,
  weaker hits do nothing, but Dodge still rolled for them and showed its cloud and sound. It now
  leaves those hits alone; a harder hit in that half second can still be dodged.
- The descriptions of **Enduring** and **Sickle**, which mods such as Enchantment Descriptions show
  in the tooltip, now say that Enduring items don't burn in fire or lava and that Sickle replants.

## [1.10.1]

For Minecraft **26.4 and 26.4.1**. Only the 26.4 files are new: 1.20.1, 1.21.1 and 26.1 stay on
1.10.0, which has the same features.

### Added

- Support for Minecraft 26.4.1 on Fabric, Forge and NeoForge. The 26.4 files are now built and
  tested against 26.4.1 (Fabric API 0.170.0, Forge 68 and NeoForge 26.4.1) and keep working on 26.4
  (Forge 67 and NeoForge 26.4.0). They still need Balm 26.4.0.3 or newer. There are no gameplay
  changes.

## [1.10.0]

For Minecraft **1.20.1, 1.21.1, 26.1 (26.1 to 26.1.2) and 26.4**.

### Added

- **Sickle** replants the crops it harvests. One seed is taken from each crop's drops and planted
  where it grew, so a field stays planted. A crop that drops no seed (in creative mode, or when
  another mod takes the drops) is not replanted.
- **Enduring** items no longer burn in fire or lava when dropped, like netherite.
- **Freeze** covers its target in frost for as long as it is rooted: it shakes, and a frozen player
  sees the frost overlay. The frost is only for show and deals no freezing damage; the target thaws
  as soon as the root ends.
- An optional server config, `config/enchantment_enhancements-common.toml`, made with Balm's config
  system. Its first option, `explosionsBreakBlocks` (default `true`), stops Explosive Tip and Curse
  of Detonation from breaking blocks when set to `false`; the explosions still hurt entities. Without
  changes the mod plays as before.
- On 1.21.1 and 26.x, the strengths of the enchantments moved from the code into the enchantment
  files, so a data pack can change them. New enchantment effect components:
  `enchantment_enhancements:dodge_chance` (Dodge), `damage_reflection` (Reflection),
  `low_health_damage` (Berserker), `attacker_drops` (Dropper's cooldown), `projectile_explosion`
  (Explosive Tip's power) and `despawn_explosion` (Curse of Detonation's power), plus the
  `enchantment_enhancements:root` entity effect that Paralysis and Freeze use, with a duration, a
  cooldown and frost. They take level-based values and requirements like vanilla's components, so a
  data pack can also add a `random_chance` requirement. Beheading's head chances were already set by
  the loot tables.

### Changed

- **Explosive Tip** can no longer be combined with Infinity: one arrow gave endless block-breaking
  explosions.
- **Magic Protection** can no longer be combined with Protection, Blast Protection, Fire Protection or
  Projectile Protection on the same piece, like the vanilla protection enchantments (it is in
  `#minecraft:exclusive_set/armor` on 1.21.1 and 26.x). It still goes with Feather Falling.
- **Paralysis** roots the same target at most once every 5 seconds, so it can no longer stun-lock
  players and mobs. The cooldown is per target, and it starts when the target is rooted.
- **Freeze** freezes the same target at most once every 10 seconds, so after 5 seconds frozen it gets
  at least 5 seconds free. Before, every arrow froze it again. Paralysis and Freeze share the timer:
  each one's cooldown counts from the last time either of them rooted the target, so they can't be
  chained into a lock.
- **Dropper** drops loot at most once every 10 seconds per wearer, so it no longer farms ender
  pearls and other loot on every hit.

### Fixed

- On 1.21.1, the mod now asks for Balm 21.0.59 or newer, the oldest Balm it starts with. It used to
  accept any 21.0.x.

## [1.9.0]

A long-term support (LTS) release for Minecraft **1.20.1, 1.21.1, 26.1 (26.1 to 26.1.2) and 26.4**.
These four versions keep getting updates. 26.2 and 26.3 stay on 1.8.0 and are no longer updated;
the 26.4 files are the ones to move to.

### Added

- Beheading heads and Dropper drops come from one loot table per mob, so data packs and other mods
  can add them for modded mobs or change the vanilla ones:
  `data/enchantment_enhancements/loot_table/beheading/<namespace>/<mob>.json` and
  `data/enchantment_enhancements/loot_table/dropper/<namespace>/<mob>.json` (`loot_tables` on
  1.20.1). A modded mob without a table of its own uses the table of the vanilla mob it is built on,
  so a modded zombie still drops zombie heads.
- Tags for data packs and mod compatibility:
  - `enchantment_enhancements:sickle_crops` (blocks): extra crops Sickle harvests, at the highest
    value of their `age` property. Holds nether wart and cocoa. Crops that extend vanilla's crop
    block were already harvested and still are.
  - `enchantment_enhancements:midas_immune` (blocks): blocks Curse of Midas leaves alone. Holds all
    shulker boxes.
  - `enchantment_enhancements:immune_to_rooting` (entity types): mobs Freeze and Paralysis can't
    hold in place. Holds the Ender Dragon, the Wither, `#c:bosses` and `#forge:bosses`.
  - `enchantment_enhancements:bypasses_magic_protection` (damage types): magic damage Magic
    Protection does not reduce. Holds Thorns and the Wither's damage.
- Magic Protection also covers the damage types in NeoForge's `#neoforge:is_magic` tag (where magic
  mods put their spells) and in `#c:is_magic` if a mod adds it.
- On 1.20.1, item tags decide which items take the mod's enchantments, at the anvil and the
  enchanting table: `enchantment_enhancements:enchantable/melee_weapon`, `sword_or_trident`,
  `tool_or_melee`, `ranged_weapon`, `gear`, `pickaxe` and `hoe`. Besides vanilla's tags they hold
  Fabric's `c:` tags (swords, axes, spears, pickaxes, shovels, hoes, bows) and Forge's
  `forge:tools/` tags (bows, crossbows, tridents), so most modded weapons work without a data pack.
  1.21.1 and 26.x already used item tags.

### Changed

- Dodge's chance is capped at 60% and Reflection at 75% of the damage, even when a data pack,
  command or other mod raises their level.
- Sickle harvests each extra crop as the player, as if they broke it by hand. Land-claim and
  protection mods can now stop it, and the loaders' block break events fire for every crop.
- Curse of Detonation follows the `mobGriefing` game rule: when it is off, the blast no longer
  breaks blocks. The blast counts as caused by whoever dropped the item.
- On 1.21.1 and 26.x, Beheading and Berserker trigger on every damage type in
  `#minecraft:is_player_attack`, which mods can add to.

### Fixed

- **Curse of Midas** deleted the contents of shulker boxes and of any other block that keeps its
  items when broken. Such blocks now drop normally.
- **Explosive Tip** cancelled the arrow's hit, so the arrow dealt no damage and Power, Punch, Flame
  and Freeze did nothing. The arrow now hits first and explodes afterwards.
- **Beheading** ignored the `doMobLoot` game rule. It now only drops heads when the mob drops loot.
- **Beheading** and **Berserker** did nothing with spear attacks and the mace's smash attack on
  26.1 and 26.4.
- **Freeze** and **Paralysis** held bosses in place.

## [1.8.0]

The mod now runs on the Minecraft 26 releases. Nothing changes on 1.20.1 and 1.21.1.

### Added

- Minecraft 26.1, 26.1.1 and 26.1.2 support for Fabric and NeoForge, and for Forge on 26.1.1 and
  26.1.2. Balm does not run on Forge for 26.1 itself.
- Minecraft 26.2 support for Fabric and NeoForge. Balm has no Forge build for 26.2.
- Minecraft 26.3 and 26.4 support for Fabric, Forge and NeoForge.

### Changed

- On 26.1 and newer, every enchantment that goes on swords also goes on spears, both at the
  enchanting table and in the anvil. Paralysis still goes on tridents but not on axes.

## [1.7.0]

The mod has been rebuilt for Minecraft 1.20.1 and 1.21.1 on top of Balm, so one codebase now runs
on Fabric, Forge and NeoForge. Along the way every enchantment was checked and a lot of long-standing
bugs from 1.6.1 were fixed.

### Added

- Minecraft 1.20.1 support for Fabric and Forge.
- Minecraft 1.21.1 support for Fabric, Forge and NeoForge.
- Fabric support (requires Fabric API).
- On 1.21.1 most enchantments are data-driven, so data packs can change their levels, costs,
  weights and items just like vanilla enchantments.
- Beheading drops player heads (with the player's skin) and piglin heads, and works on every
  zombie and skeleton variant.
- Sickle uses Fortune from the hoe and shows block break particles for every harvested crop.

### Fixed

- **Beheading** never dropped a head.
- **Curse of Weighing** never slowed you down. It is now a -15% movement speed modifier that goes
  away as soon as you take the boots off.
- **Dodge**, **Scared**, **Dropper** and **Curse of Weighing** could not be applied to vanilla
  armor in an anvil.
- **Dodge** dodged falling, fire, the void and `/kill`, and a dodged hit still caused knockback and
  invulnerability frames. It now only dodges attacks, and a dodged attack has no effect at all.
- **Reflection** counted every armor piece separately, so four pieces of Reflection II reflected
  200% of the damage. It now uses your highest level, ignores items in your hands, hits the entity
  that attacked you (the shooter, not the arrow) and never reflects Thorns damage.
- **Magic Protection** missed indirect magic (splash and lingering potions, evoker fangs, guardian
  beams) and stacked multiplicatively, even from items held in your hands. It now works like vanilla
  Protection: 10% per level, adding up across armor pieces to the usual 80% cap.
- **Explosive Tip** only worked with plain arrows, ignored the `mobGriefing` rule for mobs and was
  lost when the chunk reloaded. Arrows now remember the bow or crossbow that fired them.
- **Freeze** had the same arrow problems as Explosive Tip.
- **Scared** triggered on any damage, including falling and fire. It now only triggers when you are
  attacked.
- **Fading** applied its invisibility even when the hit was cancelled.
- **Curse of Ignition** could cut an existing, longer fire short.
- **Dropper** made magma cubes drop slime balls as well as magma cream.
- **Sickle** triggered on any block and destroyed unripe crops. It now only triggers when you
  harvest a crop and only harvests fully grown crops.
- **Curse of Midas** turned the drops of blocks that drop nothing into a gold nugget.
- **Curse of Rusting** also ran on the client, could be put on items without durability, and
  items it broke did not play the break animation.
- **Enduring** could only go on weapons. It now goes on tools, weapons and armor, and can no longer
  be combined with Curse of Detonation.
- The enchanting table offered enchantments on items they don't work on (such as Sickle on a sword
  or Curse of Midas on an axe) and put the mod's curses on books.
- Reflection, Dropper and Scared now also trigger when the hit is soaked up by absorption hearts.

### Changed

- Requires [Balm](https://www.curseforge.com/minecraft/mc-mods/balm) on every loader.

## [1.6.1]

Last release for Minecraft 1.19.4 (Forge). No longer updated.
