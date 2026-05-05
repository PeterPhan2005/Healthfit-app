import apiClient from './client';
import { ENDPOINTS } from './endpoints';
import {
  DailyMealPlan,
  Meal,
  DietLog,
  MealStats,
  MealPlan4Week,
} from '@/types/meal.types';
import { ApiResponse } from '@/types/common.types';

export const mealService = {
  // ===== NEW 4-WEEK MEAL PLAN APIs =====
  
  generate4WeekPlan: async (): Promise<ApiResponse<{ planId: string }>> => {
    return apiClient.post(ENDPOINTS.MEAL.GENERATE_4WEEK_PLAN);
  },

  getActivePlanDetailed: async (): Promise<ApiResponse<MealPlan4Week>> => {
    return apiClient.get(ENDPOINTS.MEAL.GET_ACTIVE_PLAN_DETAILED);
  },

  completeSessionMeal: async (sessionMealId: string): Promise<ApiResponse<DietLog>> => {
    return apiClient.post(ENDPOINTS.MEAL.COMPLETE_SESSION_MEAL(sessionMealId));
  },

  // ===== LEGACY MEAL PLAN APIs =====
  // Meal Plans
  getTodayPlan: async (): Promise<ApiResponse<DailyMealPlan>> => {
    return apiClient.get(ENDPOINTS.MEAL.GET_TODAY_PLAN);
  },

  getWeeklyPlan: async (): Promise<ApiResponse<any>> => {
    return apiClient.get(ENDPOINTS.MEAL.GET_WEEKLY_PLAN);
  },

  generatePlan: async (): Promise<ApiResponse<any>> => {
    return apiClient.post(ENDPOINTS.MEAL.GENERATE_PLAN);
  },

  generateWeeklyPlan: async (): Promise<ApiResponse<any>> => {
    return apiClient.post(ENDPOINTS.MEAL.GENERATE_PLAN);
  },

  // Meals & Ingredients
  getAllIngredients: async (): Promise<ApiResponse<Meal[]>> => {
    return apiClient.get(ENDPOINTS.MEAL.GET_ALL_INGREDIENTS);
  },

  searchMeals: async (query: string): Promise<ApiResponse<Meal[]>> => {
    return apiClient.get(ENDPOINTS.MEAL.SEARCH_MEALS, {
      params: { query },
    });
  },

  // Diet Logging
  logMeal: async (data: {
    mealId: string;
    quantity: number;
  }): Promise<ApiResponse<DietLog>> => {
    return apiClient.post(ENDPOINTS.MEAL.LOG_MEAL, data);
  },

  completeMealAsPlanned: async (data: {
    mealId: string;
    mealType: string;
  }): Promise<ApiResponse<DietLog>> => {
    return apiClient.post(ENDPOINTS.MEAL.COMPLETE_AS_PLANNED, data);
  },

  // Statistics
  getDailyStats: async (date?: string): Promise<ApiResponse<MealStats>> => {
    return apiClient.get(ENDPOINTS.MEAL.GET_DAILY_STATS, {
      params: { date },
    });
  },

  getRangeStats: async (
    from: string,
    to: string
  ): Promise<ApiResponse<MealStats[]>> => {
    return apiClient.get(ENDPOINTS.MEAL.GET_RANGE_STATS, {
      params: { from, to },
    });
  },

  // Lifetime Stats
  getLifetimeStats: async (): Promise<ApiResponse<any>> => {
    return apiClient.get(ENDPOINTS.MEAL.GET_LIFETIME_STATS);
  },

  // Meal History
  getMealHistory: async (
    page: number = 0,
    size: number = 20,
    startDate?: string,
    endDate?: string
  ): Promise<ApiResponse<any>> => {
    let url = `${ENDPOINTS.MEAL.GET_HISTORY}?page=${page}&size=${size}`;
    if (startDate) url += `&startDate=${startDate}`;
    if (endDate) url += `&endDate=${endDate}`;
    return apiClient.get(url);
  },

  // Active Plan
  getActivePlan: async (): Promise<ApiResponse<any>> => {
    return apiClient.get(ENDPOINTS.MEAL.GET_ACTIVE_PLAN);
  },
};
