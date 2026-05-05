import apiClient from './client';
import { ENDPOINTS } from './endpoints';
import {
  Subscription,
  QuotaStatus,
  Payment,
  PaymentResponse,
} from '@/types/subscription.types';
import { ApiResponse } from '@/types/common.types';

export const subscriptionService = {
  getStatus: async (): Promise<ApiResponse<Subscription>> => {
    return apiClient.get(ENDPOINTS.SUBSCRIPTION.GET_STATUS);
  },

  getQuota: async (): Promise<ApiResponse<QuotaStatus>> => {
    return apiClient.get(ENDPOINTS.SUBSCRIPTION.GET_QUOTA);
  },

  createPayment: async (): Promise<ApiResponse<PaymentResponse>> => {
    return apiClient.post(ENDPOINTS.SUBSCRIPTION.CREATE_PAYMENT);
  },

  getPaymentHistory: async (): Promise<ApiResponse<Payment[]>> => {
    return apiClient.get(ENDPOINTS.SUBSCRIPTION.GET_PAYMENT_HISTORY);
  },

  checkChatQuota: async (): Promise<ApiResponse<void>> => {
    return apiClient.post(ENDPOINTS.SUBSCRIPTION.CHECK_CHAT_QUOTA);
  },
};
