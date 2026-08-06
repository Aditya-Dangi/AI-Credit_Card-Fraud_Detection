import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';

import { PaymentService } from '../../core/services/payment.service';
import { CardService } from '../../core/services/card.service';

import { Payment } from '../../shared/models/payment.model';
import { Card } from '../../shared/models/card.model';
import { NextDue } from '../../shared/models/card-statement.model';

import { PaymentDialogComponent } from './payment-dialog/payment-dialog.component';
import { MatSnackBar } from '@angular/material/snack-bar';
import { Observable, finalize } from 'rxjs';
@Component({
  selector: 'app-payments',
  standalone: true,
  imports: [
    CommonModule,
    MatCardModule,
    MatButtonModule,
    MatDialogModule,
    MatIconModule,
    MatProgressSpinnerModule,
  ],
  templateUrl: './payments.component.html',
  styleUrl: './payments.component.css',
})
export class PaymentsComponent implements OnInit {
  private paymentService = inject(PaymentService);

  private cardService = inject(CardService);

  private dialog = inject(MatDialog);
  private snackBar = inject(MatSnackBar)
  loading = signal(true);

  cardsLoading = signal(true);

  pageLoading = computed(() => this.loading() || this.cardsLoading());

  nextDueLoading = signal(false);

  paymentAction = signal<'minimum' | 'full' | null>(null);

  cards = signal<Card[]>([]);

  payments = signal<Payment[]>([]);

  selectedCardId = signal<number | null>(null);
  nextDue = signal<NextDue | null>(null);

  selectedCard = computed(() => {
    return this.cards().find((c) => c.id === this.selectedCardId()) ?? null;
  });

  outstandingBalance = computed(() => {
    return this.selectedCard()?.currentBalance ?? 0;
  });

  availableCredit = computed(() => {
    return this.selectedCard()?.availableCredit ?? 0;
  });

  statementBalance = computed(() => {
    return this.nextDue()?.outstandingBalance ?? this.outstandingBalance();
  });

  minimumDue = computed(() => {
    return this.nextDue()?.minimumDue ?? this.selectedCard()?.minimumAmountDue ?? 0;
  });

  recommendedPayment = computed(() => {
    return this.nextDue()?.recommendedPayment ?? this.minimumDue();
  });

  filteredPayments = computed(() => {
    if (!this.selectedCardId()) {
      return this.payments();
    }

    return this.payments().filter((payment) => payment.cardId === this.selectedCardId());
  });

  ngOnInit(): void {
    this.loadCards(true);

    this.loadPayments();
  }

  loadCards(showLoader = false): void {
    if (showLoader) {
      this.cardsLoading.set(true);
    }

    this.cardService
      .getMyCards()
      .pipe(finalize(() => {
        if (showLoader) {
          this.cardsLoading.set(false);
        }
      }))
      .subscribe({
      next: (cards) => {
        this.cards.set(cards);
        if (cards.length > 0) {
          this.selectedCardId.set(cards[0].id);
          this.loadNextDue(cards[0].id);
        }
      },
    });
  }

  loadPayments(): void {
    this.loading.set(true);

    this.paymentService
      .getMyPayments()
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
      next: (payments) => {
        this.payments.set(payments);
      },
      error: (err) => {
        console.error(err);
      },
    });
  }

  selectCard(cardId: number): void {
    this.selectedCardId.set(cardId);
    this.loadNextDue(cardId);
  }

  loadNextDue(cardId: number): void {
    this.nextDueLoading.set(true);

    this.cardService
      .getNextDue(cardId)
      .pipe(finalize(() => this.nextDueLoading.set(false)))
      .subscribe({
      next: (nextDue) => this.nextDue.set(nextDue),

      error: console.error,
    });
  }

  makePayment(): void {
    const card = this.selectedCard();
    if (!card) {
      return;
    }

    const dialogRef = this.dialog.open(PaymentDialogComponent, {
      width: '500px',
      data: {
        card,
        nextDue: this.nextDue(),
      },
    });

    dialogRef.afterClosed().subscribe((result) => {
      if (result) {
        this.loadCards();
        this.loadPayments();

        this.snackBar.open('Payment successful 💰', 'Close', {
          duration: 3000,
        });
      }
    });
  }

  payMinimum(): void {
    const card = this.selectedCard();
    if (!card) {
      return;
    }

    this.runPaymentAction(
      'minimum',
      this.paymentService.payMinimum(card.id),
      'Minimum payment successful',
    );
  }

  payFull(): void {
    const card = this.selectedCard();
    if (!card) {
      return;
    }

    this.runPaymentAction('full', this.paymentService.payFull(card.id), 'Full payment successful');
  }

  private runPaymentAction(
    action: 'minimum' | 'full',
    request: Observable<Payment>,
    successMessage: string,
  ): void {
    this.paymentAction.set(action);

    request.pipe(finalize(() => this.paymentAction.set(null))).subscribe({
      next: () => this.afterPayment(successMessage),

      error: () => this.snackBar.open('Payment failed', 'Close', { duration: 3000 }),
    });
  }

  private afterPayment(message: string): void {
    const cardId = this.selectedCardId();
    this.loadCards();
    this.loadPayments();
    if (cardId) {
      this.loadNextDue(cardId);
    }

    this.snackBar.open(message, 'Close', {
      duration: 3000,
    });
  }

  exportCsv(): void {
    const rows = this.filteredPayments();

    const csv = [
      ['Card', 'Amount', 'Remaining Balance', 'Available Credit', 'Payment Time'],

      ...rows.map((payment) => [
        payment.cardId,

        payment.amount,

        payment.remainingBalance,

        payment.availableCredit,

        payment.paymentTime,
      ]),
    ];

    const csvContent = csv

      .map((row) => row.join(','))

      .join('\n');

    const blob = new Blob(
      [csvContent],

      {
        type: 'text/csv',
      },
    );

    const url = URL.createObjectURL(blob);

    const a = document.createElement('a');

    a.href = url;

    a.download = 'payments.csv';

    a.click();

    URL.revokeObjectURL(url);
  }
}
