import apiClient from './client';
import { ENDPOINTS } from './endpoints';
import {
  LoginRequest,
  RegisterRequest,
  AuthResponse,
  User,
} from '@/types/auth.types';
import { ApiResponse } from '@/types/common.types';

export const authService = {
  login: async (data: LoginRequest): Promise<ApiResponse<User>> => {
    return apiClient.post(ENDPOINTS.AUTH.LOGIN, data);
  },

  register: async (data: RegisterRequest): Promise<ApiResponse<User>> => {
    return apiClient.post(ENDPOINTS.AUTH.REGISTER, data);
  },

  logout: async (): Promise<ApiResponse<void>> => {
    return apiClient.post(ENDPOINTS.AUTH.LOGOUT);
  },
};
