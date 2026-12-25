#!/usr/bin/env bash
# Alternativa de compilación directa en Linux, sin Gradle ni descargas.
set -euo pipefail
cd "$(dirname "$0")"
sdk="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/Android/Sdk}}"
bt="$sdk/build-tools/35.0.0"
jar="$sdk/platforms/android-35/android.jar"
src=app/src/main
out=salida
if [[ ! -x "$bt/aapt2" || ! -f "$jar" ]]; then
  echo "Se necesitan la plataforma 35 y Android Build Tools 35.0.0 en ANDROID_HOME." >&2; exit 1
fi
mkdir -p "$out"
tmp="$(mktemp -d)"
trap 'rm -rf "$tmp"' EXIT
mkdir -p "$tmp"/{gen,classes,dex}
sed 's|^<manifest |<manifest package="es.mari.inicio" |' "$src/AndroidManifest.xml" > "$tmp/AndroidManifest.xml"
"$bt/aapt2" compile --dir "$src/res" -o "$tmp/res.zip"
"$bt/aapt2" link -I "$jar" --manifest "$tmp/AndroidManifest.xml" --min-sdk-version 29 --target-sdk-version 34 --version-code 2 --version-name 1.0 --java "$tmp/gen" -A "$src/assets" -o "$tmp/res.apk" "$tmp/res.zip"
mapfile -t sources < <(find "$src/java" "$tmp/gen" -name '*.java' -print)
java -m jdk.compiler/com.sun.tools.javac.Main -source 8 -target 8 -Xlint:-options -encoding UTF-8 -bootclasspath "$jar:$bt/core-lambda-stubs.jar" -d "$tmp/classes" "${sources[@]}"
(cd "$tmp/classes" && zip -qr "$tmp/classes.jar" .)
"$bt/d8" --release --min-api 29 --lib "$jar" --output "$tmp/dex" "$tmp/classes.jar"
(cd "$tmp/dex" && zip -q -0 "$tmp/res.apk" classes.dex)
"$bt/zipalign" -f -p 4 "$tmp/res.apk" "$tmp/aligned.apk"
dir="${MARI_KEY_DIR:-$HOME/.local/share/mari-firma}"
umask 077
mkdir -p "$dir"
if [[ ! -f "$dir/mari.p12" && ! -f "$dir/clave" ]]; then
    openssl rand -hex 32 > "$dir/clave"
    keytool -genkeypair -storetype PKCS12 -keystore "$dir/mari.p12" -storepass:file "$dir/clave" -alias mari -dname "CN=Mari Home" -keyalg RSA -keysize 3072 -validity 10000
fi
"$bt/apksigner" sign --ks "$dir/mari.p12" --ks-key-alias mari --ks-pass "file:$dir/clave" --out "$out/Mari-1.0.apk" "$tmp/aligned.apk"
"$bt/apksigner" verify --verbose --print-certs "$out/Mari-1.0.apk"
"$bt/zipalign" -c 4 "$out/Mari-1.0.apk"
