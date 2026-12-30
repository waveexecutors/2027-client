# 2027 Client

An independently implemented Fabric client mod for Minecraft Java 1.21.11.

## Build
GitHub Actions builds the mod after source changes and on manual dispatch. Download the `2027-client-1.21.11` artifact from a successful Actions run.

## Modules
- Combat: Trigger Bot, Hit Select, Auto Mace
- Movement: Sprint, Speed, Strafe, Auto Jump
- Render: Zoom, Player Radar
- Player: Auto Tool
- World: Base Finder, Chunk Finder
- Client: UI sounds, smooth GUI animation, rainbow accent and finder HUD settings

Open the ClickGUI with **Right Shift**. Module states and interface preferences are stored in the Minecraft config folder.

## Finder limitations
Base Finder inspects block entities in chunks currently loaded by the client. Chunk Finder samples nearby surface layers for common player-built block types. Neither module can reveal unloaded chunks or data the server has not sent.

Combat and movement helpers remain subject to server rules and anti-cheat behavior.

## Source
The implementation in this repository is independently written and does not bundle third-party client source.
