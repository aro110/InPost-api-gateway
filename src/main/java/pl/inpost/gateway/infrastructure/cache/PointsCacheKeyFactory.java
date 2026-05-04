package pl.inpost.gateway.infrastructure.cache;

import org.springframework.stereotype.Component;

@Component
public class PointsCacheKeyFactory {

    public String from(int page, int perPage) {
        return "page=%d:perPage=%d".formatted(page, perPage);
    }
}
