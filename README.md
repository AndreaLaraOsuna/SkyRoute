
# SkyRoute - Sistema Aerolineas


Proyecto Final - Aplicaciones Web
#
Equipo:

Carmen Andrea Lara Osuna - 00000262726

Jesus Ernesto Cisneros Valenzuela - 00000262722

Paulina Michel Guevara Cervantes - 00000262724
#
[Link StoryBoard](https://www.figma.com/design/lbgVcDPZlaZxjkZpFKg9OJ/SistemaReservas?node-id=0-1&t=L1bnRKVACAWvuvwZ-1)

## Instrucciones para ejecutar

El proyecto sigue una arquitectura **cliente-servidor desacoplada**: el frontend (storefront) y el backend (API REST)
son independientes y se comunican solo con peticiones HTTP (`fetch`). Se pueden ejecutar por separado.

### 1. Backend (API REST + panel de administración)

Desde la carpeta `SkyRoute/` del repositorio (donde está `pom.xml`):

```
./mvnw spring-boot:run 
```

O desde IntelliJ: ejecutar la clase `SkyRouteApplication`.

- API REST: http://localhost:8080/api/...
- Panel de administración: http://localhost:8080/admin/login
- Al arrancar, `DataSeeder` inserta los datos de prueba si la base está vacía. Para volver a cargarlos:
  `DROP DATABASE skyroute_db;` y reiniciar.

### 2. Frontend (storefront)

El storefront son archivos estáticos (HTML, CSS y JavaScript) en `SkyRoute/src/main/resources/static/`.
Se pueden servir con cualquier servidor web, por ejemplo:

- **Live Server (VS Code):** abrir la carpeta `static/`, clic derecho en `index.html` → *Open with Live Server*.
  Queda en http://127.0.0.1:5500/index.html

El backend debe estar corriendo, porque el storefront obtiene todos sus datos de la API.

**Configuración del frontend:** la URL de la API está en `static/js/config.js`:

```js
window.SKYROUTE_CONFIG = {
    apiBase: "http://localhost:8080/api"
};
```

Si la API se despliega en otro servidor o puerto, solo se cambia ese valor.

**CORS:** como el frontend corre en otro origen (otro puerto), la API solo acepta peticiones de los orígenes
configurados en `application.properties`:

```
skyroute.cors.origenes=http://localhost:5500,http://127.0.0.1:5500,http://localhost:3000,http://127.0.0.1:3000
```

Si el frontend se sirve desde otro puerto o dominio, hay que agregarlo ahí.

### Opción rápida: todo junto

Por comodidad, Spring Boot también sirve el storefront desde `static/`, así que con solo levantar el backend
se puede usar en http://localhost:8080/ (en este caso no hace falta CORS porque es el mismo origen).

La opción "Realizar reserva" del panel de administración (el admin reserva a nombre de un cliente) abre el
storefront en http://localhost:8080, porque el panel y su sesión viven en el backend.

Tecnologías utilizadas:
Java 21
Spring Boot 4.1.2 (Spring Web MVC, Spring Data JPA, Validation)
Spring Security + JWT (jjwt 0.12.6) para la API REST
HTML, CSS y JavaScript (Fetch API) para el storefront
Thymeleaf para el panel de administración
MySQL 8
Lombok
Maven (incluye Maven Wrapper mvnw)
Postman para probar la API

Requisitos de instalación:
JDK 21 (java -version debe mostrar 21 o mayor).
MySQL 8 corriendo en localhost:3306.
Git.
Postman (para importar la colección de la API).

Pasos de configuración:
1. Clonar el repositorio (git clone).
2. Abrir src/main/resources/application.properties y poner el usuario y la contraseña de su MySQL:
spring.datasource.username=root
spring.datasource.password=<tu-contraseña>

## Credenciales de prueba

Las crea `DataSeeder`. Todos los clientes usan la contraseña `123456`.

| Rol | Correo | Contraseña | Datos |
|---|---|---|---|
| ADMIN | admin@skyroute.com | admin123 | Panel de administración |
| CLIENTE | cliente@skyroute.com | 123456 | Ana López: una reserva en cada estado (con check-in disponible) |
| CLIENTE | luis@skyroute.com | 123456 | Luis Mendoza: algunas reservas |
| CLIENTE | carlos@skyroute.com | 123456 | Carlos Ramírez: sin reservas |
| CLIENTE | maria@skyroute.com | 123456 | María Fernández: sin reservas |

Para probar con postman:
1. Importar los dos archivos de la carpeta postman/:
SkyRoute.postman_collection.json (colección organizada por módulo: Auth, Clientes, Rutas, Vuelos, Reservaciones)
SkyRoute.postman_environment.json (environment SkyRoute Local)
2. Seleccionar el environment SkyRoute Local (arriba a la derecha).
3. Correr la collection.

Estructura del proyecto:
```
postman/ - colección y environment de Postman
SkyRoute/ - proyecto Spring Boot
  src/main/java/.../SkyRoute/
    config/ - DataSeeder (datos de prueba)
    controller/ - controladores del panel de administración
    controller/api/ - API REST que consume el storefront
    dto/ - objetos de entrada y salida
    exception/ - manejo de errores de la API
    model/ - entidades y enums
    repository/ - repositorios JPA
    security/ - Spring Security y JWT
    service/ - lógica de negocio
  src/main/resources/
    static/ - storefront (HTML, CSS y JS)
    templates/admin/ - vistas del panel de administración
```

Endpoints de la API REST:

| Método | Recurso | Descripción | Requiere token |
|---|---|---|---|
| POST | `/api/auth/sesiones` | Iniciar sesión (devuelve el JWT) | No |
| POST | `/api/auth/usuarios` | Registrar cliente | No |
| GET | `/api/rutas/origenes`, `/api/rutas/destinos`, `/api/rutas/destinos-populares` | Datos del buscador | No |
| GET | `/api/vuelos?origen=&destino=&fecha=` | Buscar vuelos | No |
| GET | `/api/vuelos/{id}`, `/api/vuelos/{id}/asientos-ocupados` | Detalle del vuelo y asientos ocupados | No |
| GET / PUT | `/api/clientes/perfil` | Consultar y actualizar el perfil | Sí |
| POST | `/api/reservaciones` | Crear reservación | Sí |
| GET | `/api/reservaciones`, `/api/reservaciones/{id}` | Mis reservaciones y detalle | Sí |
| PATCH | `/api/reservaciones/{id}/estado` | Check-in (`CONFIRMADA`) o cancelar (`CANCELADA`) | Sí |

Ciclo de la reservación:

| Estado | Cuándo |
|---|---|
| `PENDIENTE` | Al confirmar el pago. |
| `CONFIRMADA` | Al hacer check-in: se habilita 3 días antes de la salida del vuelo. |
| `CANCELADA` | El cliente la cancela antes de hacer check-in (después ya no puede). También en automático si el vuelo sale sin check-in, o si el administrador bloquea el vuelo. |
| `COMPLETADA` | En automático cuando sale el vuelo de una reservación `CONFIRMADA`. |

Los cambios automáticos los hace una tarea programada que revisa cada minuto la fecha y hora de salida de los vuelos.
