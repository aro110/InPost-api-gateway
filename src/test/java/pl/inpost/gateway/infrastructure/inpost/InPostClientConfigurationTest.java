package pl.inpost.gateway.infrastructure.inpost;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.JdkClientHttpRequestFactory;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class InPostClientConfigurationTest {

    @Autowired
    private ClientHttpRequestFactory inPostRequestFactory;

    @Autowired
    private Environment environment;

    @Test
    void usesJdkRequestFactoryForInPostRestClient() {
        assertThat(inPostRequestFactory).isInstanceOf(JdkClientHttpRequestFactory.class);
    }

    @Test
    void enablesVirtualThreadsForBlockingGatewayRequests() {
        assertThat(environment.getProperty("spring.threads.virtual.enabled", Boolean.class)).isTrue();
    }
}
