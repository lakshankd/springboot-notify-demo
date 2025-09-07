package com.lakshankd.demo.service;

import com.lakshankd.demo.exception.SmsSendingException;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class NotifyLkSmsSender implements SmsSender {

    private static final Logger logger = LoggerFactory.getLogger(NotifyLkSmsSender.class);

    @Value("${notify.lk.api.url}")
    private String apiUrl;

    @Value("${notify.lk.user_id}")
    private String userId;

    @Value("${notify.lk.api_key}")
    private String apiKey;

    @Value("${notify.lk.sender_id}")
    private String senderId;

    private final RestTemplate restTemplate;

    private final MeterRegistry meterRegistry;

    @Override
    @Async
    @Retryable(retryFor = {RestClientException.class}, maxAttempts = 3, backoff = @Backoff(delay = 1000, multiplier = 2))
    @RateLimiter(name = "smsRateLimiter")
    public void sendWelcomeSms(String phoneNumber) {
        String message = "Your account has been created successfully.";

        String uri = UriComponentsBuilder.fromHttpUrl(apiUrl)
                .queryParam("user_id", userId)
                .queryParam("api_key", apiKey)
                .queryParam("sender_id", senderId)
                .queryParam("to", phoneNumber)
                .queryParam("message", message)
                .build(false)
                .toUriString();

        try {
            ResponseEntity<Map> response = restTemplate.getForEntity(uri, Map.class);
            Map<String, Object> body = response.getBody();

            if (body == null || !"success".equals(body.get("status"))) {
                String errorMsg = body != null ? body.get("data") != null ? body.get("data").toString() : body.toString() : "No response";
                throw new SmsSendingException("SMS sending failed: " + errorMsg);
            }
            meterRegistry.counter("sms.sent.success").increment();
        } catch (RestClientException e) {
            meterRegistry.counter("sms.sent.failure").increment();
            logger.error("Error sending SMS to ****{}: {}. URI: {}", phoneNumber.substring(phoneNumber.length() - 4), e.getMessage(), uri, e);
            throw new SmsSendingException("Failed to send SMS: " + e.getMessage());
        }
    }

    @Recover
    public void recover(RestClientException e, String phoneNumber) {
        logger.error("SMS failed after retries for ****{}: {}", phoneNumber.substring(phoneNumber.length() - 4), e.getMessage());
        // Optional: Queue for manual retry or alert
    }

}
