package pl.inpost.gateway.api.model;

import java.util.List;

public record PointResponse(
        String name,
        List<String> type,
        String status,
        CoordinatesResponse location,
        AddressResponse address,
        String openingHours
) {
}
