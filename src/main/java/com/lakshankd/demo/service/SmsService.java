package com.lakshankd.demo.service;

import com.lakshankd.demo.exception.SmsSendingException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class SmsService {

    private static final Logger logger = LoggerFactory.getLogger(SmsService.class);

    @Value("${notify.lk.api.url}")
    private String apiUrl;

    @Value("${notify.lk.user_id}")
    private String userId;

    @Value("${notify.lk.api_key}")
    private String apiKey;

    @Value("${notify.lk.sender_id}")
    private String senderId;

    private final RestTemplate restTemplate;

    public void sendWelcomeSms(String phoneNumber) {
        String message = "Your account has been created successfully.";

        // Build URI without over-encoding the message
        String uri = UriComponentsBuilder.fromHttpUrl(apiUrl)
                .queryParam("user_id", userId)
                .queryParam("api_key", apiKey)
                .queryParam("sender_id", senderId)
                .queryParam("to", phoneNumber)
                .queryParam("message", message)  // Let queryParam handle necessary encoding
                .build(false)  // Avoid auto-encoding the entire URI
                .toUriString();

        try {
            ResponseEntity<Map> response = restTemplate.getForEntity(uri, Map.class);
            Map<String, String> body = response.getBody();

            if (body == null || !"success".equals(body.get("status"))) {
                throw new SmsSendingException("SMS sending failed: " + (body != null ? body.get("data") : "No response"));
            }
        } catch (RestClientException e) {
            logger.error("Error sending SMS to {}: {}", phoneNumber, e.getMessage(), e);
            throw new SmsSendingException("Failed to send SMS: " + e.getMessage());
        }
    }
}
