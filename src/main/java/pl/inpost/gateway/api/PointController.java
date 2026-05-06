package pl.inpost.gateway.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pl.inpost.gateway.application.PointQueryService;
import pl.inpost.gateway.api.model.PointsResponse;

@Validated
@RestController
@RequestMapping("/api/v1/points")
@Tag(name = "Points")
class PointController {

    private final PointQueryService pointQueryService;

    PointController(PointQueryService pointQueryService) {
        this.pointQueryService = pointQueryService;
    }

    @GetMapping
    @Operation(summary = "Get paginated InPost points")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Points loaded successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
            @ApiResponse(responseCode = "502", description = "InPost API request failed"),
            @ApiResponse(responseCode = "503", description = "InPost API is temporarily unavailable")
    })
    PointsResponse getPoints(
            @Parameter(description = "Page number, starting from 1")
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @Parameter(description = "Number of points per page")
            @RequestParam(defaultValue = "25") @Min(1) @Max(100) int perPage
    ) {
        return pointQueryService.getPoints(page, perPage);
    }
}
