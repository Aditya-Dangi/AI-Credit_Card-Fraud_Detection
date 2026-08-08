import { environment } from '../../../environments/environment';

export const API = {

  AUTH: `${environment.apiUrl}/auth`,
  CARDS: `${environment.apiUrl}/cards`,
  TRANSACTIONS: `${environment.apiUrl}/transactions`,
  PAYMENTS: `${environment.apiUrl}/payments`,
  FRAUD_ALERTS: `${environment.apiUrl}/fraud-alerts`,
  NOTIFICATIONS: `${environment.apiUrl}/notifications`,
  ADMIN_ACCESS: `${environment.apiUrl}/admin-access`,
  ADMIN_ACCESS_REQUESTS: `${environment.apiUrl}/admin/access-requests`
};
