package com.example.green_map.controller;

import com.example.green_map.DTOs.PaginatedResponseDTO;
import com.example.green_map.DTOs.PoiDTO;
import com.example.green_map.DTOs.PoiFilterDTO;
import com.example.green_map.DTOs.PoiResponseDTO;
import com.example.green_map.FE.GetPoiResponseDTO;
import com.example.green_map.service.PointOfInterestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Min;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;


@RestController
@RequestMapping("/api/poi")
@SecurityRequirement(name = "bearerAuth")
@Validated
@Tag(name = "Points of Interest", description = "CRUD operations and filtering for POIs")
public class PointOfInterestController {

    private final PointOfInterestService poiService;

    public PointOfInterestController(PointOfInterestService poiService) {
        this.poiService = poiService;
    }

    @PostMapping
    @Operation(
            summary = "Create new POI",
            description = "Creates a new point of interest with the given attributes.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "POI created successfully"),
                    @ApiResponse(responseCode = "400", description = "Validation failed or POI already exists"),
                    @ApiResponse(responseCode = "500", description = "Unexpected server error")
            }
    )
    public PoiResponseDTO createPOI(@RequestBody @Valid PoiDTO request) {
        return poiService.createPOI(request);
    }

    @PostMapping("/filter")
    @Operation(
            summary = "Filter POIs (POST)",
            description = "Returns POIs matching filter criteria in request body (use when filtering is complex).",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Filtered POIs returned"),
                    @ApiResponse(responseCode = "400", description = "Invalid filter parameters"),
                    @ApiResponse(responseCode = "500", description = "Unexpected server error")
            }
    )
    public PaginatedResponseDTO<PoiResponseDTO> filterPOIs(
            @RequestBody PoiFilterDTO filter,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(name = "sort", required = false) List<String> sort

    ) {
        String[] sortParams = parseSortParams(sort);
        String sortBy = sortParams[0];
        String sortDir = sortParams[1];

        return poiService.getAllPOIs(filter, page, size, sortBy, sortDir);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Update POI",
            description = "Updates an existing POI by its ID.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "POI updated successfully"),
                    @ApiResponse(responseCode = "400", description = "Validation failed or bad request"),
                    @ApiResponse(responseCode = "404", description = "POI not found"),
                    @ApiResponse(responseCode = "500", description = "Unexpected server error")
            }
    )
    public PoiResponseDTO updatePOI(@PathVariable @Min(1) Long id,
                                    @RequestBody @Valid PoiDTO request) {
        return poiService.updatePOI(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Delete POI",
            description = "Deletes the POI with the specified ID.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "POI deleted successfully"),
                    @ApiResponse(responseCode = "404", description = "POI not found"),
                    @ApiResponse(responseCode = "500", description = "Unexpected server error")
            }
    )
    public ResponseEntity<String> deletePOI(@PathVariable @Min(1) Long id) {
        poiService.deletePOI(id);
        return ResponseEntity.ok("POI deleted successfully.");
    }

    @GetMapping("/{id:\\d+}")
    @Operation(
            summary = "Get POI by ID",
            description = "Fetches details of a single POI.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "POI found"),
                    @ApiResponse(responseCode = "404", description = "POI not found"),
                    @ApiResponse(responseCode = "500", description = "Unexpected server error")
            }
    )
    public PoiResponseDTO getPOI(@PathVariable @Min(1) Long id) {
        return poiService.getPOI(id);
    }


    //newly added
    @GetMapping
    @Operation(
            summary = "Get all POIs (paginated)",
            description = "Returns POIs with pagination metadata (PaginatedResponseDTO).",
            responses = {
                    @ApiResponse(responseCode = "200", description = "POIs fetched successfully"),
                    @ApiResponse(responseCode = "400", description = "Invalid pagination or filter params"),
                    @ApiResponse(responseCode = "500", description = "Unexpected server error")
            }
    )
    public GetPoiResponseDTO getAllPOIs(
            @ModelAttribute PoiFilterDTO filter,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(name = "sort", required = false) List<String> sort
    ) {
        String[] sortParams = parseSortParams(sort);
        String sortBy = sortParams[0];
        String sortDir = sortParams[1];

        PaginatedResponseDTO<PoiResponseDTO> response = poiService.getAllPOIs(filter, page, size, sortBy, sortDir);

        return GetPoiResponseDTO.builder()
                .pointOfInterests(response.getContent())
                .numberOfItems(response.getTotalElements())
                .numberOfPages(response.getTotalPages())
                .build();
    }

    @GetMapping("/filtered")
    @Operation(
            summary = "Filter POIs (GET, returns PaginatedResponseDTO)",
            description = "Returns paginated POIs matching the filter criteria, with metadata.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Filtered POIs returned"),
                    @ApiResponse(responseCode = "400", description = "Invalid filter parameters"),
                    @ApiResponse(responseCode = "500", description = "Unexpected server error")
            }
    )
    public GetPoiResponseDTO getAllPOIsFiltered(PoiFilterDTO filter,
                                                @RequestParam(defaultValue = "0") int page,
                                                @RequestParam(defaultValue = "10") int size,
                                                @RequestParam(name = "sort", required = false) List<String> sort

    ) {
        String[] sortParams = parseSortParams(sort);
        String sortBy = sortParams[0];
        String sortDir = sortParams[1];
        PaginatedResponseDTO<PoiResponseDTO> response = poiService.getAllPOIs(filter, page, size, sortBy, sortDir);

        return GetPoiResponseDTO.builder()
                .pointOfInterests(response.getContent())
                .numberOfItems(response.getTotalElements())
                .numberOfPages(response.getTotalPages())
                .build();
    }

    private String[] parseSortParams(List<String> sort) {
        String sortBy = "id";
        String sortDir = "ASC";

        if (sort != null && !sort.isEmpty()) {
            if (sort.size() == 1 && sort.get(0).contains(",")) {
                String[] parts = sort.get(0).split(",");
                sortBy = parts[0];
                if (parts.length > 1) {
                    sortDir = parts[1].toUpperCase();
                }
            } else {
                sortBy = sort.get(0);
                if (sort.size() > 1) {
                    sortDir = sort.get(1).toUpperCase();
                }
            }
        }

        if ("poiId".equalsIgnoreCase(sortBy)) {
            sortBy = "id";
        }

        return new String[]{sortBy, sortDir};
    }


}

