import { CommonModule } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';

import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';

import { DashboardService } from '../../core/services/dashboard.service';
import { TransactionService } from '../../core/services/transaction.service';
import { SessionService } from '../../core/session/session.service';

import { Dashboard } from '../../shared/models/dashboard.model';
import { Transaction } from '../../shared/models/transaction.model';

import { StatCardComponent } from '../../shared/components/stat-card/stat-card.component';
import { ChartComponent } from '../../shared/components/chart/chart.component';
import { CardService } from '../../core/services/card.service';
import { MonthlySpending } from '../../shared/models/monthly-spending.model';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, MatCardModule, MatButtonModule, StatCardComponent, ChartComponent],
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
  ngOnInit(): void {
    this.loadDashboard();
    this.loadRecentTransactions();
    this.loadChart();
  }

  loadDashboard(): void {
    this.dashboardService.getDashboard().subscribe({
      next: (data) => this.dashboard.set(data),

      error: console.error,
    });
  }

  loadRecentTransactions(): void {
    this.transactionService.getMyTransactions().subscribe({
      next: (data) => this.transactions.set(data.slice(0, 5)),

      error: console.error,
    });
  }

  loadChart(): void {
    this.cardService.getMyCards().subscribe({
      next: (cards) => {
        if (!cards.length) {
          return;
        }

        const cardId = cards[0].id;

        const year = new Date().getFullYear();

        this.transactionService.getYearlySpending(cardId, year).subscribe({
          next: (response: MonthlySpending[]) => {
            this.months.set(response.map((m) => m.monthName.substring(0, 3)));

            this.monthlyData.set(response.map((m) => m.amount));
          },
        });
      },
    });
  }
}
