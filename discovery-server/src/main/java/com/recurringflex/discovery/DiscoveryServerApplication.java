package com.recurringflex.discovery;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * Service Discovery Server using Netflix Eureka.
 * Accessible at: http://localhost:8761
 */
@SpringBootApplication
@EnableEurekaServer
public class DiscoveryServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(DiscoveryServerApplication.class, args);
        System.out.println("=============================================================");
        System.out.println(" Eureka Service Discovery Server running on: http://localhost:8761");
        System.out.println("=============================================================");
    }
}
