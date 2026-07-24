# EMBRYO User Client

Player client for connecting to the EMBRYO// Pumpkin server: a modded vanilla Minecraft client.

## Stack
- Minecraft Java Edition (vanilla rendering)
- Fabric loader
- Voxy mod (super view-distance: does NOT load chunks, uses baked voxel data)
- Wrapper mod stub for the finite wrapping world (WIP)

## Quick start
1. Install Minecraft Java Edition
2. Install Fabric loader
3. Drop in mods: Voxy + this repo wrapper
4. Multiplayer -> add server -> address <Pumpkin server address>
5. Join to enter the pre-made large finite map (finite, wrapping)

## Permissions
Enforced server-side (Pumpkin): normal players default to no op; operator granted via ops config. The client contains NO permission system.

> This repo is a modpack / launch setup, not a from-scratch render engine.