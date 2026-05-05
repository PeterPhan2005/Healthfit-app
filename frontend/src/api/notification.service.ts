import apiClient from './client';
import { ENDPOINTS } from './endpoints';
import { ApiResponse } from '@/types/common.types';

interface ReminderResponse {
  id: number;
  userId: string;
  reminderHour: number;
  reminderMinute: number;
  reminderTime: string;
  isEnabled: boolean;
  createdAt: string;
  updatedAt: string;
}

export const notificationService = {
  getReminder: async (): Promise<ApiResponse<ReminderResponse | null>> => {
    return apiClient.get(ENDPOINTS.NOTIFICATION.GET_REMINDER);
  },

  setReminder: async (hour: number, minute: number): Promise<ApiResponse<ReminderResponse>> => {
    return apiClient.post(ENDPOINTS.NOTIFICATION.SET_REMINDER, { hour, minute });
  },

  deleteReminder: async (): Promise<ApiResponse<void>> => {
    return apiClient.delete(ENDPOINTS.NOTIFICATION.DELETE_REMINDER);
  },

  toggleReminder: async (): Promise<ApiResponse<ReminderResponse>> => {
    return apiClient.patch(ENDPOINTS.NOTIFICATION.TOGGLE_REMINDER);
  },

  checkReminderExists: async (): Promise<ApiResponse<boolean>> => {
    return apiClient.get(ENDPOINTS.NOTIFICATION.CHECK_REMINDER_EXISTS);
  },
};
