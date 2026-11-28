package com.recurringflex.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Main Spring Cloud API Gateway application.
 * Routes external incoming HTTP requests to internal microservices via Eureka.
 */
@SpringBootApplication
@EnableDiscoveryClient
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
        System.out.println("=============================================================");
        System.out.println(" RecurringFlex API Gateway running on: http://localhost:8080");
        System.out.println("=============================================================");
    }
}
