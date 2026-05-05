import apiClient from './client';
import { ENDPOINTS } from './endpoints';
import {
  UserProfile,
  ProfileHistory,
  CreateProfileRequest,
} from '@/types/user.types';
import { ApiResponse } from '@/types/common.types';

export const userService = {
  getProfile: async (): Promise<ApiResponse<UserProfile>> => {
    return apiClient.get(ENDPOINTS.USER.GET_PROFILE);
  },

  updateProfile: async (
    data: CreateProfileRequest
  ): Promise<ApiResponse<UserProfile>> => {
    return apiClient.put(ENDPOINTS.USER.UPDATE_PROFILE, data);
  },

  updateWeight: async (
    weightKg: number
  ): Promise<ApiResponse<UserProfile>> => {
    return apiClient.patch(ENDPOINTS.USER.UPDATE_WEIGHT, { weightKg });
  },

  getProfileRange: async (
    from: string,
    to: string
  ): Promise<ApiResponse<ProfileHistory[]>> => {
    return apiClient.get(ENDPOINTS.USER.GET_PROFILE_RANGE, {
      params: { from, to },
    });
  },
};
