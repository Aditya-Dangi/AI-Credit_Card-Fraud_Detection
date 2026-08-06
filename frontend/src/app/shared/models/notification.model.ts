export interface Notification {
  id: number;
  title: string;
  message: string;

  type:
    | 'PAYMENT'
    | 'TRANSACTION'
    | 'CARD_CREATED'
    | 'CARD_BLOCKED'
    | 'CARD_ACTIVATED'
    | 'FRAUD_ALERT'
    | 'FRAUD_APPROVED'
    | 'FRAUD_REJECTED'
    | 'PAYMENT_REMINDER';

  isRead: boolean;
  createdAt: string;
  recommendation?: string;
  daysRemaining?: number;
  dueDate?: string;
  outstandingBalance?: number;
}
