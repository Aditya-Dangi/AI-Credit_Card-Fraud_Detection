package com.bank.frauddetection.controller;

import com.bank.frauddetection.dto.request.AdminAccessRequestSubmission;
import com.bank.frauddetection.dto.response.AdminAccessStatusResponse;
import com.bank.frauddetection.service.AdminAccessService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * Self-service administrator access endpoints. Available to any authenticated user;
 * the role is decided entirely by the server.
 */
@RestController
@RequestMapping("/api/admin-access")
@RequiredArgsConstructor
public class AdminAccessController {

    private final AdminAccessService adminAccessService;

    @GetMapping("/status")
    public AdminAccessStatusResponse getStatus() {

        return adminAccessService.getMyStatus();
    }

    @PostMapping("/request")
    public AdminAccessStatusResponse requestAccess(
            @Valid @RequestBody(required = false) AdminAccessRequestSubmission submission) {

        return adminAccessService.requestAdminAccess(
                submission == null
                        ? new AdminAccessRequestSubmission()
                        : submission);
    }
}
