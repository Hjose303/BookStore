@echo off
REM Requisitos: JDK 25 (con JAVA_HOME), Maven, Inno Setup. Ejecutar desde cualquier carpeta.
setlocal
cd /d "%~dp0\.."

if exist build rmdir /s /q build
mkdir build\input
copy /y target\BookStoreApp.jar build\input\ >nul

"%JAVA_HOME%\bin\jpackage" --type app-image --name BookStoreApp --app-version 1.0.0 ^
  --input build\input --main-jar BookStoreApp.jar ^
  --main-class ec.edu.espe.bookstoreapp.view.BookStoreSplash ^
  --icon packaging\windows\icon.ico --dest build\dist ^
  --add-modules java.base,java.desktop,java.logging,java.naming,java.sql,java.management,java.xml,java.prefs,java.security.sasl,java.security.jgss,jdk.naming.dns,jdk.unsupported,jdk.charsets,jdk.localedata ^
  --java-options "-Dfile.encoding=UTF-8" || goto :err

echo.
echo Listo: build\dist\BookStoreApp\BookStoreApp.exe
echo Ahora abre packaging\windows\BookStoreApp.iss en Inno Setup y pulsa Run (F9).
exit /b 0
:err
echo ERROR en la compilacion.
exit /b 1
