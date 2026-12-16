# Bookly – Sistema de gestión para la Librería Olivo Cultural

Aplicación de escritorio en Java (Swing + Maven) con MongoDB para administrar libros y revistas, clientes, proveedores, ventas, compras, facturas y reportes.

## Estructura del repositorio
| Carpeta | Contenido |
|---|---|
| `01Definition` | Definición del problema |
| `02Requirements` | SRS, Product Backlog |
| `03Documentation` | Clases, diseño del menú (`MenuDesign.md`) |
| `04UMLDiagrams` | Casos de uso y diagrama de clases |
| `05UnitTest` | Descripción de las pruebas |
| `06Code` | Código fuente (`BookStoreApp`) |
| `07Other` | Informe de inspección y otros |
| `installer` | Scripts para generar `setup.exe` (Windows) y la app de macOS |

## Arquitectura
MVC: `view` (formularios JFrame/JPanel), `controller` (lógica de negocio) y `model` (entidades y persistencia en MongoDB).

## Ejecutar
1. Instalar JDK 25 y Maven.
2. Definir la variable de entorno `MONGODB_URI` con la cadena de conexión.
3. `cd 06Code/BookStoreApp && mvn package` y ejecutar `java -jar target/BookStoreApp.jar`.

Flujo: Splash → Inicio de sesión (perfiles Administrador, Vendedor, Contador) → Menú.

## Pruebas
`mvn test` (ver `05UnitTest/Readme.md`).

## Instaladores
Ver `installer/README.md`.
