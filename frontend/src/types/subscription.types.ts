export interface Subscription {
  isPremium: boolean;
  plan: 'FREE' | 'PRO';
  expiryDate?: string;
}

export interface QuotaStatus {
  chatMessagesUsedToday: number;
  chatMessagesLimitToday: number; // -1 for unlimited
}

export interface Payment {
  id: number;
  vnpTxnRef: string;
  amount: number;
  orderInfo: string;
  status: 'PENDING' | 'SUCCESS' | 'FAILED' | 'CANCELLED';
  createdAt: string;
  paidAt?: string;
}

export interface PaymentResponse {
  paymentUrl: string;
}
