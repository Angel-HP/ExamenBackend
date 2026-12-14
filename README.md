# API de Gestión de Órdenes de Transporte

API REST desarrollada con **Java 17** y **Spring Boot** para la gestión de órdenes de transporte, conductores, asignación de viajes con validación de reglas de negocio, adjunto de documentación (PDF e imágenes) y autenticación stateless mediante **JWT**.

---

##  Tecnologías Utilizadas

* **Java 17** & **Spring Boot**
* **Spring Web** (API RESTful)
* **Spring Data JPA / Hibernate** (Persistencia y consultas dinámicas con `Specification`)
* **PostgreSQL** (Base de datos relacional)
* **Spring Security + JJWT** (Autenticación basada en tokens JWT)
* **Jakarta Validation** (Validación de DTOs con `@Valid`)
* **Springdoc OpenAPI / Swagger UI** (Documentación interactiva)
* **JUnit 5 & Mockito** (Pruebas unitarias)
* **Lombok**

---

##  Requisitos Previos

Antes de ejecutar el proyecto, asegúrate de contar con:

1. **JDK 17** o superior instalado.
2. **Maven 3.8+** (o utilizar el wrapper `./mvnw` incluido en el proyecto).
3. **PostgreSQL 14+** en ejecución en el puerto `5432`.

---

## Configuración de la Base de Datos (PostgreSQL)

1. Crea una base de datos llamada **`Transporte`** en PostgreSQL:

```sql
CREATE DATABASE "Transporte";
```

2. Conéctate a la base de datos **`Transporte`** y ejecuta el siguiente script SQL para crear las tablas necesarias:

```sql
-- ==========================================
-- TABLA: DRIVER (Conductores)
-- ==========================================
DROP TABLE IF EXISTS PUBLIC.TBL_ORDER;
DROP TABLE IF EXISTS PUBLIC.TBL_DRIVER;

CREATE TABLE PUBLIC.TBL_DRIVER (
    PN_ID               UUID            NOT NULL PRIMARY KEY,
    S_NAME              VARCHAR(250)    NOT NULL,
    S_LICENSE_NUMBER    VARCHAR(250)    NOT NULL UNIQUE,
    B_ACTIVE            BOOLEAN         NOT NULL DEFAULT TRUE
);

-- ==========================================
-- TABLA: ORDER (Órdenes de Transporte)
-- ==========================================
CREATE TABLE PUBLIC.TBL_ORDER (
    PN_ID               UUID            NOT NULL PRIMARY KEY,
    S_STATUS            VARCHAR(50)     NOT NULL,
    S_ORIGIN            VARCHAR(250)    NOT NULL,
    S_DESTINATION       VARCHAR(250)    NOT NULL,
    FN_DRIVER_ID        UUID            NULL,
    S_PDF_PATH          VARCHAR(500)    NULL,
    S_IMAGE_PATH        VARCHAR(500)    NULL,
    T_CREATED_AT        TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    T_UPDATED_AT        TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT "FK_ORDER_DRIVER" FOREIGN KEY (FN_DRIVER_ID) REFERENCES PUBLIC.TBL_DRIVER(PN_ID)
);
```

3. Verifica las credenciales en `src/main/resources/application.properties` (ajusta usuario/contraseña según tu instalación local):

```properties
spring.application.name=Transporte
server.port=8080

spring.datasource.url=jdbc:postgresql://localhost:5432/Transporte
spring.datasource.username=postgres
spring.datasource.password=123456
spring.datasource.driver-class-name=org.postgresql.Driver
springdoc.swagger-ui.operationsSorter=method
```

---

##  Cómo Ejecutar el Proyecto

### Opción A: Desde la terminal con Maven
En la raíz del proyecto (`Transporte/`), ejecuta:

```bash
# En Windows (CMD / PowerShell)
mvnw.cmd spring-boot:run

# En Linux / macOS
./mvnw spring-boot:run
```

### Opción B: Desde IntelliJ IDEA
1. Abre el proyecto en IntelliJ IDEA y espera a que Maven descargue las dependencias.
2. Ejecuta la clase principal `TransporteApplication.java`.

Una vez iniciada la aplicación, estará disponible en: **`http://localhost:8080`**

---

##  Ejecutar Pruebas Unitarias

Para correr la suite de pruebas unitarias con JUnit 5 y Mockito:

```bash
# Windows
mvnw.cmd test

# Linux / macOS
./mvnw test
```

---

## Documentación y Pruebas en Swagger UI

1. Abre tu navegador en:  
   `http://localhost:8080/swagger-ui/index.html`

2. **Obtener Token JWT:**
   * Despliega el endpoint **`POST /api/auth/login`**.
   * Envía las credenciales por defecto:

```json
{
  "username": "admin",
  "password": "admin123"
}
```

   * Copia el `token` devuelto en la respuesta.

3. **Autorizar peticiones:**
   * Haz clic en el botón **Authorize** (arriba a la derecha), pega el token en el campo `Value` y confirma.

---

##  Resumen de Endpoints Principales

### Autenticación
* `POST /api/auth/login` — Genera un token JWT válido por 4 horas.

### Conductores (`/api/driver`)
* `POST /api/driver` — Registra un nuevo conductor.
* `GET /api/driver` — Lista todos los conductores (paginado).
* `GET /api/driver/active` — Lista únicamente los conductores activos (`active = true`).
* `PUT /api/driver/{id}` — Actualiza los datos de un conductor.
* `DELETE /api/driver/{id}` — Elimina un conductor.

### Órdenes (`/api/order`)
* `POST /api/order` — Crea una nueva orden en estado inicial `CREATED`.
* `GET /api/order/{id}` — Consulta el detalle de una orden por su UUID.
* `GET /api/order` — Lista órdenes con filtros opcionales (`status`, `date`, `origin`, `destination`).
* `PATCH /api/order/{id}/status` — Cambia el estado de la orden validando el flujo permitido:
  * `CREATED` ➔ `IN_TRANSIT` o `CANCELLED`
  * `IN_TRANSIT` ➔ `DELIVERED` o `CANCELLED`
  * `DELIVERED` / `CANCELLED` ➔ *Estados finales (no permiten cambios)*
* `PATCH /api/order/{orderId}/assign-driver/{driverId}` — Asigna un conductor activo a una orden en estado `CREATED`.
* `POST /api/order/{id}/upload-pdf` — Adjunta un documento `.pdf` a la orden (almacenado en `/uploads`).
* `POST /api/order/{id}/upload-image` — Adjunta una imagen `.png` o `.jpg` a la orden (almacenada en `/uploads`).
