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

import { PaymentDialogComponent } from './payment-dialog/payment-dialog.component';
import { MatSnackBar } from '@angular/material/snack-bar';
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

  cards = signal<Card[]>([]);

  payments = signal<Payment[]>([]);

  selectedCardId = signal<number | null>(null);

  selectedCard = computed(() => {
    return this.cards().find((c) => c.id === this.selectedCardId()) ?? null;
  });

  outstandingBalance = computed(() => {
    return this.selectedCard()?.currentBalance ?? 0;
  });

  availableCredit = computed(() => {
    return this.selectedCard()?.availableCredit ?? 0;
  });

  filteredPayments = computed(() => {
    if (!this.selectedCardId()) {
      return this.payments();
    }

    return this.payments().filter((payment) => payment.cardId === this.selectedCardId());
  });

  ngOnInit(): void {
    this.loadCards();

    this.loadPayments();
  }

  loadCards(): void {
    this.cardService.getMyCards().subscribe({
      next: (cards) => {
        this.cards.set(cards);
        if (cards.length > 0) {
          this.selectedCardId.set(cards[0].id);
        }
      },
    });
  }

  loadPayments(): void {
    this.loading.set(true);
    this.paymentService.getMyPayments().subscribe({
      next: (payments) => {
        this.payments.set(payments);
        this.loading.set(false);
      },
      error: (err) => {
        console.error(err);
        this.loading.set(false);
      },
    });
  }

  selectCard(cardId: number): void {
    this.selectedCardId.set(cardId);
  }

  makePayment(): void {
    const card = this.selectedCard();
    if (!card) {
      return;
    }

    const dialogRef = this.dialog.open(PaymentDialogComponent, {
      width: '500px',
      data: card,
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
