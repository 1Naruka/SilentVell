# SilentVeil

A player anonymity and immersion mod for Minecraft 1.20.1 (Forge), made for roleplay and hardcore servers where player names and online lists get in the way.

## Features

- **No Nametags:** Hides player nametags regardless of distance, line of sight, teams, or invisibility.
- **Locked Chat (Bed-Safe):** Disables the chat HUD, chat/command inputs, and chat visibility controls without breaking beds. Players can still sleep and leave beds normally.
- **No Online Lists or Social Menus:** Blocks the Tab list, Social Interactions, Player Reporting screens, and removes the report button from the Pause Menu. Rebinding keys does not bypass these restrictions.
- **Hidden Scoreboards:** Hides scoreboard sidebars and below-name objectives for non-OP players.
- **Anonymous Books and Player Heads:** Masks signed book authors on the client and replaces the author tag in server NBT. Player heads use a generic name and the default skin in both inventories and the world.
- **OP Bypass:** Operators can press `Alt + W` to temporarily toggle access to chat, Tab, and normal voice menus.

## Optional Integrations

Auto-detected when installed (not required):

- **Jade & Jade Addons:** Blocks players from appearing in tooltips and hides owner names on tamed pets.
- **Simple Voice Chat:** Replaces the full online list in Adjust Volumes with an anonymous list showing only who you are looking at or who spoke recently, with live speaker indicators. Also disables the volume search bar, masks names/skins in group menus, and removes the top-right group speaking overlay.

## Configuration

Every feature can be toggled or tuned in `config/silentveil-common.toml`, including the required OP level, Simple Voice Chat look range, and recent speaker timer.

On multiplayer servers, the server syncs its config to players on join and reload, so server rules always take priority over local client files.

For full anonymity before players join, set `hide-online-players=true` in `server.properties`.

## Installation

- Requires Minecraft 1.20.1, Forge, and Java 17.
- Install on both client and server.

## Building

```bash
./gradlew build
