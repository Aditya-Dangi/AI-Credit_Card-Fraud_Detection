import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import { MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { MatInputModule } from '@angular/material/input';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { finalize } from 'rxjs';

import { CardService } from '../../../core/services/card.service';
import { Card } from '../../../shared/models/card.model';

@Component({
  selector: 'app-create-transaction-dialog',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    MatDialogModule,
    MatButtonModule,
    MatInputModule,
    MatFormFieldModule,
    MatSelectModule,
    MatIconModule,
    MatProgressSpinnerModule,
  ],
  templateUrl: './create-transaction-dialog.component.html',
  styleUrl: './create-transaction-dialog.component.css',
})
export class CreateTransactionDialogComponent implements OnInit {
  private dialogRef = inject(MatDialogRef<CreateTransactionDialogComponent>);
  private cardService = inject(CardService);

  loading = signal(false);

  cardsLoading = signal(true);

  cards: Card[] = [];

  cardId!: number;
  merchantName = '';
  amount = 0;
  country = 'India';

  countries = [
    'India',
    'USA',
    'UK',
    'Australia',
    'Canada',
    'Singapore',
    'Germany',
    'France',
    'Japan',
    'UAE',
  ];

  ngOnInit(): void {
    this.cardsLoading.set(true);

    this.cardService
      .getMyCards()
      .pipe(finalize(() => this.cardsLoading.set(false)))
      .subscribe({
      next: (cards) => {
        this.cards = cards;

        if (cards.length) {
          this.cardId = cards[0].id;
        }
      },
    });
  }

  submit(): void {
    if (!this.cardId || !this.merchantName.trim() || this.amount <= 0) {
      return;
    }

    this.loading.set(true);

    setTimeout(() => {
      this.dialogRef.close({
        cardId: this.cardId,
        merchantName: this.merchantName.trim(),
        amount: this.amount,
        country: this.country,
      });
    }, 500);
  }
}
