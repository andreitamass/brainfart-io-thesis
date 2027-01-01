package com.brainfartiothesis;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class BrainfartIoThesisApplication {

    public static void main(String[] args) {
        SpringApplication.run(BrainfartIoThesisApplication.class, args);
    }

}
