package com.luis.fuelapp.entity;

import com.luis.fuelapp.entity.enums.StationType;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Embedded;
import org.springframework.data.relational.core.mapping.MappedCollection;
import org.springframework.data.relational.core.mapping.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

// Station es nuestro Aggregate Root principal.
@Table("station")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Station {

    @Id
    private Long id;

    // En JDBC no usamos @ManyToOne, guardamos directamente el ID de la referencia
    @Column("company_id")
    private Long companyId;

    @Column("station_type")
    private StationType type;

    @Embedded(onEmpty = Embedded.OnEmpty.USE_NULL)
    private Location location;

    private String margin;

    private String schedule;

    @Column("last_update")
    private LocalDateTime lastUpdate;

    // Relación 1:N. Spring Data JDBC rellenará automáticamente la columna 'station_id' en la tabla 'fuel_price'
    @MappedCollection(idColumn = "station_id")
    @Builder.Default
    private Set<FuelPrice> prices = new HashSet<>();

    public void addPrice(FuelPrice price) {
        this.prices.add(price);
    }
}