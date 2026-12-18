# X is a Core World

Moves inhabited star systems closer to the core worlds when a new game starts, so mod factions placed far
out on the map become part of the core economy.

- Game version: Starsector 0.98.5a
- Requires: [LunaLib](https://github.com/Lukas22041/LunaLib)
- Only affects new games. Adding it to an existing save does nothing; removing it from a save is not supported.

## Settings

Open the LunaLib settings menu (from the main menu) and pick a distribution before starting a new game:

| Distribution | What it does |
| --- | --- |
| None | Disables the mod. |
| Move_Inhabited_To_Core | Moves every inhabited system into a ring around the core (suggested limits 13000 to 17000). |
| All_Random_To_Core | Moves every inhabited system into a ring around the map centre (suggested limits 500 to 16000). |
| All_Random | Scatters every system across the map. |

"Access Bonus" adds a market condition that gives extra accessibility based on distance from the map centre,
so worlds that end up far away do not collapse.

The "economic decay" settings are a work in progress and currently do nothing.
