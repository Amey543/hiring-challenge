package com.example.hiring_challenge.runner;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
// NO @Component ANNOTATION
import com.example.hiring_challenge.service.ChallengeService;

public class ChallengeRunner implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(ChallengeRunner.class);

    @Autowired
    private ChallengeService challengeService;

    @Override
    public void run(String... args) throws Exception {
        logger.info("      -- HEALTHRX HIRING CHALLENGE STARTING --");
        try {
            challengeService.runChallenge();
        } catch (Exception e) {
            logger.error("An unexpected error occurred during the challenge.", e);
        }
        logger.info("      -- HEALTHRX HIRING CHALLENGE COMPLETED --");
    }
}
