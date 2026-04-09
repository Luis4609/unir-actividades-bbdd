package com.luis.fuelapp.repository;

import com.luis.fuelapp.entity.FuelType;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FuelTypeRepository extends ListCrudRepository<FuelType, Long> {

    @Query("SELECT * FROM fuel_type WHERE name = :name")
    Optional<FuelType> findByName(@Param("name") String name);
}