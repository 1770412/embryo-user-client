# EMBRYO// 架构框架（Framework v0.1）

> 这是**框架骨架**，参考现成方案搭好分层与模块边界。具体数值/行为待用户进一步确认，不在本框架内定死。

## 0. 已确认约束
- **Paper/Spigot 太重**：3050 笔记本（4G 显存 / 15G 内存）撑不住 → 不用 Java 服。
- **Pumpkin（Rust, 1.21.3）轻量能跑，但无插件 API** → 游戏机制用 Rust 源码扩展，做成模块化 `mechanics` 框架。
- **Voxy 需要 MC ≥ 1.21.6**；当前 Pumpkin 是 1.21.3 → 超视距方案为**待确认项**，框架预留渲染槽（version-parametric）。

## 1. 总体分层
```
[ 用户客户端 ]   MC + Fabric + Sodium + (Voxy / 替代超视距) + embryo-client(mod)
       │   TCP 25565 (MC 协议) / 可选 RCON
[ 服务端核心 ]   Pumpkin  (protocol + world host, 轻量)
       │   Rust mechanics 框架 (事件钩子)
[ 机制模块 ]     auth / permissions / shops / menu / loot_refresh / regen / world-wrap
       │   RCON / HTTP
[ 管理/自动化 ]  Node 面板(现有) + embryo-console(Rust RCON 控制台, 私有)
```

## 2. 服务端机制框架（扩展 Pumpkin 源码，Rust）
统一 trait + 事件总线（模块边界参考 LuckPerms / AuthMe / ChestShop / DeluxeMenus）：
```rust
trait Mechanic {
    fn name(&self) -> &str;
    fn on_event(&self, ev: &GameEvent);
    fn tick(&self, dt: Duration);
}
enum GameEvent { PlayerJoin, PlayerMove, BlockBreak, ChestInteract, DimensionChange, /* ... */ }
```
模块（每个先留骨架：trait + 钩子 + 配置，具体规则后续确认）：

- **auth（登录门禁）** 参考 AuthMe / LoginSecurity：join 后玩家冻结（禁移动/破坏/交互）直到通过账号校验；账号存 SQLite/JSON（离线账号）。框架提供冻结 + 校验事件；账号后端待确认。
- **permissions（安保 / 自动化）** 参考 LuckPerms：group/role 模型，默认非 op，ops 由配置指定；暴露 RCON/HTTP 给 Node 面板做自动化。
- **shops（玩家商店）** 参考 ChestShop：箱子 + 标牌 = 商店；框架提供 `chest_interact` 钩子 + 商店登记表。
- **menu（系统菜单）** 参考 DeluxeMenus / Essentials：按键开 GUI，含回死亡点 / 设传送点 / 商店入口；框架提供 menu 钩子（客户端配合渲染）。
- **loot_refresh（结构箱子刷新）** 参考 loot-refresh 插件：扫描结构箱子，按计时重置战利品（末地船 / 村庄等）。
- **regen（资源缓慢恢复）** 参考 resource-regen：地层模拟 tick，缓慢恢复被破坏的矿 / 方块。
- **world-wrap（环世界）** 自定义：主世界有限半径 `R`，坐标 wrap（环面拓扑）；下界 / 末地半径 = `8R`。框架提供 world-border + wrap 变换。

## 3. 用户客户端（embryo-user-client，模组包）
- MC（版本待定：1.21.3 或 1.21.6+）+ Fabric + Sodium + (Voxy / 替代超视距) + 自研 `embryo-client` mod。
- `embryo-client` 模块：
  - `render/seam`：边界外按 wrap 距离偏移复制一份世界，消除接缝（配置 wrap 尺寸）。
  - `auth/ui`：登录提示 GUI（由服务端 auth 门禁驱动）。
  - `menu/ui`：系统菜单 GUI（回死亡点 / 传送点 / 商店），配合服务端 menu 钩子。
  - `hud`：登录态 / 坐标 / wrap 指示。
- 打包：Prism `mmc-pack.json` + `modlist.html`（自动下载 mods）+ 服务器连接说明。

## 4. 管理 / 自动化
- 现有 Node 面板 + RCON（Pumpkin 支持）保留；扩展 mechanics HTTP API（触发刷新、审计商店等）供自动化。

## 5. 待确认项（用户拍板）
1. MC 版本 / 超视距方案（Voxy ≥ 1.21.6 vs 1.21.3 替代）。
2. 登录账号后端（离线自建库 vs 正版）。
3. 各机制具体数值 / 规则（刷新周期、恢复速率、商店税率等）。
4. 在线人数 / 内存预算（决定模拟距离、regen 频率）。
