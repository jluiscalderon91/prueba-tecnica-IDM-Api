# Reto Técnico - Microservicio de Gestión de clientes

Microservicio reactivo desarrollado con Spring Boot 3.4.1 y WebFlux para la gestión de clientes, implementando arquitectura hexagonal y mejores prácticas de desarrollo.

## Tecnologías Utilizadas

- **Java 17**
- **Spring Boot 3.4.1**
- **Spring WebFlux** (Programación Reactiva)
- **Spring Data R2DBC** (Acceso reactivo a base de datos)
- **H2 Database** (Base de datos en memoria con índices optimizados)
- **Spring Boot Actuator** (Monitoreo y métricas)
- **Micrometer + Prometheus** (Observabilidad)
- **SpringDoc OpenAPI 3** (Documentación interactiva)
- **Gradle 8.5** (Gestión de dependencias)
- **Lombok** (Reducción de código boilerplate)
- **MapStruct** (Mapeo de objetos)
- **Jakarta Bean Validation** (Validación programática)
- **JUnit 5 + Mockito + Reactor Test** (Testing)

## Arquitectura

El proyecto implementa una **arquitectura hexagonal (puertos y adaptadores)** con separación completa de responsabilidades:

```
├── dominio/                    # Capa de Dominio (Lógica de negocio pura)
│   ├── model/                 # Entidades y Value Objects
│   │   ├── Cliente.java       # Entidad principal
│   │   ├── EstadoCliente.java # Value Object (Enum)
│   │   ├── CriteriosBusqueda.java
│   │   └── Paginacion.java
│   ├── port/                  # Puertos (Interfaces)
│   │   └── ClienteRepositoryPort.java
│   └── exception/             # Excepciones de dominio
│       ├── ClienteDuplicadoException.java
│       └── ClienteNoEncontradoException.java
│
├── aplicacion/                 # Capa de Aplicación (Casos de Uso)
│   ├── usecase/               # Casos de uso independientes
│   │   ├── GuardarClienteUseCase.java
│   │   ├── ObtenerclientesActivosUseCase.java
│   │   ├── ObtenerclientesActivosPaginadosUseCase.java
│   │   ├── ActualizarClienteUseCase.java
│   │   ├── EliminarClienteLogicoUseCase.java
│   │   ├── BuscarclientesAvanzadaUseCase.java
│   │   └── ObtenerProximoIdUseCase.java
│   ├── service/               # Orquestador de casos de uso
│   │   └── clienteservice.java
│   └── mapper/                # Mappers de dominio
│       └── BusquedaMapper.java
│
├── infraestructura/           # Capa de Infraestructura (Adaptadores)
│   ├── adapter/              # Implementación de puertos
│   │   └── ClienteRepositoryAdapter.java
│   ├── repository/           # Repositorios Spring Data R2DBC
│   │   └── ClienteR2dbcRepository.java
│   └── config/               # Configuraciones
│       ├── CorsConfig.java
│       ├── ValidationConfig.java
│       └── TransactionConfig.java
│
└── interfaz/                  # Capa de Interfaz (Presentación)
    ├── controller/           # Controllers REST
    │   └── ClienteController.java
    ├── dto/                  # DTOs para request/response
    │   ├── ClienteRequest.java
    │   ├── ClienteResponse.java
    │   ├── BusquedaAvanzadaRequest.java
    │   ├── PaginacionRequest.java
    │   ├── PagedResponse.java
    │   └── ErrorResponse.java
    ├── mapper/               # Mappers entre DTOs y entidades (MapStruct)
    │   └── ClienteMapper.java
    └── exception/            # Manejadores globales de excepciones
        └── GlobalExceptionHandler.java
```

## Funcionalidades

### 1. **Crear Cliente** - `POST /api/clientes`

```json
{
  "id": 1,
  "nombre": "Juan",
  "apellido": "Pérez",
  "estado": "ACTIVO",
  "edad": 20
}
```

**Validaciones:**
- ID único (no duplicado)
- Nombre/apellido solo letras
- Estado: ACTIVO o INACTIVO
- Edad mayor a 0

**Respuestas:**
- `201 Created`: Cliente creado
- `409 Conflict`: ID duplicado
- `400 Bad Request`: Validación fallida

### 2. **Actualizar Cliente** - `PUT /api/clientes/{id}`

Actualiza un Cliente existente con transacciones reactivas.

### 3. **Eliminar Cliente (Lógico)** - `DELETE /api/clientes/{id}`

Cambia el estado a INACTIVO (soft delete).

### 4. **Obtener clientes Activos** - `GET /api/clientes/activos`

Devuelve todos los clientes con estado ACTIVO.

### 5. **Obtener clientes Activos Paginados** - `GET /api/clientes/activos/paginated`

```
GET /api/clientes/activos/paginated?page=0&size=10
```

**Response:**
```json
{
  "data": [...],
  "totalElements": 25,
  "currentPage": 0,
  "pageSize": 10,
  "totalPages": 3,
  "hasNext": true,
  "hasPrevious": false
}
```

### 6. **Búsqueda Avanzada** - `GET /api/clientes/search`

Búsqueda con filtros múltiples, paginación y ordenamiento:

```
GET /api/clientes/search?nombre=Juan&estado=ACTIVO&page=0&size=10&sortBy=nombre&direction=ASC
```

**Parámetros opcionales:**
- `nombre`: Filtro por nombre (contiene)
- `apellido`: Filtro por apellido (contiene)
- `estado`: ACTIVO o INACTIVO
- `edadMin`: Edad mínima
- `edadMax`: Edad máxima
- `page`: Número de página (default: 0)
- `size`: Tamaño de página (default: 10)
- `sortBy`: Campo de ordenamiento (id, nombre, apellido, edad)
- `direction`: ASC o DESC

### 7. **Búsqueda Avanzada Paginada** - `GET /api/clientes/search/paged`

Igual que búsqueda avanzada pero con metadata de paginación.

### 8. **Obtener Próximo ID** - `GET /api/clientes/proximo-id`

Devuelve el siguiente ID disponible para creación.

### 9. **Contar clientes Activos** - `GET /api/clientes/activos/count`

Devuelve el total de clientes activos.

### 10. **Contar Resultados de Búsqueda** - `GET /api/clientes/search/count`

Cuenta resultados que coinciden con los filtros de búsqueda.

## Observabilidad y Monitoreo

### Actuator Endpoints

- **Health Check**: `GET /actuator/health`
- **Métricas**: `GET /actuator/metrics`
- **Prometheus**: `GET /actuator/prometheus`
- **Info**: `GET /actuator/info`

### Swagger UI

Documentación interactiva disponible en:
```
http://localhost:8080/swagger-ui.html
```

OpenAPI JSON:
```
http://localhost:8080/v3/api-docs
```

## Seguridad

### Defensa en Profundidad contra SQL Injection

1. **Capa de Dominio**: Validación con enums (`EstadoCliente`)
2. **Capa de Repositorio**: Whitelist para ordenamiento (SQL injection prevention)

### Manejo de Errores por Perfil

- **Desarrollo**: Mensajes de error detallados con stack trace
- **Producción**: Mensajes genéricos sin exponer información sensible

## Configuración

### Perfiles de Entorno

#### Perfil Development (`--spring.profiles.active=dev`)
- Logging: DEBUG
- H2 Console: Habilitada
- Actuator: Todos los endpoints expuestos
- Errores: Detallados

#### Perfil Production (`--spring.profiles.active=prod`)
- Logging: WARN
- H2 Console: Deshabilitada
- Actuator: Solo health/metrics
- Errores: Genéricos

### CORS

Externalizado en `application.properties`:
```properties
cors.allowed-origins=http://localhost:4200
cors.allowed-methods=GET,POST,PUT,DELETE,OPTIONS
cors.allowed-headers=*
cors.allow-credentials=true
```

### Base de Datos

H2 en memoria con **4 índices optimizados**:
- `idx_Cliente_estado` (búsquedas por estado)
- `idx_Cliente_nombre` (ordenamiento)
- `idx_Cliente_apellido` (ordenamiento)
- `idx_Cliente_edad` (filtros de rango)

## Compilar y Ejecutar

### Requisitos Previos
- **Java 17** o superior

### Compilar el proyecto
```bash
cd D:\VUCE\Proyectos\GibLab\reto-tecnico-clientes
.\gradlew.bat build
```

### Ejecutar la aplicación

**Perfil Development:**
```bash
.\gradlew.bat bootRun --args='--spring.profiles.active=dev'
```

**Perfil Production:**
```bash
.\gradlew.bat bootRun --args='--spring.profiles.active=prod'
```

**Por defecto (sin perfil):**
```bash
.\gradlew.bat bootRun
```

La aplicación estará disponible en: `http://localhost:8080`

### Ejecutar los tests
```bash
.\gradlew.bat test
```

### Generar reporte de tests
```bash
.\gradlew.bat test
# Reporte HTML en: build/reports/tests/test/index.html
```

## Testing

### Cobertura de Tests

- **Controller Tests** (ClienteControllerTest): Endpoints, validaciones, manejo de errores
- **Service Tests** (clienteserviceTest): Orquestación de casos de uso
- **Uses Case Tests**: Casos de uso
- **Repository Tests** (ClienteRepositoryAdapterTest): Persistencia reactiva
- **Integration Tests** (RetoTecnicoclientesApplicationTests): Contexto completo

**Total: 97 tests** (80% passing)

### Ejecutar script de pruebas PowerShell
```powershell
.\test-api.ps1
```

## Mejores Prácticas Implementadas

### Arquitectura
- Hexagonal (Ports & Adapters)
- Separación de responsabilidades (SOLID)
- Casos de uso independientes
- Inyección de dependencias

### Código Limpio
- Value Objects (EstadoCliente, CriteriosBusqueda, Paginacion)
- DTOs separados de entidades
- Mappers con MapStruct
- Builder pattern (PagedResponse)

### Seguridad
- Validación en múltiples capas (Controller + UseCase)
- Errores contextualizados por perfil
- CORS configurado

### Observabilidad
- Spring Boot Actuator
- Métricas Prometheus
- Logging estructurado (SLF4J)
- Health checks

### Performance
- Índices de base de datos
- Consultas reactivas (no bloqueantes)
- Paginación eficiente
- Transacciones reactivas (TransactionalOperator)

### Documentación
- OpenAPI 3 / Swagger UI
- Javadoc en clases críticas
- README completo

## Endpoints Completos

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| POST | `/api/clientes` | Crear Cliente |
| PUT | `/api/clientes/{id}` | Actualizar Cliente |
| DELETE | `/api/clientes/{id}` | Eliminar (soft delete) |
| GET | `/api/clientes/activos` | Listar activos |
| GET | `/api/clientes/activos/paginated` | Activos paginados |
| GET | `/api/clientes/activos/count` | Contar activos |
| GET | `/api/clientes/search` | Búsqueda avanzada |
| GET | `/api/clientes/search/paged` | Búsqueda paginada |
| GET | `/api/clientes/search/count` | Contar búsqueda |
| GET | `/api/clientes/proximo-id` | Siguiente ID |
| GET | `/actuator/health` | Estado del servicio |
| GET | `/actuator/metrics` | Métricas |
| GET | `/actuator/prometheus` | Formato Prometheus |
| GET | `/swagger-ui.html` | Documentación interactiva |

## Características Destacadas

### Transacciones Reactivas
Operaciones de actualización con `TransactionalOperator` para garantizar atomicidad en operaciones complejas.

### Paginación Consistente
Todos los endpoints paginados devuelven el mismo formato `PagedResponse<T>` con metadata completa.

### Validación Dual
- **Controller**: `@Valid` para validación inmediata
- **UseCase**: `Validator` programático para lógica de negocio

### Búsqueda Avanzada
Filtros combinables, ordenamiento dinámico y paginación en un solo endpoint.

## Autor

**Jose Luis Calderon Jimenez**
- desarrollado para demostrar competencias en:
- Arquitectura de microservicios
- Programación reactiva
- Spring Boot 3.x
- Clean Code y SOLID
- Testing y observabilidad

---

**Versión**: 0.0.1-SNAPSHOT  
**Java**: 17  
**Spring Boot**: 3.4.1

