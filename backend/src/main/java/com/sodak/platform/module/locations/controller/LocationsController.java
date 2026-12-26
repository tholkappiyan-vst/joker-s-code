package com.sodak.platform.module.locations.controller;

import com.sodak.platform.common.dto.ApiResponse;
import com.sodak.platform.module.locations.dto.CityDto;
import com.sodak.platform.module.locations.dto.CountryDto;
import com.sodak.platform.module.locations.service.LocationsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/locations")
@RequiredArgsConstructor
@Tag(name = "Locations", description = "Country and city lookup endpoints")
public class LocationsController {

    private final LocationsService locationsService;

    @GetMapping("/countries")
    @Operation(summary = "List all countries")
    public ResponseEntity<ApiResponse<List<CountryDto>>> getCountries() {
        return ResponseEntity.ok(locationsService.getCountries());
    }

    @GetMapping("/countries/{countryId}/cities")
    @Operation(summary = "List cities for a country")
    public ResponseEntity<ApiResponse<List<CityDto>>> getCitiesByCountry(
            @PathVariable Long countryId) {
        return ResponseEntity.ok(locationsService.getCitiesByCountry(countryId));
    }
}