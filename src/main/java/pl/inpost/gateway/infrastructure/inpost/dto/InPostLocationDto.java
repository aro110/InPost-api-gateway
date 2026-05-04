package pl.inpost.gateway.infrastructure.inpost.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record InPostLocationDto(
        BigDecimal latitude,
        BigDecimal longitude
) {
}
