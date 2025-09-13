package com.example.notifications.service;

import com.example.notifications.dto.WhatsappRequest;

public interface WhatsappService {
    void sendWhatsapp(WhatsappRequest request);
}
