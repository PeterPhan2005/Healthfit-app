export interface WorkoutPlan {
  id: number;
  userId: string;
  level: 'BEGINNER' | 'INTERMEDIATE' | 'ADVANCED';
  startDate: string;
  endDate: string;
  totalWeeks: number;
  weeks: WorkoutWeek[];
}

export interface WorkoutWeek {
  weekNumber: number;
  sessions: WorkoutSession[];
}

export interface WorkoutSession {
  id: number;
  dayOfWeek: string;
  sessionName: string;
  exercises: SessionExercise[];
}

export interface SessionExercise {
  id: number;
  exerciseId: number;
  exerciseName: string;
  sets: number;
  reps: number;
  weightKg?: number;
  durationMinutes?: number;
  restSeconds: number;
  notes?: string;
  completionStatus: 'NOT_STARTED' | 'IN_PROGRESS' | 'COMPLETED';
}

export interface WorkoutLog {
  id: number;
  sessionExerciseId: number;
  exerciseName: string;
  sets: number;
  reps: number;
  weightKg?: number;
  durationMinutes?: number;
  caloriesBurned: number;
  notes?: string;
  loggedAt: string;
}

export interface WorkoutStats {
  date: string;
  totalCaloriesBurned: number;
  totalDuration: number;
  workoutCount: number;
}
