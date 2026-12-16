# Time In A Bottle: Fossil

[English](README.md) | [简体中文](README_zh_CN.md)

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
![Minecraft 1.7.10](https://img.shields.io/badge/Minecraft-1.7.10-green.svg)
![Forge 10.13.4.1614](https://img.shields.io/badge/Forge-10.13.4.1614-orange.svg)
![Mod ID: tiabf](https://img.shields.io/badge/Mod%20ID-tiabf-blue.svg)
[![Latest tag](https://img.shields.io/github/v/tag/jessie-dare/time-in-a-bottle-fossil)](https://github.com/jessie-dare/time-in-a-bottle-fossil/tags)

![Time in a Bottle item texture](docs/time_in_a_bottle.png)

**Time In A Bottle: Fossil** (`tiabf`) is a Minecraft 1.7.10 Forge port of
[Time In A Bottle](https://github.com/haoict/time-in-a-bottle), the standalone
extraction of the item from [Random Things](https://github.com/lumien231/Random-Things).
The name follows the 1.12.2 backport
[Time in a Bottle: Legacy](https://www.mcmod.cn/class/8070.html) and is meant to
signal an even older ("fossil") version. The upstream 1.16-1.20.1 source is kept
under `legacy/` for reference (excluded from Git).

## Contents

- [Usage](#usage)
- [Installation](#installation)
- [Configuration](#configuration)
- [Compatibility](#compatibility)
- [Known Limitations](#known-limitations)
- [Differences from Upstream](#differences-from-upstream)
- [Development and Build](#development-and-build)
- [License and Credits](#license-and-credits)

## Usage

- **Passive time accumulation**: a Time in a Bottle in the player's inventory gains
  20 ticks (1 second) of stored time per second, up to `Max Stored Time`
  (default 622,080,000 ticks, about 360 days). The tooltip shows stored time and
  total accumulated time.
- **Duplicate handling**: if the inventory contains more than one bottle, any bottle
  holding less stored time than another is reset to zero every 10 seconds.
- **Speeding up blocks**: right-clicking a block consumes stored time and creates an
  invisible accelerator entity:
  - Tile entities (furnaces, brewing stands, ...) have `updateEntity` called
    repeatedly according to the rate.
  - Random-ticking blocks (wheat, sugar cane, saplings, ...) get extra `updateTick`
    attempts.
  - The first use costs 30 seconds (x1); each later use doubles the rate and extends
    its duration. The default maximum rate is `2^(Max Time Rate Power - 1) = 128`.
  - One use lasts 30 seconds (`Each Use Duration`), and the current rate is drawn on
    all six faces of the entity.
- **Sound**: upgrading the accelerator plays note block harp notes whose pitch rises
  with the rate.
- **Commands** (permission level 2, players only; affects every bottle in the
  inventory):
  - `/tiabf addTime <seconds>`
  - `/tiabf removeTime <seconds>`
- **Crafting** (shaped, 3x3):

  ```text
  Gold Ingot   Gold Ingot   Gold Ingot
  Diamond      Clock        Diamond
  Lapis Lazuli Glass Bottle Lapis Lazuli
  ```

- **Item ID**: `tiabf:time_in_a_bottle` (registered name `time_in_a_bottle`).

## Installation

- **GTNH / Forge 1.7.10**: download `tiabf-<version>.jar` from the
  [Releases page](https://github.com/jessie-dare/time-in-a-bottle-fossil/releases)
  and place it in the `mods/` folder of the client and server.
- **From source**: clone the repository and build it (see
  [Development and Build](#development-and-build)).

## Configuration

The configuration file is `config/tiabf.cfg` (category `Time In A Bottle: Fossil`).

| Option | Default | Range | Description |
| --- | --- | --- | --- |
| Max Time Rate Power | 8 | 1-12 | Maximum rate is `2^(value - 1)` (8 -> 128). |
| Each Use Duration | 30 | 1-60 | Duration of one accelerator use, in seconds. |
| Average Update Random Tick | 1365 | 600-2100 | Average interval between random-tick attempts, in ticks (vanilla averages about 1365). |
| Max Stored Time | 622080000 | 600-622080000 | Maximum stored time, in ticks. |
| Time Accelerator Entity ID | 21723 | 1-32767 | Mod-local network id of the accelerator entity. Must match between server and clients. |

## Compatibility

- Targets Minecraft 1.7.10, Forge 10.13.4.1614 and MCP `stable_12`.
- Built as Java 8 bytecode (via jabel), so it runs on the Java runtimes used by
  GTNH (Java 8 or Java 17+; GTNH's current installation guide recommends Java 25+).
  See [Installing and Migrating](https://wiki.gtnewhorizons.com/wiki/Installing_and_Migrating).
- Rendering uses the classic 1.7.10 `RenderEntity` / `FontRenderer` and
  fixed-function OpenGL API, which GTNH's Angelica / lwjgl3ify stack supports.

## Known Limitations

- 1.7.10 has no `isRandomlyTicking` block flag. Random-tick blocks are detected
  by checking whether the block class overrides `updateTick`, so a few
  non-random blocks that override `updateTick` (for example `BlockFalling`,
  `BlockFire`, some redstone or stairs blocks) are also treated as
  acceleratable. Right-clicking those wastes stored time and creates an inert
  accelerator entity.
- 1.7.10 has no per-item `inventoryTick`; accumulation and duplicate handling are
  driven by a server-side `PlayerTickEvent` handler (behavior matches the original).
- If the rate label's orientation or scale looks wrong under Angelica, adjust the
  `SCALE` / `FACE_OFFSET` constants in `RenderTimeAccelerator`.
- The accelerator entity ID is configurable; it must be identical on the server
  and all clients.

## Differences from Upstream

- Accumulation uses `PlayerTickEvent` instead of `Item#inventoryTick`.
- Random-tick detection uses reflection over the block class hierarchy
  (`RandomTickBlocks`, cached, matching both MCP and SRG method names).
- The rate label shows the actual rate; upstream displayed `2 x rate`, which did
  not match the effective speed.
- Command output is summarized once per command, and `removeTime` truncates each
  bottle's stored time independently.
- The recipe is built directly as a `ShapedRecipes` with exact metadata matching.
- Command and tooltip messages are localized through `en_US.lang` / `zh_CN.lang`.

## Development and Build

The project uses the [GTNewHorizons ExampleMod1.7.10](https://github.com/GTNewHorizons/ExampleMod1.7.10)
starter (RetroFuturaGradle). A JDK is required; the toolchain is tested with
Java 25 and produces Java 8 bytecode.

```bash
./gradlew setupDecompWorkspace   # first time: download and decompile MC 1.7.10 + Forge
./gradlew build                  # output in build/libs/
./gradlew runClient              # optional: launch the development client
```

Artifacts: `build/libs/tiabf-<version>.jar` (runtime), `-dev.jar` and `-sources.jar`.

Source layout (`src/main/java/com/haoict/tiab`):

| Path | Purpose |
| --- | --- |
| `Tiab.java` | Mod entry point, config, item and entity registration |
| `CommonProxy.java`, `ClientProxy.java` | Side-specific setup and renderer registration |
| `config/` | `Constants`, `NBTKeys`, `TiabConfig` |
| `items/` | `AbstractTiabItem`, `TimeInABottleItem` |
| `entities/TimeAcceleratorEntity.java` | Invisible accelerator entity and ticking logic |
| `events/TimeTickHandler.java` | Passive accumulation and duplicate reset |
| `commands/CommandTiab.java` | `/tiabf` command |
| `client/renderer/RenderTimeAccelerator.java` | Six-face rate label rendering |
| `utils/` | `RandomTickBlocks`, `PlaySound` |
| `api/TimeInABottleAPI.java` | API access to the item |

Resources live under `src/main/resources/assets/tiabf/` (languages in `lang/`,
animated item texture in `textures/items/`). Upstream code for reference is in
`legacy/` and is ignored by Git.

## License and Credits

- License: [MIT](LICENSE). Original copyright (c) 2015 lumien; standalone mod by
  [haoict](https://github.com/haoict/time-in-a-bottle).
- Item concept: [Random Things](https://github.com/lumien231/Random-Things) by
  Lumien231.
- Naming reference: [Time in a Bottle: Legacy](https://www.mcmod.cn/class/8070.html)
  (1.12.2 backport).
- Build toolchain: [GTNewHorizons ExampleMod1.7.10](https://github.com/GTNewHorizons/ExampleMod1.7.10).
- Issues and feedback: [GitHub Issues](https://github.com/jessie-dare/time-in-a-bottle-fossil/issues).
