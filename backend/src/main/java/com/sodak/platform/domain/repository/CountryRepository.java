package com.sodak.platform.domain.repository;

import com.sodak.platform.domain.entity.Country;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CountryRepository extends JpaRepository<Country, Long> {
    List<Country> findByCountryNameContainingIgnoreCase(String countryName);

    List<Country> findAllByOrderByCountryNameAsc();
}