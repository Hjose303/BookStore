# Pruebas unitarias

Ubicación del código: `06Code/BookStoreApp/src/test/java/ec/edu/espe/bookstoreapp/controller/`

| Clase | Qué verifica |
|---|---|
| `OperationsTest` | Alta y búsqueda de libros y revistas, validaciones de datos, ventas y compras |
| `BusinessLogicTest` | Total de venta y compra, control de stock, utilidad neta, movimientos de inventario, ventas por periodo y permisos por perfil |

Cada prueba de `BusinessLogicTest` indica en su `@DisplayName` el caso de uso (UC), el elemento del backlog (CALC-xx) o el requisito del SRS que cubre.

Ejecutar: `mvn test` dentro de `06Code/BookStoreApp`.
