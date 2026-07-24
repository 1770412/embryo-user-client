# 棱凝 leaning 架构框架（Framework v0.2）

> 框架骨架，参考现成方案搭好分层与模块边界。具体数值/行为待进一步确认，不在本框架内定死。

## 0. 已确认决策（2026-07-24 更新）
- **服务端**：Pumpkin（Rust），需从 1.21.3 升级到 **1.21.6+**（WSL 重建对应版本）——因为 Voxy 需要客户端 ≥1.21.6，而客户端与服务端协议必须一致。Pumpkin 目标追踪最新 MC，故存在 1.21.6+ 构建；升级代价主要是 WSL 重建 + 回调联调。若某 1.21.6 精确版暂缺，则取最近可用 ≥1.21.6 版本。
- **客户端**：MC **1.21.6** + Fabric loader 0.19.3 + Fabric API 0.128.2+1.21.6 + Sodium 0.6.13 + **Voxy 0.2.4-alpha** + 自研 `leaning-client` mod。
- **超视距**：采用 Voxy（烘焙体素八叉树，不加载/模拟区块）——契合"超大预制地图 + 超视距但不加载区块"。
- **登录账号**：自建离线账号库（SQLite），不依赖正版验证。服务端 auth 门禁冻结未登录玩家。
- **结构箱子刷新**：参考饥饿游戏（Hunger Games）——玩家开箱取走物品后，箱面显示**固定倒计时**，到点重置战利品。
- **玩家商店税率**：低税率（参考主流服 ~1–5% 或固定小额），具体值后续定。
- **在线人数 / 模拟距离**：在线上限 = 服务器硬上限再砍一些（留余量）；模拟距离正常（不拉大）。

## 1. 总体分层
```
[ 用户客户端 ]   MC 1.21.6 + Fabric + Sodium + Voxy + leaning-client(mod)
       │   TCP 25565 (MC 协议) / 可选 RCON
[ 服务端核心 ]   Pumpkin 1.21.6+  (protocol + world host, 轻量)
       │   Rust mechanics 框架 (事件钩子)
[ 机制模块 ]     auth / permissions / shops / menu / loot_refresh / regen / world-wrap
       │   RCON / HTTP
[ 管理/自动化 ]  Node 面板(现有) + leaning-console(Rust RCON 控制台, 私有)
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

- **auth（登录门禁）** 参考 AuthMe / LoginSecurity：join 后玩家冻结（禁移动/破坏/交互）直到通过账号校验；账号存 SQLite（离线账号库）。框架提供冻结 + 校验事件。
- **permissions（安保 / 自动化）** 参考 LuckPerms：group/role 模型，默认非 op，ops 由配置指定；暴露 RCON/HTTP 给 Node 面板做自动化。
- **shops（玩家商店）** 参考 ChestShop：箱子 + 标牌 = 商店；框架提供 `chest_interact` 钩子 + 商店登记表；交易抽低税率。
- **menu（系统菜单）** 参考 DeluxeMenus / Essentials：按键开 GUI，含回死亡点 / 设传送点 / 商店入口；框架提供 menu 钩子（客户端配合渲染）。
- **loot_refresh（结构箱子刷新）** 参考 Hunger Games / loot-refresh：扫描结构箱子，玩家取走物品即启动**固定倒计时**，到点重置该箱战利品（末地船 / 村庄等）；箱面倒计时由客户端 HUD 渲染。
- **regen（资源缓慢恢复）** 参考 resource-regen：地层模拟 tick，缓慢恢复被破坏的矿 / 方块。
- **world-wrap（环世界）** 自定义：主世界有限半径 `R`，坐标 wrap（环面拓扑）；下界 / 末地半径 = `8R`（主世界 1/8 比例的八倍限制）。框架提供 world-border + wrap 变换 + 边界外复制渲染（客户端 seam 模块配合）。

## 3. 用户客户端（leaning-user-client，模组包）
- MC 1.21.6 + Fabric 0.19.3 + Fabric API 0.128.2 + Sodium 0.6.13 + Voxy 0.2.4-alpha + 自研 `leaning-client` mod。
- `leaning-client` 模块：
  - `render/seam`：边界外按 wrap 距离偏移复制一份世界，消除接缝（配置 wrap 尺寸）。
  - `auth/ui`：登录提示 GUI（由服务端 auth 门禁驱动）。
  - `menu/ui`：系统菜单 GUI（回死亡点 / 传送点 / 商店），配合服务端 menu 钩子。
  - `hud`：登录态 / 坐标 / wrap 指示 / 箱子刷新倒计时。
- 打包：Prism `mmc-pack.json` + `modlist.html`（自动下载 mods）+ 服务器连接说明。

## 4. 管理 / 自动化
- 现有 Node 面板 + RCON（Pumpkin 支持）保留；扩展 mechanics HTTP API（触发刷新、审计商店等）供自动化。

## 5. 待确认项（用户拍板）
1. ~~MC 版本 / 超视距方案~~ → 已定：1.21.6 + Voxy。
2. ~~登录账号后端~~ → 已定：离线自建库（SQLite）。
3. 各机制具体数值 / 规则（刷新周期时长、恢复速率、商店税率精确值、在线硬上限）。
4. ~~在线人数 / 内存预算~~ → 原则已定：上限砍余量、模拟距离正常；具体数字待定。
5. **Pumpkin 1.21.6+ 构建验证**：升级部署版 Pumpkin 到 1.21.6+（WSL 重建 + 联调回归）。
