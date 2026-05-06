package pl.inpost.gateway.infrastructure.inpost;

import com.github.tomakehurst.wiremock.client.WireMock;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.contract.wiremock.AutoConfigureWireMock;
import org.springframework.test.context.TestPropertySource;
import pl.inpost.gateway.infrastructure.inpost.dto.InPostPointsResponse;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.badRequest;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@AutoConfigureWireMock(port = 0)
@TestPropertySource(properties = {
        "inpost.points-api.base-url=http://localhost:${wiremock.server.port}",
        "inpost.points-api.read-timeout=100ms"
})
class HttpLockerClientTest {

    @Autowired
    @Qualifier("httpLockerClient")
    private LockerClient lockerClient;

    @Test
    void fetchesPaginatedPointsFromUpstreamApi() {
        WireMock.stubFor(get(urlPathEqualTo("/v1/points"))
                .withQueryParam("page", WireMock.equalTo("2"))
                .withQueryParam("per_page", WireMock.equalTo("10"))
                .willReturn(okJson("""
                        {
                          "count": 1,
                          "page": 2,
                          "per_page": 10,
                          "total_pages": 3,
                          "items": [
                            {
                              "name": "KRA012",
                              "type": ["parcel_locker"],
                              "status": "Operating",
                              "location": {
                                "latitude": 50.08913,
                                "longitude": 20.00399
                              },
                              "address": {
                                "line1": "Os. Kombatantow 20",
                                "line2": "31-630 Krakow"
                              },
                              "address_details": {
                                "city": "Krakow",
                                "province": "malopolskie",
                                "post_code": "31-630"
                              },
                              "opening_hours": "24/7"
                            }
                          ]
                        }
                        """)));

        InPostPointsResponse response = lockerClient.getPoints(2, 10);

        assertThat(response.count()).isEqualTo(1);
        assertThat(response.items()).hasSize(1);
        assertThat(response.items().getFirst().name()).isEqualTo("KRA012");
        WireMock.verify(getRequestedFor(urlPathEqualTo("/v1/points")));
    }

    @Test
    void reportsInvalidUpstreamRequestWhenInPostRejectsGatewayRequest() {
        WireMock.stubFor(get(urlPathEqualTo("/v1/points"))
                .willReturn(badRequest()));

        assertThatThrownBy(() -> lockerClient.getPoints(1, 25))
                .isInstanceOf(InvalidUpstreamRequestException.class)
                .hasMessage("InPost API rejected gateway request with status 400");
    }

    @Test
    void reportsUpstreamFailureWhenInPostResponseTimesOut() {
        WireMock.stubFor(get(urlPathEqualTo("/v1/points"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withFixedDelay(500)));

        assertThatThrownBy(() -> lockerClient.getPoints(1, 25))
                .isInstanceOf(UpstreamServiceException.class)
                .hasMessage("Could not fetch points from InPost API");
    }
}
