package com.example.webhook.service;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.example.webhook.model.SolutionRequest;
import com.example.webhook.model.WebhookRequest;
import com.example.webhook.model.WebhookResponse;

@Service
public class WebhookService {

    private final RestTemplate restTemplate;
    private static final String GENERATE_WEBHOOK_URL = 
        "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
    private static final String TEST_WEBHOOK_URL = 
        "https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA";

    public WebhookService() {
        this.restTemplate = new RestTemplate();
    }

    public void executeWebhookFlow() {
        try {
            System.out.println("=== Starting Webhook Flow ===");
            
            // Step 1: Generate webhook
            WebhookResponse webhookResponse = generateWebhook();
            
            if (webhookResponse != null) {
                System.out.println("✓ Webhook generated successfully!");
                System.out.println("Webhook URL: " + webhookResponse.getWebhook());
                System.out.println("Access Token received: " + 
                    (webhookResponse.getAccessToken() != null ? "Yes" : "No"));
                
                // Step 2: Solve SQL problem based on regNo - FIXED: Use same regNo as in request
                String sqlQuery = solveSqlProblem("22BIT0341"); // Now matches the regNo in WebhookRequest
                
                System.out.println("✓ SQL Query prepared:");
                System.out.println(sqlQuery);
                
                // Step 3: Submit solution
                submitSolution(sqlQuery, webhookResponse.getAccessToken());
            }
        } catch (Exception e) {
            System.err.println("❌ Error in webhook flow: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private WebhookResponse generateWebhook() {
        try {
            System.out.println("📡 Sending POST request to generate webhook...");
            
            WebhookRequest request = new WebhookRequest(
                "Pedagandham Sri Sai Sagar Teja",
                "22BIT0341",
                "srisaisagarteja@gmail.com"
            );
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<WebhookRequest> entity = new HttpEntity<>(request, headers);
            
            ResponseEntity<WebhookResponse> response = restTemplate.exchange(
                GENERATE_WEBHOOK_URL,
                HttpMethod.POST,
                entity,
                WebhookResponse.class
            );
            
            return response.getBody();
        } catch (Exception e) {
            System.err.println("❌ Error generating webhook: " + e.getMessage());
            e.printStackTrace(); // Added to see full error details
            return null;
        }
    }

    private String solveSqlProblem(String regNo) {
        // Get last two digits of registration number
        String lastTwoDigits = regNo.substring(regNo.length() - 2);
        int lastTwoDigitsInt = Integer.parseInt(lastTwoDigits);
        
        System.out.println("📊 Registration number: " + regNo);
        System.out.println("📊 Last two digits: " + lastTwoDigits);
        System.out.println("📊 Question type: " + (lastTwoDigitsInt % 2 == 1 ? "Question 1 (Odd)" : "Question 2 (Even)"));
        
        // 22BIT0341 ends in 41, which is odd, so Question 1
        if (lastTwoDigitsInt % 2 == 1) {
            return solveQuestion1();
        } else {
            return solveQuestion2(); // You might need Question 2 since regNo could be even
        }
    }

    private String solveQuestion1() {
        System.out.println("🔍 Solving Question 1...");
        System.out.println("Problem: Find highest salary NOT credited on 1st day of month");
        
        /*
         * SQL Problem Analysis for Question 1:
         * - Tables: DEPARTMENT, EMPLOYEE, PAYMENTS
         * - Find highest salary from PAYMENTS where DAY(PAYMENT_TIME) != 1
         * - Join with EMPLOYEE and DEPARTMENT for name, age, department
         * - Expected result: SALARY=74998.00, NAME="Emily Brown", AGE=32, DEPARTMENT="Sales"
         */
        
        String sqlQuery = "SELECT " +
                "p.AMOUNT as SALARY, " +
                "CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) as NAME, " +
                "FLOOR(DATEDIFF(CURDATE(), e.DOB) / 365.25) as AGE, " +
                "d.DEPARTMENT_NAME " +
                "FROM PAYMENTS p " +
                "JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID " +
                "JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID " +
                "WHERE DAY(p.PAYMENT_TIME) != 1 " +
                "ORDER BY p.AMOUNT DESC " +
                "LIMIT 1;";
        
        return sqlQuery;
    }

    private String solveQuestion2() {
        System.out.println("🔍 Solving Question 2...");
        System.out.println("Problem: [You would need to check the Google Drive link for Question 2]");
        
        String sqlQuery = "SELECT 'Question 2 not implemented' as MESSAGE;";
        
        return sqlQuery;
    }

    private void submitSolution(String sqlQuery, String accessToken) {
        try {
            System.out.println("📤 Submitting solution...");
            
            SolutionRequest solutionRequest = new SolutionRequest(sqlQuery);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", accessToken);
            
            HttpEntity<SolutionRequest> entity = new HttpEntity<>(solutionRequest, headers);
            
            ResponseEntity<String> response = restTemplate.exchange(
                TEST_WEBHOOK_URL,
                HttpMethod.POST,
                entity,
                String.class
            );
            
            System.out.println("✅ Solution submitted successfully!");
            System.out.println("📝 Response Status: " + response.getStatusCode());
            System.out.println("📝 Response Body: " + response.getBody());
            
        } catch (Exception e) {
            System.err.println("❌ Error submitting solution: " + e.getMessage());
            e.printStackTrace();
        }
    }
}