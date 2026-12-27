#!/bin/sh
# ----------------------------------------------------------------------------
# Apache Maven Wrapper startup script (only-script)
# ----------------------------------------------------------------------------
set -e

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
DIST_URL="$(grep '^distributionUrl=' "$SCRIPT_DIR/.mvn/wrapper/maven-wrapper.properties" | cut -d'=' -f2-)"
DIST_FILE="${DIST_URL##*/}"
DIST_NAME="${DIST_FILE%-bin.zip}"

M2_HOME="${MAVEN_USER_HOME:-$HOME/.m2}"
DIST_DIR="$M2_HOME/wrapper/dists/$DIST_NAME"
MVN_BIN="$DIST_DIR/$DIST_NAME/bin/mvn"

if [ ! -x "$MVN_BIN" ]; then
  mkdir -p "$DIST_DIR"
  TMP_ZIP="$DIST_DIR/$DIST_FILE"
  if command -v curl >/dev/null 2>&1; then
    curl -fsSL "$DIST_URL" -o "$TMP_ZIP"
  elif command -v wget >/dev/null 2>&1; then
    wget -q "$DIST_URL" -O "$TMP_ZIP"
  else
    echo "Erreur : curl ou wget est requis pour télécharger Maven." >&2
    exit 1
  fi
  unzip -q -o "$TMP_ZIP" -d "$DIST_DIR"
  rm -f "$TMP_ZIP"
fi

exec "$MVN_BIN" "$@"
