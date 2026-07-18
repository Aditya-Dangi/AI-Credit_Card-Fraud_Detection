import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Transaction } from '../../shared/models/transaction.model';
import { MonthlySpending } from '../../shared/models/monthly-spending.model';
import { CreateTransactionRequest } from '../../shared/models/create-transaction-request.model';
import { API } from '../config/api.config';
@Injectable({
  providedIn: 'root'
})
export class TransactionService {

  private http = inject(HttpClient);


  getMyTransactions(): Observable<Transaction[]> {
    return this.http.get<Transaction[]>(`${API.TRANSACTIONS}/my-transactions`);
  }

  getByCard(cardId: number): Observable<Transaction[]> {
    return this.http.get<Transaction[]>(`${API.TRANSACTIONS}/card/${cardId}`);
  }

  getByStatus(status: string): Observable<Transaction[]> {
    return this.http.get<Transaction[]>(`${API.TRANSACTIONS}/status/${status}`);
  }

  getYearlySpending(
    cardId: number,
    year: number
  ): Observable<MonthlySpending[]> {

    return this.http.get<MonthlySpending[]>(
      `${API.TRANSACTIONS}/card/${cardId}/yearly-spending?year=${year}`
    );

  }
  createTransaction(
    request: CreateTransactionRequest
  ): Observable<Transaction> {

    return this.http.post<Transaction>(
      API.TRANSACTIONS,
      request
    );

  }
}
