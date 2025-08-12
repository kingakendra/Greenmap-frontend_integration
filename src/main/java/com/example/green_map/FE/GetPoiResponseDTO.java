package com.example.green_map.FE;

import com.example.green_map.DTOs.PoiResponseDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Custom response DTO used to return POIs as a list with pagination info (used in filtered GET endpoint)")
public class GetPoiResponseDTO {
    @Schema(description = "List of POIs")
    private List<PoiResponseDTO> pointOfInterests;

    @Schema(description = "Total number of POIs found")
    private long numberOfItems;

    @Schema(description = "Total number of pages based on current filters and pagination")
    private int numberOfPages;
}
