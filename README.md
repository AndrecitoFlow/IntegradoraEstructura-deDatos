# Car Wash - Integradora de Estructuras de Datos

Aplicación web Java 21 con Jakarta Servlets 6.1, JSP y MySQL. Conserva las estructuras académicas: lista doble de paquetes, lista ordenada de tarjetas con búsqueda binaria y pila de servicios.

## Requisitos

- JDK 21
- MySQL 8.0.16 o superior
- Apache Tomcat 11 (compatible con Jakarta Servlet 6.1)
- Maven (o el Maven Wrapper incluido)

## Configuración de MySQL

1. Abre MySQL Workbench.
2. Ejecuta el script `src/main/resources/db/database.sql`. Este crea la base `carwash` y las tablas `usuarios`, `paquetes`, `tarjetas` y `servicios`.
3. Configura las variables de entorno de la ejecución del servidor: `DB_URL`, `DB_USER` y `DB_PASSWORD`. Ejemplo:
   - `DB_URL=jdbc:mysql://localhost:3306/carwash?useSSL=false&serverTimezone=America/Mexico_City&allowPublicKeyRetrieval=true`
   - `DB_USER=root`
   - `DB_PASSWORD=TU_CONTRASENA_MYSQL`
4. No subas tu contraseña real a Git.
5. Compila con `mvn clean package` o `mvnw.cmd clean package` en Windows.
6. Despliega `target/Integradora-Estructura-Datos-1.0-SNAPSHOT.war` en Tomcat 11.

La aplicación carga desde MySQL las listas y la pila al iniciar. Si las tablas de paquetes, tarjetas o servicios están vacías, carga los registros de demostración originales.

## Usuarios iniciales

Se crean automáticamente si no existen:

| Rol | Usuario | Contraseña inicial |
|---|---|---|
| Administrador | `admin` | `Admin123!` |
| Vendedor | `vendedor` | `Vendedor123!` |

Las contraseñas se guardan con PBKDF2-HMAC-SHA256 y salt individual. Cambia las contraseñas iniciales antes de usar el sistema fuera de la demostración. No existe registro público de usuarios.

## Permisos

- **ADMINISTRADOR:** registra y administra paquetes, registra tarjetas, registra ventas y consulta historiales.
- **VENDEDOR:** registra ventas y consulta tarjetas e historiales. No puede entrar a las pantallas ni ejecutar los servlets de gestión de paquetes o alta manual de tarjetas.

Los permisos se verifican en servidor mediante `FiltroAutenticacion`; ocultar botones no es la única medida. La sesión expira después de 30 minutos de inactividad y se invalida al cerrar sesión.

## Persistencia y estructuras de datos

MySQL es la fuente persistente. Los repositorios guardan primero en MySQL y actualizan la estructura Java correspondiente. Al iniciar, reconstruyen las estructuras con los registros de la base. La lista doble, la búsqueda binaria y la pila siguen siendo parte real del flujo.

La búsqueda binaria se ejecuta sobre la lista ordenada de tarjetas después de copiarla a un arreglo temporal. La búsqueda cuesta O(log n), pero el método completo cuesta O(n) por contar y copiar los nodos.

## Validaciones incluidas

- Usuario y contraseña obligatorios; usuarios inactivos no pueden iniciar sesión.
- Nombre de paquete, descripción, precio y duración validados en servidor.
- Se impiden nombres de paquete repetidos, también al editar.
- Tarjetas con exactamente ocho caracteres binarios y sin duplicados.
- Cliente, matrícula y paquete válidos al registrar una venta.
- El precio de venta se obtiene del paquete guardado en servidor; no se confía en el precio enviado desde el navegador.
- Restricciones `UNIQUE`, `CHECK` y `FOREIGN KEY` en MySQL.

## Nota para la demostración

Para demostrar la separación de roles, inicia sesión en dos sesiones distintas: primero `admin` y después `vendedor`. Intenta abrir manualmente `/GestionPaquetes.jsp` con el vendedor: el servidor debe responder HTTP 403. Sin iniciar sesión, cualquier pantalla privada debe redirigir al login.
