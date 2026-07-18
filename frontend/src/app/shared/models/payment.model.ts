export interface Payment {
  id: number;
  cardId: number;
  amount: number;
  paymentTime: string;
  remainingBalance: number;
  availableCredit: number;
}
