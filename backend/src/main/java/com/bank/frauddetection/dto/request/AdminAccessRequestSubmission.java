package com.bank.frauddetection.dto.request;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AdminAccessRequestSubmission {

    @Size(max = 500, message = "Reason must not exceed 500 characters")
    private String reason;

    /**
     * Only consulted during one-time bootstrap, and only when ADMIN_BOOTSTRAP_TOKEN is
     * configured on the server. Never grants anything by itself.
     */
    private String bootstrapToken;
}
