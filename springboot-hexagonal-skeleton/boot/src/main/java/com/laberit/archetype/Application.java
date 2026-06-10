package com.laberit.archetype;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.laberit.archetype")
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
