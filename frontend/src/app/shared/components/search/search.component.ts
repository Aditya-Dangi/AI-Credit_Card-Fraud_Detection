import { Component, ElementRef, HostListener, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { Subject, debounceTime, distinctUntilChanged, forkJoin, of } from 'rxjs';
import { catchError } from 'rxjs/operators';

import { SessionService } from '../../../core/session/session.service';
import { CardService } from '../../../core/services/card.service';
import { TransactionService } from '../../../core/services/transaction.service';
import { PaymentService } from '../../../core/services/payment.service';
import { NotificationService } from '../../../core/services/notifications.service';
import { FraudAlertService } from '../../../core/services/fraud-alert.service';
import { AdminAccessService } from '../../../core/services/admin-access.service';

interface SearchResult {
  icon: string;
  title: string;
  subtitle: string;
  route: string[];
}

@Component({
  selector: 'app-search',
  standalone: true,
  imports: [CommonModule, FormsModule, MatIconModule],
  templateUrl: './search.component.html',
  styleUrl: './search.component.css',
})
export class SearchComponent {
  private session = inject(SessionService);
  private cardService = inject(CardService);
  private transactionService = inject(TransactionService);
  private paymentService = inject(PaymentService);
  private notificationService = inject(NotificationService);
  private fraudAlertService = inject(FraudAlertService);
  private adminAccessService = inject(AdminAccessService);
  private router = inject(Router);
  private host = inject(ElementRef);

  query = '';
  open = signal(false);
  loading = signal(false);
  results = signal<SearchResult[]>([]);

  private input$ = new Subject<string>();

  constructor() {
    this.input$
      .pipe(debounceTime(300), distinctUntilChanged())
      .subscribe((term) => this.runSearch(term));
  }

  onInput(term: string): void {
    this.query = term;

    if (term.trim().length < 2) {
      this.results.set([]);
      this.loading.set(false);
      this.open.set(term.trim().length > 0);
      return;
    }

    this.loading.set(true);
    this.open.set(true);
    this.input$.next(term.trim().toLowerCase());
  }

  @HostListener('document:click', ['$event'])
  onDocumentClick(event: MouseEvent): void {
    if (!this.host.nativeElement.contains(event.target)) {
      this.open.set(false);
    }
  }

  select(result: SearchResult): void {
    this.open.set(false);
    this.query = '';
    this.results.set([]);
    this.router.navigate(result.route);
  }

  clear(): void {
    this.query = '';
    this.results.set([]);
    this.open.set(false);
  }

  private runSearch(term: string): void {
    const isAdmin = ['ADMIN', 'SUPER_ADMIN'].includes(this.session.getCurrentUser()?.role ?? '');

    forkJoin({
      cards: this.cardService.getMyCards().pipe(catchError(() => of([]))),
      transactions: this.transactionService.getMyTransactions().pipe(catchError(() => of([]))),
      payments: this.paymentService.getMyPayments().pipe(catchError(() => of([]))),
      notifications: this.notificationService.getNotifications().pipe(catchError(() => of([]))),
      fraudAlerts: this.fraudAlertService.getMyPending().pipe(catchError(() => of([]))),
      adminRequests: isAdmin
        ? this.adminAccessService.listRequests().pipe(catchError(() => of([])))
        : of([]),
    }).subscribe(({ cards, transactions, payments, notifications, fraudAlerts, adminRequests }) => {
      const results: SearchResult[] = [];

      for (const card of cards) {
        const last4 = card.cardNumber.slice(-4);

        if (`${card.cardType} ${card.holderName} ${last4}`.toLowerCase().includes(term)) {
          results.push({
            icon: 'credit_card',
            title: `${card.cardType} •••• ${last4}`,
            subtitle: card.holderName,
            route: ['/cards'],
          });
        }
      }

      for (const tx of transactions) {
        if (`${tx.merchantName} ${tx.country} ${tx.status}`.toLowerCase().includes(term)) {
          results.push({
            icon: 'receipt_long',
            title: tx.merchantName,
            subtitle: `₹${tx.amount} · ${tx.status}`,
            route: ['/transactions'],
          });
        }
      }

      for (const payment of payments) {
        if (`payment ${payment.amount}`.toLowerCase().includes(term)) {
          results.push({
            icon: 'payments',
            title: `Payment ₹${payment.amount}`,
            subtitle: new Date(payment.paymentTime).toLocaleDateString(),
            route: ['/payments'],
          });
        }
      }

      for (const notification of notifications) {
        if (`${notification.title} ${notification.message}`.toLowerCase().includes(term)) {
          results.push({
            icon: 'notifications',
            title: notification.title,
            subtitle: notification.message,
            route: ['/notifications'],
          });
        }
      }

      for (const alert of fraudAlerts) {
        if (`${alert.fraudReason} ${alert.aiRiskLevel}`.toLowerCase().includes(term)) {
          results.push({
            icon: 'warning',
            title: alert.fraudReason,
            subtitle: `Risk ${alert.riskScore}`,
            route: ['/fraud-alerts'],
          });
        }
      }

      for (const request of adminRequests) {
        if (`${request.username} ${request.email} ${request.status}`.toLowerCase().includes(term)) {
          results.push({
            icon: 'manage_accounts',
            title: request.username,
            subtitle: request.status,
            route: ['/admin/requests'],
          });
        }
      }

      this.results.set(results.slice(0, 8));
      this.loading.set(false);
    });
  }
}
