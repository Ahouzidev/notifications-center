package com.example.notifications.controller;

import com.example.notifications.dto.SmsRequest;
import com.example.notifications.service.SmsService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/smsNotifications")
public class SmsNotificationController {

    private final SmsService defaultSmsService;

    public SmsNotificationController(SmsService defaultSmsService) {
        this.defaultSmsService = defaultSmsService;
    }

    @PostMapping("/send")
    public ResponseEntity<String> sendSms(@Valid @RequestBody SmsRequest request) {
        defaultSmsService.sendSms(request);
        return ResponseEntity.ok("SMS sent successfully using default provider");
    }
}
