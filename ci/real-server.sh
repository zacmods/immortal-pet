#!/usr/bin/env bash
# Starts a real dedicated server for one loader and Minecraft version, installed the way a player would, with
# the finished jar in its mods folder. A test run in the development setup can't catch everything: there the
# game uses readable names, while a real Fabric 1.21.x server uses remapped ones.
#
#   ci/real-server.sh <fabric|neoforge|forge> <minecraft version key, as in versions/> <path to the jar>
#
# Passes when the server finishes starting with no mixin error or crash, and knows the collar item.
set -uo pipefail

LOADER=$1
MC=$2
JAR=$(realpath "$3")
REPO=$(pwd)
MOD_ID=zacs_immortal_pet_collar
prop() { grep -E "^$1=" "$REPO/$LOADER/versions/$MC.properties" | cut -d= -f2-; }
GAME=$(prop minecraft_version)

# Minecraft 1.21.x runs on Java 21, 26.x on Java 25 (setup-java leaves both installed).
JAVA_VERSION=$(grep -E '^java=' "$REPO/shared/versions/$MC.properties" | cut -d= -f2)
JAVA_HOME_VAR="JAVA_HOME_${JAVA_VERSION}_X64"
export JAVA_HOME=${!JAVA_HOME_VAR:-$JAVA_HOME}
export PATH="$JAVA_HOME/bin:$PATH"
java -version 2>&1 | head -1

DIR=$(mktemp -d)
cd "$DIR" || exit 1
fetch() { curl -sSfL --retry 4 --retry-delay 20 -o "$1" "$2"; }

case $LOADER in
	fabric)
		INSTALLER=$(curl -sSf https://meta.fabricmc.net/v2/versions/installer | python3 -c 'import json,sys; print(next(v["version"] for v in json.load(sys.stdin) if v["stable"]))')
		LOADER_VERSION=$(grep -E '^loader_version=' "$REPO/fabric/gradle.properties" | cut -d= -f2)
		API=$(prop fabric_api_version)
		fetch server.jar "https://meta.fabricmc.net/v2/versions/loader/$GAME/$LOADER_VERSION/$INSTALLER/server/jar" || exit 1
		mkdir -p mods
		fetch mods/fabric-api.jar "https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/$API/fabric-api-$API.jar" || exit 1
		START=(java -Xmx2G -jar server.jar nogui)
		;;
	neoforge)
		V=$(prop neo_version)
		fetch installer.jar "https://maven.neoforged.net/releases/net/neoforged/neoforge/$V/neoforge-$V-installer.jar" || exit 1
		java -jar installer.jar --install-server . > install.log 2>&1 || { tail -30 install.log; exit 1; }
		START=(bash run.sh nogui)
		;;
	forge)
		V="$GAME-$(prop forge_version)"
		fetch installer.jar "https://maven.minecraftforge.net/net/minecraftforge/forge/$V/forge-$V-installer.jar" || exit 1
		java -jar installer.jar --installServer . > install.log 2>&1 || { tail -30 install.log; exit 1; }
		START=(bash run.sh nogui)
		;;
	*)
		echo "Unknown loader $LOADER"
		exit 1
		;;
esac

mkdir -p mods
cp "$JAR" mods/
echo "eula=true" > eula.txt
printf 'online-mode=false\nspawn-protection=0\n' > server.properties

# The console reads commands from this pipe. This script keeps both ends open (file 3), so writing a command
# never waits, even if the server has already stopped.
mkfifo console
exec 3<> console
(timeout -k 30 600 "${START[@]}" < console > server.log 2>&1; echo "REAL-SERVER EXIT $?" >> server.log) &

for i in $(seq 1 420); do
	grep -qE 'Done \([0-9.]+s\)|REAL-SERVER EXIT' server.log && break
	sleep 2
done

# With nobody online, giving the collar answers "No player was found" if the item exists, "Unknown item" if not.
echo "give @a $MOD_ID:pet_collar" >&3
sleep 5
echo "stop" >&3
for i in $(seq 1 30); do grep -q 'REAL-SERVER EXIT' server.log && break; sleep 2; done
exec 3>&-
pkill -f "$DIR" 2>/dev/null || true

cp server.log "$REPO/real-server.log"
echo "---- errors and warnings ----"
grep -E '/(ERROR|WARN)\]|\[(ERROR|WARN)\]|Exception|Caused by|Mixin|Unknown item|No player' server.log | grep -vE 'Could not find a valid server icon|You are running in offline mode|online-mode|hackers|authenticate' | head -60 || true
echo "---- checks ----"
grep -qE 'Done \([0-9.]+s\)' server.log || { echo "Server never finished starting"; tail -60 server.log; exit 1; }
if grep -qE 'InvalidInjectionException|InvalidMixinException|MixinApplyError|MixinTransformerError|Mixin apply.*failed|Minecraft Crash Report|ModLoadingException|Loading errors encountered|Incompatible mods found' server.log; then echo "Mixin error or crash"; exit 1; fi
if grep -E '/(ERROR|WARN)\]|\[(ERROR|WARN)\]' server.log | grep -F "$MOD_ID" | grep -qiE "fail|couldn|error|invalid|unknown|missing"; then echo "The game reported a problem with $MOD_ID"; exit 1; fi
grep -q 'Unknown item' server.log && { echo "The server doesn't know the collar item: the mod didn't load"; exit 1; }
grep -qE 'No player was found|No targets matched' server.log || { echo "The server didn't answer the give command"; tail -40 server.log; exit 1; }
echo "A real $LOADER $GAME server started cleanly with $(basename "$JAR")"
