package pl.inpost.gateway.application;

import org.junit.jupiter.api.Test;
import pl.inpost.gateway.api.model.PointsResponse;
import pl.inpost.gateway.infrastructure.inpost.InPostPointMapper;
import pl.inpost.gateway.infrastructure.inpost.LockerClient;
import pl.inpost.gateway.infrastructure.inpost.dto.InPostPointsResponse;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PointQueryServiceTest {

    private final LockerClient lockerClient = mock(LockerClient.class);
    private final InPostPointMapper pointMapper = mock(InPostPointMapper.class);
    private final PointQueryService pointQueryService = new PointQueryService(lockerClient, pointMapper);

    @Test
    void getsPointsFromLockerClientAndMapsResponse() {
        InPostPointsResponse upstreamResponse = new InPostPointsResponse(0, 1, 25, 0, List.of());
        PointsResponse gatewayResponse = new PointsResponse(0, 1, 25, 0, List.of());
        when(lockerClient.getPoints(1, 25)).thenReturn(upstreamResponse);
        when(pointMapper.toResponse(upstreamResponse)).thenReturn(gatewayResponse);

        PointsResponse result = pointQueryService.getPoints(1, 25);

        assertThat(result).isSameAs(gatewayResponse);
        verify(lockerClient).getPoints(1, 25);
        verify(pointMapper).toResponse(upstreamResponse);
    }
}
