# shaderpacks/

把默认光影包（`.zip`）放在本目录，玩家导入实例后即生效。

## 默认选择（待用户拍板）
- **推荐：Complementary Shaders (Reimagined)**
  - 画质高、免费、内置 Performance 档，适配 4G 显存笔记本。
  - Modrinth 项目：`UMjvKG5S`
  - 文件名形如 `ComplementaryShaders_r5.5.1.zip`（具体版本号以下载为准）。
- 备选：BSL / Sildur's Vibrant（更轻或更强风格）。

## 自动启用（关键）
本目录的光影包 + 实例根目录 `config/optionsshaders.txt` 里的
`shaderPack=<文件名>` 配对后，**Iris 启动即自动加载**，玩家无需进视频设置手动开。

所以两者必须对齐：
1. 这里放 `ComplementaryShaders_r5.5.1.zip`
2. `config/optionsshaders.txt` 里写 `shaderPack=ComplementaryShaders_r5.5.1.zip`
   （一字不差，含扩展名）

## 组装 .mrpack 时
打包流程会：
1. 从 Modrinth 拉取所选光影包到本目录；
2. 把真实文件名写进 `config/optionsshaders.txt`；
3. 连同 `mods/` + `config/` 一起打进 `.mrpack`，供玩家一键导入。

> 玩家端零手动步骤：导入 → 启动 → 已有光影。
