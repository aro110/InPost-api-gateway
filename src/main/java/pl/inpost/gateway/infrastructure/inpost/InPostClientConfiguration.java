package pl.inpost.gateway.infrastructure.inpost;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
class InPostClientConfiguration {

    @Bean
    RestClient inPostRestClient(RestClient.Builder builder, InPostProperties properties) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(properties.pointsApi().connectTimeout());
        requestFactory.setReadTimeout(properties.pointsApi().readTimeout());

        return builder
                .baseUrl(properties.pointsApi().baseUrl().toString())
                .requestFactory(requestFactory)
                .build();
    }
}
