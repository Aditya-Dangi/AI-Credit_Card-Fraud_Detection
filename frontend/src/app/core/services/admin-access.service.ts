import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

import { API } from '../config/api.config';

import {
  AdminAccessDecision,
  AdminAccessRequest,
  AdminAccessStatus,
  AdminAccessSubmission,
  AdminRequestStatus,
} from '../../shared/models/admin-access.model';

@Injectable({
  providedIn: 'root',
})
export class AdminAccessService {
  private http = inject(HttpClient);

  getMyStatus(): Observable<AdminAccessStatus> {
    return this.http.get<AdminAccessStatus>(`${API.ADMIN_ACCESS}/status`);
  }

  requestAccess(submission: AdminAccessSubmission): Observable<AdminAccessStatus> {
    return this.http.post<AdminAccessStatus>(`${API.ADMIN_ACCESS}/request`, submission);
  }

  listRequests(status?: AdminRequestStatus): Observable<AdminAccessRequest[]> {
    const params = status ? new HttpParams().set('status', status) : undefined;

    return this.http.get<AdminAccessRequest[]>(API.ADMIN_ACCESS_REQUESTS, { params });
  }

  approve(requestId: number, decision: AdminAccessDecision): Observable<AdminAccessRequest> {
    return this.http.post<AdminAccessRequest>(
      `${API.ADMIN_ACCESS_REQUESTS}/${requestId}/approve`,
      decision,
    );
  }

  reject(requestId: number, decision: AdminAccessDecision): Observable<AdminAccessRequest> {
    return this.http.post<AdminAccessRequest>(
      `${API.ADMIN_ACCESS_REQUESTS}/${requestId}/reject`,
      decision,
    );
  }

  revoke(userId: number, decision: AdminAccessDecision): Observable<AdminAccessRequest> {
    return this.http.post<AdminAccessRequest>(
      `${API.ADMIN_ACCESS_REQUESTS}/users/${userId}/revoke`,
      decision,
    );
  }
}
