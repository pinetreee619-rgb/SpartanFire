# Testing and known limitations

This release targets Minecraft 26.3 Fabric with Java 25, Fabric Loader 0.20.1, and the dependencies in the [README](../README.md). The earlier [26.2 test report](https://github.com/pinetreee619-rgb/SpartanFire/blob/mc/26.2/docs/TESTING.md) covers the original Fabric migration.

| Check | Result |
| --- | --- |
| Production build | A clean Gradle build passed locally. The sandbox required disabling Loom’s Unix socket availability probe locally. The [GitHub Actions build](https://github.com/pinetreee619-rgb/SpartanFire/actions/runs/48020990312) passed with stock Loom and uploaded a JAR. |
| Production archive | The validator checked 266 items, 270 recipes and unlocks, 794 geometry models, 343 item textures, and 231 Better Combat profiles against the pinned Ice and Fire and Spartan Weaponry JARs. |
| Dedicated server | Fresh worlds started with Fabric API 0.165.0+26.3 and 0.169.0+26.3. The server registered all 266 items and 270 recipe and unlock pairs. Datapack reload preserved them. |
| Spartan Weaponry recipe configuration | Disabling ordinary daggers retained all 266 items and loaded exactly 259 recipe and unlock pairs, including the 11 parrying dagger recipes. The result persisted after datapack reload. |
| Item behavior | Checked dragonsteel repair, legendary glint, fire, ice and Myrmex poison effects, and lightning activation at the start of a player swing with suppression mid-swing. |
| Better Combat | All 231 profiles loaded with Better Combat 3.2.2, Cloth Config 26.3.161, and Player Animation Library 1.2.10. Profiles remained registered after datapack reload. |
| Graphical client | The OpenGL client joined a dedicated server over loopback and verified the 266 creative entries, their item models and English names, the legendary tooltip and glint, and all 231 Better Combat profiles. Vulkan was outside this check. |
| Full modpacks and migrations | The user’s complete modpack, long multiplayer sessions, recipe viewers, individual Better Combat animations, and upgrading an existing save from 26.2 were outside these checks. |

The first dedicated launch exposed a codec change in Minecraft 26.3: the recipe-unlocked criterion now reads `conditions.recipes`. After updating all 270 unlocks, world loading and datapack reload passed. Item, recipe and advancement IDs carry over from 26.2. The Linux client logged missing Tabula dragon models in Ice and Fire beta.18, including a filename case mismatch. The SpartanFire model checks passed.

To repeat the archive validation, run a clean Gradle build and validate the resulting JAR with the matching dependencies.

```sh
./gradlew clean build
python3 scripts/validate_resources.py build/libs/spartanfire-fabric-3.1.0+26.3.jar \
  --ice-and-fire /path/to/iceandfire-fabric-2.1.13-beta.18+26.3.jar \
  --spartan-weaponry /path/to/spartanweaponry-fabric-3.2.1.4+26.3.jar
```
