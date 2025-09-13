package com.example.notifications.service.impl;

import com.example.notifications.dto.SmsRequest;
import com.example.notifications.entity.Notification;
import com.example.notifications.repository.NotificationRepository;
import com.example.notifications.service.SmsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;


@Service("textbeeSmsService")
@RequiredArgsConstructor
@Slf4j
public class TextbeeSmsService implements SmsService {

    @Value("${textbee.api.key}")
    private String apiKey;

    @Value("${textbee.api.device-id}")
    private String deviceId;

    private final NotificationRepository notificationRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public void sendSms(SmsRequest request) {
        // Correct endpoint with device ID
        String url = "https://api.textbee.dev/api/v1/gateway/devices/" + deviceId + "/send-sms";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("x-api-key", apiKey);

        String body = String.format("{\"recipients\":[\"%s\"],\"message\":\"%s\"}",
                request.getTo(), request.getContent());

        HttpEntity<String> entity = new HttpEntity<>(body, headers);

        String status = "SUCCESS";
        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);

            if (!response.getStatusCode().is2xxSuccessful()) {
                log.error("TextBee sending failed: {}", response.getBody());
                status = "FAILED";
            } else {
                log.info("SMS sent successfully to {}", request.getTo());
            }
        } catch (Exception e) {
            log.error("Error sending SMS via TextBee", e);
            status = "FAILED";
        } finally {
            Notification notif = new Notification();
            notif.setType("SMS");
            notif.setProvider("TextBee");
            notif.setMode("SEND");
            notif.setRecipients(request.getTo());
            notif.setBody(request.getContent());
            notif.setTimestamp(LocalDateTime.now());
            notif.setStatus(status);
            notificationRepository.save(notif);
        }

        if ("FAILED".equals(status)) {
            throw new RuntimeException("TextBee sending failed");
        }
    }
}

