# IBE Editor Rebooted (1.21.1, Fabric)

A simple GUI mod to edit an item, a block or an entity in your current world.

**IBE Editor Rebooted** is a community continuation of the original [IBE Editor](https://github.com/skyecodes/IBE-Editor) by **skyecodes**, which was archived in October 2024 after almost 8 years of maintenance. The original mod stopped at Minecraft 1.20.4 because the replacement of NBT by data components in 1.20.5 required a rewrite of large parts of the editor. This reboot completes that rewrite and ports the mod to modern Minecraft versions on both NeoForge and Fabric.

## This branch

This project builds the **Fabric Loader** version for **Minecraft 1.21.1**. It requires **Java 21** and the [Fabric API](https://modrinth.com/mod/fabric-api) mod at runtime. Gradle itself must run on a Java 25 JVM (as configured in `.github/workflows/build.yml`); the mod code is compiled with an auto-provisioned Java 21 toolchain.

The other combinations are maintained in separate branches:

| Branch | Loader | Minecraft | Java | Requirements |
|---|---|---|---|---|
| `1.21.1-fabric` (this branch) | Fabric Loader | 1.21.1 | 21 | [Fabric API](https://modrinth.com/mod/fabric-api) |
| `1.21.1-neoforge` | NeoForge 21.1.x | 1.21.1 | 21 | — |
| `26.1.2-neoforge` | NeoForge 26.1.x | 26.1.2 | 25 | — |
| `26.1.2-fabric` | Fabric Loader | 26.1.2 | 25 | [Fabric API](https://modrinth.com/mod/fabric-api) |

## Features

This mod is primarily aimed at server admins and map makers. It allows you to edit anything on your item, block or entity, directly in the game using a simple user interface.

The default keybinds are `I` for the Item Editor, `N` for the NBT Editor and `R` for the SNBT Editor.

### Item Editor
- Name (with an italic toggle), Lore with formatting
- Enchantments
- Attribute Modifiers
- Hide Flags
- Can place on / Can destroy
- Potion effects

### Block Editor
- Block state
- Container name, lock code

### Entity Editor
- Name
- Health
- Misc attributes: Invulnerable, Silent, Glowing, No gravity, Fire

### NBT Editor
- Can edit items, block entities and entities
- Add, remove, edit tags
- Cut, copy, paste tags

### SNBT Editor
- Can edit items, block entities and entities
- Text formatting

## What is new in the reboot

- Rewritten for the data component system (Minecraft 1.20.5+): item editing now uses data components instead of NBT
- Ports for Minecraft 1.21.1 and 26.1.2, on both NeoForge and Fabric
- An italic toggle in the item editor: control whether renamed items render in italics
- Fixed item characteristics (renaming, enchantments, attributes and more) that broke with the component migration

## Building

```shell
./gradlew build
```

The mod JARs are written to `build/libs`. Run Gradle on Java 25; the mod code is compiled with an auto-provisioned Java 21 toolchain.

## GitHub Actions

The project ships with a ready-made workflow (`.github/workflows/build.yml`):

- On every push and pull request it first verifies that the source contains no comments (`scripts/check_no_comments.py`), then builds the mod and uploads the JARs as workflow artifacts.
- Pushing a tag starting with `v` (for example `v3.0.0`) additionally publishes a GitHub Release containing the mod JARs.

## Code style

This repository deliberately contains **no comments** in any first-party source file (Java, Gradle, TOML, JSON, YAML, properties, Python). The rule is enforced by `scripts/check_no_comments.py`, which also runs in CI. The only files that keep their comments are the unmodified standard Gradle wrapper scripts (`gradlew`, `gradlew.bat`, `gradle/wrapper/`), which are part of the Gradle toolchain and must stay intact.

## Publishing checklist

If you fork or reuse this project, remember to:

1. Replace the `contact` URLs in `fabric/src/main/resources/fabric.mod.json` with your own repository links.
2. Adjust `mod_version` in `gradle.properties` before tagging a release.

## Credits

- **skyecodes** — original [IBE Editor](https://github.com/skyecodes/IBE-Editor), including the bundled GUAPI and Data Bindings libraries
- **Emex** — logo

## License

MIT, same as the original mod. See [LICENSE](LICENSE).
