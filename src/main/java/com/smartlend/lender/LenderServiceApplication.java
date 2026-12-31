package com.smartlend.lender;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class LenderServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(LenderServiceApplication.class, args);
    }

}