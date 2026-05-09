package com.bapting;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class BaptingApplication {

    public static void main(String[] args) {
        SpringApplication.run(BaptingApplication.class, args);
    }
}
