package com.bank.frauddetection.controller;

import com.bank.frauddetection.dto.request.AdminAccessDecisionRequest;
import com.bank.frauddetection.dto.response.AdminAccessRequestResponse;
import com.bank.frauddetection.entity.AdminRequestStatus;
import com.bank.frauddetection.security.authz.RequireAdmin;
import com.bank.frauddetection.service.AdminAccessService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Administrator-only review of access requests. Sits under /api/admin/** so it is
 * covered by the URL-level rule in SecurityConfig in addition to {@link RequireAdmin}.
 */
@RestController
@RequestMapping("/api/admin/access-requests")
@RequiredArgsConstructor
@RequireAdmin
public class AdminAccessManagementController {

    private final AdminAccessService adminAccessService;

    @GetMapping
    public List<AdminAccessRequestResponse> list(
            @RequestParam(required = false) AdminRequestStatus status) {

        return adminAccessService.listRequests(status);
    }

    @PostMapping("/{requestId}/approve")
    public AdminAccessRequestResponse approve(
            @PathVariable Long requestId,
            @Valid @RequestBody(required = false) AdminAccessDecisionRequest decision) {

        return adminAccessService.approve(requestId, orEmpty(decision));
    }

    @PostMapping("/{requestId}/reject")
    public AdminAccessRequestResponse reject(
            @PathVariable Long requestId,
            @Valid @RequestBody(required = false) AdminAccessDecisionRequest decision) {

        return adminAccessService.reject(requestId, orEmpty(decision));
    }

    @PostMapping("/users/{userId}/revoke")
    public AdminAccessRequestResponse revoke(
            @PathVariable Long userId,
            @Valid @RequestBody(required = false) AdminAccessDecisionRequest decision) {

        return adminAccessService.revoke(userId, orEmpty(decision));
    }

    private static AdminAccessDecisionRequest orEmpty(AdminAccessDecisionRequest decision) {

        return decision == null ? new AdminAccessDecisionRequest() : decision;
    }
}
