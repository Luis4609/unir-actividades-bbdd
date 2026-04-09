package com.luis.fuelapp.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Table("fuel_price")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FuelPrice {
    @Id
    private Long id;

    // Solo guardamos la referencia (ID) del tipo de combustible.
    // station_id es manejado automáticamente por Spring Data JDBC gracias a @MappedCollection en Station.
    @Column("fuel_type_id")
    private Long fuelTypeId;

    private BigDecimal price;
}