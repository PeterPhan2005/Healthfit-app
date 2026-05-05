import React from 'react';
import {
  Box,
  Card,
  CardContent,
  Typography,
  Paper,
  Stack,
  IconButton,
  Chip,
  Divider,
  List,
  ListItem,
  Button,
  Alert,
} from '@mui/material';
import {
  NavigateBefore,
  NavigateNext,
  LocalFireDepartment,
  CheckCircle,
} from '@mui/icons-material';
import { MealSession, SessionMeal } from '@/types/meal.types';

interface MealPlanDayViewProps {
  sessions: MealSession[];
  currentDayIndex: number;
  onPrevious: () => void;
  onNext: () => void;
  canGoPrevious: boolean;
  canGoNext: boolean;
  onCompleteMeal: (mealId: string) => void;
  isToday: boolean;
}

export const MealPlanDayView: React.FC<MealPlanDayViewProps> = ({
  sessions,
  currentDayIndex,
  onPrevious,
  onNext,
  canGoPrevious,
  canGoNext,
  onCompleteMeal,
  isToday,
}) => {
  const currentSession = sessions[currentDayIndex];

  if (!currentSession) {
    return (
      <Alert severity="info">
        No meal plan available. Generate a new plan to get started!
      </Alert>
    );
  }

  const completedMeals = currentSession.meals?.filter(m => m.completionStatus === 'COMPLETED')?.length || 0;
  const totalMeals = currentSession.meals?.length || 0;

  return (
    <>
      {/* Day Navigation */}
      <Paper sx={{ p: 2, mb: 2 }}>
        <Stack direction="row" justifyContent="center" alignItems="center" spacing={2}>
          <IconButton onClick={onPrevious} disabled={!canGoPrevious} size="large">
            <NavigateBefore />
          </IconButton>
          <Box sx={{ minWidth: 350, textAlign: 'center' }}>
            <Typography variant="h5" fontWeight="bold">
              {currentSession.dayOfWeek}
            </Typography>
            <Typography variant="body1" color="text.secondary">
              {new Date(currentSession.sessionDate).toLocaleDateString('en-US', {
                weekday: 'long',
                month: 'long',
                day: 'numeric',
                year: 'numeric'
              })}
            </Typography>
          </Box>
          <IconButton onClick={onNext} disabled={!canGoNext} size="large">
            <NavigateNext />
          </IconButton>
        </Stack>
      </Paper>

      {/* Meal Session Card */}
      <Card>
        <CardContent>
          <Box mb={2}>
            <Typography variant="h6" fontWeight="bold">
              {currentSession.dayOfWeek}
            </Typography>
            <Typography variant="body2" color="text.secondary" mb={1}>
              {new Date(currentSession.sessionDate).toLocaleDateString('en-US', { 
                weekday: 'long', 
                year: 'numeric', 
                month: 'long', 
                day: 'numeric' 
              })}
            </Typography>
            <Stack direction="row" spacing={2} mt={1}>
              <Chip 
                icon={<LocalFireDepartment />}
                label={`${Math.round(currentSession.targetCalories)} kcal target`} 
                size="small" 
                color="warning"
              />
              <Chip 
                label={`${completedMeals}/${totalMeals} meals completed`} 
                size="small" 
                color={completedMeals === totalMeals ? 'success' : 'default'}
              />
              {currentSession.isWorkoutDay && (
                <Chip 
                  label="Workout Day" 
                  size="small" 
                  color="primary"
                />
              )}
            </Stack>
          </Box>

          <Divider sx={{ my: 2 }} />

          <List>
            {currentSession.meals?.map((meal: SessionMeal, index: number) => {
              const isCompleted = meal.completionStatus === 'COMPLETED';
              return (
                <React.Fragment key={meal.id}>
                  <ListItem
                    sx={{
                      flexDirection: { xs: 'column', sm: 'row' },
                      alignItems: { xs: 'flex-start', sm: 'center' },
                      gap: 2,
                      opacity: isCompleted ? 0.6 : 1,
                      backgroundColor: isCompleted ? 'action.hover' : 'transparent',
                    }}
                  >
                    <Box flex={1}>
                      <Stack direction="row" spacing={1} alignItems="center">
                        {isCompleted && <CheckCircle color="success" fontSize="small" />}
                        <Typography 
                          variant="body1" 
                          fontWeight="bold"
                          sx={{ textDecoration: isCompleted ? 'line-through' : 'none' }}
                        >
                          {meal.mealType}
                        </Typography>
                      </Stack>
                      
                      <Typography variant="body2" color="text.secondary">
                        {meal.mealName}
                      </Typography>
                      
                      <Typography variant="body2" color="text.secondary" mt={0.5}>
                        {Math.round(meal.plannedCalories)} kcal • 
                        P: {Math.round(meal.plannedProtein)}g • 
                        C: {Math.round(meal.plannedCarbs)}g • 
                        F: {Math.round(meal.plannedFat)}g
                      </Typography>
                      
                      {meal.description && (
                        <Typography variant="caption" color="text.secondary" mt={0.5}>
                          {meal.description}
                        </Typography>
                      )}
                    </Box>

                    <Button
                      size="small"
                      variant="contained"
                      startIcon={<CheckCircle />}
                      onClick={() => onCompleteMeal(meal.id)}
                      disabled={isCompleted || !isToday}
                    >
                      {isCompleted ? 'Completed' : 'Complete'}
                    </Button>
                  </ListItem>
                  {index < currentSession.meals.length - 1 && (
                    <Divider />
                  )}
                </React.Fragment>
              );
            })}
          </List>
        </CardContent>
      </Card>
    </>
  );
};
