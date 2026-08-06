import { CommonModule } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';

import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { finalize, of, switchMap } from 'rxjs';

import { DashboardService } from '../../core/services/dashboard.service';
import { TransactionService } from '../../core/services/transaction.service';
import { SessionService } from '../../core/session/session.service';

import { Dashboard } from '../../shared/models/dashboard.model';
import { Transaction } from '../../shared/models/transaction.model';

import { StatCardComponent } from '../../shared/components/stat-card/stat-card.component';
import { ChartComponent } from '../../shared/components/chart/chart.component';
import { CardService } from '../../core/services/card.service';
import { MonthlySpending } from '../../shared/models/monthly-spending.model';
import { UpcomingPayment } from '../../shared/models/card-statement.model';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [
    CommonModule,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatProgressSpinnerModule,
    StatCardComponent,
    ChartComponent,
  ],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.css',
})
export class DashboardComponent implements OnInit {
  session = inject(SessionService);

  private dashboardService = inject(DashboardService);
  private cardService = inject(CardService);
  private transactionService = inject(TransactionService);
  dashboard = signal<Dashboard | null>(null);
  transactions = signal<Transaction[]>([]);
  monthlyData = signal<number[]>([]);
  months = signal<string[]>([]);
  upcomingPayments = signal<UpcomingPayment[]>([]);
  statsLoading = signal(true);
  transactionsLoading = signal(true);
  chartLoading = signal(true);
  upcomingLoading = signal(true);

  ngOnInit(): void {
    this.loadDashboard();
    this.loadRecentTransactions();
    this.loadChart();
    this.loadUpcomingPayments();
  }

  loadDashboard(): void {
    this.statsLoading.set(true);

    this.dashboardService
      .getDashboard()
      .pipe(finalize(() => this.statsLoading.set(false)))
      .subscribe({
        next: (data) => this.dashboard.set(data),

        error: console.error,
      });
  }

  loadRecentTransactions(): void {
    this.transactionsLoading.set(true);

    this.transactionService
      .getMyTransactions()
      .pipe(finalize(() => this.transactionsLoading.set(false)))
      .subscribe({
        next: (data) => this.transactions.set(data.slice(0, 5)),

        error: console.error,
      });
  }

  loadChart(): void {
    this.chartLoading.set(true);

    const year = new Date().getFullYear();

    this.cardService
      .getMyCards()
      .pipe(
        switchMap((cards) => {
          if (!cards.length) {
            return of([] as MonthlySpending[]);
          }

          return this.transactionService.getYearlySpending(cards[0].id, year);
        }),
        finalize(() => this.chartLoading.set(false)),
      )
      .subscribe({
        next: (response: MonthlySpending[]) => {
          this.months.set(response.map((m) => m.monthName.substring(0, 3)));

          this.monthlyData.set(response.map((m) => m.amount));
        },

        error: console.error,
      });
  }

  loadUpcomingPayments(): void {
    this.upcomingLoading.set(true);

    this.cardService
      .getUpcomingPayments()
      .pipe(finalize(() => this.upcomingLoading.set(false)))
      .subscribe({
        next: (payments) => this.upcomingPayments.set(payments.slice(0, 5)),

        error: console.error,
      });
  }

  dueClass(payment: UpcomingPayment): string {
    if (payment.daysRemaining <= 0) {
      return 'due-red';
    }

    if (payment.daysRemaining <= 3) {
      return 'due-orange';
    }

    if (payment.daysRemaining <= 7) {
      return 'due-yellow';
    }

    return 'due-green';
  }
}
