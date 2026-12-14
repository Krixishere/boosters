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

**Boosters** is a performance mod for **Minecraft: Java Edition**. It slows down updates for distant mobs, dropped items and block entities, and limits how far away you see entities, shadows and particles.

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
3. Launch Minecraft, enter a world and press <kbd>;</kbd> to open Boosters. You can rebind the key in **Controls**.

On Fabric, [Mod Menu](https://modrinth.com/mod/modmenu) adds a shortcut to the settings. On NeoForge, open **Mods → Boosters → Config**. Both builds save settings in `config/boosters.json`.

## Presets

Start with **Performance**, the default. If mobs disappear too close to you, try **Balanced** or **Quality**. **Extreme** cuts the most detail at a distance.

| Preset | Mob AI slows beyond | Entity render limit | Nametags and shadows | Particle density |
| --- | ---: | ---: | ---: | ---: |
| Quality | 64 blocks | 160 blocks | 64 blocks | 80% |
| Balanced | 40 blocks | 112 blocks | 48 blocks | 60% |
| **Performance** | **24 blocks** | **72 blocks** | **32 blocks** | **35%** |
| Extreme | 16 blocks | 48 blocks | 20 blocks | 15% |

These are the [base settings](src/main/java/com/boosters/BoostersPreset.java) before [compatibility adjustments](#compatibility). Save a preset, then reopen the screen to fine-tune it. If your values no longer match a preset, Boosters shows **Custom**. Changing presets preserves feature switches and exclusions.

### What happens to a named sheep?

![Performance preset illustration. At 16 blocks Woolly has a name and a shadow. At 48 blocks only the sheep is visible. At 80 blocks the sheep is hidden.](docs/images/distance.svg)

With **Performance**, Boosters hides Woolly's name and shadow beyond 32 blocks. Past 72 blocks, it stops drawing the sheep too. Woolly stays in the world. You can adjust both distances separately under **Entity Rendering**.

## What else changes?

- **Mob AI** updates less often as mobs move farther from the nearest player. This affects sensing, target selection and navigation within simulation distance.
- **Dropped items and XP orbs** tick less often in distant piles. Movement, merging and despawning can take longer.
- **Block entities** such as furnaces can run more slowly at a distance. Hoppers, pistons, beacons, conduits, brewing stands, sculk sensors and sculk shriekers are excluded by default. Edit **Block Entities → Excluded types** if a machine needs normal timing.
- **Block entity renderers** have a separate distance limit for details such as sign text, chest lids, skulls and banners.
- **Particles** have a distance cutoff and a chance to spawn within that range. The density setting applies alongside Minecraft's own **Particles** option.

In multiplayer, installing Boosters on your client changes what you see. Mob AI and server-side ticking depend on what runs on the server. In singleplayer, both run on your machine.

## Compatibility

**Sodium on Fabric** and **Embeddium on NeoForge** handle chunk rendering. When Boosters detects the matching renderer, it reduces distance thresholds by 25% by default. For example, the 72-block limit becomes 54 blocks. Turn off **Extra aggressive** under **Compatibility** to restore the preset distances.

**EntityCulling** takes over the main entity visibility check by default. Boosters still applies its own limits to nametags and shadows. **Lithium** can run alongside Boosters on Fabric without changing the preset.

## Compare in your world

Stand in one spot facing a busy area. Press <kbd>F3</kbd> to check the active preset, then toggle **Presets → Enable Boosters** and save. Compare several readings from the same view with the same render distance and other mods.

<details>
<summary>See an in-game comparison and read the F3 display</summary>

![Two Minecraft debug views of the same treeline, with vanilla on the left and Boosters on the right.](docs/images/f3.webp)

This [original comparison](https://modrinth.com/mod/boosters) shows two individual FPS readings. Results depend on the scene, hardware and settings.

Boosters 1.3.2 shows the version and preset. Fabric 1.3.4.1 also shows how many updates, entity draws and particles Boosters skipped per second. Those counters measure skipped work. Use Minecraft's FPS display to check frame rate.

</details>

## Build from source

Both source trees target Minecraft 26.3. The [NeoForge source](neoforge/) targets a newer game version than the published NeoForge file above. Check the [build results](https://github.com/Krixishere/boosters/actions/workflows/build.yml) before building.

With **JDK 25**, run the Gradle wrapper from the directory for your loader.

| Loader | Directory | Build | Start a development client |
| --- | --- | --- | --- |
| Fabric | Repository root | `./gradlew build` | `./gradlew runClient` |
| NeoForge | `neoforge/` | `./gradlew build` | `./gradlew runClient` |

On Windows, use `.\gradlew.bat` in place of `./gradlew`. Each build writes its JAR to its own `build/libs/` directory.

## Bugs and security

[Report a bug](https://github.com/Krixishere/boosters/issues) with your Minecraft version, loader, Boosters version, preset and steps to reproduce it.

For a suspected vulnerability, [report it privately](https://github.com/Krixishere/boosters/security/advisories/new). The [security policy](SECURITY.md) explains what to include and how to keep sensitive details private.

## License and credits

Boosters by [Krixishere](https://github.com/Krixishere) is available under the **MIT license** for [Fabric](LICENSE) and [NeoForge](neoforge/LICENSE). You can include it in modpacks, modify it and redistribute it. Keep the copyright and permission notices with copies or substantial portions of the software.

The NeoForge project template has its [own MIT notice](neoforge/TEMPLATE_LICENSE.txt). Platform icons come from [Simple Icons](https://simpleicons.org/).

[fabric-api]: https://modrinth.com/mod/fabric-api
[cloth]: https://modrinth.com/mod/cloth-config
