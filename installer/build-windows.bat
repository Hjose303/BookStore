@echo off
REM Requiere JDK 25 (con jpackage), Maven y WiX Toolset 3.x en el PATH. Ejecutar desde la raiz del repositorio.
cd 06Code\BookStoreApp
call mvn -DskipTests package || exit /b 1
cd ..\..
jpackage --type exe --name BookStoreApp --app-version 1.0.0 ^
  --input 06Code\BookStoreApp\target --main-jar BookStoreApp.jar ^
  --main-class ec.edu.espe.bookstoreapp.view.BookStoreSplash ^
  --win-menu --win-shortcut --win-dir-chooser --dest installer\out
echo Instalador generado en installer\out
