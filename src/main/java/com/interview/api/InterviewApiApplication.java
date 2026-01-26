package com.interview.api;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Interview API Demo Application
 *
 * A Spring Boot application demonstrating various design patterns and best practices
 * for building enterprise-grade REST APIs.
 *
 * @version 1.0.0
 */
@Slf4j
@SpringBootApplication
@EnableScheduling
public class InterviewApiApplication {

    public static final String VERSION = "1.0.0";

    public static void main(String[] args) {
        SpringApplication.run(InterviewApiApplication.class, args);
        log.info("=================================================");
        log.info("Interview API Demo Application Started");
        log.info("Version: {}", VERSION);
        log.info("=================================================");
    }
}
