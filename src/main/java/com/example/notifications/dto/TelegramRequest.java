package com.example.notifications.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TelegramRequest {

    @NotBlank(message = "chatId is required ")
    private String chatId;

    @NotBlank(message = "message is required ")
    private String message;
}
