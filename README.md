# AutoFishS

English · [简体中文](README_zh.md)

AutoFishS is a client-side fishing assistant for Starcatcher. **You make the first cast.** AutoFishS can then reel in bites, cast again and optionally play the fishing minigame.

## Installation

| Minecraft | Loader | Starcatcher | AutoFishS JAR |
| --- | --- | --- | --- |
| 1.21.1 | NeoForge | 2.x from 2.3 | `autofishs-0.5.4-mc1.21.1-neoforge-sc2.jar` |

Install the matching Starcatcher release and its dependencies first. Put one matching AutoFishS JAR in your client's `mods/` folder. On multiplayer servers, check that the rules allow automated fishing.

## Your first catch

1. Press **F8** for settings. Auto-reel and auto-cast start enabled. **Minigame auto-hit starts disabled**, so you can play the minigame yourself.
2. Cast manually. AutoFishS reels in when a fish bites and casts again about a second after the session ends. These two features also apply to vanilla rods.
3. To stop, put away all rods in both hands or turn off auto-cast in F8. This cancels any pending cast. When you equip a rod or enable auto-cast again, cast manually to resume.

**During Starcatcher tournaments**, AutoFishS suspends auto-hit, auto-reel, auto-cast and blacklist skips. Entering a tournament cancels any pending cast. Make the first cast yourself after the tournament.

## Minigame settings

| F8 setting | What it does |
| --- | --- |
| SC mode | `AUTO` clicks when the pointer enters an eligible spot. Choose `PERFECT` to wait until the pointer is closer to the center. |
| Perfect leeway | Defaults to 6°. Try increasing it if the pointer often passes the center without triggering a hit. |
| Hit interval | Minimum time between automatic hits. Defaults to one second. |
| Treasure focus | Prioritizes treasure by default. Below half catch progress, other eligible spots become targets again. |
| Frozen and explosive spots | Skips both by default. You can enable each type separately. |
| Status overlay | Shows progress, angular distance to the nearest spot and why auto-hit is waiting. Enabled by default. |

If you also have Fishing Overhaul installed, AutoFishS attempts to assist its minigame. Both minigames share the auto-hit toggle and interval. The separate FO mode targets critical zones by default.

## Which fish need your input?

**First catches.** By default, auto-hit works on uncaught fish only for the `trash`, `common` and `uncommon` rarities. Catch other fish manually once. Once a fish appears in your guide, its rarity no longer limits auto-hit.

This rule applies only to Starcatcher minigame hits. To play every first catch yourself, set `allowOnUncaughtFish` to `false` in `config/autofishs-client.toml`. When it is `true`, edit `uncaughtFishRarities` to choose which rarities qualify.

**Fish to skip.** Press **F7**, search for a fish and click its icon to blacklist it. A red slot marks a blocked fish. Click again to remove it. AutoFishS closes the minigame and gives up the catch for blacklisted fish **even when auto-hit is off**.

## Build from source

Use the JDK 21 toolchain and run `.\gradlew.bat build` on Windows or `./gradlew build` from the branch root. The default Starcatcher build is `2.3.18-NEOFORGE-1.21.1`. Find the JAR in `build/libs/`.

[Changelog](CHANGELOG.md)
