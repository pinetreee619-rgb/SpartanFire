# SpartanFire for Minecraft 26.3 Fabric

SpartanFire is an addon for Spartan Weaponry and Ice and Fire. It adds 264 variants of Spartan Weaponry weapons made from dragonbone, dragonsteel and Myrmex materials, plus two witherbone crafting components.

## Install

Use Minecraft Java Edition **26.3**, **Java 25** and [Fabric Loader 0.20.1](https://fabricmc.net/use/installer/). Add SpartanFire and all five dependency JARs below to the instance’s `mods` folder. A dedicated server and all its players need the same mod set. Use the **26.3 Fabric** file for each project.

| Required mod | Build version | Download |
| --- | --- | --- |
| Fabric API | `0.165.0+26.3` | [Fabric API JAR](https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/0.165.0%2B26.3/fabric-api-0.165.0%2B26.3.jar) |
| Spartan Weaponry, Vladeezyy port | `3.2.1.4+26.3` | [Spartan Weaponry Fabric JAR](https://github.com/Vladeezyy/spartan-weaponry-1.21/releases/download/v3.2.1.4%2B26.3/spartanweaponry-fabric-3.2.1.4%2B26.3.jar) |
| Ice and Fire, Vladeezyy port | `2.1.13-beta.18+26.3` | [Ice and Fire Fabric JAR](https://github.com/Vladeezyy/IceAndFire/releases/download/v2.1.13-beta.18%2B26.3/iceandfire-fabric-2.1.13-beta.18%2B26.3.jar) |
| Rampart | `1.1.0+26.3` | [Rampart Fabric JAR](https://github.com/Vladeezyy/rampart/releases/download/v1.1.0%2B26.3/Rampart-fabric-1.1.0%2B26.3.jar) |
| Forge Config API Port | `26.3.1` | [Forge Config API Port Fabric JAR](https://raw.githubusercontent.com/Fuzss/modresources/main/maven/fuzs/forgeconfigapiport/forgeconfigapiport-fabric/26.3.1/forgeconfigapiport-fabric-26.3.1.jar) |

The items appear in the **Spartan Weaponry: Ice and Fire** creative tab. Recipes use Ice and Fire ingredients and Spartan Weaponry’s weapon patterns. Add the matching dragon blood to a dragonbone weapon to make its elemental counterpart, or add a Myrmex stinger to a chitin weapon. The three dragonsteel sets use their corresponding ingots.

Better Combat, REI, JEI and EMI are optional. SpartanFire ships Better Combat profiles for the 21 weapon types covered by the original addon. Minecraft’s ordinary item and recipe registries supply the entries for recipe viewers.

Installing the mod in a 26.3 world adds the new recipes and items without changing its world generation. The [26.2 branch](https://github.com/pinetreee619-rgb/SpartanFire/tree/mc/26.2) contains the earlier Minecraft port. See [testing and known limitations](docs/TESTING.md) for verified configurations and checks still pending.

## Build from source

Install a JDK 25 and set `JAVA_HOME` to its directory. Gradle 9.8.1 is supplied by the wrapper. Fabric Loom 1.18.4 compiles against Minecraft 26.3’s distributed, unobfuscated class names. Gradle downloads the pinned Fabric release JARs directly from GitHub and verifies their SHA-256 digests. Fabric API, Fabric Loader and Forge Config API Port resolve from their Maven repositories.

```sh
git clone --branch mc/26.3 https://github.com/pinetreee619-rgb/SpartanFire.git
cd SpartanFire
./gradlew clean build
python3 scripts/validate_resources.py build/libs/spartanfire-fabric-3.1.0+26.3.jar
```

Use `gradlew.bat` on Windows. The installable output is `build/libs/spartanfire-fabric-3.1.0+26.3.jar`. Python 3 is needed to run the resource validator. To launch the production JAR with its dependencies, use `./gradlew prodClient` or `./gradlew prodServer`. Each runs in its own directory under `run/`. The dedicated server requires Minecraft’s EULA setup on first launch.

The [Fabric 26.3 build workflow](https://github.com/pinetreee619-rgb/SpartanFire/actions/workflows/build.yml) runs on pushes to `mc/26.3` and attaches the JAR to successful runs as `SpartanFire-Fabric-26.3`.

## Source revisions and credits

| Project | Revision |
| --- | --- |
| SpartanFire 26.2 Fabric, immediate port baseline | [`c7f7548e1097d22be2d70267768da82e9cea50fa`](https://github.com/pinetreee619-rgb/SpartanFire/commit/c7f7548e1097d22be2d70267768da82e9cea50fa) |
| SpartanFire Forge 1.20.1, original reference | [`f11f9f47b9b4c82d2c04c159170332ac85c6b821`](https://github.com/KreloX/SpartanFire/commit/f11f9f47b9b4c82d2c04c159170332ac85c6b821) |
| Spartan Weaponry Fabric release | [`4ea076ce5bda9251d3577c7fb66637903583444f`](https://github.com/Vladeezyy/spartan-weaponry-1.21/commit/4ea076ce5bda9251d3577c7fb66637903583444f) |
| Ice and Fire Fabric release | [`cc4037ed640069fc31aaee38f9afbb52c21e6b56`](https://github.com/Vladeezyy/IceAndFire/commit/cc4037ed640069fc31aaee38f9afbb52c21e6b56) |
| Rampart | [`16cffe031e553cfac2511c62103474d2e43d8be4`](https://github.com/Vladeezyy/rampart/commit/16cffe031e553cfac2511c62103474d2e43d8be4) |
| Forge Config API Port | [`26.3.1` Maven publication](https://github.com/Fuzss/modresources/tree/main/maven/fuzs/forgeconfigapiport/forgeconfigapiport-fabric/26.3.1) |
| Fabric API | [`2065040b236a0d5ac011bd6a45625dc49579b222`](https://github.com/FabricMC/fabric-api/commit/2065040b236a0d5ac011bd6a45625dc49579b222) |
| Fabric Loader | [`cb9523bc29ef775c50b6aef5e43bc56927cd8e67`](https://github.com/FabricMC/fabric-loader/commit/cb9523bc29ef775c50b6aef5e43bc56927cd8e67) |
| SpartanCompat, architecture reference | [`1bf08a1129f65009a62a693f0be60c86240ba072`](https://github.com/Oculifelis/SpartanCompat-Source/commit/1bf08a1129f65009a62a693f0be60c86240ba072) |

This port retains the [MIT license](LICENSE) and original attribution to KreloX. SpartanFire continues [Spartan and Fire](https://github.com/ChaosBuffalo/SpartanFire) by ChaosBuffalo. Thanks to ChoglixVT for textures, dering999 and Juitar for Chinese localization, and alebentod for Russian localization.

Spartan Weaponry is by ObliviousSpartan, with artwork and ideas from xwerffx. Ice and Fire is by Alexthe666 and TheBv. Vladeezyy maintains their target ports and Rampart. Those release JARs are LGPL-3.0-only and are installed separately. Oculifelis’s MIT-licensed SpartanCompat served as a reference for organizing material definitions and compatibility. This port uses the artwork and resources from KreloX’s SpartanFire history.

See the [feature parity and inventory report](docs/FEATURE_PARITY.md) and [changelog](CHANGELOG.md).
