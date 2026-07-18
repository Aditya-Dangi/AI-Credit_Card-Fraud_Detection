export interface FraudAlert {
  id: number;
  userId: number;
  cardId: number;
  transactionId: number;
  fraudReason: string;
  riskScore: number;
  reviewStatus: string;
  createdAt: string;
  aiRiskLevel: string;
  aiExplanation: string;
  aiRecommendation: string;
  aiConfidence: number;
  aiModel: string;
}
