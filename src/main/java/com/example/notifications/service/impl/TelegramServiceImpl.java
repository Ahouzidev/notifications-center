package com.example.notifications.service.impl;

import com.example.notifications.dto.TelegramRequest;
import com.example.notifications.entity.Notification;
import com.example.notifications.repository.NotificationRepository;
import com.example.notifications.service.TelegramService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;

@Service("telegramService")
@RequiredArgsConstructor
@Slf4j
public class TelegramServiceImpl implements TelegramService {

    @Value("${telegram.bot.token}")
    private String botToken;

    private final NotificationRepository notificationRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public void sendMessage(TelegramRequest request) {
        String url = "https://api.telegram.org/bot" + botToken + "/sendMessage";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String body = String.format("{\"chat_id\":\"%s\",\"text\":\"%s\"}",
                request.getChatId(), request.getMessage());

        HttpEntity<String> entity = new HttpEntity<>(body, headers);

        String status = "SUCCESS";
        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            if (!response.getStatusCode().is2xxSuccessful()) {
                log.error("Telegram sending failed: {}", response.getBody());
                status = "FAILED";
            } else {
                log.info("Telegram message sent successfully to {}", request.getChatId());
            }
        } catch (Exception e) {
            log.error("Error sending Telegram message", e);
            status = "FAILED";
        } finally {
            Notification notif = new Notification();
            notif.setType("TELEGRAM");
            notif.setProvider("TELEGRAM BOT");
            notif.setMode("SEND");
            notif.setRecipients(request.getChatId());
            notif.setBody(request.getMessage());
            notif.setTimestamp(LocalDateTime.now());
            notif.setStatus(status);
            notificationRepository.save(notif);
        }

        if ("FAILED".equals(status)) {
            throw new RuntimeException("Telegram message sending failed");
        }
    }
}
