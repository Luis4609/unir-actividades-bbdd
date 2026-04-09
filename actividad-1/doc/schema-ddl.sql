-- Limpiar tablas si existen (útil para desarrollo/pruebas)
DROP TABLE IF EXISTS fuel_price CASCADE;
DROP TABLE IF EXISTS station CASCADE;
DROP TABLE IF EXISTS company CASCADE;
DROP TABLE IF EXISTS fuel_type CASCADE;

-- Creación de tablas
CREATE TABLE company (
                         id BIGSERIAL PRIMARY KEY,
                         name VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE fuel_type (
                           id BIGSERIAL PRIMARY KEY,
                           name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE station (
                         id BIGSERIAL PRIMARY KEY,
                         company_id BIGINT NOT NULL,
                         station_type VARCHAR(50) NOT NULL,
                         province VARCHAR(100) NOT NULL,
                         municipality VARCHAR(100),
                         locality VARCHAR(100),
                         postal_code VARCHAR(20),
                         address TEXT,
                         margin VARCHAR(10),
                         latitude DOUBLE PRECISION NOT NULL,
                         longitude DOUBLE PRECISION NOT NULL,
                         schedule VARCHAR(255),
                         last_update TIMESTAMP NOT NULL,
                         CONSTRAINT fk_company FOREIGN KEY (company_id) REFERENCES company (id)
);

CREATE TABLE fuel_price (
                            id BIGSERIAL PRIMARY KEY,
                            station_id BIGINT NOT NULL,
                            fuel_type_id BIGINT NOT NULL,
                            price NUMERIC(10, 3) NOT NULL,
                            CONSTRAINT fk_station FOREIGN KEY (station_id) REFERENCES station (id) ON DELETE CASCADE,
                            CONSTRAINT fk_fuel_type FOREIGN KEY (fuel_type_id) REFERENCES fuel_type (id)
);

-- Índices para mejorar el rendimiento de las consultas
CREATE INDEX idx_station_coords ON station(latitude, longitude);
CREATE INDEX idx_station_type ON station(station_type);
CREATE INDEX idx_fuel_price_type ON fuel_price(fuel_type_id);