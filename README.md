# 棱凝 leaning User Client

Player client for the 棱凝 leaning server — a modded vanilla Minecraft client.

## Stack (MC 1.21.6)
- Minecraft Java Edition 1.21.6 (vanilla rendering)
- Fabric loader 0.19.3
- Fabric API 0.128.2+1.21.6
- Sodium 0.6.13 (mc1.21.6)
- Voxy 0.2.4-alpha — super view-distance: bakes the world into voxels, does NOT load/simulate chunks
- leaning-client (this repo) — wrap-world seam, login gate UI, system menu, loot-refresh HUD

## Install (Prism Launcher)
1. Import `mmc-pack.json` (sets MC 1.21.6 + Fabric).
2. Drop the mods from `modlist.html` into the instance `mods/` folder (or let the pack pull them).
3. Multiplayer → add server → `<Pumpkin server address>`.
4. Join: you'll be frozen until you log in (offline account), then explore the finite wrapping map.

## Permissions
Enforced server-side (Pumpkin): normal players default to no op; operator granted via ops config. The client contains NO permission system.

## Repo layout
- `src/` — leaning-client Fabric mod (Java)
- `mmc-pack.json`, `modlist.html` — launcher pack
- `ARCHITECTURE.md` — full framework (server mechanics, client modules, open decisions)

> This repo is a modpack / launch setup, not a from-scratch render engine.
