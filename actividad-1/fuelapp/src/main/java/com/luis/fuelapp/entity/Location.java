package com.luis.fuelapp.entity;

import org.springframework.data.relational.core.mapping.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Location {
    private String province;
    private String municipality;
    private String locality;
    @Column("postal_code")
    private String postalCode;
    private String address;
    private Double latitude;
    private Double longitude;
}