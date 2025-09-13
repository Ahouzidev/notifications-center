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

@Service("smstoSmsService")
@RequiredArgsConstructor
@Slf4j
public class SmstoSmsService implements SmsService {

    @Value("${smsto.api-key}")
    private String apiKey;

    private final NotificationRepository notificationRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public void sendSms(SmsRequest request) {
        String url = "https://api.sms.to/sms/send";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        // ✅ Sender ID must be ≤ 11 characters
        String senderId = "NotifApp"; // safe default
        String body = String.format("{\"message\":\"%s\",\"to\":\"%s\",\"sender_id\":\"%s\"}",
                request.getContent(), request.getTo(), senderId);

        HttpEntity<String> entity = new HttpEntity<>(body, headers);

        String status = "SUCCESS";
        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);

            if (!response.getStatusCode().is2xxSuccessful()) {
                log.error("SMS.to sending failed: {}", response.getBody());
                status = "FAILED";
            } else {
                log.info("SMS sent successfully to {}", request.getTo());
            }
        } catch (Exception e) {
            log.error("Error sending SMS via SMS.to", e);
            status = "FAILED";
        } finally {
            Notification notif = new Notification();
            notif.setType("SMS");
            notif.setProvider("SMS.to");
            notif.setMode("SEND");
            notif.setRecipients(request.getTo());
            notif.setBody(request.getContent());
            notif.setTimestamp(LocalDateTime.now());
            notif.setStatus(status);
            notificationRepository.save(notif);
        }

        if ("FAILED".equals(status)) {
            throw new RuntimeException("SMS.to sending failed");
        }
    }
}
