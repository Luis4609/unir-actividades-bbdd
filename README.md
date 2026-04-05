Laboratorio: Diseño e Ingesta de una Base de Datos Relacional

Asignatura: Bases de Datos Avanzadas

Titulación: Grado en Ingeniería Informática - UNIR

📝 Descripción de la Actividad

Este proyecto contiene la solución a la sesión de laboratorio dedicada al diseño de esquemas relacionales y procesos de ingesta de datos (ETL). El objetivo principal ha sido procesar un archivo desnormalizado de texto plano (CSV) publicado por el Ministerio para la Transición Ecológica (precios diarios de combustibles en España), diseñar un modelo relacional normalizado (hasta la 3FN) e inyectar los datos optimizando el rendimiento.

🏗️ Arquitectura y Decisiones de Diseño

El proyecto ha sido desarrollado bajo un estándar profesional/producción, prestando especial atención a los principios SOLID, código DRY y la separación de responsabilidades:

Capa de Dominio (Model): Uso de records inmutables de Java para modelar las entidades de la base de datos (ej. GasStation).

Capa de Repositorio (Data Access): Encapsula todas las sentencias SQL preparadas (PreparedStatement). Para un alto rendimiento en la inserción de miles de registros, se implementó Batch Processing (executeBatch()).

Capa de Servicio (Business Logic): DataIngestionService orquesta la lectura del CSV, parseo manual (para soportar comas internas en strings) y gestión de jerarquía geográfica mediante cachés en memoria (Map), previniendo el problema de consultas N+1 a la base de datos.

Gestión de Conexiones: Se ha integrado HikariCP como Connection Pool para optimizar drásticamente la comunicación concurrente con la base de datos PostgreSQL.

🛠️ Tecnologías Utilizadas

Lenguaje: Java 25 (LTS)

Base de Datos: PostgreSQL (desplegada en Docker)

Gestor de Dependencias: Maven

Librerías principales: JDBC, HikariCP, SLF4J (Logging)

📂 Estructura del Proyecto

├── src/main/java/com/fuelapp/
│   ├── Main.java                # Punto de entrada y configuración (Inyección de dependencias manual)
│   ├── DataIngestionService.java # Lógica de parseo y orquestación ETL
│   ├── GasStationRepository.java # Acceso a datos (JDBC + Batching)
│   └── GasStation.java           # Modelo de dominio (Record)
├── schema.sql                   # Archivo DDL con la creación de tablas, relaciones (FK) e índices
├── compose.yaml                 # Configuración de Docker para levantar PostgreSQL local
├── pom.xml                      # Configuración de dependencias Maven
└── README.md


🚀 Instrucciones de Ejecución

Levantar el entorno de Base de Datos:
Asegúrate de tener Docker instalado y ejecuta el contenedor de PostgreSQL:

docker compose -p bbdd up -d


Generar el esquema Relacional:
Conéctate a la base de datos (por ejemplo, con DataGrip o DBeaver) utilizando las credenciales postgres / admin en el puerto 5432 y ejecuta el script schema.sql para generar las tablas vacías.

Ejecutar la Ingesta de Datos:
Asegúrate de que el archivo preciosEESS_es.xls - Page 1.csv se encuentra en la raíz del proyecto. Ejecuta la clase Main.java desde tu IDE. El proceso leerá el CSV e insertará los registros procesados en lote.

Validación:
Una vez completado el proceso (el logger indicará el tiempo y registros afectados), puedes ejecutar consultas analíticas sobre la tabla transaccional fuel_price y la dimensión geográfica.