package pl.inpost.gateway.api.model;

public record AddressResponse(
        String line1,
        String line2,
        String city,
        String province,
        String postCode
) {
}
