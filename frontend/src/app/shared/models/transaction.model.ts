export interface Transaction {
  id: number;
  cardId: number;
  amount: number;
  merchantName: string;
  country: string;
  status: 'SUCCESS' | 'FAILED' | 'FRAUD_DETECTED' | 'REVERSED';
  transactionTime: string;
  fraudReason: string;
}
