#!/bin/sh
# Builds backup-on-leave.jar against Minecraft 26.1.2 and Fabric.
# Downloads the compile-time libraries into libs/ on first run.
set -eu
cd "$(dirname "$0")"

JAVAC=${JAVAC:-/opt/homebrew/opt/openjdk@25/bin/javac}
JAR=${JAR:-/opt/homebrew/opt/openjdk@25/bin/jar}
MC_VERSION=26.1.2
LOADER_VERSION=0.19.3
FABRIC_API_VERSION=0.151.0+26.1.2
SLF4J_VERSION=2.0.16
JSPECIFY_VERSION=1.0.0

mkdir -p libs build/classes
if [ ! -f libs/minecraft-server.jar ]; then
    manifest=$(curl -fsS https://piston-meta.mojang.com/mc/game/version_manifest_v2.json)
    url=$(printf '%s' "$manifest" | python3 -c "import sys,json;print([v['url'] for v in json.load(sys.stdin)['versions'] if v['id']=='$MC_VERSION'][0])")
    server_url=$(curl -fsS "$url" | python3 -c 'import sys,json;print(json.load(sys.stdin)["downloads"]["server"]["url"])')
    curl -fsSL -o libs/server-bundle.jar "$server_url"
    inner=$(unzip -p libs/server-bundle.jar META-INF/versions.list | awk '{print $3}' | head -1)
    unzip -p libs/server-bundle.jar "META-INF/versions/$inner" > libs/minecraft-server.jar
fi
if [ ! -d libs/server-libs ]; then
    unzip -q -o libs/server-bundle.jar 'META-INF/libraries/*' -d libs/server-libs
fi
if [ ! -f libs/fabric-loader.jar ]; then
    curl -fsSL -o libs/fabric-loader.jar "https://maven.fabricmc.net/net/fabricmc/fabric-loader/$LOADER_VERSION/fabric-loader-$LOADER_VERSION.jar"
fi
if [ ! -f libs/fabric-api.jar ]; then
    curl -fsSL -o libs/fabric-api.jar "https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/$(printf '%s' "$FABRIC_API_VERSION" | sed 's/+/%2B/')/fabric-api-$FABRIC_API_VERSION.jar"
fi
if [ ! -f libs/jspecify.jar ]; then
    curl -fsSL -o libs/jspecify.jar "https://repo1.maven.org/maven2/org/jspecify/jspecify/$JSPECIFY_VERSION/jspecify-$JSPECIFY_VERSION.jar"
fi
if [ ! -f libs/slf4j-api.jar ]; then
    curl -fsSL -o libs/slf4j-api.jar "https://repo1.maven.org/maven2/org/slf4j/slf4j-api/$SLF4J_VERSION/slf4j-api-$SLF4J_VERSION.jar"
fi
# Fabric API ships its modules as nested jars; put those on the classpath.
rm -rf libs/fabric-api-modules && mkdir -p libs/fabric-api-modules
unzip -q -o libs/fabric-api.jar 'META-INF/jars/*' -d libs/fabric-api-modules
CP="libs/minecraft-server.jar:libs/fabric-loader.jar:libs/slf4j-api.jar:libs/jspecify.jar"
for j in libs/fabric-api-modules/META-INF/jars/*.jar; do CP="$CP:$j"; done
for j in $(find libs/server-libs -name '*.jar'); do CP="$CP:$j"; done

rm -rf build/classes && mkdir -p build/classes
"$JAVAC" --release 25 -cp "$CP" -d build/classes $(find src/main/java -name '*.java')
cp -R src/main/resources/. build/classes/
"$JAR" --create --file build/backup-on-leave.jar -C build/classes .
echo "built build/backup-on-leave.jar"
