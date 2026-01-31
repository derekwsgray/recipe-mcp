#!/bin/bash
cd "$(dirname "$0")"

# Load .env safely (only KEY=value lines, avoids executing stray values)
if [ -f .env ]; then
  set -a
  while IFS= read -r line; do
    [[ -z "$line" || "$line" =~ ^[[:space:]]*# ]] && continue
    [[ "$line" =~ ^[A-Za-z_][A-Za-z0-9_]*= ]] || continue
    export "$line"
  done < <(tr -d '\r' < .env)
  set +a
fi

# Find JAR: same dir, or build/libs/ (for development)
JAR="paprika3-mcp-server-0.0.1-SNAPSHOT.jar"
LOG="paprika-mcp-server.log"

# Redirect stderr to log file - MCP uses stdout for JSON-RPC, must stay clean
if [ -f "$JAR" ]; then
  exec java -jar "$JAR" 2>>"$LOG"
elif [ -f "build/libs/$JAR" ]; then
  exec java -jar "build/libs/$JAR" 2>>"$LOG"
else
  echo "Error: $JAR not found. Run ./gradlew build first." >&2
  exit 1
fi
