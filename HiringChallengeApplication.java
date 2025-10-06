package com.example.hiring_challenge;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import com.example.hiring_challenge.runner.ChallengeRunner;

@SpringBootApplication
public class HiringChallengeApplication {

    public static void main(String[] args) {
        SpringApplication.run(HiringChallengeApplication.class, args);
    }

    @Bean
    public CommandLineRunner commandLineRunner() {
        return new ChallengeRunner();
    }
}

