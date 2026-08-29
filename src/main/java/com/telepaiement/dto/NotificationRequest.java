package com.telepaiement.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/** Corps de la notification envoyee par STT a notre endpoint (POST /notifications). */
@Data
public class NotificationRequest {

    @NotBlank(message = "notificationType est obligatoire")
    private String notificationType;   // "ACCOUNT"

    @NotBlank(message = "transactionId est obligatoire")
    private String transactionId;      // UUID
}
