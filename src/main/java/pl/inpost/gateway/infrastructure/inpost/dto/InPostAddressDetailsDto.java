package pl.inpost.gateway.infrastructure.inpost.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record InPostAddressDetailsDto(
        String city,
        String province,
        @JsonProperty("post_code") String postCode
) {
}
