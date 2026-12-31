<h1 align="center">
  <img src="docs/images/boosters.webp" width="100%" alt="Boosters">
</h1>

<p align="center">
  <sub>This image was generated with AI.</sub>
</p>

<p align="center">
  <a href="https://modrinth.com/mod/boosters"><img src="docs/images/modrinth.svg" width="32%" alt="Download Boosters on Modrinth"></a>
  <a href="https://www.curseforge.com/minecraft/mc-mods/boosters"><img src="docs/images/curseforge.svg" width="32%" alt="Download Boosters on CurseForge"></a>
  <a href="https://github.com/Krixishere/boosters"><img src="docs/images/github.svg" width="32%" alt="View the Boosters source on GitHub"></a>
</p>

<p align="center">
  <a href="#installation">Installation</a> ·
  <a href="#presets">Presets</a> ·
  <a href="#compatibility">Compatibility</a> ·
  <a href="SECURITY.md">Security</a> ·
  <a href="LICENSE">MIT license</a>
</p>

**Boosters** is a performance mod for **Minecraft: Java Edition**. It slows down updates for distant mobs, dropped items and block entities, and limits how far away you see entities, nametags and particles. It also skips mobs and chests hidden behind walls, speeds up explosions and adds graphics switches vanilla doesn't have.

Try it near a busy farm, a village or a storage room full of chests. In a quiet world with few entities, you may see little difference.

## Installation

Choose a file that matches **both** your Minecraft version and your loader. Check [Modrinth versions](https://modrinth.com/mod/boosters/versions) or [CurseForge files](https://www.curseforge.com/minecraft/mc-mods/boosters/files/all) for new releases.

| Minecraft | Loader | Boosters | Required client mods |
| --- | --- | --- | --- |
| 26.3 | Fabric | [1.3.4.1](https://modrinth.com/mod/boosters/version/z8XAGov9) | [Fabric API][fabric-api] and [Cloth Config API][cloth] |
| 26.2 | Fabric | [1.3.2](https://modrinth.com/mod/boosters/version/BJMP8qBA) | [Fabric API][fabric-api] and [Cloth Config API][cloth] |
| 26.2 | NeoForge | [1.3.2](https://modrinth.com/mod/boosters/version/kWWnkKRA) | [Cloth Config API][cloth] |

1. Use **Java 25** and install the matching loader in your launcher.
2. Install Boosters and the dependencies in the same profile. For a manual install, put the matching `.jar` files in that profile's `mods/` folder.
3. Launch Minecraft, enter a world and press <kbd>;</kbd> to open Boosters. You can rebind the key in **Controls**, and bind **Turn Boosters on/off** there too.

![The Boosters settings screen, with the preset and adaptive distance options.](docs/images/settings.png)

On Fabric, [Mod Menu](https://modrinth.com/mod/modmenu) adds a shortcut to the settings. On NeoForge, open **Mods → Boosters → Config**. Both builds save settings in `config/boosters.json`.

## Presets

![Quality draws mobs up to 160 blocks away, Balanced up to 112, Performance up to 72 and Extreme up to 48.](docs/images/presets.png)

Start with **Performance**, the default. If mobs disappear too close to you, try **Balanced** or **Quality**. **Extreme** cuts the most detail at a distance.

| Preset | Mob AI slows beyond | Entity render limit | Nametags | Particle density |
| --- | ---: | ---: | ---: | ---: |
| Quality | 64 blocks | 160 blocks | 64 blocks | 80% |
| Balanced | 40 blocks | 112 blocks | 48 blocks | 60% |
| **Performance** | **24 blocks** | **72 blocks** | **32 blocks** | **35%** |
| Extreme | 16 blocks | 48 blocks | 20 blocks | 15% |

These are the [base settings](src/main/java/com/boosters/BoostersPreset.java) before [compatibility adjustments](#compatibility). Save a preset, then reopen the screen to fine-tune it. If your values no longer match a preset, Boosters shows **Custom**. Changing presets preserves feature switches and exclusions.

### Adaptive distances

![With FPS on target, Performance draws mobs up to 72 blocks away. With FPS too low, that can shrink to 36 blocks.](docs/images/adaptive.png)

New in 1.4.0 and off by default. Turn on **Presets → Adaptive distances** and pick a target FPS. While your frame rate stays below the target, Boosters shrinks its entity, nametag, particle and block entity render distances step by step, down to 50%. They grow back once you reach the target. Mob AI and other gameplay updates never depend on your FPS.

### What happens to a named sheep?

![Performance preset illustration. At 16 blocks Woolly has a name. At 48 blocks only the sheep is visible. At 80 blocks the sheep is not drawn.](docs/images/distance.png)

With **Performance**, Boosters hides Woolly's name beyond 32 blocks. Minecraft fades the ground shadow out by 16 blocks on its own, so the nametag distance only affects shadows when you set it lower than that. Past 72 blocks, it stops drawing the sheep too. Woolly stays in the world. You can adjust both distances separately under **Entity Rendering**.

Players, the ender dragon, withers, end crystals, ghasts and lightning ignore the limit, as do glowing entities and vehicles carrying a player. Edit **Always render these entities** to change the list.

### Too many mobs at once?

New in 1.6.0 and off by default. **Entity Rendering → Limit mobs in view** draws only the nearest mobs, 100 unless you change it. This helps in a packed farm right in front of you, where distance limits do nothing.

### Let Boosters choose

New in 1.6.0. Turn on **Presets → Set up for my computer**, save, and stand somewhere busy for up to 30 seconds. Boosters tries its settings from the best looking to the fastest and keeps the first one that reaches your target FPS. Opening a menu cancels it and restores what you had.

## Graphics

New in 1.5.0. The **Graphics** tab has switches that vanilla doesn't offer, and none of them need Sodium. Everything starts switched on, so nothing changes until you pick a profile.

| Profile | Block animations | Rain and snow | Sun and moon | Stars |
| --- | --- | --- | --- | --- |
| **Full** | All | Shown | Shown | Shown |
| Light | Water, lava and fire only | Shown | Shown | Hidden |
| Potato | None | Hidden | Hidden | Hidden |

You can also set each switch yourself, remove the fog at the edge of your render distance, and limit FPS while another window is in front. Fog in water, lava and the Nether always stays.

## What else changes?

- **Mobs, items and chests behind walls** aren't drawn. Minecraft already skips terrain behind you and sealed-off chunk sections, but it draws every mob in a section as long as you can see any part of that section. Players, glowing entities and permanent name tags are always drawn. A mob seen only through a very narrow gap can occasionally be missed. Turn this off under **Entity Rendering → Skip what's behind walls**.
- **Explosions** read each block once instead of again for every ray, which helps most with large TNT chains. The same blocks break and the same damage is dealt. When lots of TNT goes off in one tick, only the first 32 explosions create a smoke cloud. Both settings are under **Explosions**.

- **Mob AI** updates less often as mobs move farther from the nearest player. This affects sensing and decisions within simulation distance. Mobs still follow their path, and mobs that are fighting keep their full AI. Withers and wardens are excluded by default. Add `minecraft:villager` under **Mob AI → Never throttle these mobs** if a distant villager farm needs vanilla timing.
- **Dropped items and XP orbs** tick less often once they lie still far from every player. Moving items keep full speed, and merging and despawning keep vanilla timing.
- **Block entities** such as furnaces can run more slowly at a distance. Hoppers, pistons, beacons, conduits, brewing stands, sculk sensors and sculk shriekers are excluded by default. Edit **Block Entities → Excluded types** if a machine needs normal timing.
- **Block entity renderers** have a separate distance limit for details such as sign text, chest lids, skulls and banners.
- **Particles** have a distance cutoff and a chance to spawn within that range. The density setting applies alongside Minecraft's own **Particles** option. Particles the game always forces to show, such as explosions, aren't affected, apart from the smoke limit above.

In multiplayer, installing Boosters on your client changes what you see. Mob AI and server-side ticking depend on what runs on the server. In singleplayer, both run on your machine.

## Compatibility

**Sodium** handles chunk rendering. When Boosters detects it (or Embeddium on NeoForge), it reduces distance thresholds by 25% by default. For example, the 72-block limit becomes 54 blocks. Turn off **Extra aggressive** under **Compatibility** to restore the preset distances.

**EntityCulling** takes over the main entity visibility check by default. Boosters still applies its own limit to nametags. **Lithium** can run alongside Boosters without changing the preset, and Boosters leaves explosions to it. With **Iris** or **EntityCulling** installed, Boosters doesn't skip things behind walls.

## Compare in your world

Stand in one spot facing a busy area. Press <kbd>F3</kbd> to check the active preset, then toggle **Presets → Enable Boosters** and save, or use the **Turn Boosters on/off** key. Compare several readings from the same view with the same render distance and other mods.

![The Boosters group on the F3 screen, with the preset and live counters of skipped work.](docs/images/f3-panel.png)

<details>
<summary>See an in-game comparison and read the F3 display</summary>

![Two Minecraft debug views of the same treeline, with vanilla on the left and Boosters on the right.](docs/images/f3.webp)

This [original comparison](https://modrinth.com/mod/boosters) shows two individual FPS readings. Results depend on the scene, hardware and settings.

Boosters 1.3.2 shows the version and preset. Fabric 1.3.4.1 also shows how many updates, entity draws and particles Boosters skipped per second. From 1.4.0, both loaders show them in a **Boosters** group, which you can hide or pin in Minecraft's debug options (<kbd>F3</kbd> + <kbd>F6</kbd>). Those counters measure skipped work. Use Minecraft's FPS display to check frame rate, or turn on **FPS & Debug → Show FPS counter** (new in 1.6.0) for a small counter with FPS and server speed in a corner of your choice.

</details>

## Build from source

The source contains Boosters 1.6.0, which is newer than the published files above, with the same features for every version below. The 26.4.1 [NeoForge source](neoforge/) builds against a NeoForge beta. Check the [build results](https://github.com/Krixishere/boosters/actions/workflows/build.yml) before building.

With **JDK 25**, run the Gradle wrapper from the directory in the table.

| Minecraft | Loader | Directory | Build |
| --- | --- | --- | --- |
| 26.4.1 | Fabric | Repository root | `./gradlew build` |
| 26.4.1 | NeoForge | `neoforge/` | `./gradlew build` |
| 1.21 and 1.21.1 | Fabric | Repository root | `./gradlew -p legacy/1.21.1/fabric build` |
| 1.21.1 | NeoForge | Repository root | `./gradlew -p legacy/1.21.1/neoforge build` |
| 1.20.1 | Fabric | Repository root | `./gradlew -p legacy/1.20.1/fabric build` |

Replace `build` with `runClient` to start a development client. On Windows, use `.\gradlew.bat` in place of `./gradlew`. Each build writes its JAR to its own `build/libs/` directory.

The builds in [`legacy/`](legacy/) use the main source and replace only the files that Minecraft's older code needs, so most changes reach every version at once. To play, 1.21.1 needs Java 21 and 1.20.1 needs Java 17.

## Bugs and security

[Report a bug](https://github.com/Krixishere/boosters/issues) with your Minecraft version, loader, Boosters version, preset and steps to reproduce it.

For a suspected vulnerability, [report it privately](https://github.com/Krixishere/boosters/security/advisories/new). The [security policy](SECURITY.md) explains what to include and how to keep sensitive details private.

## License and credits

Boosters by [Krixishere](https://github.com/Krixishere) is available under the **MIT license** for [Fabric](LICENSE) and [NeoForge](neoforge/LICENSE). You can include it in modpacks, modify it and redistribute it. Keep the copyright and permission notices with copies or substantial portions of the software.

The NeoForge project template has its [own MIT notice](neoforge/TEMPLATE_LICENSE.txt). Platform icons come from [Simple Icons](https://simpleicons.org/).

[fabric-api]: https://modrinth.com/mod/fabric-api
[cloth]: https://modrinth.com/mod/cloth-config
