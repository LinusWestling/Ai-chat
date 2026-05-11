package org.example.aiintegration;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class AiIntegrationApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiIntegrationApplication.class, args);
    }
}
