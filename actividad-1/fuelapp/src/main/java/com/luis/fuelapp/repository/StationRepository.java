package com.luis.fuelapp.repository;

import com.luis.fuelapp.entity.Station;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StationRepository extends ListCrudRepository<Station, Long> {

    // 1 & 2. Nombre de la empresa con más estaciones por tipo
    @Query("""
        SELECT c.name FROM company c 
        JOIN station s ON c.id = s.company_id 
        WHERE s.station_type = :type 
        GROUP BY c.id, c.name 
        ORDER BY COUNT(s.id) DESC 
        LIMIT 1
    """)
    Optional<String> findCompanyNameWithMostStationsByType(@Param("type") String type);

    // 3. Estación con Gasolina 95 E5 más barata en Madrid
    @Query("""
        SELECT s.locality || ', ' || c.name || ' (Margen: ' || COALESCE(s.margin, 'N/A') || ') - Precio: ' || fp.price 
        FROM station s 
        JOIN company c ON s.company_id = c.id 
        JOIN fuel_price fp ON s.id = fp.station_id 
        JOIN fuel_type ft ON fp.fuel_type_id = ft.id 
        WHERE ft.name = 'Precio gasolina 95 E5' AND s.province ILIKE '%MADRID%' 
        ORDER BY fp.price ASC 
        LIMIT 1
    """)
    Optional<String> findLowestPriceGasolina95Madrid();

    // 4. Gasóleo A más barato a 10km del centro de Albacete (Fórmula Haversine)
    @Query("""
        SELECT s.locality || ' - ' || s.address || ', ' || c.name || ' (Margen: ' || COALESCE(s.margin, 'N/A') || ') - Precio: ' || fp.price 
        FROM station s 
        JOIN company c ON s.company_id = c.id 
        JOIN fuel_price fp ON s.id = fp.station_id 
        JOIN fuel_type ft ON fp.fuel_type_id = ft.id 
        WHERE ft.name = 'Precio gasóleo A' 
        AND (6371 * acos(cos(radians(38.9943)) * cos(radians(s.latitude)) * cos(radians(s.longitude) - radians(-1.8585)) + sin(radians(38.9943)) * sin(radians(s.latitude)))) <= 10 
        ORDER BY fp.price ASC 
        LIMIT 1
    """)
    Optional<String> findLowestPriceGasoleoAAlbacete10km();

    // 5. Provincia con Gasolina 95 E5 marítima más cara
    @Query("""
        SELECT s.province || ' - Precio: ' || fp.price 
        FROM station s 
        JOIN fuel_price fp ON s.id = fp.station_id 
        JOIN fuel_type ft ON fp.fuel_type_id = ft.id 
        WHERE s.station_type = 'MARITIME' AND ft.name = 'Precio gasolina 95 E5' 
        ORDER BY fp.price DESC 
        LIMIT 1
    """)
    Optional<String> findProvinceWithMostExpensiveMaritimeGasolina95E5();
}