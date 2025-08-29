package com.example.javaassignment;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@SpringBootApplication
public class Main implements CommandLineRunner {

    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }

    @Override
    public void run(String... args) {
        RestTemplate restTemplate = new RestTemplate();

        try {
            String genUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

            Map<String, String> genBody = new HashMap<>();
            genBody.put("name", "John Doe");
            genBody.put("regNo", "REG12347");
            genBody.put("email", "john@example.com");

            HttpHeaders genHeaders = new HttpHeaders();
            genHeaders.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, String>> genRequest = new HttpEntity<>(genBody, genHeaders);

            ResponseEntity<Map> genResponse = restTemplate.exchange(genUrl, HttpMethod.POST, genRequest, Map.class);

            if (!genResponse.getStatusCode().is2xxSuccessful() || genResponse.getBody() == null) {
                System.out.println("Failed to generate webhook: " + genResponse.getStatusCode());
                System.exit(1);
            }

            Map respMap = genResponse.getBody();
            String webhook = (String) respMap.get("webhook");
            String accessToken = (String) respMap.get("accessToken");

            System.out.println("webhook: " + webhook);
            System.out.println("accessToken: " + accessToken);

            String finalQuery = "SELECT p.AMOUNT AS SALARY, CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME, TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE, d.DEPARTMENT_NAME FROM PAYMENTS p JOIN EMPLOYEE e ON e.EMP_ID = p.EMP_ID JOIN DEPARTMENT d ON d.DEPARTMENT_ID = e.DEPARTMENT WHERE DAY(p.PAYMENT_TIME) <> 1 ORDER BY p.AMOUNT DESC LIMIT 1;";

            Map<String, String> submitBody = new HashMap<>();
            submitBody.put("finalQuery", finalQuery);

            HttpHeaders submitHeaders = new HttpHeaders();
            submitHeaders.setContentType(MediaType.APPLICATION_JSON);
            submitHeaders.setBearerAuth(accessToken);

            HttpEntity<Map<String, String>> submitRequest = new HttpEntity<>(submitBody, submitHeaders);

            ResponseEntity<String> submitResponse = restTemplate.exchange(webhook, HttpMethod.POST, submitRequest, String.class);

            System.out.println("Submission status: " + submitResponse.getStatusCode());
            System.out.println("Submission response body: " + submitResponse.getBody());

        } catch (Exception e) {
            e.printStackTrace();
            System.exit(1);
        }

        System.exit(0);
    }
}
