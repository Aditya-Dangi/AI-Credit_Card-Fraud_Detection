export type AppRole = 'CUSTOMER' | 'ADMIN' | 'SUPER_ADMIN';

export type AdminRequestStatus = 'PENDING' | 'APPROVED' | 'REJECTED' | 'REVOKED';

export interface AdminAccessStatus {
  role: AppRole;
  administrator: boolean;
  requestStatus: AdminRequestStatus | null;
  requestedAt: string | null;
  reviewedAt: string | null;
  decisionNote: string | null;
  bootstrapAvailable: boolean;
  bootstrapTokenRequired: boolean;
  canRequest: boolean;
}

export interface AdminAccessRequest {
  id: number;
  userId: number;
  username: string;
  email: string;
  currentRole: AppRole;
  status: AdminRequestStatus;
  requestedAt: string;
  reviewedByUsername: string | null;
  reviewedAt: string | null;
  decisionNote: string | null;
  bootstrap: boolean;
}

export interface AdminAccessSubmission {
  reason?: string;
  bootstrapToken?: string;
}

export interface AdminAccessDecision {
  note?: string;
}
