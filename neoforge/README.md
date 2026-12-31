# Boosters (NeoForge)

A NeoForge port of [Boosters](https://www.curseforge.com/minecraft/mc-mods/boosters/), a performance mod for Minecraft 26.4. The build for 1.21.1 is in [`legacy/1.21.1/neoforge`](../legacy/1.21.1/neoforge). Same feature set as the Fabric build:

- one-click presets: **Quality / Balanced / Performance / Extreme** (plus Custom once you tweak anything) - pick how aggressive it is without touching individual sliders
- throttles AI for distant mobs beyond what vanilla already does (configurable distance/intervals) - benefit scales with mob density, biggest with farms/villages/mob clusters, marginal for a lone player with few mobs around
- adds a hard distance cutoff for entity rendering (with a shorter one for nametags) on top of vanilla's existing off-screen/frustum culling - players, bosses, glowing entities and vehicles carrying players stay visible
- skips mobs, items and chests that are completely behind solid blocks (left to EntityCulling when installed, off with shader mods)
- faster explosions with the same result, and a limit on smoke when lots of TNT goes off at once (explosions are left to Lithium when installed)
- graphics switches vanilla doesn't have: block animations, rain and snow, sun and moon, stars, render distance fog and a background FPS limit, with **Full / Light / Potato** profiles
- throttles ticking of distant block entities (furnaces, signs, etc. - excluding hoppers/pistons/beacons/conduits/brewing stands/sculk so gameplay logic isn't affected) - not something vanilla does on its own
- throttles ticking of dropped items and XP orbs lying still far away (farm/mob-drop piles) - moving items keep full speed, stack merging and despawning keep vanilla timing
- reduces particle count by distance and density, stacking with (not replacing) vanilla's own Particles video setting
- optional limit on how many mobs are drawn at once, nearest first
- automatic setup that keeps the best looking settings that still reach your target FPS
- small FPS and server speed counter in a corner of your choice
- optional adaptive mode: pulls render distances in further while your FPS is below a target you pick
- limits the render distance of block entity renderer detail (chests, signs, skulls, banners) - not configurable in vanilla
- detects installed optimization mods (Sodium, Embeddium, Lithium, Iris, EntityCulling and others) and automatically defers to dedicated solutions (e.g. EntityCulling) instead of duplicating their work
- automatically pulls thresholds in further when Sodium or Embeddium is detected, since they remove the GPU bottleneck and make the CPU-side throttling pay off more
- live status group on the F3 debug screen showing what it's actually doing right now (throttled/culled counts per second), not just that it's installed

## Pair it with Sodium

Boosters throttles game logic and decides what gets sent to the renderer - it doesn't replace the chunk renderer itself, that's a completely different (and much bigger) undertaking. If you want the biggest FPS gain from world rendering, install [Sodium](https://modrinth.com/mod/sodium) alongside Boosters. They don't overlap: Sodium rewrites how chunks get drawn, Boosters reduces how much game logic and how many entities/particles need to be considered in the first place.

## In-game settings

- Options → Mods → Boosters → Config (uses NeoForge's built-in config screen extension point, backed by Cloth Config API)
- Keybind (default `;`, rebindable in Controls) also opens the same settings screen
- A second keybind (unbound by default) turns Boosters on or off
- Config is saved to `config/boosters.json`

## Requirements

- JDK 25
- Cloth Config API (required, for the settings screen)

## Build

```
./gradlew build
```

## Run the dev client

```
./gradlew runClient
```
