package pl.inpost.gateway.infrastructure.inpost;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriBuilder;
import pl.inpost.gateway.infrastructure.inpost.dto.InPostPointsResponse;

import java.net.URI;
import java.util.function.Function;

@Component("httpLockerClient")
class HttpLockerClient implements LockerClient {

    private final RestClient restClient;
    private final InPostProperties properties;

    HttpLockerClient(RestClient inPostRestClient, InPostProperties properties) {
        this.restClient = inPostRestClient;
        this.properties = properties;
    }

    @Override
    @CircuitBreaker(name = "inpostPoints")
    public InPostPointsResponse getPoints(int page, int perPage) {
        try {
            return restClient.get()
                    .uri(pointsUri(page, perPage))
                    .retrieve()
                    .onStatus(status -> status.is4xxClientError(), (request, response) -> {
                        throw new InvalidUpstreamRequestException(
                                "InPost API rejected gateway request with status " + response.getStatusCode().value()
                        );
                    })
                    .body(InPostPointsResponse.class);
        } catch (RestClientException exception) {
            throw new UpstreamServiceException("Could not fetch points from InPost API", exception);
        }
    }

    private Function<UriBuilder, URI> pointsUri(int page, int perPage) {
        return uriBuilder -> uriBuilder
                .path(properties.pointsApi().path())
                .queryParam("page", page)
                .queryParam("per_page", perPage)
                .build();
    }
}
