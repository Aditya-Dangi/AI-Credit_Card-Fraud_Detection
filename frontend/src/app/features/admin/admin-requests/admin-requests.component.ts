import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { finalize } from 'rxjs';

import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatTabsModule } from '@angular/material/tabs';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatTooltipModule } from '@angular/material/tooltip';

import { AdminAccessService } from '../../../core/services/admin-access.service';
import { SessionService } from '../../../core/session/session.service';
import { AdminAccessRequest } from '../../../shared/models/admin-access.model';

@Component({
  selector: 'app-admin-requests',
  standalone: true,
  imports: [
    CommonModule,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatTabsModule,
    MatProgressSpinnerModule,
    MatTooltipModule,
  ],
  templateUrl: './admin-requests.component.html',
  styleUrl: './admin-requests.component.css',
})
export class AdminRequestsComponent implements OnInit {
  private adminAccessService = inject(AdminAccessService);

  private session = inject(SessionService);

  private snackBar = inject(MatSnackBar);

  loading = signal(true);

  /** Id of the request currently being acted on, so only its buttons spin. */
  busyId = signal<number | null>(null);

  requests = signal<AdminAccessRequest[]>([]);

  currentEmail = this.session.getCurrentUser()?.email ?? '';

  pending = computed(() => this.requests().filter((r) => r.status === 'PENDING'));

  administrators = computed(() =>
    this.requests().filter((r) => r.status === 'APPROVED' && r.currentRole !== 'CUSTOMER'),
  );

  history = computed(() =>
    this.requests().filter((r) => r.status === 'REJECTED' || r.status === 'REVOKED'),
  );

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading.set(true);

    this.adminAccessService
      .listRequests()
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (requests) => this.requests.set(requests),

        error: (err) =>
          this.snackBar.open(err.error?.message ?? 'Could not load requests', 'Close', {
            duration: 3500,
          }),
      });
  }

  approve(request: AdminAccessRequest): void {
    this.act(request.id, this.adminAccessService.approve(request.id, {}), `${request.username} approved`);
  }

  reject(request: AdminAccessRequest): void {
    this.act(request.id, this.adminAccessService.reject(request.id, {}), `${request.username} declined`);
  }

  revoke(request: AdminAccessRequest): void {
    this.act(
      request.id,
      this.adminAccessService.revoke(request.userId, {}),
      `Admin access revoked for ${request.username}`,
    );
  }

  /** Self-approval is blocked by the server; hide the buttons so it is not offered. */
  isSelf(request: AdminAccessRequest): boolean {
    return request.email === this.currentEmail;
  }

  canRevoke(request: AdminAccessRequest): boolean {
    if (this.isSelf(request)) {
      return false;
    }

    return request.currentRole !== 'SUPER_ADMIN' || this.session.isSuperAdmin();
  }

  private act(id: number, call: ReturnType<AdminAccessService['approve']>, success: string): void {
    this.busyId.set(id);

    call.pipe(finalize(() => this.busyId.set(null))).subscribe({
      next: () => {
        this.snackBar.open(success, 'Close', { duration: 3000 });

        this.load();
      },

      error: (err) =>
        this.snackBar.open(err.error?.message ?? 'Action failed', 'Close', {
          duration: 4000,
        }),
    });
  }
}
