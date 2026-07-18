import { Component, OnInit, computed, inject, signal } from '@angular/core';

import { CommonModule } from '@angular/common';

import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatDividerModule } from '@angular/material/divider';
import { FraudAlertService } from '../../core/services/fraud-alert.service';
import { FraudAlert } from '../../shared/models/fraud-alert.model';

import { FraudDialogComponent } from './fraud-dialog/fraud-dialog.component';

@Component({
  selector: 'app-fraud-alerts',
  standalone: true,
  imports: [
    CommonModule,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatDialogModule,
    MatSnackBarModule,
    MatProgressSpinnerModule,
    MatProgressBarModule,
    MatDividerModule,
  ],
  templateUrl: './fraud-alerts.component.html',
  styleUrl: './fraud-alerts.component.css',
})
export class FraudAlertsComponent implements OnInit {
  private fraudService = inject(FraudAlertService);

  private dialog = inject(MatDialog);

  private snackBar = inject(MatSnackBar);

  loading = signal(true);

  alerts = signal<FraudAlert[]>([]);

  pendingCount = computed(() => this.alerts().filter((a) => a.reviewStatus === 'PENDING').length);

  approvedCount = computed(() => this.alerts().filter((a) => a.reviewStatus === 'APPROVED').length);

  rejectedCount = computed(() => this.alerts().filter((a) => a.reviewStatus === 'REJECTED').length);

  ngOnInit(): void {
    this.loadAlerts();
  }

  loadAlerts(): void {
    this.loading.set(true);

    this.fraudService.getAll().subscribe({
      next: (response) => {
        this.alerts.set(response);

        this.loading.set(false);
      },

      error: (err) => {
        console.error(err);

        this.loading.set(false);
      },
    });
  }

  approve(alert: FraudAlert): void {
    this.fraudService.approve(alert.id).subscribe({
      next: (updated) => {
        this.updateAlert(updated);

        this.snackBar.open('Alert Approved', 'Close', { duration: 2500 });
      },
    });
  }

  reject(alert: FraudAlert): void {
    this.fraudService.reject(alert.id).subscribe({
      next: (updated) => {
        this.updateAlert(updated);

        this.snackBar.open('Card Blocked', 'Close', { duration: 2500 });
      },
    });
  }

  private updateAlert(updated: FraudAlert): void {
    this.alerts.update((list) => list.map((item) => (item.id === updated.id ? updated : item)));
  }

  view(alert: FraudAlert): void {
    this.dialog.open(
      FraudDialogComponent,

      {
        width: '800px',

        data: alert,
      },
    );
  }

  chip(status: string): string {
    switch (status) {
      case 'APPROVED':
        return 'approved';

      case 'REJECTED':
        return 'rejected';

      default:
        return 'pending';
    }
  }

  risk(level: string): string {
    switch (level) {
      case 'HIGH':
        return 'high';

      case 'MEDIUM':
        return 'medium';

      default:
        return 'low';
    }
  }
}
