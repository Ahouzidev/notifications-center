package com.example.notifications.config;

import com.example.notifications.service.EmailService;
import com.example.notifications.service.PushNotificationService;
import com.example.notifications.service.SmsService;
import com.example.notifications.service.WhatsappService;
import com.example.notifications.service.TelegramService;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
@Getter
public class NotificationConfig {

    @Value("${notification.email.default}")
    private String defaultEmailProvider;

    @Value("${notification.push.default}")
    private String defaultPushProvider;

    @Value("${notification.push.mode}")
    private String pushMode;

    @Value("${notification.sms.default}")
    private String defaultSmsProvider;

    @Value("${notification.whatsapp.default}")
    private String defaultWhatsappProvider;

    @Value("${notification.telegram.default}")
    private String defaultTelegramProvider;

    private final ApplicationContext applicationContext;

    public NotificationConfig(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }


    //  Default EmailService
    @Bean
    public EmailService defaultEmailService() {
        Map<String, EmailService> emailServices = applicationContext.getBeansOfType(EmailService.class);
        EmailService service = emailServices.get(defaultEmailProvider);
        if (service == null) {
            throw new IllegalArgumentException(
                    "No EmailService bean found for name: " + defaultEmailProvider +
                            ". Available beans: " + emailServices.keySet()
            );
        }
        return service;
    }

    //  Default PushService

    @Bean
    public PushNotificationService defaultPushService() {
        Map<String, PushNotificationService> pushServices = applicationContext.getBeansOfType(PushNotificationService.class);
        PushNotificationService service = pushServices.get(defaultPushProvider);
        if (service == null) {
            throw new IllegalArgumentException(
                    "No PushNotificationService bean found for name: " + defaultPushProvider +
                            ". Available beans: " + pushServices.keySet()
            );
        }
        return service;
    }

    //  Default SmsService

    @Bean
    public SmsService defaultSmsService() {
        Map<String, SmsService> smsServices = applicationContext.getBeansOfType(SmsService.class);
        SmsService service = smsServices.get(defaultSmsProvider);
        if (service == null) {
            throw new IllegalArgumentException(
                    "No SmsService bean found for name: " + defaultSmsProvider +
                            ". Available beans: " + smsServices.keySet()
            );
        }
        return service;
    }

    //  Default WhatsAppService
    @Bean
    public WhatsappService defaultWhatsappService() {
        Map<String, WhatsappService> whatsappServices = applicationContext.getBeansOfType(WhatsappService.class);
        WhatsappService service = whatsappServices.get(defaultWhatsappProvider);
        if (service == null) {
            throw new IllegalArgumentException(
                    "No WhatsappService bean found for name: " + defaultWhatsappProvider +
                            ". Available beans: " + whatsappServices.keySet()
            );
        }
        return service;
    }

    //  Default TelegramService
    @Bean
    public TelegramService defaultTelegramService() {
        Map<String, TelegramService> telegramServices = applicationContext.getBeansOfType(TelegramService.class);
        TelegramService service = telegramServices.get(defaultTelegramProvider);
        if (service == null) {
            throw new IllegalArgumentException(
                    "No TelegramService bean found for name: " + defaultTelegramProvider +
                            ". Available beans: " + telegramServices.keySet()
            );
        }
        return service;
    }

}
