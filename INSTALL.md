# Create: Train Utils 1.6.2
Dylan's railway and station utilities addon for Minecraft Java 1.21.1 / NeoForge.

## Installation
Install Java 21 and NeoForge 21.1.219 for Minecraft 1.21.1. Put the release JAR in the instance's `mods` folder, replacing the older Train Utils JAR. Install Create 6.0.10 for NeoForge 1.21.1 and the dependencies required by that Create distribution. This addon deliberately supports Create 6.0.10; an upgrade to 6.0.11 is not required.

Exact development dependencies: Create 6.0.10-280 slim, Ponder 1.0.82+mc1.21.1, Flywheel 1.0.6, Registrate MC1.21-1.3.0+67. The normal full Create release packages some dependencies internally; do not duplicate bundled copies. Install Train Utils on server and clients. Back up worlds before replacing mods.

## Artwork update
Only borrowed vanilla artwork in the 1.6 additions is replaced: original plants, saplings, log end-grain, glass, painted frames and clay textures. Existing custom designs are preserved. The same three Creative tabs remain; Terra has a new tree-island icon. Banners use textured materials, the approved locomotive illustration and animated item models rather than rectangle-drawn trains.

## Chat narration fix
The megaphone and creative train wrench speak only the chat message, without adding the sender name. Normal Minecraft chat still identifies the sender.

## This update
- Animated in-grid headers on Create: Train Utils, Train Utils: Extra, and Train Utils: Terra. These are native animated graphics, not decoded GIF files.
- Main: 45 entries; Extra: 45 entries; Terra: 48 entries, with scrolling to the final rows.
- Actual train speedometer: attach with glue to a Create carriage and assemble. Shows blocks/second or km/h, plus FWD/REV/STOP. Wrench the placed meter before assembly to switch units. Server telemetry updates four times a second; WAIT means no recent reading. Disassembled meters show zero.
- Sixteen dyed plank colors; right-click with dye to recolor for one dye in Survival. Reapplying the same color costs nothing.
- Maple, ginkgo and willow logs, planks, leaves and growable saplings. Sparse forest generation in new chunks. Craft a starter sapling from oak sapling, wheat seeds and orange/yellow/green dye respectively.
- Four non-solid landscaping plants. Bone meal duplicates them. Twenty landscaping entries in total, including ground surfaces.
- Sixteen connecting colored windows, two connecting carriage handrails, colored hollow brick frames, copper hollow bricks and a platform slab.
- Functional Create passenger seating; shaped table and luggage rack models and collision.
- 106 added Ponder scenes, including five speedometer pages. Hover an item and hold W. Existing tutorials remain registered.

## Building
Use a full JDK 21, not a Java runtime alone. Windows: `gradlew.bat build`. Linux/macOS: `chmod +x gradlew` then `./gradlew build`. Output: `build/libs/trainutils-1.6.2.jar`.
Dedicated server tests: `./gradlew runGameTestServer`. Optional automated client test: `./gradlew runClient -Psmoke=true -Prestored=true` (requires OpenGL/display). Without these explicit properties the QA fixture does not run.
Run `original_16_assets.py` after `generate_restored.py` to apply this artwork refresh. The atlas extraction requires ImageMagick. `generate_restored.py` regenerates new resource JSON, recipes, language and schematic files. It does not overwrite the approved icon or item artwork. Do not run historical base asset generators unless intentionally rebuilding those earlier assets.

## Scope and limitations
This update preserves the older station utilities, connected departure boards, machines and Easter eggs. It adds no speed booster and no general-purpose terrain editing tool. The 1.6 additions use original or existing Train Utils textures; standard Minecraft parent-model templates remain. Create gear models are used in the animated headers. Tree shapes use vanilla straight-trunk/blob-foliage generators with custom blocks. Speedometer Ponder pages explain setup; the separate native-carriage QA fixture tests actual speed telemetry. See reports/RELEASE_QA.md for precise passed and unexecuted checks.
