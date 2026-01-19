package com.slimup;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SlimUpApplication {

    public static void main(String[] args) {
        SpringApplication.run(SlimUpApplication.class, args);
    }
}
