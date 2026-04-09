package com.luis.fuelapp.repository;

import com.luis.fuelapp.entity.Company;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CompanyRepository extends ListCrudRepository<Company, Long> {

    @Query("SELECT * FROM company WHERE name = :name")
    Optional<Company> findByName(@Param("name") String name);
}