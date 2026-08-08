import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { FraudAlert } from '../../shared/models/fraud-alert.model';

import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root',
})
export class FraudAlertService {
  private http = inject(HttpClient);

  private api = `${environment.apiUrl}/fraud-alerts`;

  getAll() {
    return this.http.get<FraudAlert[]>(this.api);
  }

  getPending() {
    return this.http.get<FraudAlert[]>(`${this.api}/pending`);
  }

  getMyPending() {
    return this.http.get<FraudAlert[]>(`${this.api}/my-pending`);
  }

  approve(id: number) {
    return this.http.put<FraudAlert>(`${this.api}/${id}/approve`, {});
  }

  reject(id: number) {
    return this.http.put<FraudAlert>(`${this.api}/${id}/reject`, {});
  }
}
