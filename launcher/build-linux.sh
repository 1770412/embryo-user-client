#!/usr/bin/env bash
set -e
BUILD=~/leaning-build
mkdir -p "$BUILD"
cd "$BUILD"

JAVA_HOME_VAR="$BUILD/jdk21"
PRISM_TAR="PrismLauncher-Linux-Qt6-Portable-11.0.3.tar.gz"
PRISM_URL="https://github.com/PrismLauncher/PrismLauncher/releases/download/11.0.3/$PRISM_TAR"
WIN="/mnt/c/Users/Administrator/WorkBuddy/1"
JAR="$WIN/leaning-launcher/leaning-launcher.jar"
MRPACK="$WIN/leaning-user-client/leaning-user-client-v1.0.0.mrpack"

echo "[1/5] JDK21 (Adoptium)"
if [ ! -d "$JAVA_HOME_VAR" ]; then
  echo "  downloading..."
  curl -sL -o jdk21.tar.gz "https://api.adoptium.net/v3/binary/latest/21/ga/linux/x64/jdk/hotspot/normal/eclipse"
  tar xzf jdk21.tar.gz
  mv jdk-21* jdk21
fi
export JAVA_HOME="$JAVA_HOME_VAR"
export PATH="$JAVA_HOME/bin:$PATH"
java -version 2>&1 | head -1

echo "[2/5] Prism Linux portable"
if [ ! -f "$BUILD/prism/prismlauncher" ]; then
  echo "  downloading..."
  curl -sL -o "$PRISM_TAR" "$PRISM_URL"
  rm -rf prism-raw && mkdir prism-raw && tar xzf "$PRISM_TAR" -C prism-raw
  rm -rf prism && mv prism-raw/* prism
fi
ls prism/prismlauncher && echo "  prism ok"

echo "[3/5] assemble pkg-linux"
rm -rf pkg-linux dist-linux && mkdir -p pkg-linux/prism
cp "$JAR" pkg-linux/
cp "$MRPACK" pkg-linux/
cp -r prism/. pkg-linux/prism/
ls pkg-linux/

echo "[4/5] jpackage app-image"
"$JAVA_HOME/bin/jpackage" --type app-image --name leaning-launcher \
  --input pkg-linux --main-jar leaning-launcher.jar \
  --dest dist-linux --app-version 1.0.0 2>&1 | tail -15
find dist-linux -maxdepth 2 -name leaning-launcher -type f

echo "[5/5] tar"
rm -f "$WIN/leaning-launcher/leaning-launcher-linux-x64.tar.gz"
tar czf "$WIN/leaning-launcher/leaning-launcher-linux-x64.tar.gz" -C dist-linux leaning-launcher
ls -la "$WIN/leaning-launcher/leaning-launcher-linux-x64.tar.gz"
echo "DONE"