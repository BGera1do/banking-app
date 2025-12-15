package com.api_gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(excludeName = {
	"org.springframework.cloud.autoconfigure.LifecycleMvcEndpointAutoConfiguration",
	"org.springframework.cloud.autoconfigure.RefreshAutoConfiguration",
	"org.springframework.cloud.autoconfigure.RefreshEndpointAutoConfiguration",
	"org.springframework.cloud.autoconfigure.ConfigurationPropertiesRebinderAutoConfiguration"
})
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
