import { Component, OnInit, computed, inject, signal } from '@angular/core';

import { CommonModule } from '@angular/common';

import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { finalize } from 'rxjs';

import { DashboardService } from '../../../core/services/dashboard.service';
import { FraudAlertService } from '../../../core/services/fraud-alert.service';

import { Dashboard } from '../../../shared/models/dashboard.model';
import { FraudAlert } from '../../../shared/models/fraud-alert.model';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [CommonModule, MatCardModule, MatIconModule, MatButtonModule, MatProgressSpinnerModule],
  templateUrl: './admin-dashboard.component.html',
  styleUrl: './admin-dashboard.component.css',
})
export class AdminDashboardComponent implements OnInit {
  private dashboardService = inject(DashboardService);

  private fraudService = inject(FraudAlertService);

  loading = signal(true);

  fraudAlertsLoading = signal(true);

  pageLoading = computed(() => this.loading() || this.fraudAlertsLoading());

  dashboard = signal<Dashboard | null>(null);

  fraudAlerts = signal<FraudAlert[]>([]);

  pendingAlerts = computed(() => this.fraudAlerts().filter((a) => a.reviewStatus === 'PENDING'));

  approvedAlerts = computed(() => this.fraudAlerts().filter((a) => a.reviewStatus === 'APPROVED'));

  rejectedAlerts = computed(() => this.fraudAlerts().filter((a) => a.reviewStatus === 'REJECTED'));

  highRiskAlerts = computed(() =>
    this.fraudAlerts()
      .filter((a) => a.riskScore >= 80)
      .sort((a, b) => b.riskScore - a.riskScore)
      .slice(0, 5),
  );

  ngOnInit(): void {
    this.loadDashboard();

    this.loadFraudAlerts();
  }

  loadDashboard(): void {
    this.loading.set(true);

    this.dashboardService
      .getAdminDashboard()
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (response) => {
          this.dashboard.set(response);
        },

        error: (err) => {
          console.error(err);
        },
      });
  }

  loadFraudAlerts(): void {
    this.fraudAlertsLoading.set(true);

    this.fraudService
      .getAll()
      .pipe(finalize(() => this.fraudAlertsLoading.set(false)))
      .subscribe({
        next: (alerts) => {
          this.fraudAlerts.set(alerts);
        },

        error: console.error,
      });
  }

  riskClass(score: number): string {
    if (score >= 80) {
      return 'high';
    }

    if (score >= 50) {
      return 'medium';
    }

    return 'low';
  }
}
