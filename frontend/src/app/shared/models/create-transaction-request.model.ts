export interface CreateTransactionRequest {
  cardId: number;

  amount: number;

  merchantName: string;

  country: string;
}
