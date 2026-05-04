package pl.inpost.gateway.api.model;

import java.util.List;

public record PointsResponse(
        int count,
        int page,
        int perPage,
        int totalPages,
        List<PointResponse> items
) {
}
