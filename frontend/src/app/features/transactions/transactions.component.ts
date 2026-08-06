import { Component, OnInit, computed, inject, signal } from '@angular/core';

import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSelectModule } from '@angular/material/select';

import { TransactionService } from '../../core/services/transaction.service';
import { Transaction } from '../../shared/models/transaction.model';
import { TransactionDialogComponent } from './transaction-dialog/transaction-dialog.component';
import { CreateTransactionDialogComponent } from './create-transaction-dialog/create-transaction-dialog.component';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { finalize } from 'rxjs';
@Component({
  selector: 'app-transactions',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    MatCardModule,
    MatButtonModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatIconModule,
    MatProgressSpinnerModule,
    MatSnackBarModule,
  ],
  templateUrl: './transactions.component.html',
  styleUrl: './transactions.component.css',
})
export class TransactionsComponent implements OnInit {
  private transactionService = inject(TransactionService);
  private snackBar = inject(MatSnackBar);
  private dialog = inject(MatDialog);

  loading = signal(true);

  creatingTransaction = signal(false);

  transactions = signal<Transaction[]>([]);

  searchText = signal('');

  selectedStatus = signal('');

  selectedCountry = signal('');

  currentPage = signal(1);

  pageSize = signal(10);

  sortColumn = signal<'merchantName' | 'amount' | 'transactionTime'>('transactionTime');

  ascending = signal(false);

  filteredTransactions = computed(() => {
    let data = [...this.transactions()];

    const search = this.searchText().toLowerCase();

    if (search) {
      data = data.filter((t) => t.merchantName.toLowerCase().includes(search));
    }

    if (this.selectedStatus()) {
      data = data.filter((t) => t.status === this.selectedStatus());
    }

    if (this.selectedCountry()) {
      data = data.filter((t) => t.country.toLowerCase() === this.selectedCountry().toLowerCase());
    }

    const column = this.sortColumn();

    data.sort((a, b) => {
      let result = 0;

      switch (column) {
        case 'merchantName':
          result = a.merchantName.localeCompare(b.merchantName);

          break;

        case 'amount':
          result = Number(a.amount) - Number(b.amount);

          break;

        case 'transactionTime':
          result = new Date(a.transactionTime).getTime() - new Date(b.transactionTime).getTime();

          break;
      }

      return this.ascending() ? result : -result;
    });

    return data;
  });

  totalPages = computed(() => Math.ceil(this.filteredTransactions().length / this.pageSize()));

  paginatedTransactions = computed(() => {
    const start = (this.currentPage() - 1) * this.pageSize();

    return this.filteredTransactions().slice(start, start + this.pageSize());
  });

  ngOnInit(): void {
    this.loadTransactions();
  }
  loadTransactions(): void {
    this.loading.set(true);

    this.transactionService
      .getMyTransactions()
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
      next: (response) => {
        this.transactions.set(response);
      },

      error: (err) => {
        console.error(err);
      },
    });
  }

  onSearch(value: string): void {
    this.searchText.set(value);

    this.currentPage.set(1);
  }

  onStatusChange(status: string): void {
    this.selectedStatus.set(status);

    this.currentPage.set(1);
  }

  onCountryChange(country: string): void {
    this.selectedCountry.set(country);

    this.currentPage.set(1);
  }

  clearFilters(): void {
    this.searchText.set('');

    this.selectedStatus.set('');

    this.selectedCountry.set('');

    this.currentPage.set(1);
  }

  sort(column: 'merchantName' | 'amount' | 'transactionTime'): void {
    if (this.sortColumn() === column) {
      this.ascending.update((value) => !value);
    } else {
      this.sortColumn.set(column);

      this.ascending.set(true);
    }
  }

  nextPage(): void {
    if (this.currentPage() < this.totalPages()) {
      this.currentPage.update((value) => value + 1);
    }
  }

  previousPage(): void {
    if (this.currentPage() > 1) {
      this.currentPage.update((value) => value - 1);
    }
  }

  goToPage(page: number): void {
    this.currentPage.set(page);
  }

  pageNumbers(): number[] {
    return Array.from(
      {
        length: this.totalPages(),
      },

      (_, index) => index + 1,
    );
  }

  openTransaction(transaction: Transaction): void {
    this.dialog.open(TransactionDialogComponent, {
      width: '700px',

      data: transaction,

      autoFocus: false,
    });
  }

  exportCsv(): void {
    const rows = this.filteredTransactions();

    const csv = [
      ['Merchant', 'Amount', 'Country', 'Status', 'Date'],

      ...rows.map((transaction) => [
        transaction.merchantName,

        transaction.amount,

        transaction.country,

        transaction.status,

        transaction.transactionTime,
      ]),
    ];

    const csvContent = csv

      .map((row) => row.join(','))

      .join('\n');

    const blob = new Blob(
      [csvContent],

      {
        type: 'text/csv;charset=utf-8;',
      },
    );

    const url = URL.createObjectURL(blob);

    const link = document.createElement('a');

    link.href = url;

    link.download = 'transactions.csv';

    link.click();

    URL.revokeObjectURL(url);
  }

  getCountryFlag(country: string): string {
    switch (country.toLowerCase()) {
      case 'india':
        return '🇮🇳';

      case 'usa':

      case 'united states':
        return '🇺🇸';

      case 'uk':

      case 'united kingdom':
        return '🇬🇧';

      case 'australia':
        return '🇦🇺';

      case 'canada':
        return '🇨🇦';

      default:
        return '🌍';
    }
  }

  getStatusClass(status: string): string {
    switch (status) {
      case 'SUCCESS':
        return 'success';

      case 'FAILED':
        return 'failed';

      case 'FRAUD_DETECTED':
        return 'fraud';

      default:
        return '';
    }
  }

  openCreateTransaction(): void {
    const dialogRef = this.dialog.open(CreateTransactionDialogComponent, {
      width: '520px',

      autoFocus: false,
    });

    dialogRef.afterClosed().subscribe((result) => {
      if (!result) {
        return;
      }

      this.creatingTransaction.set(true);

      this.transactionService
        .createTransaction(result)
        .pipe(finalize(() => this.creatingTransaction.set(false)))
        .subscribe({
        next: () => {
          this.loadTransactions();

          this.snackBar.open('Transaction completed successfully 💳', 'Close', {
            duration: 3000,
          });
        },

        error: (err) => {
          this.snackBar.open(err.error?.message ?? 'Transaction failed', 'Close', {
            duration: 4000,
          });
        },
      });
    });
  }
}
