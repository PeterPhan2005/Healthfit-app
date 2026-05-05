export interface UserProfile {
  userId: string;
  fullName: string;
  gender: 'MALE' | 'FEMALE';
  heightCm: number;
  weightKg: number;
  dateOfBirth: string;
  tdee: number;
  bmi: number;
  message: string;
  goal: 'LOSE_WEIGHT' | 'BUILD_MUSCLE' | 'MAINTAIN';
  activityLevel: 'SEDENTARY' | 'LIGHTLY_ACTIVE' | 'MODERATELY_ACTIVE' | 'VERY_ACTIVE' | 'EXTRA_ACTIVE';
  injuries?: string[];
  trainingLocation: 'GYM' | 'HOME_BASIC' | 'HOME_NO_EQUIPMENT';
}

export interface ProfileHistory {
  date: string;
  weight: number;
  bmi: number;
  tdee: number;
}

export interface CreateProfileRequest {
  fullName: string;
  gender: string;
  heightCm: number;
  weightKg: number;
  dateOfBirth: string;
  goal: string;
  activityLevel: string;
  injuries?: string[];
  trainingLocation: string;
}
