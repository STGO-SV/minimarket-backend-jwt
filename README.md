# Minimarket Plus — Backend con Spring Boot

Minimarket Plus es un backend monolitico y modular desarrollado con Spring Boot para gestionar productos, inventario, ventas, usuarios, autenticacion y autorizacion mediante JWT. El proyecto incluye pruebas unitarias, pruebas de seguridad, validaciones de reglas de negocio y medicion de cobertura con JaCoCo.

## Tecnologias

- Java 17
- Spring Boot 3.4.1
- Spring Web
- Spring Data JPA
- Spring Security
- JWT con JJWT 0.12.6
- H2
- JUnit 5
- Mockito
- MockMvc
- JaCoCo
- Maven Wrapper

## Arquitectura

El proyecto esta organizado por paquetes y capas:

- `controller`: expone endpoints REST y recibe solicitudes HTTP.
- `entity`: define las entidades persistentes del dominio.
- `repository`: contiene interfaces Spring Data JPA para acceso a datos.
- `service`: concentra contratos y logica de negocio.
- `security`: agrupa configuracion de seguridad, JWT y adaptadores de usuario autenticado.
- `exception`: centraliza excepciones propias del dominio.

La aplicacion es un backend monolitico organizado por dominios y capas. No corresponde a una arquitectura de microservicios.

## Requisitos

- JDK 17.
- Conexion a Internet para la primera descarga de dependencias.
- PowerShell, CMD o terminal compatible.
- No es necesario instalar Maven, porque el proyecto incluye Maven Wrapper.

## Configuracion JWT

La configuracion actual es:

```properties
jwt.secret=${JWT_SECRET:minimarket-plus-local-development-secret-key-2026}
jwt.expiration-ms=3600000
```

El valor por defecto de `jwt.secret` es solo para desarrollo local. En entornos reales debe configurarse la variable de entorno `JWT_SECRET` y no deben almacenarse secretos productivos en Git.

Ejemplo en PowerShell:

```powershell
$env:JWT_SECRET="una-clave-segura-de-al-menos-32-caracteres"
```

## Ejecucion

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Linux/macOS:

```bash
./mvnw spring-boot:run
```

No existe una configuracion explicita de `server.port`, por lo que Spring Boot usa el puerto por defecto `8080`.

## Base H2

Configuracion actual:

- URL JDBC: `jdbc:h2:mem:testdb`
- Base: `testdb`
- Driver: `org.h2.Driver`
- Usuario: `sa`
- Password: vacio
- Consola H2: habilitada

La base H2 se ejecuta en memoria, por lo que sus datos son temporales y se pierden al detener la aplicacion.

## Autenticacion

Endpoint:

```http
POST /auth/login
```

Ejemplo de request:

```json
{
  "username": "usuario",
  "password": "clave"
}
```

Ejemplo de respuesta:

```json
{
  "token": "<jwt>",
  "tipo": "Bearer",
  "username": "usuario",
  "roles": ["ROLE_CAJERO"]
}
```

Los ejemplos no representan credenciales reales incluidas en el repositorio.

## Uso del token

Las solicitudes autenticadas deben enviar:

```http
Authorization: Bearer <token>
```

Codigos relevantes:

- `400`: solicitud invalida.
- `401`: falta autenticacion o token invalido.
- `403`: usuario autenticado sin permisos suficientes.

## Roles y permisos

Las authorities finales usan el prefijo `ROLE_`.

| Recurso    | Operacion                    | Roles                                                   |
| ---------- | ---------------------------- | ------------------------------------------------------- |
| Productos  | Consultar                    | `ROLE_CLIENTE`, `ROLE_CAJERO`, `ROLE_ADMINISTRADOR`     |
| Productos  | Crear, actualizar y eliminar | `ROLE_ADMINISTRADOR`                                    |
| Inventario | Operaciones                  | `ROLE_CAJERO`, `ROLE_ADMINISTRADOR`                     |
| Ventas     | Crear                        | `ROLE_CAJERO`                                           |
| Ventas     | Consultar                    | `ROLE_CAJERO`, `ROLE_ADMINISTRADOR`                     |
| Usuarios   | Administrar                  | `ROLE_ADMINISTRADOR`                                    |

## Reglas de negocio

- Los productos validan datos obligatorios, precio mayor que cero y stock no negativo.
- Las entradas de inventario aumentan stock.
- Las salidas de inventario descuentan stock.
- Se rechazan operaciones con stock insuficiente.
- La generacion de ventas es transaccional.
- El total de la venta se calcula desde sus detalles.
- Las contrasenas se codifican con BCrypt.
- Las actualizaciones de usuario conservan hashes BCrypt existentes.
- `DetalleVenta.precio` se utiliza actualmente como subtotal del detalle, de acuerdo con la decision implementada en el modelo existente.

## Pruebas

Ejecutar pruebas:

```powershell
.\mvnw.cmd clean test
```

Ejecutar pruebas y generar cobertura:

```powershell
.\mvnw.cmd clean verify
```

`test` ejecuta las pruebas. `verify` ejecuta las pruebas y genera el reporte JaCoCo.

Estado actual:

- Pruebas ejecutadas: 92
- Pruebas aprobadas: 92
- Pruebas fallidas: 0
- Pruebas omitidas: 0

## Cobertura

| Metrica       | Cobertura |
| ------------- | --------: |
| Instrucciones |   69,97 % |
| Ramas         |   59,66 % |
| Lineas        |   68,13 % |
| Complejidad   |   57,01 % |
| Metodos       |   63,18 % |
| Clases        |     100 % |

El reporte HTML se genera en:

```text
target/site/jacoco/index.html
```

`target` no se versiona. El reporte debe regenerarse localmente o en integracion continua.

## Clases centrales cubiertas

| Clase                    | Lineas |   Ramas |
| ------------------------ | -----: | ------: |
| InventarioServiceImpl    |  100 % | 94,44 % |
| CustomUserDetailsService |  100 % |     N/A |
| CustomUserDetails        |  100 % | 85,71 % |
| JwtUtil                  |  100 % | 83,33 % |
| AuthController           |  100 % | 70,00 % |

## Estructura del proyecto

```text
.
|-- .github/
|   `-- workflows/
|       `-- maven.yml
|-- .mvn/
|   `-- wrapper/
|-- src/
|   |-- main/
|   |   |-- java/
|   |   |   `-- com/minimarket/
|   |   |       |-- controller/
|   |   |       |-- entity/
|   |   |       |-- exception/
|   |   |       |-- repository/
|   |   |       |-- security/
|   |   |       `-- service/
|   |   `-- resources/
|   |       `-- application.properties
|   `-- test/
|       `-- java/
|           `-- com/minimarket/
|-- .gitignore
|-- mvnw
|-- mvnw.cmd
|-- pom.xml
`-- README.md
```

## Estado y limitaciones

- No hay refresh tokens.
- No hay revocacion de tokens ni lista negra.
- No hay registro publico de usuarios.
- H2 es una base en memoria.
- `DetalleVenta.precio` funciona como subtotal del detalle.
- `@MockBean` esta deprecado en Spring Boot 3.4, aunque las pruebas funcionan.
- No existe base de produccion configurada.
