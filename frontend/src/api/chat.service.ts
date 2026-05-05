import apiClient from './client';
import { ENDPOINTS } from './endpoints';
import {
  ChatRequest,
  ChatResponse,
  ChatHistory,
  ChatMessage,
} from '@/types/chat.types';
import { ApiResponse, PaginatedResponse } from '@/types/common.types';

export const chatService = {
  sendMessage: async (message: string): Promise<ApiResponse<ChatResponse>> => {
    return apiClient.post(ENDPOINTS.CHAT.SEND_MESSAGE, { message });
  },

  getHistory: async (
    page: number = 0,
    size: number = 20
  ): Promise<ApiResponse<PaginatedResponse<ChatMessage>>> => {
    return apiClient.get(ENDPOINTS.CHAT.GET_HISTORY, {
      params: { page, size },
    });
  },

  deleteMessage: async (id: number): Promise<ApiResponse<void>> => {
    return apiClient.delete(ENDPOINTS.CHAT.DELETE_MESSAGE(id));
  },

  deleteAllHistory: async (): Promise<ApiResponse<void>> => {
    return apiClient.delete(ENDPOINTS.CHAT.DELETE_ALL_HISTORY);
  },

  getStats: async (): Promise<ApiResponse<{ totalMessages: number }>> => {
    return apiClient.get(ENDPOINTS.CHAT.GET_STATS);
  },

  getSuggestions: async (): Promise<ApiResponse<{ questions: string[] }>> => {
    return apiClient.get(ENDPOINTS.CHAT.GET_SUGGESTIONS);
  },
};
