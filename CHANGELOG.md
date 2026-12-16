# Changelog

All notable changes to Enchantment Enhancements. When a version is published, the publishing
workflow copies its section from this file into the Modrinth and CurseForge changelog.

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

- Requires [Balm](https://modrinth.com/mod/balm) on every loader.
- The mod metadata now lists the GPL-3.0 license used by the source repository.

## [1.6.1]

Last release for Minecraft 1.19.4 (Forge). No longer updated.
