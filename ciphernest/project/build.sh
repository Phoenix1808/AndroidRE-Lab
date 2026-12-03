#!/usr/bin/env bash
# Builds CipherNest into ../dist/. First run creates random secrets in .secrets/ (gitignored);
# later runs reuse them. Delete .secrets/ to roll a brand-new challenge.
set -euo pipefail
cd "$(dirname "$0")"
S=.secrets
mkdir -p "$S"

if ! command -v keytool >/dev/null 2>&1; then
  for d in "${JAVA_HOME:-}/bin" "/c/Program Files/Android/Android Studio/jbr/bin"; do
    [ -x "$d/keytool.exe" ] || [ -x "$d/keytool" ] && { PATH="$d:$PATH"; break; }
  done
fi
command -v keytool >/dev/null || { echo "keytool not found: set JAVA_HOME"; exit 1; }

if [ ! -f "$S/ciphernest.jks" ]; then
  keytool -genkeypair -keystore "$S/ciphernest.jks" -storepass ciphernest -keypass ciphernest \
    -alias cn -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=CipherNest CTF, O=AndroidRE-Lab" >/dev/null 2>&1
fi
keytool -exportcert -keystore "$S/ciphernest.jks" -storepass ciphernest -alias cn -file "$S/cert.der" >/dev/null 2>&1

echo "[1/4] secrets + payload source"
java tools/Gen.java init

echo "[2/4] payload dex"
./gradlew -q :payload:assembleRelease
python -c "import zipfile,sys; open(sys.argv[2],'wb').write(zipfile.ZipFile(sys.argv[1]).read('classes.dex'))" \
  payload/build/outputs/apk/release/payload-release-unsigned.apk "$S/payload.dex"

echo "[3/4] app constants, assets, resources"
java tools/Gen.java main "$S/cert.der" "$S/payload.dex"

echo "[4/4] app"
./gradlew -q :app:assembleRelease

mkdir -p ../dist
cp app/build/outputs/apk/release/app-release.apk ../dist/CipherNest.apk
cp "$S/flags.sha256" ../dist/flags.sha256
echo "done -> ciphernest/dist/CipherNest.apk"
