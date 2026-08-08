package com.bank.frauddetection.service;

import com.bank.frauddetection.dto.request.AdminAccessDecisionRequest;
import com.bank.frauddetection.dto.request.AdminAccessRequestSubmission;
import com.bank.frauddetection.dto.response.AdminAccessRequestResponse;
import com.bank.frauddetection.dto.response.AdminAccessStatusResponse;
import com.bank.frauddetection.entity.AdminRequestStatus;

import java.util.List;

public interface AdminAccessService {

    AdminAccessStatusResponse getMyStatus();

    AdminAccessStatusResponse requestAdminAccess(AdminAccessRequestSubmission submission);

    List<AdminAccessRequestResponse> listRequests(AdminRequestStatus status);

    AdminAccessRequestResponse approve(Long requestId, AdminAccessDecisionRequest decision);

    AdminAccessRequestResponse reject(Long requestId, AdminAccessDecisionRequest decision);

    AdminAccessRequestResponse revoke(Long userId, AdminAccessDecisionRequest decision);
}
