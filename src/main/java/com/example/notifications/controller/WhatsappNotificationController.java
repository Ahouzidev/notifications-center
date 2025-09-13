package com.example.notifications.controller;

import com.example.notifications.dto.WhatsappRequest;
import com.example.notifications.service.WhatsappService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/whatsappNotifications")
public class WhatsappNotificationController {

    private final WhatsappService defaultWhatsappService;

    public WhatsappNotificationController(WhatsappService defaultWhatsappService) {
        this.defaultWhatsappService = defaultWhatsappService;
    }

    @PostMapping("/send")
    public ResponseEntity<String> sendWhatsapp(@Valid @RequestBody WhatsappRequest request) {
        defaultWhatsappService.sendWhatsapp(request);
        return ResponseEntity.ok("WhatsApp sent successfully using default provider");
    }
}
