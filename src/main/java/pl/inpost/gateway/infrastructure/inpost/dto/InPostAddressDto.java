package pl.inpost.gateway.infrastructure.inpost.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record InPostAddressDto(
        String line1,
        String line2
) {
}
