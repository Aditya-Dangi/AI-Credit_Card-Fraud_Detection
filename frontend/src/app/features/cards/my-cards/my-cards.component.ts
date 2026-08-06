import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';

import { MatButtonModule } from '@angular/material/button';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar } from '@angular/material/snack-bar';
import { finalize } from 'rxjs';

import { Card } from '../../../shared/models/card.model';
import { CardService } from '../../../core/services/card.service';

import { CreditCardComponent } from '../../../shared/components/credit-card/credit-card.component';
import { CreateCardDialogComponent } from '../create-card-dialog/create-card-dialog.component';
import { CardDetailsDialogComponent } from '../card-details-dialog/card-details-dialog.component';

@Component({
  selector: 'app-my-cards',
  standalone: true,
  imports: [
    CommonModule,
    MatButtonModule,
    MatIconModule,
    MatProgressSpinnerModule,
    CreditCardComponent,
    MatDialogModule,
  ],
  templateUrl: './my-cards.component.html',
  styleUrl: './my-cards.component.css',
})
export class MyCardsComponent implements OnInit {
  private cardService = inject(CardService);

  private dialog = inject(MatDialog);

  private snackBar = inject(MatSnackBar);

  cards = signal<Card[]>([]);

  loading = signal(true);

  creatingCard = signal(false);

  loadingCardId = signal<number | null>(null);

  ngOnInit(): void {
    this.loadCards();
  }

  loadCards(): void {
    this.loading.set(true);

    this.cardService
      .getMyCards()
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
      next: (cards) => this.cards.set(cards),

      error: () => {
        this.snackBar.open('Unable to load cards', 'Close', {
          duration: 3000,
        });
      },
    });
  }

  openCreateDialog(): void {
    const dialogRef = this.dialog.open(CreateCardDialogComponent, {
      width: '420px',
    });

    dialogRef.afterClosed().subscribe((result) => {
      if (!result) {
        return;
      }

      this.creatingCard.set(true);

      this.cardService
        .createCard(result)
        .pipe(finalize(() => this.creatingCard.set(false)))
        .subscribe({
        next: () => {
          this.loadCards();

          this.snackBar.open('Credit card created successfully 🎉', 'Close', {
            duration: 3000,
          });
        },

        error: (err) => {
          this.snackBar.open(err.error?.message ?? 'Unable to create card', 'Close', {
            duration: 4000,
          });
        },
      });
    });
  }

  blockCard(id: number): void {
    this.loadingCardId.set(id);

    this.cardService
      .blockCard(id)
      .pipe(finalize(() => this.loadingCardId.set(null)))
      .subscribe({
      next: () => {
        this.loadCards();

        this.snackBar.open('Card blocked successfully', 'Close', {
          duration: 3000,
        });
      },

      error: (err) => {
        this.snackBar.open(err.error?.message ?? 'Unable to block card', 'Close', {
          duration: 4000,
        });
      },
    });
  }

  activateCard(id: number): void {
    this.loadingCardId.set(id);

    this.cardService
      .activateCard(id)
      .pipe(finalize(() => this.loadingCardId.set(null)))
      .subscribe({
      next: () => {
        this.loadCards();

        this.snackBar.open('Card activated successfully', 'Close', {
          duration: 3000,
        });
      },

      error: (err) => {
        this.snackBar.open(err.error?.message ?? 'Unable to activate card', 'Close', {
          duration: 4000,
        });
      },
    });
  }

  viewCard(card: Card): void {
    this.dialog.open(CardDetailsDialogComponent, {
      width: '500px',
      data: card,
    });
  }
}
