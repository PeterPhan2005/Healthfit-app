export interface Meal {
  id: number;
  name: string;
  mealType: 'BREAKFAST' | 'MAIN_DISH' | 'SNACK' | 'SIDE_DISH';
  mealCategory: 'HIGH_CARB' | 'LOW_CARB' | 'BALANCED' | 'FIBER_SOURCE';
  calories: number;
  protein: number;
  carbs: number;
  fat: number;
  isIngredient: boolean;
  unit?: string;
  servingSize?: string;
  imageUrl?: string;
}

export interface DailyMealPlan {
  date: string;
  targetCalories: number;
  meals: MealPlanItem[];
}

export interface MealPlanItem {
  mealId: number;
  name: string;
  mealType: string;
  calories: number;
  protein: number;
  carbs: number;
  fat: number;
  timeRange?: string;
  imageUrl?: string;
}

export interface DietLog {
  id: number;
  userId: string;
  date: string;
  mealType: string;
  mealId: number;
  mealName: string;
  servings: number;
  calories: number;
  protein: number;
  carbs: number;
  fat: number;
  notes?: string;
  timeEaten: string;
}

export interface MealStats {
  date: string;
  totalCalories: number;
  totalProtein: number;
  totalCarbs: number;
  totalFat: number;
}

// ===== NEW 4-WEEK MEAL PLAN TYPES =====

export interface MealPlan4Week {
  planId: string;
  userId: string;
  weeksDuration: number;
  startDate: string;
  isActive: boolean;
  sessions: MealSession[];
}

export interface MealSession {
  sessionId: string;
  weekNumber: number;
  dayOfWeek: string;
  sessionDate: string;
  isWorkoutDay: boolean;
  tdee?: number;
  caloriesBurned?: number;
  targetCalories: number;
  meals: SessionMeal[];
}

export interface SessionMeal {
  id: string;
  mealId: string;
  mealType: 'BREAKFAST' | 'LUNCH' | 'DINNER' | 'SNACK';
  mealName: string;
  description?: string;
  mealOrder: number;
  plannedQuantity: number;
  plannedCalories: number;
  plannedProtein: number;
  plannedCarbs: number;
  plannedFat: number;
  plannedFiber: number;
  completionStatus: 'PENDING' | 'COMPLETED' | 'SKIPPED';
  unit?: string;
  category: string;
  tags: string[];
}
