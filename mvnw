#!/bin/sh
set -eu

MAVEN_VERSION="3.9.16"
SCRIPT_DIR=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
M2_WRAPPER_HOME="${MAVEN_USER_HOME:-$HOME/.m2}/wrapper/dists/apache-maven-${MAVEN_VERSION}"

for dir in "$M2_WRAPPER_HOME"/*; do
  if [ -x "$dir/bin/mvn" ]; then
    exec "$dir/bin/mvn" "$@"
  fi
done

DIST_URL=$(grep '^distributionUrl=' "$SCRIPT_DIR/.mvn/wrapper/maven-wrapper.properties" | cut -d'=' -f2- | tr -d '\r')
TARGET_DIR="$M2_WRAPPER_HOME/default"
TMP_ZIP="$(mktemp)"
trap 'rm -f "$TMP_ZIP"' EXIT

mkdir -p "$TARGET_DIR"
curl -fsSL "$DIST_URL" -o "$TMP_ZIP"
unzip -q "$TMP_ZIP" -d "$TARGET_DIR"

for dir in "$TARGET_DIR"/*; do
  if [ -x "$dir/bin/mvn" ]; then
    exec "$dir/bin/mvn" "$@"
  fi
done

echo "ERROR: Could not locate mvn under $TARGET_DIR" >&2
exit 1
