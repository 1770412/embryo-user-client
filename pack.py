#!/usr/bin/env python3
# 组装 棱凝 leaning 客户端增强 的 Modrinth .mrpack
# 用法：先 ./gradlew build 产出 mods/leaning-user-client-1.0.0.jar，再运行本脚本。
import json, os, zipfile

ROOT = os.path.dirname(os.path.abspath(__file__))
INDEX = os.path.join(ROOT, "modrinth.index.json")
CFG   = os.path.join(ROOT, "config", "optionsshaders.txt")
JAR   = os.path.join(ROOT, "mods", "leaning-user-client-1.0.0.jar")
OUT   = os.path.join(ROOT, "leaning-user-client-v1.0.0.mrpack")

with open(INDEX, encoding="utf-8") as f:
    index = json.load(f)

if not os.path.exists(JAR):
    print("[warn] 尚未构建 mods/leaning-user-client-1.0.0.jar —— 临时从包中移除该条目。")
    print("       请先 ./gradlew build，再运行本脚本得到含本模组的完整包。")
    index["files"] = [x for x in index["files"] if x.get("path") != "mods/leaning-user-client-1.0.0.jar"]

with zipfile.ZipFile(OUT, "w", zipfile.ZIP_DEFLATED) as z:
    z.writestr("modrinth.index.json", json.dumps(index, indent=2, ensure_ascii=False))
    if os.path.exists(CFG):
        z.write(CFG, "config/optionsshaders.txt")
    else:
        print("[warn] config/optionsshaders.txt 缺失，未写入包。")
    if os.path.exists(JAR):
        z.write(JAR, "mods/leaning-user-client-1.0.0.jar")
    names = z.namelist()

print("已生成:", OUT)
print("包含文件:", names)
