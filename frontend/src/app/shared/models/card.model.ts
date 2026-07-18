export interface Card {
  id: number;
  cardNumber: string;
  holderName: string;
  expiryDate: string;
  status: 'ACTIVE' | 'BLOCKED';
  cardType: 'VISA' | 'MASTERCARD' | 'RUPAY';
  creditLimit: number;
  currentBalance: number;
  availableCredit: number;
}
