package pl.inpost.gateway.infrastructure.inpost;

import org.junit.jupiter.api.Test;
import pl.inpost.gateway.api.model.PointsResponse;
import pl.inpost.gateway.infrastructure.inpost.dto.InPostAddressDetailsDto;
import pl.inpost.gateway.infrastructure.inpost.dto.InPostAddressDto;
import pl.inpost.gateway.infrastructure.inpost.dto.InPostLocationDto;
import pl.inpost.gateway.infrastructure.inpost.dto.InPostPointDto;
import pl.inpost.gateway.infrastructure.inpost.dto.InPostPointsResponse;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class InPostPointMapperTest {

    private final InPostPointMapper mapper = new InPostPointMapper();

    @Test
    void mapsInPostResponseToGatewayResponse() {
        InPostPointsResponse upstreamResponse = new InPostPointsResponse(
                1,
                1,
                25,
                1,
                List.of(new InPostPointDto(
                        "KRA012",
                        List.of("parcel_locker"),
                        "Operating",
                        new InPostLocationDto(new BigDecimal("50.08913"), new BigDecimal("20.00399")),
                        new InPostAddressDto("Os. Kombatantow 20", "31-630 Krakow"),
                        new InPostAddressDetailsDto("Krakow", "malopolskie", "31-630"),
                        "24/7"
                ))
        );

        PointsResponse response = mapper.toResponse(upstreamResponse);

        assertThat(response.count()).isEqualTo(1);
        assertThat(response.items()).singleElement()
                .satisfies(point -> {
                    assertThat(point.name()).isEqualTo("KRA012");
                    assertThat(point.address().city()).isEqualTo("Krakow");
                    assertThat(point.location().latitude()).isEqualByComparingTo("50.08913");
                });
    }
}
