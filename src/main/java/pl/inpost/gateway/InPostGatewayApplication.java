package pl.inpost.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.cache.annotation.EnableCaching;

@EnableCaching
@SpringBootApplication
@ConfigurationPropertiesScan
public class InPostGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(InPostGatewayApplication.class, args);
    }
}
