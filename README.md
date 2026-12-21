# MorphTweaks — Minecraft 1.21.1 NeoForge
**Version 1.21.1-2.0.0-beta.1** — community modernization of MorphTweaks 1.12.2 (release 1.3.8, CurseForge file 2613200).

Original project and license: https://github.com/p455w0rd/MorphTweaks (MIT, copyright 2018). Original authors/contributors: TheRealp455w0rd and Morpheus1101. Original release: https://www.curseforge.com/minecraft/mc-mods/morph-tweaks/files/2613200. The original mod ID and three main registry IDs are retained, but this is NOT a 1.12.2 world-save migration.

## Installation
- Minecraft Java 1.21.1, **NeoForge 21.1.268**, Java 21.
- Put the released JAR in the mods folder on both client and dedicated server. Remove the old 1.12.2 JAR. No CodeChickenLib or p455w0rd's Library dependency.
- Start a test instance first. The common configuration file is config/morphtweaks-common.toml (an example is supplied). Restart after config changes. The original 1.12 CFG is not read.
- For dry vanilla-style terrain, start a **new world** and select MorphCraft (Dry World) in the world type options. Dedicated server: set `level-type=morphtweaks:morphcraft` in server.properties before generating a new world. Keep the original level-name/save backed up; use a new level-name for testing.
- Nether and End generators remain vanilla. Dry generation does not delete player-placed water in existing or already-generated chunks.

## Implemented features
| Original feature | Modern implementation |
|---|---|
| MorphCraft world type | Registered world preset. Modern overworld noise shape, no noise-generated water/aquifers; generated water, waterlogging and vanilla ice removed from newly loaded full Overworld chunks. Vanilla river and ocean identities map to plains by default; low ocean-shaped depressions remain. |
| No infinite water | NeoForge CreateFluidSourceEvent cancels vanilla water source conversion by default, in all dimensions. Other mods may provide water independently. |
| Mob Capture Wand | Right-click a living mob; its entity data is held in a single non-stackable wand. Right-click a block face to release the mob if there is room and the player has permission. Hostile mobs are disabled by default. Passengers/vehicles cannot be captured. A captured mob is removed from the world even in creative to prevent cloning. |
| Voidifier | An intentionally destructive input-only block: accepts items, fluids and Forge Energy from all sides using NeoForge capabilities. There is also a 27-slot manual trash interface. It returns nothing. Simulated insertion has no side effects. |
| Enchanter | Right-click the block and put a Book and Quill in slot 1, ingredient in slot 3, lapis lazuli in slot 5. Take the resulting enchanted book from slot 9 when you meet the XP level requirement. The highest available recipe by ingredient and lapis is selected. An action-bar message reports the XP cost. Shift-click output supported, and inputs are returned when closing the interface. 87 original recipes preserved with modern item IDs. See ENCHANTER_RECIPES.csv. Original bespoke GUI and JEI category are not yet ported; current vanilla one-row GUI is functional server-side and intentionally does not persist inputs or support automation. |
| Soul Bound | Data-driven treasure enchantment `morphtweaks:soul_bound` for all vanilla items and compatible durability-tagged mod items. Enchanter uses one diamond, 15 lapis, book and quill, and 30 XP levels. Nonstandard mod items can be added to `#morphtweaks:soulbound_eligible` via a datapack. Enchanted drops are protected in vanilla death/respawn flow. Curios / custom gravestone integrations have not been tested or implemented. |
| Crafting | Original three shaped crafting recipes with 1.21.1 recipe JSONs. |
| Fake air | Invisible no-collision block registry ID retained (not a public creative item). |

## Configuration
```toml
DisableInfiniteWater = true
DisableHostileMobCapture = true
DisableVanillaBiomeReplacement = false
DryWorldCleanup = true
DryAllOverworld = false
```
Set DryAllOverworld to true to request new-chunk cleanup with another Overworld generator, such as one used by a modpack. This is a compatibility mode, not a guarantee about every mod's feature order or source of water. With an external generator, ocean and river biomes will not necessarily be replaced, and former water basins may be empty. Do not use it in an existing world without backing up the world. DisableVanillaBiomeReplacement only affects the MorphCraft biome source; all other biomes are preserved.

## Optional integrations and examples
**Twilight Forest 1.21.1:** modern Twilight Forest defines portal pool blocks in tag `twilightforest:portal/fluid` (confirmed in its 1.21.1 sources: https://github.com/TeamTwilight/twilightforest/blob/1.21.1/src/main/java/twilightforest/block/TFPortalBlock.java). Instead of replacing its portal block and teleporter, use the supplied datapack ZIP template in examples/. Open the ZIP and edit `data/twilightforest/tags/block/portal/fluid.json`. Replace `minecraft:water` with the actual registered **block** ID of the source fluid you want. Keep replace=true. Install that ZIP in world/datapacks before creating a new world, or reload the datapack on an existing compatible world. Select the catalyst using Twilight Forest's own configs/tags. The template starts with water and does not alter behavior until edited. Avoid fluids that destroy the catalyst. Modern Twilight Forest is optional. This integration is source-verified but not runtime-tested.

**Lost Cities:** this port no longer writes legacy character-table internals. Set DryAllOverworld=true if using a Lost Cities world generator or Lost Worlds LC. Configure city placement and profiles in the modern Lost Cities ecosystem itself. Existing chunks are not modified. No live integration test was run with Lost Cities.

**Biomes O' Plenty:** an experimental optional Wasteland preset datapack is included. Requires Biomes O' Plenty for 1.21.1 and its dependencies. Install it in the new world's datapacks directory BEFORE world generation and set `level-type=morphtweaks:wasteland`. Do not enable without BOP. This sets a fixed Wasteland biome and MorphTweaks dry noise settings; the exact BOP surface rules and interaction with city generators have not been tested. The standard MorphCraft preset is the verified option.

**Thermal / Tinkers' Construct:** the old conditional molten Enderium block registration is not ported. Use a fluid/block supplied by your modern mods where available; duplicate registrations risk conflicts. The former CodeChickenLib, Baubles, custom Twilight Forest portal block, JEI, WAILA/TOP integration, particle effects and animated Enchanter book renderer were not carried over in this beta. No modded integration-specific source code is included.

## Validation
Built as Java 21 classes against patched Minecraft 1.21.1/NeoForge 21.1.268 server libraries. Tested on a clean dedicated server with the final JAR. Two clean dedicated-server starts, registry placement checks, clean shutdown, and a saved-world inspection of 49 fully generated spawn chunks detected zero water, ice, waterlogged, aquatic blocks or vanilla river/ocean biome entries. An isolated server test harness checked item, fluid and FE capabilities; Enchanter recipe production/payment/no duplication; wand capture/release; Soul Bound drop capture and restore with test server-player instances; prevention of infinite water source conversion; and all 87 ingredient/enchantment IDs. The test harness source is in tests/ but is not in the production JAR. The server's online-auth service was unavailable in the test environment so the isolated local smoke test used offline mode; normal public server settings should remain authenticated.
There has been no graphical client launch test, no multiplayer stress test and no test in a large modpack. The native Gradle wrapper could not download its distribution in the build environment. The release JAR was compiled directly using Eclipse ECJ and the production NeoForge server classes; this was a genuine Java 21 compiled, runnable NeoForge mod, not a renamed 1.12 JAR.

## Building from source
Install a Java 21 **JDK** and have internet access for Gradle, NeoForge and dependencies. Run:
- Windows: `gradlew.bat build`
- Linux/macOS: `./gradlew build`
The Gradle project uses the NeoForge 1.21.1 ModDevGradle template. Output should be in build/libs/. Wrapper-based build has not been independently executed here; the direct Java build was tested as described above. Original MIT license is included. Preserve attribution when publishing.
