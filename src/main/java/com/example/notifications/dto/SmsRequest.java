package com.example.notifications.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SmsRequest {
    @NotBlank(message = "Phone number is required ")
    private String to;

    @NotBlank(message = "Content is required ")
    private String content;
}
