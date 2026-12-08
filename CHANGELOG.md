# Changelog

## 3.1.0+26.3

- Updated the Minecraft, Fabric, Ice and Fire, Spartan Weaponry, Rampart, and Forge Config API Port versions for 26.3.
- Moved Myrmex damage and lightning swing checks to the 26.3 swing animation API.
- Updated all 270 recipe unlock criteria to the 26.3 advancement format. The recipes and their IDs carry over from 26.2.

## 3.0.0+26.2

- Ported SpartanFire 2.1.0 from Forge 1.20.1 to Minecraft 26.2 Fabric using the Vladeezyy dependency ports.
- Registered all 264 weapon variants and both witherbone components through Fabric and Spartan Weaponry’s current item factories. Kept the original item IDs and creative tab.
- Used Ice and Fire’s current material tiers and repair tags. Preserved the original dragonbone, dragonsteel and Myrmex material traits and tied bow and crossbow effects to the fired projectile’s material.
- Moved the three elemental dragonbone variants’ glint and Legendary Weapon tooltip to 26.2 data components and a client tooltip callback.
- Migrated 270 crafting recipes and their unlocks, weapon and enchantment tags, and model state definitions for ranged, thrown and blocking items. Kept the original textures and 231 Better Combat profiles.
- Filled missing Russian item and trait translations. Retained English and Simplified Chinese localization.
- Added the Java 25 Gradle build, resource validation and a GitHub Actions artifact workflow.
