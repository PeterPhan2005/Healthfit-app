import apiClient from './client';
import { ENDPOINTS } from './endpoints';
import { WorkoutPlan, WorkoutLog, WorkoutStats } from '@/types/workout.types';
import { ApiResponse } from '@/types/common.types';

export const workoutService = {
  // Workout Plans
  generatePlan: async (): Promise<ApiResponse<WorkoutPlan>> => {
    return apiClient.post(ENDPOINTS.FITNESS.GENERATE_PLAN);
  },

  getAllPlans: async (): Promise<ApiResponse<WorkoutPlan[]>> => {
    return apiClient.get(ENDPOINTS.FITNESS.GET_ALL_PLANS);
  },

  getActivePlan: async (): Promise<ApiResponse<WorkoutPlan>> => {
    return apiClient.get(ENDPOINTS.FITNESS.GET_ACTIVE_PLAN);
  },

  getPlanById: async (planId: number): Promise<ApiResponse<WorkoutPlan>> => {
    return apiClient.get(ENDPOINTS.FITNESS.GET_PLAN_BY_ID(planId));
  },

  activatePlan: async (planId: number): Promise<ApiResponse<void>> => {
    return apiClient.patch(ENDPOINTS.FITNESS.ACTIVATE_PLAN(planId));
  },

  deletePlan: async (planId: number): Promise<ApiResponse<void>> => {
    return apiClient.delete(ENDPOINTS.FITNESS.DELETE_PLAN(planId));
  },

  getSessionByDate: async (date: string): Promise<ApiResponse<any>> => {
    return apiClient.get(ENDPOINTS.FITNESS.GET_SESSION_BY_DATE, {
      params: { date },
    });
  },

  // Exercises
  getExercises: async (params?: {
    equipment?: string[];
    fitnessLevel?: string;
    injuries?: string[];
    trainingGoal?: string;
    muscleGroup?: string;
    page?: number;
    size?: number;
  }): Promise<ApiResponse<any[]>> => {
    return apiClient.get(ENDPOINTS.FITNESS.GET_EXERCISES, { params });
  },

  getExerciseById: async (id: number): Promise<ApiResponse<any>> => {
    return apiClient.get(ENDPOINTS.FITNESS.GET_EXERCISE_BY_ID(id));
  },

  // Workout Logs
  createLog: async (data: {
    sessionExerciseId: number;
    setsCompleted: number;
    repsCompleted: number;
    weightUsed?: number;
    durationMinutes?: number;
  }): Promise<ApiResponse<WorkoutLog>> => {
    return apiClient.post(ENDPOINTS.FITNESS.CREATE_LOG, data);
  },

  completeAsPlanned: async (
    sessionExerciseId: number
  ): Promise<ApiResponse<WorkoutLog>> => {
    return apiClient.post(
      ENDPOINTS.FITNESS.COMPLETE_AS_PLANNED(sessionExerciseId)
    );
  },

  getLogsByDateRange: async (
    startDate: string,
    endDate: string
  ): Promise<ApiResponse<WorkoutLog[]>> => {
    return apiClient.get(ENDPOINTS.FITNESS.GET_LOGS_BY_DATE_RANGE, {
      params: { startDate, endDate },
    });
  },

  getStatsByRange: async (
    from: string,
    to: string
  ): Promise<ApiResponse<WorkoutStats[]>> => {
    return apiClient.get(ENDPOINTS.FITNESS.GET_STATS_BY_RANGE, {
      params: { from, to },
    });
  },

  getWorkoutLogs: async (
    startDate: string,
    endDate: string
  ): Promise<ApiResponse<WorkoutLog[]>> => {
    return apiClient.get(ENDPOINTS.FITNESS.GET_LOGS_BY_DATE_RANGE, {
      params: { startDate, endDate },
    });
  },

  getExerciseDetail: async (exerciseId: number): Promise<ApiResponse<any>> => {
    return apiClient.get(ENDPOINTS.FITNESS.GET_EXERCISE_BY_ID(exerciseId));
  },

  // Workout Stats
  getLifetimeStats: async (): Promise<ApiResponse<any>> => {
    return apiClient.get(ENDPOINTS.FITNESS.GET_LIFETIME_STATS);
  },

  getDailyStats: async (from: string, to: string): Promise<ApiResponse<any[]>> => {
    return apiClient.get(ENDPOINTS.FITNESS.GET_DAILY_STATS, {
      params: { from, to },
    });
  },

  getWorkoutLogsWithPagination: async (
    startDate?: string,
    endDate?: string,
    page: number = 0,
    size: number = 10
  ): Promise<ApiResponse<any>> => {
    const params: any = { page, size };
    if (startDate) params.startDate = startDate;
    if (endDate) params.endDate = endDate;
    
    return apiClient.get(ENDPOINTS.FITNESS.GET_LOGS_BY_DATE_RANGE, { params });
  },
};
