# Feature parity and inventory

The comparison uses KreloX’s SpartanFire `1.20.1` branch at `f11f9f47b9b4c82d2c04c159170332ac85c6b821`, which identifies itself as version 2.1.0. The 26.3 port builds on the Fabric 26.2 branch and preserves its item and recipe IDs. The [testing report](TESTING.md) records which behaviors have been exercised.

| Upstream feature | Fabric 26.3 implementation |
| --- | --- |
| 264 weapons and two crafting components | Same material and weapon ID matrix, registered as `spartanfire:<material>_<weapon>`. Components remain `witherbone_handle` and `witherbone_pole`. |
| Attack damage, speed, durability, reach, material stats and weapon passives | The 24 Spartan Weaponry factory classes use the corresponding Ice and Fire tiers. Spartan Weaponry supplies weapon-specific stats, modifiers and configurable behavior. |
| Blood and stinger upgrades, base crafting and repair | The same upgrade paths and ingredient counts use the target Ice and Fire material tags. Dragonbone and its three elemental variants repair with dragonbone. Stinger variants repair with chitin of the matching biome. Each dragonsteel set repairs with its own ingot. |
| Material traits | Registered as 11 Spartan Weaponry trait entries and assigned through the corresponding material trait tags. Dragonbone’s base tier has an empty trait tag. |
| Glint and tooltip | Flamed, iced and lightning dragonbone variants always glint and display Ice and Fire’s gold Legendary Weapon line. The client handles tooltip presentation. |
| Arrows, bolts and throwing weapons | Spartan Weaponry handles projectiles, ammunition, flight, pickup, return and item models. The server ties elemental arrow and bolt traits to their material at launch. Thrown weapons use Spartan Weaponry’s hit path. |
| Crafting and progression | Same 270 crafting recipe and advancement IDs. There are 264 weapon recipes and six recipes for the two witherbone components. Weapon recipes use Spartan Weaponry’s Fabric condition for disabled weapon types. |
| Creative inventory | The dedicated tab retains original icon and item ordering. Throwing items use Spartan Weaponry’s creative stack setup. |
| Assets and localization | The 343 original item textures and 794 item models are retained with migrated model references. There are 266 modern item definitions and English, Russian and Simplified Chinese localization. |
| Enchantment and item tags | Includes Spartan Weaponry’s 24 weapon-type tags, vanilla and Spartan enchantable item tags and Ice and Fire repair tag references. |
| Better Combat | Original 231 profiles inherit from Spartan Weaponry base profiles. The original excludes longbows, heavy crossbows and boomerangs from these profiles. |
| Configuration | Spartan Weaponry’s configuration governs weapon types and attributes. Material trait tags can be changed by data packs. There is no separate SpartanFire configuration file. |
| Legacy support libraries | Fabric Loader and Fabric API provide the loader services. Spartan Weaponry provides the API and weapon mechanics formerly used through SpartanToolkit. Rampart provides Ice and Fire’s shared tier and model APIs. |

## Materials

Each material is available for each of the 24 weapon types. Durability and attack bonus below describe the Ice and Fire base material. Final weapon values depend on the Spartan Weaponry archetype and its configuration.

| Material ID | Main craft ingredient or upgrade | Base durability | Base attack bonus | Material traits |
| --- | --- | ---: | ---: | --- |
| `dragon_bone` | Dragonbone | 1660 | +4 | — |
| `flamed_dragon_bone` | Dragonbone weapon + fire dragon blood | 2000 | +5.5 | Flamed I, Ice Dragon Damage Bonus II |
| `iced_dragon_bone` | Dragonbone weapon + ice dragon blood | 2000 | +5.5 | Iced I, Fire Dragon Damage Bonus II |
| `lightning_dragon_bone` | Dragonbone weapon + lightning dragon blood | 2000 | +5.5 | Shocked, Ice Dragon Damage Bonus I, Fire Dragon Damage Bonus I |
| `desert_myrmex_chitin` | Desert Myrmex chitin | 600 | +1 | Non-Arthropod Damage Bonus |
| `desert_myrmex_stinger` | Desert Myrmex chitin weapon + Myrmex stinger | 600 | +1 | Non-Arthropod Damage Bonus, Poisoned |
| `jungle_myrmex_chitin` | Jungle Myrmex chitin | 600 | +1 | Non-Arthropod Damage Bonus |
| `jungle_myrmex_stinger` | Jungle Myrmex chitin weapon + Myrmex stinger | 600 | +1 | Non-Arthropod Damage Bonus, Poisoned |
| `fire_dragonsteel` | Fire dragonsteel ingot | 8000 | +21 | Flamed II |
| `ice_dragonsteel` | Ice dragonsteel ingot | 8000 | +21 | Iced II |
| `lightning_dragonsteel` | Lightning dragonsteel ingot | 8000 | +21 | Shocked |

| Material trait | Original behavior carried forward |
| --- | --- |
| Flamed I and II | Ignition for 5 or 15 seconds and knockback. |
| Iced I and II | Uses Ice and Fire’s frozen effect and applies Slowness III for 10 or 15 seconds. |
| Ice Dragon Damage Bonus I and II | A separate fire damage hit against ice dragons. The level adds 4 or 8 damage points above the 5.5-point elemental baseline. |
| Fire Dragon Damage Bonus I and II | A separate drowning damage hit against fire dragons. The level adds 4 or 8 damage points above the 5.5-point elemental baseline. |
| Shocked | Knockback and Ice and Fire–tagged lightning. The original swing restriction determines when a player attack summons lightning. |
| Non-Arthropod Damage Bonus | Extra damage against non-arthropods and Ice and Fire death worms. |
| Poisoned | Poison III for 10 seconds. |

## Weapon types

These are the pinned Spartan Weaponry release defaults. For a player with normal base attributes, melee damage before traits and enchantments is the weapon base plus the material attack bonus multiplied by the weapon multiplier. The throwing weapons’ rows give their melee stats.

| Weapon ID | Melee base | Material multiplier | Attacks/sec | Spartan Weaponry traits or ranged behavior |
| --- | ---: | ---: | ---: | --- |
| `dagger` | 2.5 | 1 | 2.5 | Throwable, Backstab Damage Bonus |
| `parrying_dagger` | 2.5 | 1 | 2.5 | Melee Block |
| `longsword` | 4.5 | 1.5 | 1.4 | Two-Handed I, Sweep I |
| `katana` | 3.5 | 0.5 | 2 | Two-Handed I, Chest Damage Bonus, Sweep I |
| `saber` | 3.5 | 0.5 | 1.6 | Damage Absorption, Chest Damage Bonus, Sweep I |
| `rapier` | 2 | 0.5 | 2.4 | Damage Absorption, Unarmored Damage Bonus |
| `greatsword` | 4 | 1.5 | 1.4 | Two-Handed II, Reach I, Sweep III |
| `battle_hammer` | 5 | 2 | 0.8 | Enhanced Knockback, Nauseous Blow, Hammer Slam |
| `warhammer` | 4 | 1.5 | 1.1 | Two-Handed I, Armor Piercing |
| `spear` | 5.5 | 0.5 | 1.4 | Reach I |
| `halberd` | 5 | 1.5 | 1.2 | Two-Handed II, Reach I, Shield Breach |
| `pike` | 4 | 1 | 1.4 | Two-Handed I, Reach II |
| `lance` | 4 | 1 | 1 | Reach I, Riding Damage Bonus, Sweep I |
| `longbow` | — | — | — | Draws and fires arrows |
| `heavy_crossbow` | — | — | — | Loads and fires bolts |
| `throwing_knife` | 1.5 | 1 | 2.5 | Throwing Damage Bonus I |
| `tomahawk` | 2 | 1.5 | 0.9 | Throwing Damage Bonus I |
| `javelin` | 1.5 | 1 | 1.2 | Throwing Damage Bonus II |
| `boomerang` | 4 | 1 | 2 | Returning projectile |
| `battleaxe` | 4 | 2 | 1 | Two-Handed I, Versatile (Axe) |
| `flanged_mace` | 3 | 1.5 | 1.2 | Undead Damage Bonus |
| `glaive` | 4 | 1.5 | 1 | Two-Handed I, Reach I, Sweep II |
| `quarterstaff` | 3 | 1.5 | 1.4 | Two-Handed I, Sweep II |
| `scythe` | 5 | 1 | 1 | Head Damage Bonus, Decapitate |

## Version-specific differences

- Base attributes and durability come from the target dependency APIs. Changes to the underlying 26.3 Spartan Weaponry archetypes or Ice and Fire tiers apply to their corresponding SpartanFire variants. Ice and Fire’s separate dragonsteel sword settings govern its own swords.
- Arrow and bolt traits follow the weapon that launched them, even after the player switches hotbar slots. The old upstream toolkit inferred the weapon from the attacker’s held item at impact.
- Weapon, recipe and advancement IDs remain stable. Forge-era tag names and file paths have 26.3 equivalents, so a custom 1.20.1 pack referencing the old tags needs the corresponding tag and format changes.
- The original Forge version required SpartanToolkit for registration and compatibility. The Fabric addon uses Fabric and Spartan Weaponry APIs directly. SpartanCompat was studied for its material registration and ranged bridge, and its separate NeoForge implementation remains independent.
