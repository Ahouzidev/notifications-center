package com.example.notifications.service.impl;

import com.example.notifications.config.TwilioConfig;
import com.example.notifications.dto.WhatsappRequest;
import com.example.notifications.entity.Notification;
import com.example.notifications.repository.NotificationRepository;
import com.example.notifications.service.WhatsappService;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service("twilioWhatsappService")
@RequiredArgsConstructor
@Slf4j
public class TwilioWhatsappService implements WhatsappService {

    private final TwilioConfig twilioConfig;
    private final NotificationRepository notificationRepository;

    @Override
    public void sendWhatsapp(WhatsappRequest request) {
        String status = "SUCCESS";
        try {
            Message message = Message.creator(
                    new PhoneNumber("whatsapp:" + request.getTo()),
                    new PhoneNumber(twilioConfig.getWhatsappFrom()),
                    request.getBody()
            ).create();
            log.info("WhatsApp sent! SID: {}", message.getSid());
        } catch (Exception e) {
            log.error("Error sending WhatsApp message", e);
            status = "FAILED";
        } finally {
            Notification notif = new Notification();
            notif.setType("WHATSAPP");
            notif.setProvider("TWILIO");
            notif.setMode("SEND");
            notif.setRecipients(request.getTo());
            notif.setBody(request.getBody());
            notif.setTimestamp(LocalDateTime.now());
            notif.setStatus(status);
            notificationRepository.save(notif);
        }

        if ("FAILED".equals(status)) {
            throw new RuntimeException("WhatsApp sending failed");
        }
    }

}
