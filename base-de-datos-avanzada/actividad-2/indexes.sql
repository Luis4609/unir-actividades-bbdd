
CREATE INDEX idx_station_company_id ON station(company_id);
CREATE INDEX idx_fuel_price_station_id ON fuel_price(station_id);
CREATE INDEX idx_fuel_price_fuel_type_id ON fuel_price(fuel_type_id);

CREATE INDEX idx_station_type ON station(station_type);
CREATE INDEX idx_station_province ON station(province);
CREATE INDEX idx_fuel_type_name ON fuel_type(name);

CREATE INDEX idx_station_type_company
    ON station(station_type, company_id);

CREATE INDEX idx_fuel_price_price ON fuel_price(price);