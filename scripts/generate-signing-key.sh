#!/usr/bin/env bash
set -euo pipefail

# Generates a persistent RSA-2048 Android release signing keystore compatible
# with app/build.gradle.kts (alias: upload) and prints GitHub Secrets values.

KEYSTORE_OUT="${1:-my-upload-key.jks}"
ALIAS="upload"

if [ -f "$KEYSTORE_OUT" ]; then
  echo "Refusing to overwrite existing keystore: $KEYSTORE_OUT"
  exit 1
fi

PASS="${SIGNING_PASSWORD:-$(openssl rand -hex 20)}"

keytool -genkeypair -noprompt \
  -keystore "$KEYSTORE_OUT" \
  -storepass "$PASS" \
  -keypass "$PASS" \
  -alias "$ALIAS" \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000 \
  -dname "CN=ChimePay Release,OU=Mobile,O=ChimePay,C=IN"

echo "Generated keystore: $KEYSTORE_OUT (alias: $ALIAS)"
echo "Do NOT commit this file to git (.gitignore already excludes *.jks)."
echo ""
echo "Add these 3 GitHub Actions Secrets (Settings -> Secrets and variables -> Actions):"
echo "  STORE_PASSWORD  = $PASS"
echo "  KEY_PASSWORD    = $PASS"
echo "  KEYSTORE_BASE64 = $(base64 < "$KEYSTORE_OUT" | tr -d '\n')"
