package pl.inpost.gateway.infrastructure.inpost;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;

@Configuration
class InPostClientConfiguration {

    @Bean
    RestClient inPostRestClient(RestClient.Builder builder, InPostProperties properties,
                                ClientHttpRequestFactory inPostRequestFactory) {
        return builder
                .baseUrl(properties.pointsApi().baseUrl().toString())
                .requestFactory(inPostRequestFactory)
                .build();
    }

    @Bean
    ClientHttpRequestFactory inPostRequestFactory(InPostProperties properties) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(properties.pointsApi().connectTimeout())
                .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(properties.pointsApi().readTimeout());
        return requestFactory;
    }
}
