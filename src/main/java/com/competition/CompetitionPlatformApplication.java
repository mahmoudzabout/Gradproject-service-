package com.competition;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Main Application Class for Competition Platform
 * 
 * This is the entry point of the Spring Boot application.
 * The @SpringBootApplication annotation combines:
 * - @Configuration: Tags the class as a source of bean definitions
 * - @EnableAutoConfiguration: Tells Spring Boot to auto-configure beans
 * - @ComponentScan: Tells Spring to scan for components in this package
 * 
 * @author Competition Platform Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableScheduling
public class CompetitionPlatformApplication {

    /**
     * Main method - Entry point of the application
     * 
     * @param args Command line arguments passed to the application
     */
    public static void main(String[] args) {
        SpringApplication.run(CompetitionPlatformApplication.class, args);
        System.out.println("===========================================");
        System.out.println("  Competition Platform Started Successfully!");
        System.out.println("  Access API at: http://localhost:8080");
        System.out.println("  H2 Console at: http://localhost:8080/h2-console");
        System.out.println("===========================================");
    }
}
