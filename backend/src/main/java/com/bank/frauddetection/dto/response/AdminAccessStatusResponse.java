package com.bank.frauddetection.dto.response;

import com.bank.frauddetection.entity.AdminRequestStatus;
import com.bank.frauddetection.entity.Role;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class AdminAccessStatusResponse {

    private Role role;

    private boolean administrator;

    /** Null when the user has never requested administrator access. */
    private AdminRequestStatus requestStatus;

    private LocalDateTime requestedAt;

    private LocalDateTime reviewedAt;

    private String decisionNote;

    /** True only while the system has no administrators and bootstrap has never run. */
    private boolean bootstrapAvailable;

    /** True when the server requires a bootstrap token to claim the first admin. */
    private boolean bootstrapTokenRequired;

    private boolean canRequest;
}
