package com.bank.frauddetection.service.impl;

import com.bank.frauddetection.dto.request.AdminAccessDecisionRequest;
import com.bank.frauddetection.dto.request.AdminAccessRequestSubmission;
import com.bank.frauddetection.dto.response.AdminAccessRequestResponse;
import com.bank.frauddetection.dto.response.AdminAccessStatusResponse;
import com.bank.frauddetection.entity.AdminAccessRequest;
import com.bank.frauddetection.entity.AdminRequestStatus;
import com.bank.frauddetection.entity.NotificationType;
import com.bank.frauddetection.entity.Role;
import com.bank.frauddetection.entity.User;
import com.bank.frauddetection.exception.AdminAccessConflictException;
import com.bank.frauddetection.exception.ForbiddenOperationException;
import com.bank.frauddetection.exception.InvalidAdminOperationException;
import com.bank.frauddetection.exception.UserNotFoundException;
import com.bank.frauddetection.repository.AdminAccessRequestRepository;
import com.bank.frauddetection.repository.UserRepository;
import com.bank.frauddetection.service.AdminAccessService;
import com.bank.frauddetection.service.NotificationService;
import com.bank.frauddetection.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminAccessServiceImpl implements AdminAccessService {

    private static final List<Role> ADMIN_ROLES =
            List.of(Role.ADMIN, Role.SUPER_ADMIN);

    private final AdminAccessRequestRepository requestRepository;

    private final UserRepository userRepository;

    private final UserService userService;

    private final NotificationService notificationService;

    /**
     * Optional shared secret required to claim the first administrator. Empty by default,
     * in which case the first authenticated requester wins the bootstrap.
     */
    @Value("${admin.bootstrap-token:}")
    private String bootstrapToken;

    // ------------------------------------------------------------------
    // Self-service
    // ------------------------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public AdminAccessStatusResponse getMyStatus() {

        return buildStatus(userService.getCurrentUser());
    }

    @Override
    @Transactional
    public AdminAccessStatusResponse requestAdminAccess(
            AdminAccessRequestSubmission submission) {

        User current = userService.getCurrentUser();

        if (current.getRole().isAdministrator()) {

            throw new AdminAccessConflictException(
                    "You already have administrator access");
        }

        if (requestRepository.existsByUserIdAndStatus(
                current.getId(),
                AdminRequestStatus.PENDING)) {

            throw new AdminAccessConflictException(
                    "You already have a pending administrator access request");
        }

        if (isBootstrapAvailable()) {

            return bootstrapFirstAdministrator(current, submission);
        }

        AdminAccessRequest request =
                AdminAccessRequest.builder()
                        .user(current)
                        .status(AdminRequestStatus.PENDING)
                        .requestedAt(LocalDateTime.now())
                        .decisionNote(trimToNull(submission.getReason()))
                        .bootstrap(false)
                        .build();

        try {
            requestRepository.saveAndFlush(request);

        } catch (DataIntegrityViolationException ex) {

            // Lost a race against a concurrent request from the same account.
            throw new AdminAccessConflictException(
                    "You already have a pending administrator access request");
        }

        notifyAdministrators(current);

        return buildStatus(current);
    }

    /**
     * Grants the very first administrator. The partial unique index on
     * {@code bootstrap = TRUE} is the real guarantee that this can only ever succeed once,
     * even under concurrency; the pre-check is just for a friendly error.
     */
    private AdminAccessStatusResponse bootstrapFirstAdministrator(
            User current,
            AdminAccessRequestSubmission submission) {

        if (StringUtils.hasText(bootstrapToken)
                && !constantTimeEquals(
                bootstrapToken,
                submission.getBootstrapToken())) {

            log.warn("Rejected admin bootstrap attempt with invalid token by userId={}",
                    current.getId());

            throw new ForbiddenOperationException(
                    "Invalid bootstrap token");
        }

        LocalDateTime now = LocalDateTime.now();

        AdminAccessRequest request =
                AdminAccessRequest.builder()
                        .user(current)
                        .status(AdminRequestStatus.APPROVED)
                        .requestedAt(now)
                        .reviewedBy(current)
                        .reviewedAt(now)
                        .decisionNote(
                                "Initial super administrator created by one-time bootstrap")
                        .bootstrap(true)
                        .build();

        try {
            requestRepository.saveAndFlush(request);

        } catch (DataIntegrityViolationException ex) {

            log.warn("Concurrent admin bootstrap attempt rejected for userId={}",
                    current.getId());

            throw new AdminAccessConflictException(
                    "Administrator bootstrap has already been completed. "
                            + "Please submit a normal request for approval.");
        }

        current.setRole(Role.SUPER_ADMIN);

        userRepository.save(current);

        log.info("Admin bootstrap completed: userId={} promoted to SUPER_ADMIN",
                current.getId());

        notificationService.createNotification(
                current,
                "Super administrator access granted",
                "You are the initial super administrator for this system. "
                        + "Administrator bootstrap is now permanently closed; "
                        + "all further administrators must be approved by you.",
                NotificationType.ADMIN_ACCESS_APPROVED);

        return buildStatus(current);
    }

    // ------------------------------------------------------------------
    // Administrator review
    // ------------------------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public List<AdminAccessRequestResponse> listRequests(AdminRequestStatus status) {

        List<AdminAccessRequest> requests =
                status == null
                        ? requestRepository.findAllByOrderByRequestedAtDesc()
                        : requestRepository.findByStatusOrderByRequestedAtDesc(status);

        return requests.stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public AdminAccessRequestResponse approve(
            Long requestId,
            AdminAccessDecisionRequest decision) {

        User reviewer = userService.getCurrentUser();

        AdminAccessRequest request = lockPendingRequest(requestId);

        User target = request.getUser();

        if (target.getId().equals(reviewer.getId())) {

            throw new ForbiddenOperationException(
                    "You cannot approve your own administrator access request");
        }

        LocalDateTime now = LocalDateTime.now();

        request.setStatus(AdminRequestStatus.APPROVED);
        request.setReviewedBy(reviewer);
        request.setReviewedAt(now);
        request.setDecisionNote(trimToNull(decision.getNote()));

        target.setRole(Role.ADMIN);

        userRepository.save(target);
        requestRepository.save(request);

        log.info("Admin access approved: requestId={} targetUserId={} reviewerId={}",
                requestId, target.getId(), reviewer.getId());

        notificationService.createNotification(
                target,
                "Administrator access approved",
                "Your request for administrator access was approved by "
                        + reviewer.getUsername() + ".",
                NotificationType.ADMIN_ACCESS_APPROVED);

        return toResponse(request);
    }

    @Override
    @Transactional
    public AdminAccessRequestResponse reject(
            Long requestId,
            AdminAccessDecisionRequest decision) {

        User reviewer = userService.getCurrentUser();

        AdminAccessRequest request = lockPendingRequest(requestId);

        User target = request.getUser();

        if (target.getId().equals(reviewer.getId())) {

            throw new ForbiddenOperationException(
                    "You cannot decide your own administrator access request");
        }

        LocalDateTime now = LocalDateTime.now();

        request.setStatus(AdminRequestStatus.REJECTED);
        request.setReviewedBy(reviewer);
        request.setReviewedAt(now);
        request.setDecisionNote(trimToNull(decision.getNote()));

        requestRepository.save(request);

        log.info("Admin access rejected: requestId={} targetUserId={} reviewerId={}",
                requestId, target.getId(), reviewer.getId());

        notificationService.createNotification(
                target,
                "Administrator access declined",
                "Your request for administrator access was declined."
                        + (request.getDecisionNote() == null
                        ? ""
                        : " Reason: " + request.getDecisionNote()),
                NotificationType.ADMIN_ACCESS_REJECTED);

        return toResponse(request);
    }

    @Override
    @Transactional
    public AdminAccessRequestResponse revoke(
            Long userId,
            AdminAccessDecisionRequest decision) {

        User reviewer = userService.getCurrentUser();

        User target = userRepository.findById(userId)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found"));

        if (target.getId().equals(reviewer.getId())) {

            throw new ForbiddenOperationException(
                    "You cannot revoke your own administrator access");
        }

        if (!target.getRole().isAdministrator()) {

            throw new InvalidAdminOperationException(
                    "User is not an administrator");
        }

        if (target.getRole() == Role.SUPER_ADMIN
                && reviewer.getRole() != Role.SUPER_ADMIN) {

            throw new ForbiddenOperationException(
                    "Only a super administrator can revoke another super administrator");
        }

        if (userRepository.countByRoleIn(ADMIN_ROLES) <= 1) {

            throw new InvalidAdminOperationException(
                    "Cannot revoke the last remaining administrator");
        }

        LocalDateTime now = LocalDateTime.now();

        target.setRole(Role.CUSTOMER);

        userRepository.save(target);

        AdminAccessRequest record =
                requestRepository
                        .findFirstByUserIdAndStatusOrderByReviewedAtDescIdDesc(
                                target.getId(),
                                AdminRequestStatus.APPROVED)
                        .orElseGet(() ->
                                AdminAccessRequest.builder()
                                        .user(target)
                                        .requestedAt(now)
                                        .bootstrap(false)
                                        .build());

        record.setStatus(AdminRequestStatus.REVOKED);
        record.setReviewedBy(reviewer);
        record.setReviewedAt(now);
        record.setDecisionNote(trimToNull(decision.getNote()));

        requestRepository.save(record);

        log.info("Admin access revoked: targetUserId={} reviewerId={}",
                target.getId(), reviewer.getId());

        notificationService.createNotification(
                target,
                "Administrator access revoked",
                "Your administrator access has been revoked."
                        + (record.getDecisionNote() == null
                        ? ""
                        : " Reason: " + record.getDecisionNote()),
                NotificationType.ADMIN_ACCESS_REVOKED);

        return toResponse(record);
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private AdminAccessRequest lockPendingRequest(Long requestId) {

        AdminAccessRequest request =
                requestRepository.findByIdForUpdate(requestId)
                        .orElseThrow(() ->
                                new InvalidAdminOperationException(
                                        "Administrator access request not found"));

        if (request.getStatus() != AdminRequestStatus.PENDING) {

            throw new InvalidAdminOperationException(
                    "This request has already been "
                            + request.getStatus().name().toLowerCase());
        }

        return request;
    }

    private boolean isBootstrapAvailable() {

        return !requestRepository.existsByBootstrapTrue()
                && userRepository.countByRoleIn(ADMIN_ROLES) == 0;
    }

    private void notifyAdministrators(User requester) {

        List<User> administrators =
                userRepository.findByRoleInOrderByIdAsc(ADMIN_ROLES);

        for (User administrator : administrators) {

            notificationService.createNotification(
                    administrator,
                    "Administrator access requested",
                    requester.getUsername()
                            + " (" + requester.getEmail() + ") "
                            + "has requested administrator access and is awaiting review.",
                    NotificationType.ADMIN_ACCESS_REQUESTED);
        }
    }

    private AdminAccessStatusResponse buildStatus(User user) {

        Optional<AdminAccessRequest> latest =
                requestRepository
                        .findFirstByUserIdOrderByRequestedAtDescIdDesc(user.getId());

        boolean bootstrapAvailable = isBootstrapAvailable();

        boolean pending = latest
                .map(r -> r.getStatus() == AdminRequestStatus.PENDING)
                .orElse(false);

        return AdminAccessStatusResponse.builder()
                .role(user.getRole())
                .administrator(user.getRole().isAdministrator())
                .requestStatus(latest.map(AdminAccessRequest::getStatus).orElse(null))
                .requestedAt(latest.map(AdminAccessRequest::getRequestedAt).orElse(null))
                .reviewedAt(latest.map(AdminAccessRequest::getReviewedAt).orElse(null))
                .decisionNote(latest.map(AdminAccessRequest::getDecisionNote).orElse(null))
                .bootstrapAvailable(bootstrapAvailable)
                .bootstrapTokenRequired(
                        bootstrapAvailable && StringUtils.hasText(bootstrapToken))
                .canRequest(!user.getRole().isAdministrator() && !pending)
                .build();
    }

    private AdminAccessRequestResponse toResponse(AdminAccessRequest request) {

        User target = request.getUser();

        return AdminAccessRequestResponse.builder()
                .id(request.getId())
                .userId(target.getId())
                .username(target.getUsername())
                .email(target.getEmail())
                .currentRole(target.getRole())
                .status(request.getStatus())
                .requestedAt(request.getRequestedAt())
                .reviewedByUsername(
                        request.getReviewedBy() == null
                                ? null
                                : request.getReviewedBy().getUsername())
                .reviewedAt(request.getReviewedAt())
                .decisionNote(request.getDecisionNote())
                .bootstrap(request.isBootstrap())
                .build();
    }

    private static String trimToNull(String value) {

        if (value == null) {
            return null;
        }

        String trimmed = value.trim();

        return trimmed.isEmpty() ? null : trimmed;
    }

    private static boolean constantTimeEquals(String expected, String provided) {

        if (provided == null) {
            return false;
        }

        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                provided.getBytes(StandardCharsets.UTF_8));
    }
}
