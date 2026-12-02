# Testing and known limitations

The build pins Minecraft 26.2, Fabric Loader 0.19.5, Fabric API 0.161.0+26.2 and the mod versions listed in the [README](../README.md). Resource validation and in-game checks cover different parts of the port.

| Check | Evidence or status |
| --- | --- |
| Upstream feature audit | Static check passed. All 270 crafting recipes and 270 unlock criteria matched the pinned Forge baseline after normalizing formats and translating ingredient tags. The 343 original item textures and the logo are byte-for-byte identical. See [feature parity](FEATURE_PARITY.md). |
| Production compilation | Passed `./gradlew --no-daemon --info --console=plain clean build` with Temurin 25.0.5.1, Gradle 9.8.1 and Fabric Loom 1.18.4. The sandbox required disabling Loom’s Unix socket availability probe locally. The project build uses stock Loom. |
| JAR and resource validation | Passed against the production archive with both Ice and Fire beta.14 and beta.17 archives. The validator checked the full material and weapon matrix, recipes, unlocks, models, textures, tags, localization and Better Combat resources. |
| Dedicated server | Passed with both Ice and Fire beta.14 and beta.17. The production JAR loaded, generated worlds and completed the server checks below. |
| Fabric client and singleplayer | Passed. A graphical client created a singleplayer world and reopened it on the final JAR. It verified all 266 item entries, English names and models, the creative tab’s title and icon, and legendary glint. The first run found the gold tooltip line one position too far down. The final run verified the corrected ordering. |
| Dedicated client connection | Passed. The graphical client joined an offline dedicated server over loopback with Better Combat installed, received its weapon profiles and rebuilt the SpartanFire creative tab with all 266 entries after registry sync. |
| Weapon-type configuration | Passed on a dedicated server. Setting `disable = true` in the `[dagger]` section of Spartan Weaponry’s common config kept all 266 item IDs and removed 11 dagger recipe and unlock pairs. All parrying dagger and witherbone component recipes remained. A datapack reload yielded the same 259 matching recipe and unlock IDs. |
| Recipes, stats and enchantments | Both dedicated configurations passed checks for 266 items and tab entries, durability and repair ingredients, legendary glint, damage and speed on melee variants, pike reach, and representative bow, crossbow, melee and thrown weapon enchantments. All 270 recipes assembled with resolvable ingredients and all unlock advancements loaded. Datapack reload preserved the recipes, tags and enchantments. |
| Material trait edge cases | Four targeted server checks passed on both Ice and Fire versions. Opposite-element dragon hits used 9.5 or 13.5 raw trait damage, Myrmex damage excluded spiders and applied to pigs and death worms, lightning respected the swing restriction, and arrows preserved their launch material across weapon changes and applied effects on normal and lethal hits. A canceled arrow hit applied no effect. |
| Core melee and projectile checks | Both dedicated configurations passed fire, freeze, lightning and poison effects, and fired and hit with the longbow, heavy crossbow and javelin through their ordinary mechanics. |
| Better Combat | All 231 profiles resolved in static checks and loaded on both the client and dedicated server with Better Combat 3.2.2, Cloth Config 26.2.155 and Player Animation Library 1.2.10. They remained registered after reloading the server’s resources. Individual attacks and animations were outside this check. |
| REI, JEI and EMI | Items and recipes use standard registries. Individual viewer testing pending. |
| Existing worlds | The dedicated suite passed when SpartanFire was added to an existing 26.2 Fabric world. Migration of a 1.20.1 Forge save remains untested. |
| Large multiplayer packs | Extended play with multiple players, optimization mods and a full modpack remains untested. |
| GitHub Actions | The branch workflow built and uploaded a JAR on its [first successful run](https://github.com/pinetreee619-rgb/SpartanFire/actions/runs/46885437980). |

## Repeat the resource check

After `./gradlew clean build`, run the validator as follows. The dependency arguments are optional and let the validator check references outside SpartanFire’s JAR.

```sh
python3 scripts/validate_resources.py build/libs/spartanfire-fabric-3.0.0+26.2.jar \
  --ice-and-fire /path/to/iceandfire-fabric-2.1.13-beta.17+26.2.jar \
  --spartan-weaponry /path/to/spartanweaponry-fabric-3.2.1.4+26.2.jar
```

## Known limitations

- Supported target is Minecraft 26.2 Fabric. The original 1.20.1 Forge mod remains in the upstream repository.
- Weapon stats, passive traits, item tags and recipe viewers depend on the installed 26.2 versions of the parent mods. The pinned versions in the README provide the baseline.
- Item IDs are preserved for world compatibility. Migrating a full Forge save also requires compatible ports for the other mods and custom data packs in that save.
- The client emitted missing model and texture warnings for some Ice and Fire and Spartan Weaponry assets. All 266 SpartanFire item models resolved in the client test.
