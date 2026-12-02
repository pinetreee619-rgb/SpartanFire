# Testing and known limitations

The build pins Minecraft 26.2, Fabric Loader 0.19.5, Fabric API 0.161.0+26.2 and the mod versions listed in the [README](../README.md). Resource validation and in-game checks cover different parts of the port.

| Check | Evidence or status |
| --- | --- |
| Upstream feature audit | Source and resource inventories compared against the pinned Forge baseline. See [feature parity](FEATURE_PARITY.md). |
| Production compilation | Pending clean Gradle build. |
| JAR and resource validation | Pending validation against the production archive. The validator compares the full material and weapon matrix, recipes, unlocks, models, textures, tags, localization and Better Combat resources. |
| Dedicated server | Pending with the production JAR, dependency set and generated world. |
| Fabric client and singleplayer | Pending the client launch and world-entry test. |
| Recipes, config, stats and enchantments | Implementation reviewed in Java and the data pack. Runtime verification pending. |
| Elemental, ranged and thrown attacks | Implementation reviewed against the dependency APIs. Combat playtest pending. |
| Better Combat | Compatibility files reuse the pinned Spartan Weaponry base profiles. In-game animation and attack testing pending. |
| REI, JEI and EMI | Items and recipes use standard registries. Individual viewer testing pending. |
| Existing worlds and large multiplayer packs | Registry IDs preserved. Regression testing in a migrated Forge save and representative modpack pending. |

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
