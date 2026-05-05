package pl.inpost.gateway.infrastructure.inpost;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.context.ConfigurationPropertiesAutoConfiguration;
import org.springframework.boot.autoconfigure.validation.ValidationAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;

import static org.assertj.core.api.Assertions.assertThat;

class InPostPropertiesTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(
                    ConfigurationPropertiesAutoConfiguration.class,
                    ValidationAutoConfiguration.class
            ))
            .withUserConfiguration(PropertiesConfiguration.class);

    @Test
    void bindsValidInPostProperties() {
        contextRunner
                .withPropertyValues(validProperties())
                .run(context -> {
                    assertThat(context).hasSingleBean(InPostProperties.class);
                    assertThat(context.getBean(InPostProperties.class).pointsApi().path()).isEqualTo("/v1/points");
                });
    }

    @Test
    void failsFastWhenBaseUrlIsMissing() {
        contextRunner
                .withPropertyValues(
                        "inpost.points-api.path=/v1/points",
                        "inpost.points-api.connect-timeout=2s",
                        "inpost.points-api.read-timeout=3s",
                        "inpost.points-api.cache-ttl=5m"
                )
                .run(context -> assertThat(context).hasFailed());
    }

    @Test
    void failsFastWhenTimeoutIsNotPositive() {
        contextRunner
                .withPropertyValues(
                        "inpost.points-api.base-url=https://api-global-points.easypack24.net",
                        "inpost.points-api.path=/v1/points",
                        "inpost.points-api.connect-timeout=0ms",
                        "inpost.points-api.read-timeout=3s",
                        "inpost.points-api.cache-ttl=5m"
                )
                .run(context -> assertThat(context).hasFailed());
    }

    private String[] validProperties() {
        return new String[]{
                "inpost.points-api.base-url=https://api-global-points.easypack24.net",
                "inpost.points-api.path=/v1/points",
                "inpost.points-api.connect-timeout=2s",
                "inpost.points-api.read-timeout=3s",
                "inpost.points-api.cache-ttl=5m"
        };
    }

    @Configuration
    @EnableConfigurationProperties(InPostProperties.class)
    static class PropertiesConfiguration {
    }
}
