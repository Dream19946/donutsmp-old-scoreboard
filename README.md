# DonutSMP Old Scoreboard

A client-side Fabric mod for Minecraft 1.21.11 that brings back the old DonutSMP sidebar scoreboard.

![All regions](modrinth/gallery/all-regions.png)

Download: [Modrinth](https://modrinth.com/mod/donutsmp-old-scoreboard)

## What it does

The mod reads your stats from DonutSMP's new sidebar and redraws them in the old layout, with the old icons and colors:

- **Money, Shards, Kills, Deaths, Playtime**: read live from the server's scoreboard
- **Keyall**: counts down to the next full hour
- **Team**: shows any name you choose
- **Footer**: shows the region you're standing in (NA East, NA West, EU Central, EU West, Asia, Oceania) and your real ping

There's a settings menu (key `P`, `/oldboard`, or Mod Menu) where you can hide or show each line and change the title, team name and footer text. Press `O` to turn the old scoreboard on or off. Use `/oldboard team <name>` to set the team name.

## Building

You need JDK 25 to run Gradle. The mod itself targets Java 21.

```bash
./gradlew build
```

The jar ends up in `build/libs/`.

To run the in-game screenshot test (it opens a real client in a singleplayer world):

```bash
./gradlew runClientGameTest
```

## License

MIT, see [LICENSE](LICENSE). This is a fan-made mod and isn't affiliated with DonutSMP.
