# DonutSMP Old Scoreboard

Miss the old DonutSMP scoreboard? This mod brings it back.

It reads your stats from DonutSMP's new sidebar and redraws them in the old layout, with the old icons and colors:

- **$ Money**, **★ Shards**, **🗡 Kills**, **☠ Deaths**, **⌚ Playtime**: read live from the server's scoreboard
- **⌛ Keyall**: counts down to the next full hour
- **🪓 Team**: shows any name you choose
- **Footer**: shows the region you're standing in (NA East, NA West, EU Central, EU West, Asia, Oceania) and your **real ping**

## Features

- Settings menu: hide or show each line, change the title, team name and footer text, and toggle text shadow
- **Mod Menu** support: open the settings from the mod list
- Region footer: follows DonutSMP's overworld region map and updates as you move
- Real ping: measured with the same packet as the F3 ping graph, so it doesn't stay stuck at 0 like the tab list value does behind a proxy
- Only switches on when you're connected to DonutSMP (you can change this in the settings)
- Client-side only, no resource pack needed

## Controls

| Key / command | Action |
|---|---|
| `O` | Turn the old scoreboard on or off |
| `P` | Open the settings |
| `/oldboard` | Open the settings |
| `/oldboard team <name>` | Set the team name |

You can change the keys under Options → Controls → DonutSMP Old Scoreboard.

## Setup

1. Install **Fabric Loader** and **Fabric API** for Minecraft 1.21.11
2. Put this mod in your `mods` folder
3. Optional: install **Mod Menu** to get a settings button in the mod list
4. On DonutSMP, turn these on in `/settings`: Show Scoreboard, Money, Shards, Kills, Deaths and Playtime. The mod reads its values from them.

## Notes

- This is a fan-made mod and isn't affiliated with DonutSMP.
- If the server's scoreboard is hidden, the old one is hidden too.
