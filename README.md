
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
Thymeleaf para las vistas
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

La aplicación queda en http://localhost:8080. Al arrancar, DataSeeder inserta datos de prueba (rutas, aviones, vuelos, un cliente y un administrador) si la base está vacía.

Storefront (cliente): http://localhost:8080/login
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
