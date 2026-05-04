package pl.inpost.gateway.infrastructure.inpost;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import pl.inpost.gateway.infrastructure.cache.CacheNames;
import pl.inpost.gateway.infrastructure.inpost.dto.InPostPointsResponse;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest
class CachedLockerClientTest {

    @Autowired
    private LockerClient lockerClient;

    @Autowired
    private CacheManager cacheManager;

    @MockitoBean(name = "httpLockerClient")
    private LockerClient httpLockerClient;

    @BeforeEach
    void clearCache() {
        cacheManager.getCache(CacheNames.INPOST_POINTS).clear();
    }

    @Test
    void returnsSecondResponseFromCacheForSamePagination() {
        InPostPointsResponse upstreamResponse = new InPostPointsResponse(0, 1, 25, 0, List.of());
        when(httpLockerClient.getPoints(1, 25)).thenReturn(upstreamResponse);

        InPostPointsResponse firstResult = lockerClient.getPoints(1, 25);
        InPostPointsResponse secondResult = lockerClient.getPoints(1, 25);

        assertThat(firstResult).isSameAs(upstreamResponse);
        assertThat(secondResult).isSameAs(upstreamResponse);
        verify(httpLockerClient, times(1)).getPoints(1, 25);
    }

    @Test
    void usesDifferentCacheEntriesForDifferentPagination() {
        when(httpLockerClient.getPoints(1, 25)).thenReturn(new InPostPointsResponse(0, 1, 25, 0, List.of()));
        when(httpLockerClient.getPoints(2, 25)).thenReturn(new InPostPointsResponse(0, 2, 25, 0, List.of()));

        lockerClient.getPoints(1, 25);
        lockerClient.getPoints(2, 25);

        verify(httpLockerClient).getPoints(1, 25);
        verify(httpLockerClient).getPoints(2, 25);
    }
}
