#!/usr/bin/env bash
# Headless dedicated-server smoke test: datapack load, dimension creation,
# The Sift chunk generation and custom entity spawning.
set -uo pipefail

mkdir -p run _ci_logs
echo "eula=true" > run/eula.txt
cat > run/server.properties <<'EOF'
online-mode=false
spawn-protection=0
max-tick-time=600000
view-distance=6
simulation-distance=4
sync-chunk-writes=false
level-seed=wellspring-ci-26.3
initial-enabled-packs=vanilla,fabric
EOF

FIFO=$(mktemp -u /tmp/wellspring-server-in.XXXXXX)
mkfifo "$FIFO"
rm -f run/logs/latest.log

./gradlew runServer --no-daemon --console=plain --args='nogui' < "$FIFO" > _ci_logs/server-gradle.log 2>&1 &
GRADLE_PID=$!

# Keep FIFO writer open
exec 3>"$FIFO"

BOOTED=0
for i in $(seq 1 240); do
    if ! kill -0 "$GRADLE_PID" 2>/dev/null; then
        echo "Server process exited before boot completed"
        break
    fi
    if [ -f run/logs/latest.log ] && grep -q 'Done (' run/logs/latest.log; then
        BOOTED=1
        break
    fi
    sleep 1
done

if [ "$BOOTED" -eq 1 ]; then
    echo "Server booted; running Sift worldgen & entity checks..."
    {
        echo 'execute in wellspring:thesift run forceload add -32 -32 32 32'
        sleep 12
        echo 'execute in wellspring:thesift run summon wellspring:bluub 8 140 8'
        echo 'execute in wellspring:thesift run summon wellspring:seedling 12 140 8'
        echo 'execute in wellspring:thesift run locate biome wellspring:roseatebarrens'
        echo 'execute in wellspring:thesift run locate biome wellspring:pitcher'
        echo 'execute in wellspring:thesift run locate biome wellspring:biomtorch'
        sleep 8
        echo 'save-all flush'
        sleep 2
        echo 'stop'
    } >&3
else
    echo "Server failed to boot in time; stopping..."
    echo 'stop' >&3 || true
fi

exec 3>&-
rm -f "$FIFO"

for i in $(seq 1 90); do
    if ! kill -0 "$GRADLE_PID" 2>/dev/null; then
        break
    fi
    sleep 1
done

if kill -0 "$GRADLE_PID" 2>/dev/null; then
    pkill -f "fabric-server\|net.fabricmc.loader.impl.launch.knot.KnotServer" || true
    kill -9 "$GRADLE_PID" 2>/dev/null || true
fi

[ -f run/logs/latest.log ] && cp run/logs/latest.log _ci_logs/server.log
echo "BOOTED=$BOOTED"
if [ "$BOOTED" -ne 1 ]; then
    tail -n 80 _ci_logs/server-gradle.log || true
    exit 1
fi

# Surface errors/warnings from server log
echo "=== SERVER WARN/ERROR SUMMARY ==="
grep -E "\[(Server thread|Worker-Main[^\]]*|Render thread|main)/(WARN|ERROR)\]|Exception|Caused by:" _ci_logs/server.log | head -n 120 || true
