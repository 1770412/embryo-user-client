#!/usr/bin/env bash
# Windows 启动器构建（在 Windows + Git Bash 下运行，需 JDK21 在 PATH）
set -e
cd "$(dirname "$0")"
JAVA_HOME="${JAVA_HOME:-/c/Program Files/Java/jdk-21.0.11}"
export PATH="$JAVA_HOME/bin:$PATH"
SRC_JAR="${1:-../leaning-user-client/leaning-user-client-v1.0.0.mrpack}"
PRISM="${2:-../prism-win}"

rm -rf out pkg-win dist-win && mkdir -p out pkg-win/prism
echo "[1/3] compile + jar"
javac -d out src/leaning/launcher/*.java
jar cfe leaning-launcher.jar leaning.launcher.Main -C out .
cp leaning-launcher.jar pkg-win/
cp "$SRC_JAR" pkg-win/
cp -r "$PRISM/." pkg-win/prism/

echo "[2/3] jpackage app-image (bundled JRE)"
"$JAVA_HOME/bin/jpackage" --type app-image --name leaning-launcher \
  --input pkg-win --main-jar leaning-launcher.jar \
  --dest dist-win --app-version 1.0.0

echo "[3/3] zip"
python - <<'PY'
import zipfile, os
src="dist-win/leaning-launcher"; out="leaning-launcher-win-x64.zip"
with zipfile.ZipFile(out,"w",zipfile.ZIP_DEFLATED) as z:
    for r,_,fs in os.walk(src):
        for f in fs:
            p=os.path.join(r,f); z.write(p, os.path.relpath(p,"dist-win"))
print("wrote", out)
PY
echo DONE
