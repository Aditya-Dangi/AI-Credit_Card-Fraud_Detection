import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';

import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';

import { Card } from '../../../shared/models/card.model';
import { PaymentService } from '../../../core/services/payment.service';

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
    MatSnackBarModule,
  ],
  templateUrl: './payment-dialog.component.html',
  styleUrl: './payment-dialog.component.css',
})
export class PaymentDialogComponent {
  card = inject<Card>(MAT_DIALOG_DATA);

  private paymentService = inject(PaymentService);

  private dialogRef = inject(MatDialogRef<PaymentDialogComponent>);

  private snackBar = inject(MatSnackBar);

  amount = 0;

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
      .makePayment({
        cardId: this.card.id,

        amount: this.amount,
      })
      .subscribe({
        next: () => {
          this.loading = false;

          this.snackBar.open('Payment Successful', 'Close', { duration: 3000 });

          this.dialogRef.close(true);
        },

        error: (err) => {
          this.loading = false;

          console.error(err);

          this.snackBar.open('Payment Failed', 'Close', { duration: 3000 });
        },
      });
  }
}
