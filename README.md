# EMBRYO User Client (framework v0.1)

Player client for connecting to the EMBRYO// server — a modded vanilla Minecraft client.
**This is a framework skeleton**, not a finished product. Specific behaviors are confirmed later by the project owner.

## Stack
- Minecraft Java Edition (vanilla rendering)
- Fabric loader
- Sodium (performance)
- Voxy (super view-distance, does NOT load chunks) — **TODO: requires MC ≥ 1.21.6; version pending** (see below)
- `embryo-client` — our framework mod (seam rendering / login+menu UI hooks / HUD)

## Architecture
See [`ARCHITECTURE.md`](./ARCHITECTURE.md) for the full framework (server mechanics, client modules, open decisions).

## Install (players)
1. Install Minecraft Java Edition.
2. Install Prism Launcher (or any Fabric-capable launcher).
3. Import `mmc-pack.json` (Prism reads it) — it pulls Minecraft 1.21.3 + Fabric loader + Fabric API + Sodium automatically.
4. Build & drop `embryo-client.jar` (from this repo) into `mods/`.
5. Multiplayer → add server → address `<EMBRYO server address>`.
6. Join to enter the pre-made large finite wrapping map.

## Build the mod (developers)
Requires JDK 21 + Gradle (Fabric Loom).
```
./gradlew build        # outputs build/libs/embryo-client-0.1.0-framework.jar
```
Config lives in `config/embryo-client.json` (generated on first run): `wrapRadius` (Overworld finite radius; Nether/End = 8x), `seamRender`, `loginGate`.

## Open decisions (owner to confirm)
- MC version / super-distance: Voxy needs ≥ 1.21.6; current target is 1.21.3.
- Login backend (offline self-built accounts vs Mojang).
- Per-mechanic numbers (refresh cadence, regen rate, shop tax, etc.).

> The client contains NO permission system — permissions/security are enforced server-side.
