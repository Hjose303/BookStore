# Instaladores de Bookly (BookStoreApp)

| Sistema | Entregable | Cómo se genera |
|---|---|---|
| Windows (PC) | `setup.exe` (instalador con acceso directo y menú inicio) | `build-windows.bat` o el workflow de GitHub Actions |
| macOS | Carpeta `BookStoreApp.app` | `build-macos.sh` o el workflow de GitHub Actions |

jpackage no genera instaladores de otro sistema operativo, por eso el workflow
`.github/workflows/build-installer.yml` compila cada uno en su propio sistema.

## Opción rápida (sin instalar nada)
1. En GitHub: pestaña **Actions** → **Build installers** → **Run workflow**.
2. Al terminar, descargar los artefactos `BookStoreApp-windows-setup` y `BookStoreApp-macos-app`.
3. Subirlos a la sección **Releases** del repositorio.

## Requisitos para generarlos en tu máquina
JDK 25 (incluye `jpackage`), Maven y, solo en Windows, WiX Toolset 3.x.
La aplicación necesita la variable `MONGODB_URI` configurada para conectarse a MongoDB.
