import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';

import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { finalize } from 'rxjs';

import { Card } from '../../../shared/models/card.model';
import { NextDue } from '../../../shared/models/card-statement.model';
import { PaymentService } from '../../../core/services/payment.service';

interface PaymentDialogData {
  card: Card;
  nextDue: NextDue | null;
}

@Component({
  selector: 'app-payment-dialog',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    MatDialogModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    MatProgressSpinnerModule,
    MatSnackBarModule,
  ],
  templateUrl: './payment-dialog.component.html',
  styleUrl: './payment-dialog.component.css',
})
export class PaymentDialogComponent {
  data = inject<PaymentDialogData>(MAT_DIALOG_DATA);

  card = this.data.card;

  nextDue = this.data.nextDue;

  private paymentService = inject(PaymentService);

  private dialogRef = inject(MatDialogRef<PaymentDialogComponent>);

  private snackBar = inject(MatSnackBar);

  amount = this.nextDue?.recommendedPayment ?? this.card.minimumAmountDue ?? 0;

  loading = false;

  pay(): void {
    if (this.amount <= 0) {
      this.snackBar.open('Enter a valid amount', 'Close', { duration: 3000 });

      return;
    }

    if (this.amount > this.card.currentBalance) {
      this.snackBar.open('Amount exceeds outstanding balance', 'Close', { duration: 3000 });

      return;
    }

    this.loading = true;

    this.paymentService
      .payCustom({
        cardId: this.card.id,

        amount: this.amount,
      })
      .pipe(finalize(() => (this.loading = false)))
      .subscribe({
        next: () => {
          this.snackBar.open('Payment Successful', 'Close', { duration: 3000 });

          this.dialogRef.close(true);
        },

        error: (err) => {
          console.error(err);

          this.snackBar.open('Payment Failed', 'Close', { duration: 3000 });
        },
      });
  }
}
