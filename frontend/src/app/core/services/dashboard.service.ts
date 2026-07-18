import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { forkJoin, map, Observable } from 'rxjs';

import { CardService } from './card.service';
import { FraudAlertService } from './fraud-alert.service';

import { Dashboard } from '../../shared/models/dashboard.model';

@Injectable({
  providedIn: 'root',
})
export class DashboardService {
  private http = inject(HttpClient);

  private cardService = inject(CardService);

  private fraudAlertService = inject(FraudAlertService);

  getDashboard(): Observable<Dashboard> {
    return forkJoin({
      cards: this.cardService.getMyCards(),

      alerts: this.fraudAlertService.getPending(),
    }).pipe(
      map(({ cards, alerts }) => ({
        totalCards: cards.length,

        availableCredit: cards.reduce((sum, card) => sum + card.availableCredit, 0),

        currentBalance: cards.reduce((sum, card) => sum + card.currentBalance, 0),

        pendingAlerts: alerts.length,
      })),
    );
  }

  getAdminDashboard(): Observable<Dashboard> {
    return this.http.get<Dashboard>('http://localhost:8080/api/admin/dashboard');
  }
}
