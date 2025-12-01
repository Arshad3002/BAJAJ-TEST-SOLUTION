package com.example.bajaj_test.service;

import com.example.bajaj_test.dto.GenerateRequest;
import com.example.bajaj_test.dto.GenerateResponse;
import com.example.bajaj_test.dto.SubmitRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@Service
@Slf4j
public class BfhService {

    private final RestTemplate restTemplate = new RestTemplate();

    private static final String GENERATE_URL =
            "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

    public void executeFlow() {


        GenerateRequest req = new GenerateRequest(
                "Md Arshad Nesar",
                "22BCE1240",   // Even → Question 2
                "mdarshadnesar@gmail.com"
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<GenerateRequest> entity = new HttpEntity<>(req, headers);

        ResponseEntity<GenerateResponse> response = null;
        try {
            response = restTemplate.exchange(GENERATE_URL, HttpMethod.POST, entity, GenerateResponse.class);
        } catch (HttpClientErrorException e) {
            log.error("generateWebhook failed: status={}, body={}", e.getStatusCode(), e.getResponseBodyAsString());
            throw e;
        }

        GenerateResponse data = response.getBody();
        if (data == null) {
            log.error("generateWebhook returned empty body");
            return;
        }

        String webhookUrl = data.getWebhook();
        String accessToken = data.getAccessToken();

        log.info("Webhook URL: {}", webhookUrl);
        log.info("Access token: {}", accessToken == null ? "null" : (accessToken.length() > 20 ? accessToken.substring(0,20) + "..." : accessToken));

        if (webhookUrl == null || webhookUrl.isBlank()) {
            log.error("webhook URL is null/blank - cannot submit");
            return;
        }
        if (accessToken == null || accessToken.isBlank()) {
            log.error("accessToken is null/blank - cannot submit");
            return;
        }


        String finalSqlQuery = """
                SELECT d.DEPARTMENT_NAME,
                       AVG(TIMESTAMPDIFF(YEAR, e.DOB, CURDATE())) AS AVERAGE_AGE,
                       GROUP_CONCAT(CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME)
                                    ORDER BY e.EMP_ID
                                    SEPARATOR ', ') AS EMPLOYEE_LIST
                FROM EMPLOYEE e
                JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID
                JOIN PAYMENTS p ON p.EMP_ID = e.EMP_ID
                WHERE p.AMOUNT > 70000
                GROUP BY d.DEPARTMENT_ID, d.DEPARTMENT_NAME
                ORDER BY d.DEPARTMENT_ID DESC;
                """;


        HttpHeaders submitHeaders = new HttpHeaders();
        submitHeaders.setContentType(MediaType.APPLICATION_JSON);


        submitHeaders.set("Authorization", accessToken);

        SubmitRequest submitReq = new SubmitRequest(finalSqlQuery);
        HttpEntity<SubmitRequest> submitEntity = new HttpEntity<>(submitReq, submitHeaders);

        try {
            ResponseEntity<String> submitResponse = restTemplate.exchange(webhookUrl, HttpMethod.POST, submitEntity, String.class);
            log.info("Webhook response status: {}, body: {}", submitResponse.getStatusCode(), submitResponse.getBody());
        } catch (HttpClientErrorException e) {

            log.error("Submit failed: status={}, body={}", e.getStatusCode(), e.getResponseBodyAsString());

            throw e;
        } catch (Exception ex) {
            log.error("Unexpected error while submitting: ", ex);
            throw ex;
        }
    }
}