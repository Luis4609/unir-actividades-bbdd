package com.luis.fuelapp.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Table("fuel_type")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FuelType {
    @Id
    private Long id;
    private String name;
}