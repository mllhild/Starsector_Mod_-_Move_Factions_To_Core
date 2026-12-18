# Suggestions and known issues

Notes from the 0.98.5a update and cleanup (December 2026). Items marked **Fixed** were changed in that update;
everything else is still open.

## Must do before the next release

1. **Rebuild the jar.** `jars/X_is_a_Core_World.jar` is still the December 2024 build. The source fixes below only
   take effect after you rebuild it (see "Building" in the top-level README). The old jar still loads on 0.98.5a
   because every class name and condition id it references was kept the same, but it has all the old bugs.
2. **Test a new game on 0.98.5a** with each of the four distributions, with and without Nexerelin, and check
   `starsector.log` for lines starting with `X is a Core World`.
3. **Check the hyperspace side after moving systems.** Open the map, fly to a moved system in hyperspace and confirm
   its jump points, the system's hyperspace icon and any slipstreams line up with the new position. If jump points
   are left behind, call `system.autogenerateHyperspaceJumpPoints(true, true)` after moving, or move
   `system.getHyperspaceAnchor()` as well.

## Bugs found

| # | Issue | Status |
| --- | --- | --- |
| 1 | `mod_info.json` targeted 0.97a-RC6. | **Fixed**, now `0.98.5a`. |
| 2 | The mod needs LunaLib (it calls `LunaSettings`) but did not declare it, so the game crashed at new game without a clear message if LunaLib was missing. | **Fixed**, LunaLib is now a dependency. |
| 3 | Ring placement passed degrees (0 to 360) to `Math.cos`/`Math.sin`, which expect radians. It still looked random, but by accident. | **Fixed**. |
| 4 | `ThreadLocalRandom.nextInt(radiusMin, radiusMax)` throws if Core Inner Limit is set equal to or above Core Outer Limit (the sliders allow it). | **Fixed**, the two are swapped if needed. |
| 5 | Sector Decay `unapply()` removed a modifier from `getSupplyBonusFromOther()`, but `apply()` added it to each supply's quantity. Removing the condition would have left the production penalty on forever. | **Fixed**. |
| 6 | Markets more than 70000 from the centre got no access bonus at all (the if/else chain ended at Lv7 < 70000). | **Fixed**, they now get Lv7. |
| 7 | Access bonus: uninhabited planets were detected as "market size 1", but uninhabited planets have condition-only markets, so they could get the bonus even with "Access Bonus for all worlds" off. | **Fixed**, uses `isPlanetConditionMarketOnly()`. |
| 8 | The three modes used two different rules for "inhabited" (market size > 1 in one, non-neutral faction in another). | **Fixed**, all use "has a planet with a real market". |
| 9 | Systems were compared by name (`equalsIgnoreCase`), so two systems with the same name (possible with mods or procgen) would skip each other in distance checks. | **Fixed**, compares the objects. |
| 10 | A missing LunaLib setting (null) would crash with a NullPointerException while unboxing. | **Fixed**, falls back to defaults. |
| 11 | The decay settings were shown in LunaLib but did nothing. | Labelled "(work in progress)". Still not implemented. |
| 12 | Core Outer/Inner Limit descriptions said "Speed at which the sectors economies decay" (copy paste). | **Fixed**. |
| 13 | Sector Decay Lv3 is -20% income and -40% accessibility, which breaks the -10/-20/-30 pattern of the other values. | Kept as is. Decide if it is intended. |
| 14 | Randomness used `ThreadLocalRandom`, so the same sector seed gave a different layout every time. | **Fixed**, now uses the sector generator's seeded random. |

## Design oversights to think about

- **Vanilla core systems are moved too.** `Move_Inhabited_To_Core` moves *every* inhabited system, including Corvus,
  Askonia, Hybrasil and so on, into the ring. If the goal is "bring outer factions to the core", skip systems that
  already sit near the core (for example, distance to `(-5000, -5000)` below the inner limit), or skip vanilla
  systems by tag. Be careful with tags: many mod factions also tag their systems `theme_core_populated`, so that tag
  alone would skip exactly the systems you want to move.
- **Station-only systems are ignored.** Inhabited detection only looks at planets. A system whose only market is a
  station (some mod factions, pirate and Pather bases) is treated as uninhabited. That is probably right for pirate
  bases, but check the mod factions you care about.
- **Two different centres.** `Move_Inhabited_To_Core` uses `(-5000, -5000)` as the centre, but the access bonus measures
  distance from `(0, 0)`. A system placed right next to the core can still get a bonus. Pick one centre (a constant in
  `xcw_SystemRelocator`) and use it for both.
- **Old hyperspace holes stay.** The nebula is cleared at the new location, but the cleared hole at the old location
  stays. Harmless, but it looks odd on the map.
- **Abyss and map edges.** `All_Random` scatters systems across ±80000 × ±40000. Systems near the edges can end up in
  the abyss (deep hyperspace with no fuel scooping and no beacons). Consider reading the real sector size and keeping
  a margin, or using a smaller area.
- **Overlap is only checked against already-placed systems, at most 10 tries.** With large minimum distances, systems
  can still overlap. Logging a warning when it gives up would make this visible.
- **Nexerelin random sector.** With Nexerelin's random sector mode the factions are already placed randomly; the mod
  probably should do nothing there. Nexerelin's `SectorManager` can tell you whether the game is in Corvus mode (check the exact method name in its source).
- **The access bonus is static.** It is added once at game start based on position. If a player founds a colony
  later on a planet that did not get the condition (because "all worlds" was off), it gets no bonus. A
  `PlayerColonizationListener` could add it on colonization.
- **Settings only apply to new games**, which is fine, but the LunaLib header now says so, and the README too.

## Finishing the economic decay feature

The pieces exist (three conditions, icons, settings, and `xcw_SectorDecay.setDecayLevel(...)`), only the timer is
missing. A simple version:

1. Add an `EveryFrameScript` (or an `EconomyTickListener`, which runs once per economy tick) in `onGameLoad` if
   `decayBoolean` is on and it is not already registered.
2. Store the start date in `Global.getSector().getPersistentData()`.
3. Each month, compute the level from elapsed days and `decayInt`, and call
   `xcw_SectorDecay.setDecayLevelForAllMarkets(level)`.
4. Register a `PlayerColonizationListener` with `Global.getSector().getListenerManager().addListener(...)` so new
   colonies get the current level as well.

## Repository and project hygiene

- Build output (`out/`), the template example ship, IntelliJ template screenshots, the unused template config/data
  files and the `Restart-Battle.iml` from another project were removed. `.gitignore` now keeps build output out.
- The top-level `README.md` explains the layout and how to build and release. The mod's own `README.md` is now
  player-facing instead of the IntelliJ template's instructions.
- Version Checker is set up (`xcw.version`). If you post the mod on the forum, add `"modThreadId"` to it, and
  consider a `"directDownloadURL"` pointing at the GitHub release zip.
- Consider GitHub Releases for zips instead of committing the jar. If you keep the jar in git, rebuild it in the
  same commit as any source change so they never drift apart again.
- Java: the old jar was built for Java 7. Building with `--release 8` works on both the old and the new runtime.
- Class names use a `xcw_` prefix with underscores, which is unusual for Java (`XcwSystemRelocator` would be the norm).
  They were kept for the condition classes because renaming those can break existing saves.
