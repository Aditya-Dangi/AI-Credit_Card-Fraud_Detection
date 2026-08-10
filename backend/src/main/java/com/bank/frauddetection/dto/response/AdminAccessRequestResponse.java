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
public class AdminAccessRequestResponse {

    private Long id;

    private Long userId;

    private String username;

    private String email;

    private Role currentRole;

    private AdminRequestStatus status;

    private LocalDateTime requestedAt;

    private String reviewedByUsername;

    private LocalDateTime reviewedAt;

    private String decisionNote;

    private boolean bootstrap;
}
