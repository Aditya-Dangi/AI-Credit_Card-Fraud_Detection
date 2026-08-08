import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs';

import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar } from '@angular/material/snack-bar';

import { AdminAccessService } from '../../../core/services/admin-access.service';
import { SessionService } from '../../../core/session/session.service';
import { AdminAccessStatus } from '../../../shared/models/admin-access.model';

@Component({
  selector: 'app-admin-access',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatFormFieldModule,
    MatInputModule,
    MatProgressSpinnerModule,
  ],
  templateUrl: './admin-access.component.html',
  styleUrl: './admin-access.component.css',
})
export class AdminAccessComponent implements OnInit {
  private adminAccessService = inject(AdminAccessService);

  private session = inject(SessionService);

  private snackBar = inject(MatSnackBar);

  loading = signal(true);

  submitting = signal(false);

  status = signal<AdminAccessStatus | null>(null);

  reason = '';

  bootstrapToken = '';

  ngOnInit(): void {
    this.loadStatus();
  }

  loadStatus(): void {
    this.loading.set(true);

    this.adminAccessService
      .getMyStatus()
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (status) => {
          this.status.set(status);
        },

        error: (err) => {
          this.snackBar.open(
            err.error?.message ?? 'Could not load administrator access status',
            'Close',
            { duration: 3500 },
          );
        },
      });
  }

  submit(): void {
    this.submitting.set(true);

    this.adminAccessService
      .requestAccess({
        reason: this.reason?.trim() || undefined,
        bootstrapToken: this.bootstrapToken?.trim() || undefined,
      })
      .pipe(finalize(() => this.submitting.set(false)))
      .subscribe({
        next: (status) => {
          this.status.set(status);

          this.reason = '';

          this.bootstrapToken = '';

          // The role may have just changed (bootstrap), so refresh the cached session.
          this.session.refresh().subscribe({ error: () => {} });

          this.snackBar.open(
            status.administrator
              ? 'You are now the super administrator'
              : 'Request submitted and awaiting approval',
            'Close',
            { duration: 4000 },
          );
        },

        error: (err) => {
          this.snackBar.open(err.error?.message ?? 'Request failed', 'Close', {
            duration: 4000,
          });
        },
      });
  }

  statusLabel(): string {
    const current = this.status();

    if (!current) {
      return '';
    }

    if (current.role === 'SUPER_ADMIN') {
      return 'Super Administrator';
    }

    if (current.role === 'ADMIN') {
      return 'Administrator';
    }

    switch (current.requestStatus) {
      case 'PENDING':
        return 'Awaiting approval';
      case 'REJECTED':
        return 'Request declined';
      case 'REVOKED':
        return 'Access revoked';
      default:
        return 'Customer';
    }
  }

  statusClass(): string {
    const current = this.status();

    if (!current) {
      return '';
    }

    if (current.administrator) {
      return 'badge approved';
    }

    switch (current.requestStatus) {
      case 'PENDING':
        return 'badge pending';
      case 'REJECTED':
      case 'REVOKED':
        return 'badge rejected';
      default:
        return 'badge neutral';
    }
  }
}
