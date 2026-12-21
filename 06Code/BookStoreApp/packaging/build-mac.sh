#!/usr/bin/env bash
# Requisitos (en un Mac): JDK 25, Maven, Xcode Command Line Tools (xcode-select --install)
# Genera un .dmg para la arquitectura del Mac donde lo compilas (Apple Silicon o Intel).
set -euo pipefail
cd "$(dirname "$0")/.."
mvn -q clean package -DskipTests
rm -rf build && mkdir -p build/input build/dist build/icon.iconset
cp target/BookStoreApp.jar build/input/

# PNG -> .icns
SRC=packaging/mac/icon-1024.png
for s in 16 32 128 256 512; do
  sips -z $s $s $SRC --out build/icon.iconset/icon_${s}x${s}.png >/dev/null
  sips -z $((s*2)) $((s*2)) $SRC --out build/icon.iconset/icon_${s}x${s}@2x.png >/dev/null
done
iconutil -c icns build/icon.iconset -o packaging/mac/icon.icns

jpackage --type dmg --name BookStoreApp --app-version 1.0.0 \
  --input build/input --main-jar BookStoreApp.jar \
  --main-class ec.edu.espe.bookstoreapp.view.BookStoreSplash \
  --icon packaging/mac/icon.icns --dest build/dist \
  --mac-package-name BookStoreApp \
  --add-modules java.base,java.desktop,java.logging,java.naming,java.sql,java.management,java.xml,java.prefs,java.security.sasl,java.security.jgss,jdk.naming.dns,jdk.unsupported,jdk.charsets,jdk.localedata \
  --java-options "-Dfile.encoding=UTF-8"

echo "Listo: build/dist/BookStoreApp-1.0.0.dmg"
echo "Si macOS dice que la app no se puede abrir (no esta firmada): clic derecho > Abrir."
