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
    | 'FRAUD_REJECTED';

  isRead: boolean;
  createdAt: string;
}
