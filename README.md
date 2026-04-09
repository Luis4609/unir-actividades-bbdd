# Laboratorio: Diseño e Ingesta de una Base de Datos Relacional

Asignatura: Bases de Datos Avanzadas

Titulación: Grado en Ingeniería Informática - UNIR

📝 Descripción de la Actividad

Este proyecto contiene la solución a la sesión de laboratorio dedicada al diseño de esquemas relacionales y procesos de ingesta de datos (ETL). El objetivo principal ha sido procesar archivos desnormalizados de texto plano (Excel convertidos a CSV) publicados por el Ministerio para la Transición Ecológica (precios diarios de combustibles en España), diseñar un modelo relacional normalizado (hasta la 3FN) e inyectar los datos optimizando el rendimiento mediante una aplicación Spring Boot.

🏗️ Arquitectura y Decisiones de Diseño

El proyecto ha sido desarrollado bajo un estándar profesional/producción, prestando especial atención a los principios SOLID, código DRY y la separación de responsabilidades:

**Capa de Presentación/Aplicación**: Aplicación Spring Boot 4.0.5 con Java 21 que ejecuta la ingesta de datos al arrancar (`CommandLineRunner`) y posterior validación con consultas analíticas.

**Capa de Dominio (Entity)**: Uso de anotaciones Spring Data JDBC para modelar las entidades de la base de datos mediante `@Table`:

- `Company`: Empresas suministradoras de combustible
- `FuelType`: Tipos de combustible (Gasolina 95 E5, Gasóleo A, etc.)
- `Station`: Estaciones de servicio (gasolineras) con ubicación geográfica
- `FuelPrice`: Precios de combustible por estación y tipo

**Capa de Repositorio (Data Access)**: Repositorios que extiendan `CrudRepository<T, ID>` de Spring Data JDBC. Implementan consultas personalizadas en SQL para operaciones analíticas complejas, optimizadas para mil de registros.

**Capa de Servicio (Business Logic)**: `DataIngestionService` orquesta:

- Lectura de múltiples archivos CSV (terrestres y marítimos)
- Parseo robusto con OpenCSV (soporta comas internas en strings)
- Gestión de jerarquía geográfica e identidades mediante cachés en memoria (`Map`), previniendo consultas N+1
- Batch insertion para optimizar el rendimiento de inserciones masivas

**Gestión de Conexiones**: Spring Data JDBC integra HikariCP como Connection Pool para optimizar la comunicación concurrente con PostgreSQL.

🛠️ Tecnologías Utilizadas

| Componente | Versión |
| --- | --- |
| Lenguaje | Java 21 (LTS) |
| Framework | Spring Boot 4.0.5 |
| Base de Datos | PostgreSQL (Docker) |
| Acceso a Datos | Spring Data JDBC |
| Parseo CSV | OpenCSV 5.9 |
| Gestor de Dependencias | Maven |
| Logging | SLF4J + Log4j2 |

📂 Estructura del Proyecto

```java
.
├── actividad-1/
│   ├── doc/
│   │   ├── schema-ddl.sql          # Schema DDL original
│   │   └── fuelapp/                # Versión anterior (referencia)
│   │
│   └── fuelapp/                    # Aplicación Spring Boot principal
│       ├── pom.xml                 # Dependencias Maven
│       ├── docker-compose.yml      # Configuración PostgreSQL + Docker
│       │
│       ├── src/main/
│       │   ├── java/com/luis/fuelapp/
│       │   │   ├── FuelappApplication.java    # Punto de entrada Spring Boot
│       │   │   │
│       │   │   ├── entity/                    # Modelos de dominio (JDBC)
│       │   │   │   ├── Company.java
│       │   │   │   ├── FuelType.java
│       │   │   │   ├── Station.java
│       │   │   │   ├── FuelPrice.java
│       │   │   │   ├── FuelPriceId.java      # Clave compuesta para FuelPrice
│       │   │   │   ├── Location.java         # DTO para queryoperaciones geográficas
│       │   │   │   └── enums/
│       │   │   │       └── StationType.java  # TERRESTRIAL, MARITIME
│       │   │   │
│       │   │   ├── repository/                # Acceso a datos (Spring Data)
│       │   │   │   ├── CompanyRepository.java
│       │   │   │   ├── FuelTypeRepository.java
│       │   │   │   └── StationRepository.java # Consultas analíticas personalizadas
│       │   │   │
│       │   │   └── service/
│       │   │       └── DataIngestionService.java  # Orquestación ETL
│       │   │
│       │   └── resources/
│       │       ├── application.yaml           # Configuración Spring Boot
│       │       ├── schema.sql                 # DDL: tablas, FKs e índices
│       │       └── data/                      # Archivos CSV para ingesta
│       │           ├── preciosEESS_es.xls
│       │           └── embarcacionesPrecios_es.xls
│       │
│       └── src/test/
│           └── java/com/luis/fuelapp/
│               └── FuelappApplicationTests.java
│
└── README.md
```

🗄️ Esquema de Base de Datos (Normalización 3FN)

**Tablas principales**:

- `company`: Empresas suministradoras (id, name)
- `fuel_type`: Tipos de combustible (id, name)
- `station`: Estaciones de servicio (id, company_id, station_type, ubicación, etc.)
- `fuel_price`: Relación de muchos a muchos entre estaciones y tipos de combustible (id, station_id, fuel_type_id, price)

**Relaciones y constrains**:

- `station.company_id → company.id` (FK)
- `fuel_price.station_id → station.id` (FK, ON DELETE CASCADE)
- `fuel_price.fuel_type_id → fuel_type.id` (FK)

**Índices de rendimiento**:

- `idx_station_coords`: Búsquedas geoespaciales (latitude, longitude)
- `idx_station_type`: Filtrado por tipo de estación
- `idx_fuel_price_type`: Búsquedas de precios por tipo de combustible

🚀 Instrucciones de Ejecución

## 1. Levantar el entorno de Base de Datos

Asegúrate de tener Docker instalado y ejecuta:

```bash
cd actividad-1/fuelapp
docker compose up -d
```

Credenciales PostgreSQL:

- **Usuario**: `fueluser`
- **Contraseña**: `fuelpassword`
- **Base de datos**: `fueldb`
- **Puerto**: `5432`

### 2. Preparar archivos de ingesta

Asegúrate de que los archivos CSV se encuentran en `src/main/resources/data/`:

- `preciosEESS_es.xls` (estaciones terrestres)
- `embarcacionesPrecios_es.xls` (estaciones marítimas)

Los archivos deben estar convertidos a formato CSV desde sus originales XLS.

### 3. Ejecutar la aplicación

```bash
mvn spring-boot:run
```

O desde tu IDE favorito (IntelliJ IDEA, VS Code con Extension Pack for Java, etc.):

- Click derecho en `FuelappApplication.java` → Run

La aplicación ejecutará automáticamente:

1. **Inicialización del schema** (`schema.sql` se inyecta al arrancar gracias a `sql.init.mode: always` en `application.yaml`)
2. **Ingesta de datos**: Lee los archivos CSV y carga los datos en batch
3. **Validación**: Ejecuta 5 consultas analíticas y muestra resultados en el logger:
   - Empresa con más estaciones terrestres
   - Empresa con más estaciones marítimas
   - Gasolina 95 E5 más barata en Madrid
   - Gasóleo A más barato en centro de Albacete (<10km)
   - Provincia con Gasolina 95 E5 marítima más cara

### 4. Verificación de datos

Una vez completada la ingesta, puedes conectarte a la base de datos con herramientas como **DBeaver** o **pgAdmin** y ejecutar consultas analíticas sobre las tablas `fuel_price`, `station` y `company`.

Ejemplo de consulta:

```sql
SELECT c.name, COUNT(*) as num_stations
FROM station s
JOIN company c ON s.company_id = c.id
WHERE s.station_type = 'TERRESTRIAL'
GROUP BY c.id, c.name
ORDER BY num_stations DESC
LIMIT 1;
```
