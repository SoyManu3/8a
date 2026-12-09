#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(cd -- "$SCRIPT_DIR/../.." && pwd)"

mvn -q -f "$PROJECT_DIR/pom.xml" -Denforcer.skip=true -DskipTests package
java -jar "$PROJECT_DIR/target/my-app-1.0-SNAPSHOT.jar" \
    regression "$SCRIPT_DIR/caso2.txt"
