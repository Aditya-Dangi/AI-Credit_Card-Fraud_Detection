import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { Payment } from '../../shared/models/payment.model';
import { PaymentRequest } from '../../shared/models/payment-request.model';

@Injectable({
  providedIn: 'root',
})
export class PaymentService {
  private http = inject(HttpClient);

  private api = 'http://localhost:8080/api/payments';

  getMyPayments(): Observable<Payment[]> {
    return this.http.get<Payment[]>(this.api);
  }

  getCardPayments(cardId: number): Observable<Payment[]> {
    return this.http.get<Payment[]>(`${this.api}/card/${cardId}`);
  }

  makePayment(request: PaymentRequest): Observable<Payment> {
    return this.http.post<Payment>(this.api, request);
  }
}
