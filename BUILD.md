# 构建与发布指南（在「有正常网络 + JDK21」的机器上执行）

本仓库的源代码与打包配置已就绪，但 **mod 本体 jar 与完整的 `.mrpack` 需要在你自己的机器上构建**——
沙箱环境（WorkBuddy 会话机）受出口策略限制，既无法 `git push` 写 GitHub，也无法拉取 Gradle / Minecraft 等大体积依赖
（实测：小文件下载正常，>100MB 的二进制被代理限速到 ~40KB/s 后 504 / 超时）。

所以流程是：**本仓库先以 `git bundle` 形式交到你手上 → 你在另一台电脑 push + build → 得到可发布的 `.mrpack`。**

---

## 前置条件（构建机）

- **Git**，且已登录 GitHub（能往 `1770412/leaning-user-client` push）
- **JDK 21**（MC 1.21.6 + Fabric Loom 1.9 强制要求；JDK 17 会直接拒）
- **Gradle 8.10**（或本地有 `gradle` 命令，仓库未带 `gradlew` 见下）
- **Python 3**（跑 `pack.py`）
- **正常网络**（不被限速的代理 / 直连）

---

## 步骤

```bash
# 1) 把 bundle 克隆成普通仓库（bundle 已含完整历史，且把远程旧骨架当祖先 → push 是快进）
git clone leaning-user-client.bundle leaning-user-client
cd leaning-user-client

# 2) 指向真实远程并推送（首次需你输入 GitHub 凭证）
git remote set-url origin https://github.com/1770412/leaning-user-client.git
git push -u origin main

# 3) 构建 mod jar
#    若本机没装 Gradle，先生成 wrapper（需要联网拉一次 Gradle 8.10）：
#      gradle wrapper --gradle-version 8.10
#    然后：
./gradlew build            # 或：gradle build
#    产物：build/libs/leaning-user-client-1.0.0.jar

# 4) 把 jar 放进 mods/，重跑打包脚本生成【含本模组】的完整 .mrpack
cp build/libs/leaning-user-client-1.0.0.jar mods/
python pack.py            # 输出 leaning-user-client-v1.0.0.mrpack

# 5) 把 jar 和完整包一起提交回仓库（方便以后别人直接下载，无需再 build）
git add -A
git commit -m "build: add mod jar + complete .mrpack"
git push
```

---

## 用户怎么用 `.mrpack`

玩家用支持 Modrinth 格式的启动器（Prism Launcher / Modrinth App / 官方 launcher 的导入等）导入
`leaning-user-client-v1.0.0.mrpack` 即可：依赖（Fabric API / Sodium / Iris / Voxy / Photon 光影）会自动从
Modrinth CDN 拉取，登录 UI 与 Voxy 环面接缝渲染随 mod 启用，**Photon 光影通过 `config/optionsshaders.txt`
开机自动加载**，零手动配置。

> 注意：`.mrpack` 里 **不包含** Photon 的二进制本身，只在 `modrinth.index.json` 里写了它的 Modrinth 版本，
> 由启动器导入时按需下载——这点符合 Modrinth 规范，不影响一键使用。

---

## 版本兼容（硬约束）

- MC 1.21.6 ↔ Fabric loader 0.16.14 ↔ Fabric API 0.128.2 ↔ Sodium 0.7.3 ↔ Iris 1.9.6 ↔ Voxy 0.2.4-alpha ↔ Photon 1.3b
- **客户端协议版本必须与服务端（Pumpkin，当前 1.21.6 / protocol 771）一致**，否则进不了服。
- 升级任一依赖前先核对整套版本矩阵，Voxy 因 mixin 注入渲染内部、版本耦合强，不要随便跨小版本。

---

## 沙箱限制备忘（开发参考，用户无需操作）

- 沙箱可 `git fetch` / `ls-remote`（只读通），但 `git push` 写被出网策略阻断（Connection reset / 150s timeout）。
- 沙箱出口代理对大文件 HTTPS 下载限速 ~40KB/s 后超时（curl exit 28）；小请求（HEAD / API / 1MB 级 jar）正常。
- 因此 WorkBuddy 会话机只能产出源码 + 打包配置 + 自包含 bundle，**不能**在此 build 或 push。
