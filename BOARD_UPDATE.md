# Train Utils 1.5.0 — Expandable Departure Boards

Keep Minecraft Java 1.21.1 / NeoForge / Java 21 and Create 6.0.10. Replace your old Train Utils JAR on the server and clients. Existing boards and links migrate automatically.

## Departure Board (expanded in 1.5.0)

Place more Departure Boards beside or above the first one. A completely filled rectangle of boards with the same facing and owner joins into ONE display, up to **8 blocks wide and 4 tall**. There are no internal screen dividers. Text scales with the display dimensions. A hole, L-shape, mixed facing/owner, oversized group, or more than 64 combined sources leaves panels independent until corrected.

Use the Station Linker on a Create Train Station or Passenger Counter, then on ANY panel. The joined screen shares up to **64 source links**, including multiple stations and counters. Sources must be in the same dimension and loaded when linking. Owner or operator edits only. Joining copies the shared links onto every panel immediately; removing a panel normally keeps those links on survivors. Links survive saving. Sources are not force-loaded. Unloaded and missing sources are reported.

Every second, each station lists all detected trains on its connected **approach side behind the station**, nearest first. Manual driving, stopped trains and trains moving away are included; no schedule is necessary. Trains entirely ahead of the marker, on disconnected parallel tracks, or derailed are excluded. The station's placement direction determines its approach side. A train with bogeys spanning the marker, or Create's current-station occupancy, displays AT PLATFORM.

Distances are actual rail lengths, including curves, rounded upward. For manual trains this is the shortest compatible connected path from the nearest bogey to the station, not an estimate of the driver's future junction choice. A scheduled train routed to this station retains Create's navigation distance once detected on the approach network. No straight-line proximity calculation is used. This is not an ETA or a promise that the train will arrive.

The reverse track search stays in the dimension and is bounded to **32768 rail blocks / 8192 directed track edges** per relevant graph. The board explicitly reports when the scan limit is reached. Paths that require an impossible sharp turn are excluded.

Display rows page every five seconds; a joined screen can fit 4–12 rows depending on its proportions. Right-click any panel for the full list in chat. Sneak-right-click any panel with the Create wrench to clear the WHOLE screen's links. Normal block removal is separate from clearing links. The five updated Ponder pages demonstrate joining panels, linking, manual train detection, shared counters, and resetting.


All features from 1.4.1, including the signal sneak-wrench fix, remain. No new item is needed: craft or obtain more Departure Board blocks and place them alongside the existing board.
