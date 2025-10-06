package com.example.hiring_challenge.service;

import com.healthrx.hiringchallenge.dto.SolutionRequest;
import com.healthrx.hiringchallenge.dto.WebhookRequest;
import com.healthrx.hiringchallenge.dto.WebhookResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;


@Service
public class ChallengeService {

    private static final Logger logger = LoggerFactory.getLogger(ChallengeService.class);
    private static final String GENERATE_WEBHOOK_URL = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

    private final RestTemplate restTemplate;

    @Autowired
    public ChallengeService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public void runChallenge() {
        // Step 1 & 2: Generate webhook and get access token
        // IMPORTANT: Use a registration number with an ODD last two digits to test this query
        WebhookRequest request = new WebhookRequest("John Doe", "REG12347", "john@example.com");
        WebhookResponse response = generateWebhook(request);

        if (response == null || response.getWebhookUrl() == null || response.getAccessToken() == null) {
            logger.error("Failed to get webhook URL or access token. Aborting.");
            return;
        }

        logger.info("Successfully received webhook URL: {}", response.getWebhookUrl());
        logger.info("Successfully received access token.");

        // Step 3: Solve the SQL problem based on registration number
        String sqlQuery = solveSqlProblem(request.getRegNo());
        logger.info("Determined final SQL query:\n{}", sqlQuery);

        // Step 4: Submit the solution
        submitSolution(response.getWebhookUrl(), response.getAccessToken(), sqlQuery);
    }

    /**
     * @param request The request body containing name, regNo, and email.
     * @return A WebhookResponse object or null if an error occurs.
     */
    private WebhookResponse generateWebhook(WebhookRequest request) {
        try {
            logger.info("Sending request to generate webhook for RegNo: {}", request.getRegNo());
            return restTemplate.postForObject(GENERATE_WEBHOOK_URL, request, WebhookResponse.class);
        } catch (HttpClientErrorException e) {
            logger.error("Error while generating webhook: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
            return null;
        } catch (Exception e) {
            logger.error("An unexpected error occurred during webhook generation.", e);
            return null;
        }
    }

    /**
     * @param regNo The registration number.
     * @return The final SQL query as a string.
     */
    private String solveSqlProblem(String regNo) {
        try {
            String numericPart = regNo.replaceAll("[^0-9]", "");
            // Get the last two digits
            int lastTwoDigits = Integer.parseInt(numericPart.substring(numericPart.length() - 2));

            logger.info("Last two digits of RegNo are: {}. Determining question...", lastTwoDigits);

            if (lastTwoDigits % 2 != 0) {
                // Odd Number: Question 1 - THIS IS THE UPDATED QUERY
                logger.info("Number is ODD. Using Question 1 solution.");
                return "SELECT p.AMOUNT AS SALARY, CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME, TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE, d.DEPARTMENT_NAME FROM PAYMENTS p JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID WHERE DAY(p.PAYMENT_TIME) <> 1 ORDER BY SALARY DESC LIMIT 1;";
            } else {
                // Even Number: Question 2
                logger.info("Number is EVEN. Using Question 2 solution.");
                return "SELECT e1.EMP_ID, e1.FIRST_NAME, e1.LAST_NAME, d.DEPARTMENT_NAME, COUNT(e2.EMP_ID) AS YOUNGER_EMPLOYEES_COUNT FROM EMPLOYEE e1 JOIN DEPARTMENT d ON e1.DEPARTMENT = d.DEPARTMENT_ID LEFT JOIN EMPLOYEE e2 ON e1.DEPARTMENT = e2.DEPARTMENT AND e1.DOB < e2.DOB GROUP BY e1.EMP_ID, e1.FIRST_NAME, e1.LAST_NAME, d.DEPARTMENT_NAME ORDER BY e1.EMP_ID DESC;";
            }
        } catch (Exception e) {
            logger.error("Could not parse registration number: {}. Defaulting to Question 1.", regNo, e);
            // Default to Question 1 if parsing fails
            return "SELECT p.AMOUNT AS SALARY, CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME, TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE, d.DEPARTMENT_NAME FROM PAYMENTS p JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID WHERE DAY(p.PAYMENT_TIME) <> 1 ORDER BY SALARY DESC LIMIT 1;";
        }
    }

    /**
     * Submits the final SQL query to the provided webhook URL.
     *
     * @param webhookUrl  The URL to send the solution to.
     * @param accessToken The JWT token for authorization.
     * @param sqlQuery    The final SQL query.
     */
    private void submitSolution(String webhookUrl, String accessToken, String sqlQuery) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(accessToken); // Sets the "Authorization: Bearer <token>" header

        SolutionRequest solutionRequest = new SolutionRequest(sqlQuery);
        HttpEntity<SolutionRequest> entity = new HttpEntity<>(solutionRequest, headers);

        try {
            logger.info("Submitting final solution to: {}", webhookUrl);
            ResponseEntity<String> response = restTemplate.exchange(webhookUrl, HttpMethod.POST, entity, String.class);
            logger.info("Successfully submitted solution! Status: {}, Response: {}", response.getStatusCode(), response.getBody());
        } catch (HttpClientErrorException e) {
            logger.error("Error while submitting solution: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
        } catch (Exception e) {
            logger.error("An unexpected error occurred during solution submission.", e);
        }
    }
}

