package pl.inpost.gateway.application;

import org.springframework.stereotype.Service;
import pl.inpost.gateway.api.model.PointsResponse;
import pl.inpost.gateway.infrastructure.inpost.InPostPointMapper;
import pl.inpost.gateway.infrastructure.inpost.LockerClient;

@Service
public class PointQueryService {

    private final LockerClient lockerClient;
    private final InPostPointMapper pointMapper;

    public PointQueryService(LockerClient lockerClient, InPostPointMapper pointMapper) {
        this.lockerClient = lockerClient;
        this.pointMapper = pointMapper;
    }

    public PointsResponse getPoints(int page, int perPage) {
        return pointMapper.toResponse(lockerClient.getPoints(page, perPage));
    }
}
