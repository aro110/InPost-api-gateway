package pl.inpost.gateway.api.model;

import java.math.BigDecimal;

public record CoordinatesResponse(
        BigDecimal latitude,
        BigDecimal longitude
) {
}
