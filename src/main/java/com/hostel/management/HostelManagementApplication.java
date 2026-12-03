package com.hostel.management;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * HostelManagementApplication
 * 
 * The main entry point for the Spring Boot application.
 * Running this class starts the embedded Tomcat server on port 8080.
 */
@SpringBootApplication
public class HostelManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(HostelManagementApplication.class, args);
        System.out.println("=================================================");
        System.out.println(" Hostel Management System Started Successfully!  ");
        System.out.println(" Access Application: http://localhost:8081        ");
        System.out.println(" REST API Base URL:  http://localhost:8081/api/v1/hostel-students ");
        System.out.println("=================================================");
    }
}
