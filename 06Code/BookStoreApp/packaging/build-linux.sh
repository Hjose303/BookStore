#!/usr/bin/env bash
# Requisitos (Debian/Ubuntu): sudo apt install openjdk-25-jdk maven fakeroot dpkg-dev
# Para .rpm (Fedora): sudo dnf install rpm-build  y usar:  TYPE=rpm ./build-linux.sh
set -euo pipefail
cd "$(dirname "$0")/.."
TYPE="${TYPE:-deb}"
mvn -q clean package -DskipTests
rm -rf build && mkdir -p build/input build/dist
cp target/BookStoreApp.jar build/input/

jpackage --type "$TYPE" --name bookstoreapp --app-version 1.0.0 \
  --input build/input --main-jar BookStoreApp.jar \
  --main-class ec.edu.espe.bookstoreapp.view.BookStoreSplash \
  --icon packaging/linux/icon.png --dest build/dist \
  --linux-shortcut --linux-menu-group "Office" \
  --linux-app-category "office" \
  --description "Sistema de gestion de libreria" \
  --add-modules java.base,java.desktop,java.logging,java.naming,java.sql,java.management,java.xml,java.prefs,java.security.sasl,java.security.jgss,jdk.naming.dns,jdk.unsupported,jdk.charsets,jdk.localedata \
  --java-options "-Dfile.encoding=UTF-8"

echo "Listo: $(ls build/dist)"
echo "Instalar:  sudo apt install ./build/dist/bookstoreapp_1.0.0-1_amd64.deb"
