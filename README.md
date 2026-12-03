# Gestión de Eventos Académicos
camilo
Aplicación web para publicar, consultar y gestionar eventos académicos: catálogo público con filtros, inscripciones con control de cupo, registro de asistencia, indicadores e historial de operaciones.

## Tecnologías

- Backend: Java 21, Spring Boot 4.1.1 (Web MVC, Data JPA, Validation, Security), Maven. API REST en el puerto **8082**.
- Base de datos: PostgreSQL (probado con la versión 18). El proyecto también incluye H2.
- Frontend: HTML5, CSS3 y JavaScript (ES6) en archivos separados, dentro de la carpeta `fronted/`. Consume la API del backend con `fetch()`.

## Estructura del proyecto

El backend y el frontend son dos carpetas independientes:

```
backend/   API REST (Spring Boot, puerto 8082)
fronted/   Frontend estático (HTML, CSS y JS); se abre con Live Server (puerto 5500)
```

Dentro de cada una:

```
backend/src/main/java/co/edu/uniajc/eventos/
  config/       Seguridad, CORS y datos de demostración
  controller/   Endpoints REST
  service/      Reglas de negocio
  repository/   Acceso a datos (Spring Data JPA)
  entity/       Entidades y enums
  dto/          Objetos de entrada y salida
backend/docs/   Matriz de historias de usuario

fronted/
  *.html        Páginas
  css/          styles.css
  js/           Un archivo por página; comun.js tiene la URL de la API
```

Nota: `backend/src/main/resources/static/` conserva una copia antigua del frontend. La versión que se mantiene es `fronted/`.

## Requisitos

- JDK 21 o superior.
- PostgreSQL y, opcionalmente, pgAdmin.
- Git.
- Visual Studio Code con la extensión **Live Server** (o cualquier servidor estático que use el puerto 5500).

## Instalación y ejecución

El backend debe estar corriendo antes de abrir el frontend.

### 1. Backend

1. Clona el repositorio y entra a la carpeta `backend/`.
2. Crea la base de datos vacía (en pgAdmin o con `psql`):
```sql
   CREATE DATABASE eventos_academicos;
```
3. Copia la plantilla de configuración y escribe tu clave de PostgreSQL:
```bash
   cp src/main/resources/application.properties.example src/main/resources/application.properties
```
   En Windows, copia el archivo y renómbralo a `application.properties`. Comprueba que diga `server.port=8082`.
4. Ejecuta la aplicación:
```bash
   ./mvnw spring-boot:run
```
   En Windows: `mvnw.cmd spring-boot:run`. En Eclipse: importa `backend` como *Existing Maven Project* y, con clic derecho sobre el proyecto, usa Run As → Spring Boot App.
5. Espera a que la consola muestre `Started EventosAcademicosApplication`. La API queda en http://localhost:8082.

Al arrancar, Hibernate crea las tablas (`ddl-auto=update`) y `DatosDemo` siembra los roles, tres usuarios de prueba y dos eventos publicados con fecha futura.

### 2. Frontend

1. En Visual Studio Code abre la carpeta `fronted/` (File → Open Folder). Debe ser esa carpeta, no la que contiene `backend/` y `fronted/`.
2. Clic derecho sobre `index.html` → **Open with Live Server**.
3. Se abre en http://127.0.0.1:5500/index.html o en http://localhost:5500/index.html. Cualquiera de las dos funciona.

### Si cambias un puerto

- **Puerto del backend:** `server.port` en `application.properties` y la línea 2 de `fronted/js/comun.js` (`API_BASE`) deben usar el mismo número.
- **Puerto del frontend:** el backend solo acepta peticiones desde `http://localhost:5500` y `http://127.0.0.1:5500`. Si usas otro puerto, agrégalo en `SecurityConfig.java` y `CorsConfig.java`.

## Credenciales de prueba

| Rol | Correo | Clave |
|---|---|---|
| Administrador | admin@demo.com | Demo1234! |
| Organizador | organizador@demo.com | Demo1234! |
| Participante | participante@demo.com | Demo1234! |

Las cuentas nuevas que se crean desde `registro.html` quedan como PARTICIPANTE.

## Páginas

Rutas dentro de `fronted/` (con Live Server, por ejemplo http://localhost:5500/login.html):

| Página | Acceso |
|---|---|
| `index.html` (catálogo, filtros e inscripción) | Público; para inscribirse hay que iniciar sesión |
| `login.html`, `registro.html` | Público |
| `mis-inscripciones.html` | Usuario con sesión |
| `organizador.html` | Organizador o administrador |
| `historial.html` | Administrador |

## API principal

| Método y ruta | Quién |
|---|---|
| `GET /api/catalogo`, `GET /api/categorias` | Público |
| `POST /api/auth/registro`, `POST /api/auth/login`, `POST /api/auth/logout`, `GET /api/auth/me` | Público / sesión |
| `GET/POST /api/eventos`, `GET/PUT/DELETE /api/eventos/{id}` | Organizador, administrador |
| `PATCH /api/eventos/{id}/estado`, `PATCH /api/eventos/{id}/cancelar` | Dueño del evento o administrador |
| `GET /api/eventos/{id}/inscritos`, `.../indicadores` | Dueño del evento o administrador |
| `PATCH /api/eventos/{id}/inscritos/{idInscripcion}/asistencia` | Dueño del evento o administrador |
| `POST /api/inscripciones/{idEvento}`, `GET /api/inscripciones/mias`, `DELETE /api/inscripciones/{idEvento}` | Usuario con sesión |
| `GET /api/auditoria` | Administrador |

## Reglas de negocio implementadas

- Solo los eventos PUBLICADOS aceptan inscripciones, y un evento que ya empezó no admite nuevas.
- Un usuario no puede tener dos inscripciones activas al mismo evento (restricción única en base de datos).
- Las inscripciones activas no superan el cupo; la validación bloquea el evento para evitar condiciones de carrera.
- Cancelar una inscripción libera el cupo.
- Cancelar un evento exige un motivo y conserva el historial. Un evento con inscripciones no se elimina físicamente.
- La asistencia solo se registra para inscritos activos, desde el día del evento.
- Las operaciones relevantes quedan en la auditoría.

## Pruebas

- Prueba automática: `./mvnw test` (por ahora solo verifica que la aplicación arranca).
- Matriz de historias de usuario con estado y evidencia: [backend/docs/MATRIZ_HU.md](backend/docs/MATRIZ_HU.md)

## Convertir a un usuario en organizador

Todavía no hay pantalla de administración de roles. Se hace con SQL:

```sql
INSERT INTO usuario_rol (id_usuario, id_rol)
SELECT u.id_usuario, r.id_rol FROM usuario u, rol r
WHERE u.email = 'correo@ejemplo.com' AND r.codigo = 'ORGANIZADOR';
```

## Limitaciones conocidas

- No hay gestión de usuarios, roles ni categorías desde la interfaz.
- El listado "Mis eventos" muestra los eventos de todos los organizadores. Modificarlos solo está permitido al dueño o al administrador.
- Cancelar una inscripción no tiene un plazo configurable.
- El detalle del evento se muestra en la tarjeta del catálogo, sin página aparte.
- CSRF está desactivado y no se usa HTTPS: es una configuración de desarrollo.
- CORS solo permite los orígenes de desarrollo `localhost:5500` y `127.0.0.1:5500`.

## Seguridad

Las contraseñas se guardan con BCrypt. `application.properties` no se versiona. Las cuentas de demostración usan una clave pública y no deben existir en un despliegue real.
