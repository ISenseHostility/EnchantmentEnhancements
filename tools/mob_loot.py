#!/usr/bin/env python3
"""Writes the Beheading and Dropper loot tables for every supported Minecraft version.

Beheading and Dropper read their drops from one loot table per mob, so data packs and other mods
can change them, or add tables for any mob:

  data/enchantment_enhancements/loot_table/beheading/<namespace>/<mob>.json
      Rolled when a player kills the mob with a Beheading weapon.
  data/enchantment_enhancements/loot_table/dropper/<namespace>/<mob>.json
      Rolled when the mob hits someone wearing a Dropper chestplate.

(On 1.20.1 the folder is "loot_tables".) This script writes the tables for the vanilla mobs.
Minecraft changed the loot table format over the years, so each version gets its own copy in the
format it reads. Run it from the repository root after changing a table:

  python3 tools/mob_loot.py
"""

import json
import shutil
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent

BEHEADING = "enchantment_enhancements:beheading"
DROPPER = "enchantment_enhancements:dropper"

# Mobs that only exist from a given version on.
ADDED_IN = {
    "bogged": "1.21.1",
    "breeze": "1.21.1",
    "parched": "26.1",
    "creaking": "26.1",
    "zombie_nautilus": "26.1",
    "frostbite": "26.4",
}

# Beheading: (mobs, head, chance at level I, extra chance per level). 20% per level for most mobs.
HEADS = [
    (["player"], "minecraft:player_head", 0.2, 0.2),
    (["wither_skeleton"], "minecraft:wither_skeleton_skull", 0.03, 0.03),
    (["skeleton", "stray", "bogged", "parched"], "minecraft:skeleton_skull", 0.2, 0.2),
    (["zombified_piglin", "piglin", "piglin_brute"], "minecraft:piglin_head", 0.2, 0.2),
    (["zombie", "husk", "drowned", "zombie_villager", "frostbite"], "minecraft:zombie_head", 0.2, 0.2),
    (["creeper"], "minecraft:creeper_head", 0.2, 0.2),
    (["ender_dragon"], "minecraft:dragon_head", 0.5, 0.25),
]

# Dropper: (mobs, items at every level, extra items from level II on).
DROPS = [
    (["zombified_piglin"], ["minecraft:rotten_flesh"], ["minecraft:gold_nugget"]),
    (["zombie", "husk", "drowned", "zombie_villager", "frostbite"], ["minecraft:rotten_flesh"], []),
    (["zoglin"], ["minecraft:rotten_flesh"], ["minecraft:leather"]),
    (["spider", "cave_spider"], ["minecraft:string"], ["minecraft:spider_eye"]),
    (["wither_skeleton"], [], ["minecraft:coal"]),
    (["skeleton", "stray", "bogged", "parched"], ["minecraft:bone"], ["minecraft:arrow"]),
    (["enderman"], ["minecraft:ender_pearl"], []),
    (["magma_cube"], ["minecraft:magma_cream"], []),
    (["slime"], ["minecraft:slime_ball"], []),
    (["iron_golem"], ["minecraft:poppy"], ["minecraft:iron_ingot"]),
    (["polar_bear"], ["minecraft:cod"], []),
    (["hoglin"], ["minecraft:porkchop"], ["minecraft:leather"]),
    (["phantom"], ["minecraft:phantom_membrane"], []),
    (["blaze"], ["minecraft:blaze_powder"], ["minecraft:blaze_rod"]),
    (["ghast"], ["minecraft:gunpowder"], ["minecraft:ghast_tear"]),
    (["guardian"], ["minecraft:prismarine_shard"], ["minecraft:prismarine_crystals"]),
    (["witch"], ["minecraft:redstone"], ["minecraft:glowstone_dust"]),
    (["breeze"], ["minecraft:wind_charge"], ["minecraft:breeze_rod"]),
    (["creeper"], ["minecraft:gunpowder"], []),
    (["piglin"], ["minecraft:gold_nugget"], []),
    (["shulker"], [], ["minecraft:shulker_shell"]),
    (["pillager"], ["minecraft:arrow"], []),
    (["vindicator"], ["minecraft:emerald"], []),
    (["evoker"], ["minecraft:emerald"], []),
    (["ravager"], ["minecraft:leather"], ["minecraft:saddle"]),
    (["silverfish"], ["minecraft:cobblestone"], ["minecraft:iron_nugget"]),
    (["endermite"], ["minecraft:chorus_fruit"], ["minecraft:ender_pearl"]),
    (["warden"], ["minecraft:sculk"], ["minecraft:sculk_catalyst"]),
    (["creaking"], ["minecraft:resin_clump"], []),
    (["zombie_nautilus"], ["minecraft:rotten_flesh"], []),
    (["llama", "trader_llama"], ["minecraft:leather"], []),
    (["panda"], ["minecraft:bamboo"], []),
    (["dolphin"], ["minecraft:cod"], []),
    (["pufferfish"], ["minecraft:pufferfish"], ["minecraft:bone_meal"]),
    (["bee"], ["minecraft:honeycomb"], []),
]

# format: "26.4" (single "condition" objects and "modifier" lists), "1.21" (the "conditions" and
# "functions" lists, plus random_chance_with_enchanted_bonus) or "1.20" (no enchanted bonus
# condition, so table_bonus on the "tool", which the mod sets to the weapon).
# dropper_type: the Dropper tables' parameter set. It must allow the "tool" (the chestplate), which
# "minecraft:shearing" only does from 26.1 on.
VERSIONS = {
    "1.20.1": {"resources": "1.20.1/common/src/main/resources", "folder": "loot_tables", "format": "1.20",
               "dropper_type": "minecraft:generic"},
    "1.21.1": {"resources": "1.21.1/common/src/main/resources", "folder": "loot_table", "format": "1.21",
               "dropper_type": "minecraft:generic"},
    "26.1": {"resources": "26.x/common/versions/26.1/src/main/resources", "folder": "loot_table", "format": "1.21",
             "dropper_type": "minecraft:shearing"},
    "26.4": {"resources": "26.x/common/versions/26.4/src/main/resources", "folder": "loot_table", "format": "26.4",
             "dropper_type": "minecraft:shearing"},
}


def version_key(version):
    return tuple(int(part) for part in version.split("."))


def exists_in(mob, version):
    return version_key(version) >= version_key(ADDED_IN.get(mob, "0"))


def condition(fmt, kind, **fields):
    key = "type" if fmt == "26.4" else "condition"
    return {key: kind, **fields}


def with_conditions(fmt, target, conditions):
    if not conditions:
        return target
    if fmt == "26.4":
        target["condition"] = conditions[0] if len(conditions) == 1 else {"type": "minecraft:all_of", "terms": conditions}
    else:
        target["conditions"] = conditions
    return target


def item(fmt, name, functions=()):
    entry = {"type": "minecraft:item", "name": name}
    if functions:
        entry["modifier" if fmt == "26.4" else "functions"] = [
            {("type" if fmt == "26.4" else "function"): kind, **fields} for kind, fields in functions
        ]
    return entry


def table_bonus(fmt, enchantment, chances):
    return condition(fmt, "minecraft:table_bonus", enchantment=enchantment, chances=chances)


def beheading_table(fmt, head, base, per_level):
    functions = [("minecraft:fill_player_head", {"entity": "this"})] if head == "minecraft:player_head" else []
    if fmt == "1.20":
        # Level 0 to V; higher levels use the level V chance.
        chances = [0.0] + [round(min(1.0, base + per_level * level), 4) for level in range(5)]
        chance = table_bonus(fmt, BEHEADING, chances)
        table_type = "minecraft:generic"
    else:
        chance = condition(fmt, "minecraft:random_chance_with_enchanted_bonus", enchantment=BEHEADING,
                           unenchanted_chance=0.0,
                           enchanted_chance={"type": "minecraft:linear", "base": base, "per_level_above_first": per_level})
        table_type = "minecraft:entity"
    pool = with_conditions(fmt, {"rolls": 1, "entries": [item(fmt, head, functions)]}, [chance])
    return {"type": table_type, "pools": [pool]}


def dropper_table(fmt, table_type, always, level_two):
    pools = [{"rolls": 1, "entries": [item(fmt, name)]} for name in always]
    for name in level_two:
        pool = {"rolls": 1, "entries": [item(fmt, name)]}
        pools.append(with_conditions(fmt, pool, [table_bonus(fmt, DROPPER, [0.0, 0.0, 1.0])]))
    return {"type": table_type, "pools": pools}


def write(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def main():
    for version, config in VERSIONS.items():
        base = ROOT / config["resources"] / "data" / "enchantment_enhancements" / config["folder"]
        for kind in ("beheading", "dropper"):
            shutil.rmtree(base / kind, ignore_errors=True)
        fmt = config["format"]
        count = 0
        for mobs, head, chance, per_level in HEADS:
            for mob in mobs:
                if exists_in(mob, version):
                    write(base / "beheading" / "minecraft" / f"{mob}.json", beheading_table(fmt, head, chance, per_level))
                    count += 1
        for mobs, always, level_two in DROPS:
            for mob in mobs:
                if exists_in(mob, version):
                    write(base / "dropper" / "minecraft" / f"{mob}.json", dropper_table(fmt, config["dropper_type"], always, level_two))
                    count += 1
        print(f"{version}: {count} tables in {base.relative_to(ROOT)}")


if __name__ == "__main__":
    main()
