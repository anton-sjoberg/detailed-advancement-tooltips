# Detailed Advancement Tooltips

A client-side Fabric mod for **Minecraft 26.4** that adds detailed, real-time progress checklists directly inside advancement tooltips so you can see exactly what you still have left to do for the game's grindiest "collect them all" advancements.

## Features

- **Shows what remains at a glance**: Displays missing items (`✗`) by default along with a progress bar and `completed/total (%)` counter, even at `0%` progress.
- **Hold `Shift` for full breakdown**: Hold `Shift` while hovering an advancement to include completed items (`✓`), or to inspect the full completed list after finishing an advancement.
- **Scrollable multi-column layout**: Automatically adapts between 1–3 columns, stays clamped inside the screen around the vanilla tooltip, and supports mouse-wheel scrolling when lists overflow.
- **Tracks all multi-requirement advancements** (including datapack/modded advancements with multiple requirements):
  - **Adventuring Time** (`minecraft:adventure/adventuring_time`) — all 57 Overworld biomes
  - **Monsters Hunted** (`minecraft:adventure/kill_all_mobs`) — all 42 hostile mobs
  - **A Balanced Diet** (`minecraft:husbandry/balanced_diet`) — all 40 edible foods
  - **Two by Two** (`minecraft:husbandry/bred_all_animals`) — all 26 breedable animals
  - **A Complete Catalogue** (`minecraft:husbandry/complete_catalogue`) — all 11 cat variants
  - **The Whole Pack** (`minecraft:husbandry/whole_pack`) — all 9 wolf variants
  - **Smithing with Style** (`minecraft:adventure/trim_with_all_exclusive_armor_patterns`) — all 8 exclusive armor trims
  - **Hot Tourist Destinations** (`minecraft:nether/explore_nether`) — all 5 Nether biomes
  - **When Squads Attack** (`minecraft:husbandry/leash_all_frog_variants`) — all 3 frog variants
  - **Respecting the Remnants** (`minecraft:adventure/salvage_sherd`)
- **Live active-effect tracking**:
  - **A Furious Cocktail** (`minecraft:nether/all_potions`) — all 18 potion effects
  - **How Did We Get Here?** (`minecraft:nether/all_effects`) — all 35 status effects

## Requirements

- **Minecraft**: `26.4`
- **Fabric Loader**: `>=0.20.1`
- **Fabric API**: `26.4`
- **Java**: `25`

## Installation

1. Download or build `detailed-advancement-tooltips-1.0.0+26.4.jar`.
2. Place the `.jar` into your Minecraft instance's `mods/` folder.
3. Launch Minecraft `26.4` with Fabric Loader.

## Building from Source

```bash
./gradlew test build
```

The built mod JAR will be output to `build/libs/detailed-advancement-tooltips-1.0.0+26.4.jar`.

## Versioning & Branches

- Mod versions follow `<mod_version>+<minecraft_version>` (for example, `1.0.0+26.4`).
- `main` tracks the newest supported Minecraft version, while version-specific branches (such as `26.4`) track individual Minecraft releases while keeping the core `x.x.x` mod version consistent across branches.

## License

MIT
