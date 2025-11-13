package com.example.emailqueue;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class EmailQueueApplication {

    public static void main(String[] args) {
        SpringApplication.run(EmailQueueApplication.class, args);
    }
}
