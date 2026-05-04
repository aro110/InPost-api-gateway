package pl.inpost.gateway.infrastructure.cache;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import pl.inpost.gateway.infrastructure.inpost.InPostProperties;

@Configuration
class CacheConfiguration {

    @Bean
    CacheManager cacheManager(InPostProperties properties) {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager(CacheNames.INPOST_POINTS);
        cacheManager.setCaffeine(Caffeine.newBuilder()
                .recordStats()
                .expireAfterWrite(properties.pointsApi().cacheTtl()));
        return cacheManager;
    }
}
