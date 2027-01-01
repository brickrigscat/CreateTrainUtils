# 1.5.0 — Expanded screens and manual trains

Same-facing boards owned by the same player join into one rectangular display, up to 8x4. Shared links persist on all panels; text scales across the screen. The board scans the connected approach side of each station for manual, stopped and scheduled trains, using rail-edge lengths, directional connectivity, curve distances and nearest-first sorting. Ahead/disconnected/derailed trains are excluded. Updated five Ponder pages and owner-only shared link resetting. All 1.4.1 features retained.

# 1.4.1 — Signal wrench fix

Sneak-right-clicking a shaft-operated signal with the Create wrench adjusts arm length instead of dismantling it. Added explicit Create wrench callbacks on the base and mast, including offhand support. Normal right-click still changes pole height. Other Create wrench pickup behavior is retained. New regression test exercises the real server interaction path in Survival and Creative.

# 1.4.0 — Moving station utilities

Adds platform fans, switchable lamps, editable luggage labels, sealable letters, mailbox storage, popcorn, banana warning signs, rotating doors, shaft-powered coconut crackers, stocked juice taps and shaft-operated signals. Coconut flesh is the cracker output. All normal new blocks and the four new items have genuine Ponder registration; the signal has five pages. Twelve new visible entries, survival recipes, original voxel models, server-authoritative processing and synchronized animation.

# 1.3.1 — Item artwork refresh

Redrawn station linker, megaphone, banana, coconut, coconut juice and coconut sapling textures. Transparent 32x32 sprites; original art included. Gameplay, recipes, Ponder scenes, mod logo and dependency versions unchanged. Optional development-only art renderer check added.

# 1.3.0 — Stations, luggage and coconuts

- Departure Board: up to 16 station/counter links, active railway-route distances, paging and saved owner settings.
- Passenger Counter: persistent entry count with owner/operator reset.
- Lost & Found storage and decorative sign pole.
- 54-slot portable Luggage Trolley with cursor insertion, ordinary chest GUI, component-preserving storage and carrying model.
- Extra tab: Megaphone with configurable hearing radius, Banana, Coconut, Coconut Juice, sapling and leaves.
- Coconut palms in new beach chunks, starter sapling recipes, real Create pressing recipe, and removable one-hour Very Full cosmetic effect after twenty coconuts.
- 21 new distinct Ponder pages; five-page tutorials for the board, trolley and coconut items.
- Per-message narrator volume is unavailable; narration uses each listener's voice volume. No pretend volume settings were added.
- Keeps Create 6.0.10 / Ponder 1.0.82 compatibility.

# 1.2.0 — Railway utilities expansion

- Stocked owner-configurable vending machine with actual payment storage.
- Two-block pass-through security detector with item/tag ban list and entry pulse.
- Real Create track-linked departure detector: 15 redstone for 20 ticks after clearing.
- Upward-only redstone poles and centered, single-lens red/green train lights.
- Purple/black Creative Train Wrench with miniature train, global chat narration, Create relocation integration and dancing-cat secret.
- Extra tab with held five-block-radius Grass Cutter and item-deleting Vacuum.
- Wolf-to-cat Train Light secret preserving ownership and proportional health.
- Seven new survival recipes; eight new genuine Ponder scenes.
- Keeps Create 6.0.10 / Ponder 1.0.82 compatibility and all earlier features.
- 32 server GameTests and eight-scene integrated client smoke passed. See the release QA report for exact coverage and unexecuted checks.

# Changelog

## 1.1.1 — Ticket Checker

- Add a handheld Ticket Checker with model, recipe, Creative entry, tooltip, and item Ponder scene.
- Right-click another player: server checks main/offhand STJs and reports only to the inspector. No consumption.
- Reject hidden-inventory tickets and renamed non-STJ items.
- Retain station utilities and Create 6.0.10 support.

## 1.1.0 — Station utilities

- Add the STJ Ticket Machine: default 5 emeralds for one STJ, server-validated purchases and owner/operator settings.
- Add the Announcement Speaker: custom text, range from 1 to 128 blocks, redstone-triggered local narrator speech, text copy, and local voice toggle.
- Add original models, recipes, loot, Creative entries, and individual Ponder tutorials for both blocks.
- Add station gameplay and client network smoke checks.
- Retain Create 6.0.10 support, wall turnstile, INSERT consumption, and approved icon.

## 1.0.3 — INSERT consumes STJ

- Successful INSERT activation consumes exactly one token, including Creative mode. TAP keeps it.
- Wrong-side clicks and busy readers consume nothing.
- Updated Ponder instructions, item/block tooltips, and gameplay tests.

## 1.0.2 — Wall-mounted Turn Tenba

- Wall-only placement and supporting-wall removal handling.
- New fixed wall bracket and independently rotating arms.
- Detect entry throughout continuous power; one quarter-turn per occupancy, rearm after clear.
- Preserve safe collision restoration and persistent state.
- Rewrite the Turn Tenba Ponder demonstration and add wall-placement/continuous-power tests.

## 1.0.1 — Create 6.0.10 compatibility

- Compile against Create 6.0.10-280, Ponder 1.0.82+mc1.21.1, and Flywheel 1.0.6.
- Lower the declared Create minimum to 6.0.10 and Ponder minimum to 1.0.82, matching the APIs used in this build.
- Keep the approved block-built train logo and existing gameplay features.
- Replace `trainutils-1.0.0.jar` with `trainutils-1.0.1.jar`; keep your existing Create 6.0.10 installation.

See reports/COMPATIBILITY_1.0.1.md for actual test results and limitations.
