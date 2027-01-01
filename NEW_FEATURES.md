# Train Utils 1.4.1

Install by replacing your old Train Utils JAR. Keep Minecraft 1.21.1, NeoForge 21.1.219 or newer 21.1, Java 21 and Create 6.0.10. Use the same mod version on server and clients. Create Maven 6.0.10-280, Ponder 1.0.82+mc1.21.1, Flywheel 1.0.6 and Registrate MC1.21-1.3.0+67 were tested. No Create upgrade is required.

## Main tab

- Platform Fan: connect a vertical Create shaft ABOVE it. The guarded brass blades spin with RPM. Air pushes players and dropped items down through a four-block column. Solid blocks stop airflow. Flying/spectator players are excluded. Not a replacement for Create's processing fan.
- Station Lamp: floor-standing or ceiling-hung. Empty-hand right-click toggles level-15 light.
- Lost Luggage Label: right-click, type up to 64 characters and Save. Drag onto a luggage trolley in your inventory. Survival uses one label and preserves the trolley contents.
- Letter: right-click to write four lines of up to 120 characters each. Save leaves it editable; Seal makes it permanently read-only. Right-click to read. Author and contents travel with the item. Sealed letters cannot be reopened for editing.
- Mailbox: public 27-slot storage for letters or items. Collect mail in person; no remote teleportation. Breaking it drops stored items.
- Rotating Door: needs two clear blocks vertically. Approach or right-click to turn its four glass leaves. Both halves remain passable while a player is in the doorway; collision returns when clear. Optional rotation input BELOW drives continuous turning. Either half can be broken to remove the door.
- Shaft-operated Train Signal: connect rotation at the BACK. Positive RPM raises the arm toward 90 degrees; negative RPM lowers it. Zero RPM holds the angle. Speed controls movement; there is no countdown. Wrench cycles pole height 1–8 blocks; sneak-wrench cycles arm length 1–4 blocks. Both wrench actions work on the base or mast, in either hand. To remove the signal, break it normally with a pickaxe. Height increases require air above. Physical mast segments are installed and removed with the base. Leave open space beside/above the mast for the decorative arm's sweep. Fully raised emits redstone 15 for connection to station controls. It does not replace Create's automatic track-occupancy signal. Five Ponder pages explain this.

## Extra tab

- Popcorn: smelt wheat in a furnace (five seconds). Restores five hunger points. Original 3D striped carton and kernels.
- Banana Peel Warning Sign: folding yellow sign with banana picture. Decorative collision; does not cause slipping.
- Coconut Cracker: right-click with one coconut, supply rotation at the BACK. Moving jaws produce two coconut flesh pieces. Faster RPM is faster; no rotation pauses it. Breaking returns the unprocessed coconut.
- Coconut Flesh: edible, three hunger points. Cracker yields two; hand crafting a coconut yields one. Create pressing turns flesh into coconut juice. Existing whole-coconut pressing still works.
- Juice Dispenser Tap: right-click with coconut juice to store up to 16 servings and receive the empty bottle. Right-click with an empty glass bottle to pour one serving. Handle animates and bottle-fill sound plays. Breaking returns stored juice.

All visible new entries have Ponder tutorials, accessed by hovering and holding W. The hidden signal mast is an internal component, not a separately craftable block.

## Crafting ingredients

All combinations below are shapeless; ingredients are consumed normally.

| Result | Ingredients |
|---|---|
| Platform Fan | Create propeller + andesite casing + shaft |
| Station Lamp | Lantern + brass sheet |
| Luggage Label | Paper + string |
| Letter | Paper + ink sac |
| Mailbox | Barrel + iron ingot + red dye |
| Banana Warning Sign | Stick + yellow dye + banana |
| Rotating Door | Two glass + shaft + brass sheet |
| Coconut Cracker | Andesite casing + cogwheel + iron ingot |
| Juice Tap | Copper ingot + glass bottle + lever |
| Shaft Signal | Shaft + brass sheet + red dye + iron ingot |
| Coconut Flesh | One coconut |

Popcorn is furnace-smelted wheat. Coconut flesh-to-juice uses Create's Mechanical Press. The new machine stress impact is 2 SU per RPM, except the manually operated juice tap which has no shaft input.

## Building and development checks

Use Java 21 and Gradle 8.14.3: `./gradlew build` or `gradlew.bat build` on Windows. Dependencies download from the configured repositories. `./gradlew runGameTestServer` runs the registered server tests. `./gradlew runClient -Psmoke=true -Pmachines=true` runs the new Ponder/editor client smoke in a graphics-capable environment. The smoke flags are off by default. They create a disposable local test world and quit the client after checks.

`generate_machines.py` regenerates new models, recipes, language and Ponder schematics; `generate_machine_ponder.py` uses MachinePonder.template. Original models reuse this addon's brass/copper/iron textures and reference Minecraft glass, glowstone and white concrete. Approved 1.3.1 item artwork and the mod logo are retained.
