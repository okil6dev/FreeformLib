# FreeformLib

FreeformLib is a client-side NeoForge and Fabric mod for Minecraft 1.21.1 through 1.21.10. It widens the rotation angle limit on JSON model elements to `-180` to `180` degrees and adds multi-axis rotation in the Minecraft 1.21.11 format.

Vanilla rotation limits in these versions are:

- 1.21.1 to 1.21.5: only `-45`, `-22.5`, `0`, `22.5`, and `45` degrees for single-axis rotation.
- 1.21.6 to 1.21.10: any single-axis angle from `-45` to `45` degrees.
- No 1.21.1 to 1.21.10 version supports multi-axis element rotation.

With this mod, on every supported version:

- `angle` can be any finite value from `-180` to `180` degrees.
- An element can rotate around several axes with `x`, `y`, and `z` angles.

## Requirements

- Minecraft 1.21.1, 1.21.2, 1.21.3, 1.21.4, 1.21.5, 1.21.6, 1.21.7, 1.21.8, 1.21.9, or 1.21.10
- NeoForge for your Minecraft version (see `stonecutter.properties.toml` for the tested builds), or Fabric Loader 0.16.0 or later (tested with 0.20.1)
- Java 21
- Client side only. Servers do not need this mod.

Fabric API is not needed.

## Installation

1. Install NeoForge or Fabric Loader for your Minecraft version.
2. Put the matching jar for your loader in your `mods` folder:
   - NeoForge: `freeformlib-1.0+<minecraft version>-neoforge.jar`
   - Fabric: `freeformlib-1.0+<minecraft version>-fabric.jar`
3. Start the game.

Each jar targets one Minecraft version and one loader. For example, use `freeformlib-1.0+1.21.1-neoforge.jar` on NeoForge 1.21.1, `freeformlib-1.0+1.21.10-fabric.jar` on Fabric 1.21.10, and so on.

## Rotation formats

### Single-axis rotation

This is the classic format. `axis` must be `x`, `y`, or `z`.

```json
"rotation": { "origin": [8, 8, 8], "axis": "y", "angle": 30, "rescale": true }
```

### Multi-axis rotation

This is the Minecraft 1.21.11 format.

```json
"rotation": { "origin": [8, 8, 8], "x": 30, "y": 45, "z": -15, "rescale": true }
```

- `x`, `y`, and `z` are angles in degrees. An omitted axis is `0`.
- The element rotates around X first, then Y, then Z.
- At least one of `x`, `y`, or `z` must be present.
- If `axis` or `angle` is present, the single-axis format is used and `x`, `y`, and `z` are ignored. This matches modern Minecraft.
- `rescale` is optional and defaults to `false`. With this mod it works for every allowed angle.

## Example model

This is a complete block model JSON file. It uses a multi-axis rotation, which vanilla rejects on all supported versions.

```json
{
  "textures": {
    "all": "minecraft:block/stone",
    "particle": "minecraft:block/stone"
  },
  "elements": [
    {
      "from": [4, 4, 4],
      "to": [12, 12, 12],
      "rotation": { "origin": [8, 8, 8], "x": 30, "y": 45, "z": -15, "rescale": true },
      "faces": {
        "down":  { "texture": "#all" },
        "up":    { "texture": "#all" },
        "north": { "texture": "#all" },
        "south": { "texture": "#all" },
        "west":  { "texture": "#all" },
        "east":  { "texture": "#all" }
      }
    }
  ]
}
```

Put the model in a resource pack or mod under `assets/<namespace>/models/block/<name>.json` and reference it as usual.

## Troubleshooting

- `Missing axis`: the single-axis format needs `"axis": "x"`, `"y"`, or `"z"`. For multi-axis rotation, use `x`, `y`, and `z` instead.
- `Missing rotation value`: a `rotation` object needs either `axis` and `angle`, or at least one of `x`, `y`, and `z`.
- `Invalid rotation ... only angles from -180 to 180 allowed`: the angle is outside the allowed range. This applies to `angle`, `x`, `y`, and `z`.

## How it works

- `BlockElementDeserializerMixin` replaces vanilla's angle check with a range check for `-180` to `180` degrees. It also reads the multi-axis `x`, `y`, `z` fields.
- `BlockElementRotationMixin` stores the multi-axis angles on the rotation object.
- `FaceBakeryMixin` replaces vanilla element rotation. It applies multi-axis rotations in X, Y, Z order and makes `rescale` use the modern factor (`1 / max(|cos|, |sin|)`) for every single-axis angle and the modern per-axis factor for multi-axis rotations. The `22.5` and `45` degree single-axis factors match vanilla.
- Vanilla 1.21.1 to 1.21.5 uses a scale of `1.414` for `angle: 0` with `rescale: true`. This mod uses a scale of `1` for angle `0`, the same as vanilla 1.21.6 and later.

## Notes

- Models with free angles or multi-axis rotation need the mod on the client to load and render.
- Free single-axis angles and multi-axis rotation were added to vanilla in Minecraft 1.21.11, outside the supported range of these builds.

## Build

The build uses Stonecutter and requires Gradle through the wrapper. Stonecutter 0.10 needs Java 25 for Gradle. The mod itself still targets Java 21.

```bash
./gradlew buildAndCollect
```

This builds every Minecraft version for both loaders in `settings.gradle.kts`. Mod jars and source jars are written to `build/libs/1.0/`, for example `build/libs/1.0/freeformlib-1.0+1.21.10-neoforge.jar` and `build/libs/1.0/freeformlib-1.0+1.21.10-fabric.jar`.

Individual versions can be built with their project path, for example:

```bash
./gradlew :1.21.10-neoforge:build
./gradlew :1.21.10-fabric:build
```

## License

FreeformLib is licensed under the WTFPL. See `LICENSE`.

Parts of the build setup come from the NeoForge MDK and keep their MIT notice in `TEMPLATE_LICENSE.txt`.
