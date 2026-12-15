# Almacén Backend API

API REST para la gestión de un almacén logístico: productos, ubicaciones, proveedores, pedidos a proveedor y empleados. Los datos se guardan en una base de datos relacional **MariaDB**.

El repositorio incluye:

* La **API real** (Spring Boot + JPA + MariaDB).
* El contrato **OpenAPI 3.0** (`openapi.yaml`).
* Una **API simulada con WireMock** (`wiremock/`).
* Una **colección de Postman** parametrizada (`postman_collection.json`) para probar la API real y el mock.

## Tecnologías

| Tecnología | Versión / detalle |
|---|---|
| Java | 17 |
| Spring Boot | 4.2.0 (Web MVC, Data JPA, Validation) |
| Base de datos | MariaDB (conector `mariadb-java-client`) |
| Lombok | getters, setters y constructores |
| Maven Wrapper | `./mvnw` |
| WireMock | `wiremock-standalone.jar` |


## Estructura del proyecto

```
Almacen-backend-api/
├── openapi.yaml                 Contrato OpenAPI 3.0
├── postman_collection.json      Colección de Postman (80 peticiones)
├── wiremock-standalone.jar      Servidor de mocks
├── wiremock/mappings/           Mocks (80 ficheros JSON)
├── src/main/java/.../
│   ├── controller/              Controladores REST
│   ├── model/                   Entidades JPA
│   ├── repository/              Repositorios (con consultas de filtrado)
│   └── exception/               Manejo global de errores
├── src/main/resources/application.properties
├── pom.xml
└── mvnw, mvnw.cmd, .mvn/        Maven Wrapper
```

## Modelo de datos

Cinco entidades relacionadas entre sí. Todas tienen al menos 6 atributos propios, con `String`, `int`, `float`, `boolean` y fecha.

### Relaciones

* **Producto** → **Ubicación** : dónde está almacenado.
* **Producto** → **Proveedor** : quién lo suministra.
* **Pedido a proveedor** → **Proveedor** : a quién se pide.
* **Pedido a proveedor** → **Empleado** : quién gestiona el pedido.

En el JSON las relaciones se expresan con el id: `ubicacionId`, `proveedorId` y `empleadoId`.

### Producto (`/api/v1/productos`)

| Atributo | Tipo | Obligatorio | Restricción |
|---|---|---|---|
| `codigoSKU` | String | Sí | Formato `PROD-00000` |
| `nombre` | String | Sí | |
| `precio` | float | No | Mínimo 0.01 |
| `stock` | int | No | Mínimo 0 |
| `perecedero` | boolean | No | |
| `fechaAlta` | fecha | Sí | |

### Ubicación (`/api/v1/ubicaciones`)

| Atributo | Tipo | Obligatorio | Restricción |
|---|---|---|---|
| `codigoUbicacion` | String | Sí | Formato `PAS-00-A` |
| `pasillo` | int | No | Entre 1 y 50 |
| `altura` | float | No | |
| `capacidadMaxima` | int | No | Mínimo 1 |
| `ocupada` | boolean | Sí | |
| `fechaUltimaRevision` | fecha | No | |

### Proveedor (`/api/v1/proveedores`)

| Atributo | Tipo | Obligatorio | Restricción |
|---|---|---|---|
| `cif` | String | Sí | Formato: una letra y 8 dígitos |
| `nombreEmpresa` | String | Sí | |
| `telefono` | int | No | |
| `evaluacionCalidad` | float | No | Mínimo 0.0 |
| `activo` | boolean | No | |
| `fechaInicioContrato` | fecha | No | |
| `activo` | boolean | No | |
| `fechaInicioContrato` | fecha | No | |
| `direccion` | String | No | Máximo 255 caracteres |
| `latitud` | double | No | Entre -90 y 90 |
| `longitud` | double | No | Entre -180 y 180 |

### Pedido a proveedor (`/api/v1/pedidos-proveedor`)

| Atributo | Tipo | Obligatorio | Restricción |
|---|---|---|---|
| `numeroAlbaran` | String | Sí | Formato `ALB-2026-001` |
| `cantidadUnidades` | int | Sí | Mínimo 1 |
| `costeTotal` | float | No | Mínimo 0.0 |
| `recibido` | boolean | No | |
| `fechaEntregaPrevista` | fecha | Sí | |
| `observaciones` | String | No | Máximo 255 caracteres |

### Empleado (`/api/v1/empleados`)

| Atributo | Tipo | Obligatorio | Restricción |
|---|---|---|---|
| `dni` | String | Sí | 8 dígitos y una letra |
| `nombreCompleto` | String | Sí | |
| `turnoNoche` | boolean | No | |
| `salarioBase` | float | No | Mínimo 1080.00 |
| `fechaContratacion` | fecha | No | |
| `horasSemanales` | int | No | Entre 1 y 40 |

### Ocupación de ubicaciones

Cada ubicación solo puede contener **un producto**. La API mantiene el campo `ocupada` automáticamente:

| Operación sobre un producto | Efecto en las ubicaciones |
|---|---|
| Crear con ubicación (`POST`) | La ubicación pasa a `ocupada: true` |
| Cambiar de ubicación (`PUT` / `PATCH`) | La anterior se libera y la nueva se ocupa |
| Quitar la ubicación (`ubicacionId: null`) | La anterior se libera |
| Borrar (`DELETE`) | Su ubicación se libera |

Si se intenta asignar una ubicación que ya está ocupada, la API responde **409 Conflict** y no guarda nada. Todas estas operaciones son transaccionales: o se guardan todos los cambios, o ninguno.

## Operaciones por entidad

Ruta base: `http://localhost:8080/api/v1`

| Operación | Ruta | Respuestas |
|---|---|---|
| Listar (con filtros) | `GET /{recurso}` | 200, 400, 500 |
| Consultar por id | `GET /{recurso}/{id}` | 200, 404, 500 |
| Crear | `POST /{recurso}` | 201, 400, 500 |
| Actualizar completo | `PUT /{recurso}/{id}` | 200, 400, 404, 500 |
| Modificar parcialmente | `PATCH /{recurso}/{id}` | 200, 400, 404, 500 |
| Borrar | `DELETE /{recurso}/{id}` | 204, 404, 500 |

`PATCH` permite modificar cualquier atributo de forma independiente: solo hay que enviar los campos que cambian.

### Filtros del listado (hasta 3 campos)

| Recurso | Parámetros |
|---|---|
| `productos` | `codigoSKU`, `stockMin`, `precioMax` |
| `ubicaciones` | `codigoUbicacion`, `pasillo`, `ocupada` |
| `proveedores` | `cif`, `nombreEmpresa`, `activo` |
| `pedidos-proveedor` | `numeroAlbaran`, `recibido`, `proveedorId` |
| `empleados` | `dni`, `turnoNoche`, `salarioMin` |

Ejemplo: `GET /api/v1/productos?codigoSKU=PROD-12345&stockMin=100&precioMax=100`

### Formato de los errores

Todos los errores (400, 404, 409 y 500) devuelven el mismo JSON:

```json
{
  "timestamp": "2026-11-28",
  "status": 404,
  "error": "Not Found",
  "mensaje": "Producto 999 no encontrado."
}
```

Cada recurso tiene además `GET /api/v1/{recurso}/simular-error`, un endpoint auxiliar que fuerza un error 500 para poder probar ese caso.


## Cómo clonar el repositorio

Hace falta tener **Git** instalado. Desde una terminal:

```bash
git clone https://github.com/Gemma-Fernandez/almacen-backend-api.git
cd almacen-backend-api
```

## Cómo poner en marcha la API real

### 1. Requisitos

* Java 17 o superior.
* MariaDB instalado y arrancado.

### 2. Crear la base de datos

```sql
CREATE DATABASE almacen_db;
```

Las tablas se crean solas al arrancar (`spring.jpa.hibernate.ddl-auto=update`).

### 3. Configurar la conexión

Los datos están en `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mariadb://localhost:3306/almacen_db
spring.datasource.username=root
spring.datasource.password=
```

Ajusta usuario y contraseña a los de tu MariaDB.

### 4. Arrancar

Desde la raíz del proyecto:

```bash
./mvnw spring-boot:run
```

(En Windows: `mvnw.cmd spring-boot:run`.)

Cuando aparezca `Started AlmacenBackendApiApplication`, la API escucha en `http://localhost:8080/api/v1`. Para pararla, `Ctrl+C`.

## Cómo levantar la API simulada con WireMock

La API simulada y la real usan el mismo puerto (8080), así que **solo puede estar activa una a la vez**. 

Desde la raíz del proyecto:

```bash
java -jar wiremock-standalone.jar --root-dir ./wiremock --port 8080
```

Comprobación rápida:

```bash
curl -i http://localhost:8080/api/v1/productos
```

Debe devolver `200` con una lista de productos.

El mock cubre, para las 5 entidades: listado, listado con filtros (3 campos) y con filtro inválido (400), consulta por id (200 y 404), POST (201 y 400), PUT (200, 400 y 404), PATCH (200, 400 y 404), DELETE (204 y 404) y el error 500.

Los mocks no guardan estado: un `POST` siempre devuelve el id `1`, y los ids existentes son siempre el `1`; el `999` simula un recurso inexistente.
Además, `POST /productos` con `"ubicacionId": 2` simula una ubicación ocupada y devuelve `409`.

## Cómo ejecutar las pruebas con Postman

1. En Postman, **Import** y selecciona `postman_collection.json`.
2. Comprueba que la variable de colección `baseUrl` vale `http://localhost:8080/api/v1`.
3. Arranca **una** de las dos APIs: la real o el mock (ver apartados anteriores).
4. Clic en los tres puntos de la colección **Almacen API - Coleccion Completa CRUD + PATCH** > **Run collection** > **Run**.

La colección tiene **80 peticiones** (15 por entidad más 5 de limpieza) con sus comprobaciones (`pm.test`):

* Los `POST` guardan el id creado en variables de colección (`ubicacionId`, `productoId`...), que usan después el GET por id, PUT, PATCH y DELETE. También generan códigos aleatorios (SKU, CIF, albarán) para poder ejecutarla varias veces seguidas.
* La variable `idInexistente` (por defecto `999`) se usa en las pruebas de 404.
* La carpeta final **Limpieza DELETE (204)** borra todo lo creado, en el orden que respeta las relaciones.

Hay que ejecutarla **de arriba abajo**, porque unas peticiones dependen de los ids que guardan las anteriores.

## Contrato OpenAPI

El fichero `openapi.yaml` describe todas las rutas, los modelos con sus validaciones y las respuestas `200`, `201`, `204`, `400`, `404` y `500`. 

## Flujo de trabajo con Git

El desarrollo se ha hecho con Git y GitHub usando ramas de funcionalidad (`feature/...`), con commits pequeños y descriptivos, que se integran en `main` mediante Pull Request.
