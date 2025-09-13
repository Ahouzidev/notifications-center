package com.example.notifications.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WhatsappRequest {
    @NotBlank(message = "Whatsapp number is required ")
    private String to;

    @NotBlank(message = "body is required ")
    private String body;
}
