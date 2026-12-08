
# SkyRoute - Sistema Aerolines


Poryecto Final - Aplicaciones Web
#
Equipo:

Carmen Andrea Lara Osuna - 00000262726

Jesus Ernesto Cisneros Valenzuela - 00000262722

Paulina Michel Guevara Cervantes - 00000262724
#
[Link StoryBoard](https://www.figma.com/design/lbgVcDPZlaZxjkZpFKg9OJ/SistemaReservas?node-id=0-1&t=L1bnRKVACAWvuvwZ-1)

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

Instrucciones para ejecutar:
Desde la carpeta SkyRoute/SkyRoute (donde está pom.xml):
./mvnw spring-boot:run

Este comando levanta el backend y también el frontend (Spring Boot sirve las páginas del storefront).

La aplicación queda en http://localhost:8080. Al arrancar, DataSeeder inserta datos de prueba (rutas, aviones, vuelos, un cliente y un administrador) si la base está vacía.

Storefront (cliente): http://localhost:8080/
Panel de administración: http://localhost:8080/admin/login
API REST: http://localhost:8080/api/...

Credenciales de prueba:
CLIENTE - cliente@skyroute.com - 123456
ADMIN - admin@skyroute.com - admin123

Para probar con postman:
1. Importar los dos archivos de la carpeta postman/:
SkyRoute.postman_collection.json (colección organizada por módulo: Auth, Rutas, Vuelos, Reservaciones)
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
