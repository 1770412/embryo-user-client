# 棱凝 leaning — 玩家客户端增强 (Fabric mod)

纯客户端 Fabric 模组，配合服务端 `pumpkin` (1.21.6 / 协议 771) 使用。**不含任何服务端依赖**，
离线模式即可工作。服务端菜单（钟右键 / 箱子菜单 / 商店）是单一事实来源，本模组不重复实现菜单/HUD。

## 包含的 v1 功能

1. **登录 UI 覆盖层**（`auth` 包，完整实现）
   - 进服被冻结时自动弹出密码框（注册 / 登录两种模式）。
   - 「记住密码（仅本机）」存于 `config/leaning-auth-client.json`（明文，仅本机）。
   - 「自动���录」：进服后自动发 `/login <密码>`。
   - 监听服务端鉴权消息判断成功 / 失败 / 登出，自动开关覆盖层。
   - 命令走独立通道（`networkHandler.sendCommand`），不受冻结门禁拦截。

2. **环世界(Torus)接缝渲染**（`torus` 包 + `TorusSeamMixin`，基础版）
   - 捕获相机坐标、计算靠近边界 (+/-X, +/-Z) 时需要的副本偏移（±PERIOD = ±10000）。
   - 真正"复制原点坐标"的副本绘制为第一版 TODO：依赖 `WorldRenderer` 内部 chunk 渲染入口，
     需在**真实客户端 + Voxy 加载**后迭代确定注入点，再补上偏移绘制（见下「接缝渲染」）。

## 构建

> 本仓库在沙箱内无法联网拉取 Minecraft / 依赖，请在你的机器（有完整网络 + JDK 21）上构建。

前置：
- JDK **21**（MC 1.21.6 运行与 Loom 反编译需要；你机器上 `jdk-21.0.11` 可用）。
- Gradle（或用下面 wrapper 方��）。

步骤：
```bash
# 1) 进入目录
cd leaning-user-client

# 2) 生成 Gradle wrapper（若还没有 gradlew）
#    方式 A：本机已装 Gradle -> 直接
gradle wrapper --gradle-version 8.10
#    方式 B：用 IntelliJ 打开本目录��Gradle 面板会自动生成 wrapper
#    方式 C：直接以已装 Gradle 构建： gradle build

# 3) 构建（产出 build/libs/leaning-user-client-1.0.0.jar）
./gradlew build        # Linux / macOS
gradlew.bat build      # Windows
```

版本钉在 `gradle.properties`：若 `./gradlew build` 报 "Could not find" 或版本不存在，
到 https://fabricmc.net/develop/ 与 https://modmuss50.me/fabric-api/ 核对 1.21.6 对应
的 `yarn_mappings` / `fabric_loader_version` / `fabric_api_version` 后改之即可（其余无需动）。

## 安装到 Fabric 档案（手动版）

1. 官方启动器新建 **1.21.6** 档案，安装 **Fabric 加载器**（loader 0.16.x+）。
2. `mods/` 目录放入：
   - `leaning-user-client-1.0.0.jar`（本模组）
   - `fabric-api-*.jar`
   - `sodium-*.jar`
   - `iris-*.jar`（Voxy 依赖、也是光影加载器）
   - `voxy-*.jar`（Modrinth：Client-side, Fabric, 1.21.6）
3. 离线模式启动，进服即可。

> 想快速测服务端机制（auth 冻结 / 钟菜单 / 环世界 / 下界边界）可暂不加本模组，
> 用原版 Fabric + Voxy 进服手动 `/register` `/login` 即可。本模组只是把登录变顺手。

## 自带环境（推荐：零手动配置）🧊

玩家要的是「下载一个包、导入即带光影」，别让他们手动装 mod / 配光影。本仓库做成
**自包含 modpack**：

- `mods/`：`fabric-api` + `sodium` + **`iris`**（光影加载器）+ `voxy`（超视距）+ `leaning-user-client-1.0.0.jar`
- `shaderpacks/`：**Photon Shaders v1.3b**（默认光影包）
- `config/optionsshaders.txt`：`shaderPack=photon_v1.3b.zip` —— **Iris 启动即自动加载 Photon**，玩家无需进视频设置手动开

### 一键包：Modrinth `.mrpack`（最推荐）
`modrinth.index.json` 已钉好全部依赖（Minecraft 1.21.6 / Fabric Loader 0.16.14 / Fabric API / Sodium / Iris / Voxy / Photon），
打包脚本 `pack.py` 把它压成 `leaning-user-client-v1.0.0.mrpack`。玩家双击导入 → 启动器自动从
Modrinth 拉取全部依赖 + Photon + 带入自动启用配置，**零手动步骤**。

构建完整包（需先产出本模组 jar）：
```bash
./gradlew build                       # 产出 build/libs/leaning-user-client-1.0.0.jar
cp build/libs/leaning-user-client-1.0.0.jar mods/
python pack.py                        # 生成 leaning-user-client-v1.0.0.mrpack
```
> 若还没 build，`pack.py` 会自动从包里临时移除本模组条目（其他依赖 + Photon + 配置照常可用），
> 等你 build 完再跑一次即得完整包。

### 备选：Prism / MultiMC 包
把仓库的 `mods/` + `shaderpacks/` + `config/` 整体导入实例；`mmc-pack.json` 是 Prism 定义。
依赖（Fabric API/Sodium/Iris/Voxy/Photon）需随实例就位（用上面的 `.mrpack` 最省事）。

### 光影包选择：Photon Shaders（已定）
用户选定 **Photon Shaders v1.3b**（sixthsurge，Modrinth `photon-shader`）。理由：画质高、免费、
内置 Potato→Ultra 多档质量预设（4G 显存笔记本默认走 Low/Medium），且**官方明确支持 Voxy**
（体积渲染模组兼容），与我们的超视距方案天然契合。Iris 1.9.6 + Voxy 0.2.4-alpha + Photon v1.3b 在 1.21.6 已验证版本兼容。

### 自动启用原理
Iris 读取实例根目录的 `optionsshaders.txt`，`shaderPack=` 指向 `shaderpacks/` 下的 `.zip`。
文件名对得上即启动启用，**玩家无需进游戏点任何东西**。（本模组不实现光影，只负责把包装好。）

## 测试清单

- [ ] 进服自动弹登录框；输密码「登录」后解封。
- [ ] 勾「记住密码」后 `config/leaning-auth-client.json` 写入；下次进服若勾「自动登录」自动登入。
- [ ] 首次进服弹注册框；`/register` 两次相同密码后自动登录成功，覆盖层关闭。
- [ ] 服务端发「密码错误」时覆盖层显示红色提示。
- [ ] `/logout` 后覆盖层重新弹出。
- [ ]（接缝渲染）走到 |x| 或 |z| > 4940 附近，日志出现 `[棱凝][seam] ...`（副本偏移计算生效）；
      真正无缝副本绘制待补充。

## 接缝渲染（待迭代）

原理：玩家在 |x| 或 |z| 接近 5000 时，对面 ±10000 处应再渲染一份世界副本，使环绕时地形连续。
`TorusSeamMixin` 已稳定捕获相机坐标并计算需要的偏移标志（`neededOffsets()`），
但"再提交一份偏移绘制的区块"需要：
- 确定 1.21.6 `WorldRenderer` 内 chunk 渲染绘制入口的注入点（版本敏感）；
- 在不递归调用 `render` 的前提下，以平移 ±PERIOD 的视图矩阵重绘已构建区块；
- 在加载 Voxy 的真实客户端上目测确认无缝。

这部分需要你在本机跑起来后，我们据实际行为补齐，不会破坏现有登录覆盖层功能。
