package pl.inpost.gateway.infrastructure.inpost;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import pl.inpost.gateway.infrastructure.cache.CacheNames;
import pl.inpost.gateway.infrastructure.inpost.dto.InPostPointsResponse;

@Primary
@Component
class CachedLockerClient implements LockerClient {

    private final LockerClient delegate;

    CachedLockerClient(@Qualifier("httpLockerClient") LockerClient delegate) {
        this.delegate = delegate;
    }

    @Override
    @Cacheable(cacheNames = CacheNames.INPOST_POINTS, key = "@pointsCacheKeyFactory.from(#page, #perPage)", sync = true)
    public InPostPointsResponse getPoints(int page, int perPage) {
        return delegate.getPoints(page, perPage);
    }
}
