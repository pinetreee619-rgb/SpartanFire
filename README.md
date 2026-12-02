# SpartanFire for Minecraft 26.2 Fabric

SpartanFire is an addon for Spartan Weaponry and Ice and Fire. It adds 264 variants of Spartan Weaponry weapons made from dragonbone, dragonsteel and Myrmex materials, plus two witherbone crafting components.

## Install

Use Minecraft Java Edition **26.2**, **Java 25** and [Fabric Loader 0.19.5](https://fabricmc.net/use/installer/). Add SpartanFire and all five dependency JARs below to the instance’s `mods` folder. A dedicated server and all its players need the same mod set. Use the **26.2 Fabric** file for each project.

| Required mod | Build version | Download |
| --- | --- | --- |
| Fabric API | `0.161.0+26.2` | [Fabric API JAR](https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/0.161.0%2B26.2/fabric-api-0.161.0%2B26.2.jar) |
| Spartan Weaponry, Vladeezyy port | `3.2.1.4+26.2` | [Spartan Weaponry Fabric JAR](https://github.com/Vladeezyy/spartan-weaponry-1.21/releases/download/v3.2.1.4%2B26.2/spartanweaponry-fabric-3.2.1.4%2B26.2.jar) |
| Ice and Fire, Vladeezyy port | `2.1.13-beta.17+26.2` | [Ice and Fire Fabric JAR](https://github.com/Vladeezyy/IceAndFire/releases/download/v2.1.13-beta.17%2B26.2/iceandfire-fabric-2.1.13-beta.17%2B26.2.jar) |
| Rampart | `1.1.0+26.2` | [Rampart Fabric JAR](https://github.com/Vladeezyy/rampart/releases/download/v1.1.0%2B26.2/Rampart-fabric-1.1.0%2B26.2.jar) |
| Forge Config API Port | `26.2.1` | [Forge Config API Port Fabric JAR](https://raw.githubusercontent.com/Fuzss/modresources/main/maven/fuzs/forgeconfigapiport/forgeconfigapiport-fabric/26.2.1/forgeconfigapiport-fabric-26.2.1.jar) |

The Ice and Fire `2.1.13-beta.14+26.2` Fabric release also passed the dedicated server suite. Keep one Ice and Fire JAR installed. [Ice and Fire beta.14 Fabric JAR](https://github.com/Vladeezyy/IceAndFire/releases/download/v2.1.13-beta.14%2B26.2/iceandfire-fabric-2.1.13-beta.14%2B26.2.jar)

The items appear in the **Spartan Weaponry: Ice and Fire** creative tab. Recipes use Ice and Fire ingredients and Spartan Weaponry’s weapon patterns. Add the matching dragon blood to a dragonbone weapon to make its elemental counterpart, or add a Myrmex stinger to a chitin weapon. The three dragonsteel sets use their corresponding ingots.

Better Combat, REI, JEI and EMI are optional. SpartanFire ships Better Combat profiles for the 21 weapon types covered by the original addon. Minecraft’s ordinary item and recipe registries supply the entries for recipe viewers.

Installing the mod in a 26.2 world adds the new recipes and items without changing its world generation. See [testing and known limitations](docs/TESTING.md) for verified configurations and checks still pending.

## Build from source

Install a JDK 25 and set `JAVA_HOME` to its directory. Gradle 9.8.1 is supplied by the wrapper. Fabric Loom 1.18.4 compiles against Minecraft 26.2’s distributed, unobfuscated class names. Gradle downloads the pinned Fabric release JARs directly from GitHub and verifies their SHA-256 digests. Fabric API, Fabric Loader and Forge Config API Port resolve from their Maven repositories.

```sh
git clone --branch mc/26.2 https://github.com/pinetreee619-rgb/SpartanFire.git
cd SpartanFire
./gradlew clean build
python3 scripts/validate_resources.py build/libs/spartanfire-fabric-3.0.0+26.2.jar
```

Use `gradlew.bat` on Windows. The installable output is `build/libs/spartanfire-fabric-3.0.0+26.2.jar`. Python 3 is needed to run the resource validator. To launch the production JAR with its dependencies, use `./gradlew prodClient` or `./gradlew prodServer`. Each runs in its own directory under `run/`. The dedicated server requires Minecraft’s EULA setup on first launch.

The [Fabric 26.2 build workflow](https://github.com/pinetreee619-rgb/SpartanFire/actions/workflows/build.yml) runs on pushes to `mc/26.2` and attaches the JAR to successful runs as `SpartanFire-Fabric-26.2`.

## Source revisions and credits

| Project | Revision |
| --- | --- |
| SpartanFire Forge 1.20.1, port baseline | [`f11f9f47b9b4c82d2c04c159170332ac85c6b821`](https://github.com/KreloX/SpartanFire/commit/f11f9f47b9b4c82d2c04c159170332ac85c6b821) |
| Spartan Weaponry Fabric release | [`bb1914c9783690b3d5ec576bafb1371f423a66dd`](https://github.com/Vladeezyy/spartan-weaponry-1.21/commit/bb1914c9783690b3d5ec576bafb1371f423a66dd) |
| Spartan Weaponry `mc/26.2`, inspected | [`a18499aec04b125ffea13678ac0e86d54d543f1d`](https://github.com/Vladeezyy/spartan-weaponry-1.21/commit/a18499aec04b125ffea13678ac0e86d54d543f1d) |
| Ice and Fire Fabric release | [`2eb1eb557b6f6efea7d93d4a3ac4e0db155e494e`](https://github.com/Vladeezyy/IceAndFire/commit/2eb1eb557b6f6efea7d93d4a3ac4e0db155e494e) |
| Ice and Fire beta.14 compatibility test | [`d6718245cb389c1eb1eafc0c556aca5823091ed7`](https://github.com/Vladeezyy/IceAndFire/commit/d6718245cb389c1eb1eafc0c556aca5823091ed7) |
| Ice and Fire `mc/26.2`, inspected | [`1c24188422d88003113b4cc80ec19f539ec49370`](https://github.com/Vladeezyy/IceAndFire/commit/1c24188422d88003113b4cc80ec19f539ec49370) |
| Rampart | [`cecaf51053e48fb20c30fc3f896d3017abcc3924`](https://github.com/Vladeezyy/rampart/commit/cecaf51053e48fb20c30fc3f896d3017abcc3924) |
| Forge Config API Port | [`baa0f26b12913a3ed167b9a636eb1e96bce5751b`](https://github.com/Fuzss/forge-config-api-port/commit/baa0f26b12913a3ed167b9a636eb1e96bce5751b) |
| Fabric API | [`6a8ed6bc5a15a01cd6979998fc950f32a67010dc`](https://github.com/FabricMC/fabric-api/commit/6a8ed6bc5a15a01cd6979998fc950f32a67010dc) |
| Fabric Loader | [`c75cac153757b1a75e63e901bed5bc97eff630d3`](https://github.com/FabricMC/fabric-loader/commit/c75cac153757b1a75e63e901bed5bc97eff630d3) |
| SpartanCompat, architecture reference | [`1bf08a1129f65009a62a693f0be60c86240ba072`](https://github.com/Oculifelis/SpartanCompat-Source/commit/1bf08a1129f65009a62a693f0be60c86240ba072) |

This port retains the [MIT license](LICENSE) and original attribution to KreloX. SpartanFire continues [Spartan and Fire](https://github.com/ChaosBuffalo/SpartanFire) by ChaosBuffalo. Thanks to ChoglixVT for textures, dering999 and Juitar for Chinese localization, and alebentod for Russian localization.

Spartan Weaponry is by ObliviousSpartan, with artwork and ideas from xwerffx. Ice and Fire is by Alexthe666 and TheBv. Vladeezyy maintains their target ports and Rampart. Those release JARs are LGPL-3.0-only and are installed separately. Oculifelis’s MIT-licensed SpartanCompat served as a reference for organizing material definitions and compatibility. This port uses the artwork and resources from KreloX’s SpartanFire history.

See the [feature parity and inventory report](docs/FEATURE_PARITY.md) and [changelog](CHANGELOG.md).
