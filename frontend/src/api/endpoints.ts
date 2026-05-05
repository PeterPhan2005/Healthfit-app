export const SERVICES = {
  AUTH: import.meta.env.VITE_AUTH_SERVICE_URL || 'http://localhost:8081',
  USER: import.meta.env.VITE_USER_SERVICE_URL || 'http://localhost:8082',
  FITNESS: import.meta.env.VITE_FITNESS_SERVICE_URL || 'http://localhost:8083',
  MEAL: import.meta.env.VITE_MEAL_SERVICE_URL || 'http://localhost:8084',
  CHAT: import.meta.env.VITE_CHAT_SERVICE_URL || 'http://localhost:8085',
  SUBSCRIPTION: import.meta.env.VITE_SUBSCRIPTION_SERVICE_URL || 'http://localhost:8086',
  NOTIFICATION: import.meta.env.VITE_NOTIFICATION_SERVICE_URL || 'http://localhost:8088',
};

export const ENDPOINTS = {
  // Auth Service (8081)
  AUTH: {
    LOGIN: `${SERVICES.AUTH}/api/v1/auth/login`,
    REGISTER: `${SERVICES.AUTH}/api/v1/auth/register`,
    LOGOUT: `${SERVICES.AUTH}/api/v1/auth/logout`,
  },

  // User Service (8082)
  USER: {
    GET_PROFILE: `${SERVICES.USER}/api/v1/users/profile`,
    UPDATE_PROFILE: `${SERVICES.USER}/api/v1/users/profile`,
    UPDATE_WEIGHT: `${SERVICES.USER}/api/v1/users/profile/weight`,
    GET_PROFILE_RANGE: `${SERVICES.USER}/api/v1/users/profile/range`,
  },

  // Fitness Service (8083)
  FITNESS: {
    // Workout Plans
    GENERATE_PLAN: `${SERVICES.FITNESS}/api/fitness/plans/generate`,
    GET_ALL_PLANS: `${SERVICES.FITNESS}/api/fitness/plans`,
    GET_ACTIVE_PLAN: `${SERVICES.FITNESS}/api/fitness/plans/active`,
    GET_PLAN_BY_ID: (planId: number) => `${SERVICES.FITNESS}/api/fitness/plans/${planId}`,
    ACTIVATE_PLAN: (planId: number) => `${SERVICES.FITNESS}/api/fitness/plans/${planId}/activate`,
    DELETE_PLAN: (planId: number) => `${SERVICES.FITNESS}/api/fitness/plans/${planId}`,
    GET_SESSION_BY_DATE: `${SERVICES.FITNESS}/api/fitness/plans/session-by-date`,
    
    // Exercises
    GET_EXERCISES: `${SERVICES.FITNESS}/api/fitness/exercises`,
    GET_EXERCISE_BY_ID: (id: number) => `${SERVICES.FITNESS}/api/fitness/exercises/${id}`,
    
    // Workout Logs
    CREATE_LOG: `${SERVICES.FITNESS}/api/fitness/logs`,
    COMPLETE_AS_PLANNED: (sessionExerciseId: number) => `${SERVICES.FITNESS}/api/fitness/logs/complete-as-planned/${sessionExerciseId}`,
    GET_LOGS_BY_DATE_RANGE: `${SERVICES.FITNESS}/api/fitness/logs`,
    GET_STATS_BY_RANGE: `${SERVICES.FITNESS}/api/fitness/logs/stats/range`,
    
    // Workout Stats
    GET_LIFETIME_STATS: `${SERVICES.FITNESS}/api/fitness/stats/lifetime`,
    GET_DAILY_STATS: `${SERVICES.FITNESS}/api/fitness/stats/daily`,
  },

  // Meal Service (8084)
  MEAL: {
    // Meal Plans (NEW 4-week system)
    GENERATE_4WEEK_PLAN: `${SERVICES.MEAL}/api/v1/meals/plan/generate/4weeks`,
    GET_ACTIVE_PLAN_DETAILED: `${SERVICES.MEAL}/api/v1/meals/plan/active/detailed`,
    COMPLETE_SESSION_MEAL: (sessionMealId: string) => `${SERVICES.MEAL}/api/v1/meals/plan/complete/${sessionMealId}`,
    
    // Meal Plans (Legacy/Backward compatibility)
    GET_TODAY_PLAN: `${SERVICES.MEAL}/api/v1/meals/plan/today`,
    GET_WEEKLY_PLAN: `${SERVICES.MEAL}/api/v1/meals/plan/weekly`,
    GENERATE_PLAN: `${SERVICES.MEAL}/api/v1/meals/plan/generate`,
    GET_ACTIVE_PLAN: `${SERVICES.MEAL}/api/v1/meals/plan/active`,
    
    // Meals & Ingredients
    GET_ALL_INGREDIENTS: `${SERVICES.MEAL}/api/v1/meals/ingredients`,
    SEARCH_MEALS: `${SERVICES.MEAL}/api/v1/meals/search`,
    
    // Diet Logging
    LOG_MEAL: `${SERVICES.MEAL}/api/v1/meals/log`,
    COMPLETE_AS_PLANNED: `${SERVICES.MEAL}/api/v1/meals/log/complete`,
    
    // Statistics
    GET_DAILY_STATS: `${SERVICES.MEAL}/api/v1/meals/stats/daily`,
    GET_RANGE_STATS: `${SERVICES.MEAL}/api/v1/meals/stats/range`,
    GET_LIFETIME_STATS: `${SERVICES.MEAL}/api/v1/meals/stats/lifetime`,
    
    // History
    GET_HISTORY: `${SERVICES.MEAL}/api/v1/meals/history`,
  },

  // Chat Service (8085)
  CHAT: {
    SEND_MESSAGE: `${SERVICES.CHAT}/api/chat/message`,
    GET_HISTORY: `${SERVICES.CHAT}/api/chat/history`,
    DELETE_MESSAGE: (id: number) => `${SERVICES.CHAT}/api/chat/history/${id}`,
    DELETE_ALL_HISTORY: `${SERVICES.CHAT}/api/chat/history`,
    GET_STATS: `${SERVICES.CHAT}/api/chat/stats`,
    GET_SUGGESTIONS: `${SERVICES.CHAT}/api/chat/suggestions`,
  },

  // Subscription Service (8086)
  SUBSCRIPTION: {
    GET_STATUS: `${SERVICES.SUBSCRIPTION}/api/subscriptions/status`,
    GET_QUOTA: `${SERVICES.SUBSCRIPTION}/api/subscriptions/quota`,
    CREATE_PAYMENT: `${SERVICES.SUBSCRIPTION}/api/subscriptions/create-payment`,
    PAYMENT_CALLBACK: `${SERVICES.SUBSCRIPTION}/api/subscriptions/payment-callback`,
    GET_PAYMENT_HISTORY: `${SERVICES.SUBSCRIPTION}/api/subscriptions/payment-history`,
    CHECK_CHAT_QUOTA: `${SERVICES.SUBSCRIPTION}/api/subscriptions/quota/chat/check`,
  },

  // Notification Service (8088)
  NOTIFICATION: {
    GET_REMINDER: `${SERVICES.NOTIFICATION}/api/notifications/reminder`,
    SET_REMINDER: `${SERVICES.NOTIFICATION}/api/notifications/reminder`,
    DELETE_REMINDER: `${SERVICES.NOTIFICATION}/api/notifications/reminder`,
    TOGGLE_REMINDER: `${SERVICES.NOTIFICATION}/api/notifications/reminder/toggle`,
    CHECK_REMINDER_EXISTS: `${SERVICES.NOTIFICATION}/api/notifications/reminder/exists`,
  },
};
