package com.example.notifications.service;

import com.example.notifications.dto.TelegramRequest;

public interface TelegramService {
    void sendMessage(TelegramRequest request);
}
