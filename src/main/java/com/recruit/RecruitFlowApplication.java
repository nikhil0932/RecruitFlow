package com.recruit;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * RecruitFlow CRM Application Entry Point
 * 
 * This is the main Spring Boot application class that initializes
 * the entire application context, configures components, and starts
 * the embedded Tomcat server.
 * 
 * @author RecruitFlow Team
 * @version 1.0.0
 */
@SpringBootApplication
@ComponentScan(basePackages = "com.recruit")
public class RecruitFlowApplication {

    public static void main(String[] args) {
        SpringApplication.run(RecruitFlowApplication.class, args);
    }

}
