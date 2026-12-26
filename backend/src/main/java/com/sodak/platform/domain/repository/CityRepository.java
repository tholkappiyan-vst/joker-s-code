package com.sodak.platform.domain.repository;

import com.sodak.platform.domain.entity.City;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CityRepository extends JpaRepository<City, Long> {
    List<City> findByCountryCountryName(String countryName);
    boolean existsByCityNameAndCountryCountryName(String cityName, String countryName);

    List<City> findByCountryCountryIdOrderByCityNameAsc(Long countryId);
}