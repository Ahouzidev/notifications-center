package com.example.notifications.service;

import com.example.notifications.dto.SmsRequest;

public interface SmsService {
    void sendSms(SmsRequest request);
}
