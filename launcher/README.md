# 棱凝 leaning · 启动器

跨平台启动器（Windows / Linux），内置 JRE 与 Prism Launcher 便携版，双击即玩，无需安装 Java、无需微软账号。

## 下载
- Windows：`leaning-launcher-win-x64.zip` → 解压后运行 `leaning-launcher.exe`
- Linux：`leaning-launcher-linux-x64.tar.gz` → 解压后运行 `leaning-launcher/bin/leaning-launcher`

## 使用
1. 解压到任意目录（路径不要含中文/空格最佳）。
2. 运行启动器。
3. 填写：
   - **玩家名**：离线模式下的显示名（随意，进服后由游戏内登录覆盖层用 `login <密码>` 鉴权）
   - **服务器地址**：如 `your-server:25565`（本地服填 `localhost:25565`）
4. 点「启动游戏」。
5. 首次启动会下载 Minecraft 1.21.6 + Fabric + 模组（Sodium / Iris / Voxy / 本模组），体积较大，请耐心。
6. 游戏窗口出现后，用游戏内登录覆盖层输入密码进服。

「仅打开 Prism」按钮可打开 Prism 主界面自行管理实例。

## 技术说明
- 引擎：Prism Launcher 11.0.3 便携版（离线启动 `--offline`，免微软账号）
- 实例由 `.mrpack` 解包生成，含本模组 + Sodium/Iris/Voxy + 光影配置
- MC 服务端为离线模式（`online_mode=false`），故无需正版账号
- 版本对齐：MC 1.21.6 / Fabric / Fabric API 0.128.2 / Sodium 0.6.13 / Iris 1.9.0 / Voxy 0.2.4

## 目录
- 启动器目录下的 `app/prism/` 为内嵌 Prism 引擎（只读）
- 用户数据（实例、缓存、配置）在：
  - Windows：`%APPDATA%/leaning-launcher/prism-data`
  - Linux：`~/.leaning-launcher/prism-data`
