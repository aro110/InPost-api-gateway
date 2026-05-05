package pl.inpost.gateway.api;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class OpenApiConfiguration {

    @Bean
    OpenAPI inPostGatewayOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("InPost API Gateway")
                        .version("0.0.1")
                        .description("Gateway for paginated InPost points API access."));
    }
}
