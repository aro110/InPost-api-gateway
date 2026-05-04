package pl.inpost.gateway.infrastructure.inpost;

import org.springframework.stereotype.Component;
import pl.inpost.gateway.api.model.AddressResponse;
import pl.inpost.gateway.api.model.CoordinatesResponse;
import pl.inpost.gateway.api.model.PointResponse;
import pl.inpost.gateway.api.model.PointsResponse;
import pl.inpost.gateway.infrastructure.inpost.dto.InPostPointDto;
import pl.inpost.gateway.infrastructure.inpost.dto.InPostPointsResponse;

import java.util.List;

@Component
public class InPostPointMapper {

    public PointsResponse toResponse(InPostPointsResponse response) {
        return new PointsResponse(
                response.count(),
                response.page(),
                response.perPage(),
                response.totalPages(),
                mapItems(response.items())
        );
    }

    private List<PointResponse> mapItems(List<InPostPointDto> items) {
        return items.stream()
                .map(this::toPointResponse)
                .toList();
    }

    private PointResponse toPointResponse(InPostPointDto point) {
        return new PointResponse(
                point.name(),
                point.type(),
                point.status(),
                new CoordinatesResponse(point.location().latitude(), point.location().longitude()),
                new AddressResponse(
                        point.address().line1(),
                        point.address().line2(),
                        point.addressDetails().city(),
                        point.addressDetails().province(),
                        point.addressDetails().postCode()
                ),
                point.openingHours()
        );
    }
}
