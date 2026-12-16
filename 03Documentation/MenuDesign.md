# Diseño del menú – Bookly (Librería Olivo Cultural)

El menú lateral se arma según el **perfil** con el que se inicia sesión. Las secciones se despliegan al hacer clic en su título.
Barra superior en todas las pantallas: **◀ Atrás · Adelante ▶ · ⌂ Inicio · Salir**.

## Perfil Administrador – 24 opciones
| Sección | Opciones |
|---|---|
| (principal) | 1. Panel principal |
| GESTIÓN | 2. Consultar libros · 3. Consultar revistas · 4. Nueva venta · 5. Registrar compra |
| INVENTARIO | 6. Agregar libro · 7. Agregar revista · 8. Editar o eliminar libros · 9. Editar o eliminar revistas |
| REGISTROS | 10. Clientes · 11. Proveedores · 12. Autores · 13. Editoriales · 14. Géneros literarios · 15. Niveles educativos · 16. Métodos de pago |
| REPORTES | 17. Estado económico · 18. Frecuencia de clientes · 19. Reporte de compras (CSV) · 20. Reporte de compras (PDF) · 21. Reporte de ventas (CSV) · 22. Reporte de ventas (PDF) |
| (sesión) | 23. Cerrar sesión · 24. Salir |

## Perfil Vendedor – 10 opciones
Panel principal · Consultar libros · Consultar revistas · Nueva venta · Clientes · Frecuencia de clientes · Reporte de ventas (CSV) · Reporte de ventas (PDF) · Cerrar sesión · Salir.

## Perfil Contador – 11 opciones
Panel principal · Consultar libros · Consultar revistas · Estado económico · Frecuencia de clientes · Reporte de compras (CSV/PDF) · Reporte de ventas (CSV/PDF) · Cerrar sesión · Salir.

## Permisos por perfil
| Función | Administrador | Vendedor | Contador |
|---|:-:|:-:|:-:|
| Consultar productos | ✔ | ✔ | ✔ |
| Registrar ventas | ✔ | ✔ | – |
| Registrar compras y agregar productos | ✔ | – | – |
| Editar y eliminar registros | ✔ | – | – |
| Reportes de ventas | ✔ | ✔ | ✔ |
| Estado económico y reportes de compras | ✔ | – | ✔ |
