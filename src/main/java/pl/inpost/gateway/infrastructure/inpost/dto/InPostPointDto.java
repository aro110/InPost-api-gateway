package pl.inpost.gateway.infrastructure.inpost.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record InPostPointDto(
        String name,
        List<String> type,
        String status,
        InPostLocationDto location,
        InPostAddressDto address,
        @JsonProperty("address_details") InPostAddressDetailsDto addressDetails,
        @JsonProperty("opening_hours") String openingHours
) {
}
