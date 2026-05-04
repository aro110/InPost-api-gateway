package pl.inpost.gateway.infrastructure.inpost;

import pl.inpost.gateway.infrastructure.inpost.dto.InPostPointsResponse;

public interface LockerClient {

    InPostPointsResponse getPoints(int page, int perPage);
}
