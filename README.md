# Disco Ball (Fabric, Minecraft 26.4)

Adds one block: the **Disco Ball**.

- Place it anywhere (it looks best hanging up high).
- Power it with redstone: it lights up (light level 15), shimmers with an animated mirror texture, throws rainbow sparkles around the room and plays a kick/hi-hat beat.
- Recipe: 4 iron ingots, 3 glass, 1 note block, 1 redstone.

```
I G I
G N G
I R I
```

## Build

Requirements: **JDK 25**, internet access (Gradle downloads Minecraft, Loom and Fabric API).

```
gradle wrapper --gradle-version 9.5.1   # once, if there is no gradlew yet
./gradlew build
```

The mod jar ends up in `build/libs/disco-ball-1.0.0.jar` (not the `-sources` one).
Put it in your `mods` folder together with **Fabric API 0.169.4+26.4**.

Run in a dev client with `./gradlew runClient`.

## Versions (gradle.properties)

| What | Version |
|---|---|
| Minecraft | 26.4 |
| Fabric Loader | 0.20.1 |
| Fabric Loom | 1.19-SNAPSHOT (plugin id `net.fabricmc.fabric-loom`) |
| Fabric API | 0.169.4+26.4 |
| Java | 25 |

If you are on 26.4.1, set `minecraft_version=26.4.1` and `fabric_api_version=0.169.5+26.4.1`
and change `"minecraft": "~26.4"` in `fabric.mod.json` if needed.
Check https://fabricmc.net/develop for the newest recommended values.

## Files worth editing

- `DiscoBallBlock.java`: behavior (beat speed `BEAT_TICKS`, particle count/radius).
- `assets/discoball/textures/block/*.png`: animated mirror textures (strips of 16x16 frames).
- `data/discoball/recipe/disco_ball.json`: crafting recipe.
