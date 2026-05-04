package pl.inpost.gateway.infrastructure.inpost;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.time.DurationMin;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.net.URI;
import java.time.Duration;

@Validated
@ConfigurationProperties(prefix = "inpost")
public record InPostProperties(
        @Valid @NotNull PointsApi pointsApi
) {

    public record PointsApi(
            @NotNull URI baseUrl,
            @NotBlank String path,
            @NotNull @DurationMin(millis = 1) Duration connectTimeout,
            @NotNull @DurationMin(millis = 1) Duration readTimeout,
            @NotNull @DurationMin(millis = 1) Duration cacheTtl
    ) {
    }
}
