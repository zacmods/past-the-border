#!/usr/bin/env bash
# Temporary: prints the parts of Minecraft's code that the mixins change.
set -u
jar=""
for j in $(find ~/.gradle fabric/.gradle -name '*.jar' -path '*minecraft*' 2>/dev/null); do
  if unzip -l "$j" 2>/dev/null | grep -q 'net/minecraft/world/entity/Entity.class'; then jar="$j"; break; fi
done
echo "JAR: $jar"
mkdir -p /tmp/mc && cd /tmp/mc && unzip -oq "$jar" 'net/minecraft/*'
show() { # class, grep pattern for javap -p, grep pattern for javap -c
  echo "===== $1"
  javap -p "$1.class" | grep -E "$2"
  if [ -n "${3:-}" ]; then javap -c -p "$1.class" | grep -nE "^  [a-z].*\(|$3" | grep -B1 -E "$3"; fi
}
show net/minecraft/world/entity/Entity 'SnapTo|MoveTo|void load|setPos|teleport' 'clamp|3.0000512|2.9999'
show net/minecraft/world/entity/player/Player ' tick\(' '2.9999999|clamp'
show net/minecraft/server/network/ServerGamePacketListenerImpl 'clamp' 'clamp|3.0E7|2.9999'
show net/minecraft/world/level/Level 'InWorldBounds|SpawnableBounds' '30000000'
show net/minecraft/world/level/LevelReader 'Brightness' ''
show net/minecraft/world/level/ChunkPos 'isValid|INVALID|static' '1875066|1875065'
show net/minecraft/server/commands/ForceLoadCommand 'changeForceLoad' '30000000'
show net/minecraft/server/MinecraftServer 'createLevels' 'setAbsoluteMaxSize'
show net/minecraft/world/level/border/WorldBorder 'AbsoluteMaxSize|setSize|lerpSize|getLerpTarget|getSize|absoluteMaxSize' ''
