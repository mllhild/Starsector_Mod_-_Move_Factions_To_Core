# X is a Core World (Starsector mod)

A Starsector mod that moves inhabited star systems (including those added by faction mods) into or near the core worlds
when a new game starts. See [`X_is_a_Core_World/README.md`](X_is_a_Core_World/README.md) for what the mod does and its settings.

![Sector map after the reshuffle](docs/sector-map.png)

![LunaLib settings](docs/options.png)

## Repository layout

| Path | Contents |
| --- | --- |
| `X_is_a_Core_World/` | The mod itself. Copy or zip this folder into `Starsector/mods/`. |
| `X_is_a_Core_World/src/` | Java source, compiled into `X_is_a_Core_World/jars/X_is_a_Core_World.jar`. |
| `art/` | Source art (PSD, unused icon drafts). Not shipped with the mod. |
| `docs/` | Screenshots for this README. |
| `SUGGESTIONS.md` | Known issues and ideas for future work. |

## Building

The jar must be rebuilt whenever anything in `src/` changes. The game does not compile Java sources from `src/`.

1. Open `X_is_a_Core_World/` in IntelliJ (the module file is `starsector-intellij-template.iml`).
2. Add these jars as libraries:
   - `starfarer.api.jar`, `lwjgl_util.jar` and `log4j-1.2.9.jar` from `Starsector/starsector-core/`
   - `LunaLib.jar` from `Starsector/mods/LunaLib/jars/`
3. Build the artifact into `X_is_a_Core_World/jars/X_is_a_Core_World.jar`.

Or from a terminal, with `SS` pointing at your `starsector-core` folder and `LUNA` at the LunaLib mod folder:

```sh
cd X_is_a_Core_World
CP="$SS/starfarer.api.jar:$SS/lwjgl_util.jar:$SS/log4j-1.2.9.jar:$LUNA/jars/LunaLib.jar"
rm -rf build && mkdir build
javac --release 8 -cp "$CP" -d build $(find src -name '*.java')
jar cf jars/X_is_a_Core_World.jar -C build .
```

On Windows, use `;` instead of `:` between the jar paths.

## Releasing

1. Bump `version` in `X_is_a_Core_World/mod_info.json` and `modVersion` in `X_is_a_Core_World/xcw.version`.
2. Rebuild the jar.
3. Zip the `X_is_a_Core_World/` folder and attach it to a GitHub release.

Version Checker reads `xcw.version` from the `main` branch, so players see the update once it is merged.
