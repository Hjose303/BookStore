#!/bin/bash
# Requiere JDK 25 (con jpackage) y Maven. Ejecutar desde la raiz del repositorio en una Mac.
set -e
(cd 06Code/BookStoreApp && mvn -DskipTests package)
jpackage --type app-image --name BookStoreApp --app-version 1.0.0 \
  --input 06Code/BookStoreApp/target --main-jar BookStoreApp.jar \
  --main-class ec.edu.espe.bookstoreapp.view.BookStoreSplash \
  --dest installer/out
echo "Carpeta de la aplicacion generada en installer/out/BookStoreApp.app"
