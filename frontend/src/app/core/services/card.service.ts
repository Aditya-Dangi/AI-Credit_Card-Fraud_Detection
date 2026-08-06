import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { Card } from '../../shared/models/card.model';
import { CardStatement, NextDue, UpcomingPayment } from '../../shared/models/card-statement.model';
import { API } from '../config/api.config';

@Injectable({
  providedIn: 'root',
})
export class CardService {
  private http = inject(HttpClient);

  getMyCards(): Observable<Card[]> {
    return this.http.get<Card[]>(`${API.CARDS}/my-cards`);
  }

  getCard(id: number): Observable<Card> {
    return this.http.get<Card>(`${API.CARDS}/${id}`);
  }

  blockCard(id: number): Observable<Card> {
    return this.http.put<Card>(`${API.CARDS}/${id}/block`, {});
  }

  activateCard(id: number): Observable<Card> {
    return this.http.put<Card>(`${API.CARDS}/${id}/activate`, {});
  }

  createCard(data: any): Observable<Card> {
    return this.http.post<Card>(API.CARDS, data);
  }

  getUpcomingPayments(): Observable<UpcomingPayment[]> {
    return this.http.get<UpcomingPayment[]>(`${API.CARDS}/upcoming-payments`);
  }

  getStatements(): Observable<CardStatement[]> {
    return this.http.get<CardStatement[]>(`${API.CARDS}/statements`);
  }

  getStatementHistory(cardId: number): Observable<CardStatement[]> {
    return this.http.get<CardStatement[]>(`${API.CARDS}/${cardId}/statement-history`);
  }

  getNextDue(cardId: number): Observable<NextDue> {
    return this.http.get<NextDue>(`${API.CARDS}/${cardId}/next-due`);
  }
}
