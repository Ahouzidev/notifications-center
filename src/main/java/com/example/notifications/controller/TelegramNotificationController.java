package com.example.notifications.controller;

import com.example.notifications.dto.TelegramRequest;
import com.example.notifications.service.TelegramService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/telegramNotifications")
public class TelegramNotificationController {

    private final TelegramService defaultTelegramService;

    public TelegramNotificationController(TelegramService defaultTelegramService) {
        this.defaultTelegramService = defaultTelegramService;
    }

    @PostMapping("/send")
    public ResponseEntity<String> sendTelegram(@Valid @RequestBody TelegramRequest request) {
        defaultTelegramService.sendMessage(request);
        return ResponseEntity.ok("Telegram message sent successfully using default provider");
    }
}
