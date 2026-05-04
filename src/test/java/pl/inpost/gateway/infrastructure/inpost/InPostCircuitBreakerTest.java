package pl.inpost.gateway.infrastructure.inpost;

import com.github.tomakehurst.wiremock.client.WireMock;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.contract.wiremock.AutoConfigureWireMock;
import org.springframework.test.context.TestPropertySource;

import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.serverError;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@AutoConfigureWireMock(port = 0)
@TestPropertySource(properties = {
        "inpost.points-api.base-url=http://localhost:${wiremock.server.port}",
        "resilience4j.circuitbreaker.instances.inpostPoints.sliding-window-type=COUNT_BASED",
        "resilience4j.circuitbreaker.instances.inpostPoints.sliding-window-size=2",
        "resilience4j.circuitbreaker.instances.inpostPoints.minimum-number-of-calls=2",
        "resilience4j.circuitbreaker.instances.inpostPoints.failure-rate-threshold=50",
        "resilience4j.circuitbreaker.instances.inpostPoints.wait-duration-in-open-state=1m"
})
class InPostCircuitBreakerTest {

    @Autowired
    @Qualifier("httpLockerClient")
    private LockerClient lockerClient;

    @Test
    void opensCircuitAfterRepeatedUpstreamFailures() {
        WireMock.stubFor(get(urlPathEqualTo("/v1/points"))
                .willReturn(serverError()));

        assertThatThrownBy(() -> lockerClient.getPoints(1, 25))
                .isInstanceOf(UpstreamServiceException.class);
        assertThatThrownBy(() -> lockerClient.getPoints(1, 25))
                .isInstanceOf(UpstreamServiceException.class);
        assertThatThrownBy(() -> lockerClient.getPoints(1, 25))
                .isInstanceOf(CallNotPermittedException.class);

        WireMock.verify(2, getRequestedFor(urlPathEqualTo("/v1/points")));
    }
}
