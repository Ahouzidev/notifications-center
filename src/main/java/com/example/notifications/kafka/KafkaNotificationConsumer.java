package com.example.notifications.kafka;

import com.example.notifications.config.NotificationConfig;
import com.example.notifications.dto.*;
import com.example.notifications.service.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaNotificationConsumer {

    private final NotificationConfig notificationConfig;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @KafkaListener(topics = "notifications", groupId = "notification-service")
    public void consumeNotification(String message) {
        try {
            KafkaNotificationMessage notif = objectMapper.readValue(message, KafkaNotificationMessage.class);

            switch (notif.getType().toUpperCase()) {
                case "PUSH" -> sendPushNotification(notif);
                case "EMAIL" -> sendEmailNotification(notif);
                case "SMS" -> sendSmsNotification(notif);
                case "WHATSAPP" -> sendWhatsappNotification(notif);
                case "TELEGRAM" -> sendTelegramNotification(notif);
                default -> log.warn("Unknown notification type: {}", notif.getType());
            }

        } catch (Exception e) {
            log.error("Error processing Kafka message: {}", message, e);
        }
    }

    // -------------------- Push --------------------
    private void sendPushNotification(KafkaNotificationMessage notif) {
        PushNotificationService pushService = notificationConfig.defaultPushService();
        String mode = notificationConfig.getPushMode();

        if ("TOKEN".equalsIgnoreCase(mode)) {
            PushNotificationRequest request = new PushNotificationRequest();
            request.setToken(notif.getToken());
            request.setTitle(notif.getTitle());
            request.setBody(notif.getBody());
            pushService.sendPushNotification(request);
        } else if ("TOPIC".equalsIgnoreCase(mode)) {
            String topic = "tmp_" + UUID.randomUUID();

            SubscribeRequest subscribeRequest = new SubscribeRequest();
            subscribeRequest.setToken(notif.getToken());
            subscribeRequest.setTopic(topic);

            try {
                pushService.subscribeToTopic(subscribeRequest);

                TopicNotificationRequest topicRequest = new TopicNotificationRequest();
                topicRequest.setTopic(topic);
                topicRequest.setTitle(notif.getTitle());
                topicRequest.setBody(notif.getBody());
                pushService.sendPushNotificationToTopic(topicRequest);

            } finally {
                pushService.unsubscribeFromTopic(subscribeRequest);
            }
        }
    }

    // -------------------- Email --------------------
    private void sendEmailNotification(KafkaNotificationMessage notif) {
        EmailService emailService = notificationConfig.defaultEmailService();
        emailService.sendEmail(new EmailRequest(
                notif.getTo(),
                notif.getSubject(),
                notif.getContent()
        ));
    }

    // -------------------- SMS --------------------
    private void sendSmsNotification(KafkaNotificationMessage notif) {
        SmsService smsService = notificationConfig.defaultSmsService();
        smsService.sendSms(new SmsRequest(
                notif.getTo().getFirst(),  // take only the first recipient
                notif.getContent()
        ));
    }

    // -------------------- WhatsApp --------------------
    private void sendWhatsappNotification(KafkaNotificationMessage notif) {
        WhatsappService whatsappService = notificationConfig.defaultWhatsappService();
        whatsappService.sendWhatsapp(new WhatsappRequest(
                notif.getTo().getFirst(),  // take only the first recipient
                notif.getContent()
        ));
    }

    // -------------------- Telegram --------------------
    private void sendTelegramNotification(KafkaNotificationMessage notif) {
        TelegramService telegramService = notificationConfig.defaultTelegramService();
        telegramService.sendMessage(new TelegramRequest(
                notif.getChatIds().getFirst(),  // take only the first chatId
                notif.getContent()
        ));
    }
}
