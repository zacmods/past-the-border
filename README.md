# Past the Border

By **ZacMods**. A mod for Minecraft Java Edition 26.1 to 26.4, on Fabric, NeoForge and Forge.

Minecraft stops you twice at the end of the world:

1. **The world border**, the blue wall at 29,999,984 blocks.
2. **An invisible wall** at 29,999,999 blocks, 15 blocks further out. It isn't part of the border, so no `/worldborder` command can move it.

This mod removes both. You can walk, build, teleport, save and reload out to **33,550,000** blocks in every direction, about 3.5 million further than normal.

## Why it isn't endless

Minecraft stores block positions as small numbers that run out at 33,554,432. Past that, two different places share the same position, so light, block updates and mobs break and the game can crash. The mod puts the border just before that point.

## Good to know

- Install it on the server **and** on every player's game. Single player just needs it once.
- Pick the file for your loader and Minecraft version, for example `past-the-border-neoforge-1.0.0+26.3.jar`. The 26.1 file works on 26.1, 26.1.1 and 26.1.2, and the 26.4 file on 26.4 and 26.4.1.
- On Fabric, Fabric API is not needed.
- Borders you set yourself with `/worldborder set 1000` still work. `/worldborder set 59999968` opens the world up again.
- A dedicated server with a smaller `max-world-size` in `server.properties` keeps that limit.
- **Back up your world first.** Before you remove the mod, bring everyone back inside 29,999,984 blocks.

## Building

GitHub builds all 12 jars (Fabric, NeoForge and Forge for 26.1, 26.2, 26.3 and 26.4) on every push and tests each one in the real game. They are in the **Past the Border jars** download on the workflow run's page.

To build one yourself, run for example `./gradlew -p neoforge build -Pmc=26.3`. The jar lands in `neoforge/build/libs/`. Versions for each Minecraft release are in `versions/`.

- `common/`: the mod itself, shared by all three loaders
- `fabric/`, `neoforge/`, `forge/`: the small part that differs per loader

## License

MIT
