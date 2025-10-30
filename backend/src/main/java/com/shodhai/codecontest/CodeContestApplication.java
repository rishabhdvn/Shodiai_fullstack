package com.shodhai.codecontest;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class CodeContestApplication {

    public static void main(String[] args) {
        SpringApplication.run(CodeContestApplication.class, args);
    }

}
