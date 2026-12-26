package com.sodak.platform.module.locations.service;

import com.sodak.platform.common.dto.ApiResponse;
import com.sodak.platform.common.exception.BusinessException;
import com.sodak.platform.domain.entity.City;
import com.sodak.platform.domain.entity.Country;
import com.sodak.platform.domain.repository.CityRepository;
import com.sodak.platform.domain.repository.CountryRepository;
import com.sodak.platform.module.locations.dto.CityDto;
import com.sodak.platform.module.locations.dto.CountryDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class LocationsService {

    private final CountryRepository countryRepository;
    private final CityRepository cityRepository;

    public ApiResponse<List<CountryDto>> getCountries() {
        List<Country> countries = countryRepository.findAllByOrderByCountryNameAsc();
        List<CountryDto> countryDtos = countries.stream()
                .map(this::toCountryDto)
                .collect(Collectors.toList());
        return ApiResponse.success(countryDtos);
    }

    public ApiResponse<List<CityDto>> getCitiesByCountry(Long countryId) {
        Country country = countryRepository.findById(countryId)
                .orElseThrow(() -> new BusinessException("COUNTRY_NOT_FOUND", "Country not found"));

        List<City> cities = cityRepository.findByCountryCountryIdOrderByCityNameAsc(countryId);
        List<CityDto> cityDtos = cities.stream()
                .map(this::toCityDto)
                .collect(Collectors.toList());
        return ApiResponse.success(cityDtos);
    }

    private CountryDto toCountryDto(Country country) {
        return CountryDto.builder()
                .countryId(country.getCountryId())
                .countryName(country.getCountryName())
                .build();
    }

    private CityDto toCityDto(City city) {
        return CityDto.builder()
                .cityId(city.getCityId())
                .cityName(city.getCityName())
                .countryId(city.getCountry().getCountryId())
                .countryName(city.getCountry().getCountryName())
                .build();
    }
}