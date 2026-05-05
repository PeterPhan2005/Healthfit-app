import React, { useEffect, useState } from 'react';
import {
  Box,
  Card,
  CardContent,
  Typography,
  Grid,
  Button,
  Chip,
  CircularProgress,
  Alert,
  Tabs,
  Tab,
  LinearProgress,
  Stack,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
} from '@mui/material';
import {
  CheckCircle,
  LocalFireDepartment,
  FitnessCenter,
} from '@mui/icons-material';
import { mealService } from '@/api/meal.service';
import { MealPlan4Week, MealSession, SessionMeal } from '@/types/meal.types';
import { toast } from 'react-toastify';

interface WeekViewProps {
  plan: MealPlan4Week | null;
  onRefresh: () => void;
}

export const MealPlan4WeekView: React.FC<WeekViewProps> = ({ plan, onRefresh }) => {
  const [selectedWeek, setSelectedWeek] = useState(1);
  const [selectedDay, setSelectedDay] = useState<MealSession | null>(null);
  const [detailDialogOpen, setDetailDialogOpen] = useState(false);
  const [completingMeal, setCompletingMeal] = useState<string | null>(null);

  useEffect(() => {
    // Auto-select current week and day
    if (plan && plan.sessions.length > 0) {
      const today = new Date().toISOString().split('T')[0];
      const todaySession = plan.sessions.find(s => s.sessionDate === today);
      if (todaySession) {
        setSelectedWeek(todaySession.weekNumber);
      }
    }
  }, [plan]);

  const weekSessions = plan?.sessions.filter(s => s.weekNumber === selectedWeek) || [];

  const handleCompleteMeal = async (sessionMeal: SessionMeal) => {
    if (sessionMeal.completionStatus === 'COMPLETED') {
      toast.info('Meal already logged!');
      return;
    }

    try {
      setCompletingMeal(sessionMeal.id);
      const res = await mealService.completeSessionMeal(sessionMeal.id);
      
      if (res.success) {
        toast.success(`✅ Logged: ${sessionMeal.mealName}`);
        onRefresh();
      } else {
        toast.error(res.message || 'Failed to log meal');
      }
    } catch (error: any) {
      toast.error(error.response?.data?.message || 'Error logging meal');
    } finally {
      setCompletingMeal(null);
    }
  };

  const getMealTypeColor = (type: string) => {
    switch (type) {
      case 'BREAKFAST':
        return '#FFA726';
      case 'LUNCH':
        return '#66BB6A';
      case 'DINNER':
        return '#42A5F5';
      case 'SNACK':
        return '#AB47BC';
      default:
        return '#90A4AE';
    }
  };

  const getDayName = (dayOfWeek: string) => {
    const days: Record<string, string> = {
      MONDAY: 'Mon',
      TUESDAY: 'Tue',
      WEDNESDAY: 'Wed',
      THURSDAY: 'Thu',
      FRIDAY: 'Fri',
      SATURDAY: 'Sat',
      SUNDAY: 'Sun',
    };
    return days[dayOfWeek] || dayOfWeek;
  };

  const isPastDate = (dateStr: string) => {
    const date = new Date(dateStr);
    const today = new Date();
    today.setHours(0, 0, 0, 0);
    date.setHours(0, 0, 0, 0);
    return date < today;
  };

  const isToday = (dateStr: string) => {
    const date = new Date(dateStr);
    const today = new Date();
    return date.toDateString() === today.toDateString();
  };

  if (!plan) {
    return (
      <Alert severity="info">
        No active meal plan. Generate a new 4-week plan to get started!
      </Alert>
    );
  }

  return (
    <Box>
      {/* Week Tabs */}
      <Tabs
        value={selectedWeek - 1}
        onChange={(_, newValue) => setSelectedWeek(newValue + 1)}
        sx={{ mb: 3, borderBottom: 1, borderColor: 'divider' }}
      >
        {[1, 2, 3, 4].map((week) => (
          <Tab key={week} label={`Week ${week}`} />
        ))}
      </Tabs>

      {/* Days Grid */}
      <Grid container spacing={2}>
        {weekSessions.map((session) => {
          const totalCal = session.meals.reduce((sum, m) => sum + m.plannedCalories, 0);
          const completedMeals = session.meals.filter(m => m.completionStatus === 'COMPLETED').length;
          const pendingMeals = session.meals.filter(m => m.completionStatus === 'PENDING').length;
          const past = isPastDate(session.sessionDate);
          const today = isToday(session.sessionDate);

          return (
            <Grid item xs={12} sm={6} md={4} lg={3} key={session.sessionId}>
              <Card
                sx={{
                  cursor: 'pointer',
                  border: today ? '2px solid #1976d2' : undefined,
                  boxShadow: today ? 3 : 1,
                  opacity: past && completedMeals === 0 ? 0.6 : 1,
                  transition: 'all 0.2s',
                  '&:hover': {
                    boxShadow: 4,
                    transform: 'translateY(-2px)',
                  },
                }}
                onClick={() => {
                  setSelectedDay(session);
                  setDetailDialogOpen(true);
                }}
              >
                <CardContent>
                  {/* Date Header */}
                  <Stack direction="row" justifyContent="space-between" alignItems="center" mb={1}>
                    <Typography variant="subtitle2" fontWeight="bold">
                      {getDayName(session.dayOfWeek)}
                    </Typography>
                    {session.isWorkoutDay && (
                      <Chip
                        icon={<FitnessCenter />}
                        label="Workout"
                        size="small"
                        color="primary"
                        variant="outlined"
                      />
                    )}
                  </Stack>

                  <Typography variant="caption" color="text.secondary" display="block" mb={1}>
                    {new Date(session.sessionDate).toLocaleDateString('en-US', {
                      month: 'short',
                      day: 'numeric',
                    })}
                  </Typography>

                  {/* Target Calories */}
                  <Stack direction="row" spacing={1} alignItems="center" mb={1}>
                    <LocalFireDepartment fontSize="small" color="error" />
                    <Typography variant="body2" fontWeight="medium">
                      {Math.round(session.targetCalories)} cal
                    </Typography>
                  </Stack>

                  {/* Progress */}
                  <Box mb={1}>
                    <LinearProgress
                      variant="determinate"
                      value={(completedMeals / session.meals.length) * 100}
                      sx={{ height: 6, borderRadius: 1 }}
                    />
                  </Box>

                  <Typography variant="caption" color="text.secondary">
                    {completedMeals}/{session.meals.length} meals logged
                  </Typography>

                  {/* Meal Types Preview */}
                  <Stack direction="row" spacing={0.5} mt={1} flexWrap="wrap">
                    {session.meals.slice(0, 4).map((meal) => (
                      <Chip
                        key={meal.id}
                        label={meal.mealType.charAt(0)}
                        size="small"
                        sx={{
                          bgcolor: getMealTypeColor(meal.mealType),
                          color: 'white',
                          fontSize: '0.65rem',
                          height: 20,
                          '& .MuiChip-label': { px: 0.5 },
                        }}
                      />
                    ))}
                  </Stack>
                </CardContent>
              </Card>
            </Grid>
          );
        })}
      </Grid>

      {/* Day Detail Dialog */}
      <Dialog
        open={detailDialogOpen}
        onClose={() => setDetailDialogOpen(false)}
        maxWidth="md"
        fullWidth
      >
        {selectedDay && (
          <>
            <DialogTitle>
              <Stack direction="row" justifyContent="space-between" alignItems="center">
                <Box>
                  <Typography variant="h6">
                    {getDayName(selectedDay.dayOfWeek)} - Week {selectedDay.weekNumber}
                  </Typography>
                  <Typography variant="caption" color="text.secondary">
                    {new Date(selectedDay.sessionDate).toLocaleDateString('en-US', {
                      weekday: 'long',
                      year: 'numeric',
                      month: 'long',
                      day: 'numeric',
                    })}
                  </Typography>
                </Box>
                {selectedDay.isWorkoutDay && (
                  <Chip icon={<FitnessCenter />} label="Workout Day" color="primary" />
                )}
              </Stack>
            </DialogTitle>

            <DialogContent dividers>
              {/* Calories Info */}
              <Card sx={{ mb: 2, bgcolor: 'primary.light', color: 'primary.contrastText' }}>
                <CardContent>
                  <Stack direction="row" spacing={3} justifyContent="space-around">
                    <Box textAlign="center">
                      <Typography variant="caption">TDEE</Typography>
                      <Typography variant="h6">{Math.round(selectedDay.tdee || 0)}</Typography>
                    </Box>
                    {selectedDay.caloriesBurned && selectedDay.caloriesBurned > 0 && (
                      <>
                        <Typography variant="h6">+</Typography>
                        <Box textAlign="center">
                          <Typography variant="caption">Workout Burned</Typography>
                          <Typography variant="h6">
                            {Math.round(selectedDay.caloriesBurned)}
                          </Typography>
                        </Box>
                      </>
                    )}
                    <Typography variant="h6">=</Typography>
                    <Box textAlign="center">
                      <Typography variant="caption">Target</Typography>
                      <Typography variant="h6" fontWeight="bold">
                        {Math.round(selectedDay.targetCalories)}
                      </Typography>
                    </Box>
                  </Stack>
                </CardContent>
              </Card>

              {/* Meals List */}
              <Stack spacing={2}>
                {['BREAKFAST', 'LUNCH', 'DINNER', 'SNACK'].map((type) => {
                  const mealsOfType = selectedDay.meals.filter((m) => m.mealType === type);
                  if (mealsOfType.length === 0) return null;

                  return (
                    <Box key={type}>
                      <Typography
                        variant="subtitle2"
                        fontWeight="bold"
                        gutterBottom
                        sx={{ color: getMealTypeColor(type) }}
                      >
                        {type}
                      </Typography>
                      <Stack spacing={1}>
                        {mealsOfType.map((meal) => (
                          <Card
                            key={meal.id}
                            variant="outlined"
                            sx={{
                              bgcolor:
                                meal.completionStatus === 'COMPLETED'
                                  ? 'success.lighter'
                                  : undefined,
                            }}
                          >
                            <CardContent>
                              <Stack direction="row" justifyContent="space-between" alignItems="start">
                                <Box flex={1}>
                                  <Typography variant="body1" fontWeight="medium">
                                    {meal.mealName}
                                  </Typography>
                                  {meal.description && (
                                    <Typography variant="caption" color="text.secondary" display="block">
                                      {meal.description}
                                    </Typography>
                                  )}
                                  <Typography variant="body2" color="text.secondary" mt={0.5}>
                                    {meal.plannedQuantity} {meal.unit || 'serving'} • {Math.round(meal.plannedCalories)} cal
                                  </Typography>
                                  <Stack direction="row" spacing={1} mt={0.5}>
                                    <Typography variant="caption">
                                      P: {Math.round(meal.plannedProtein)}g
                                    </Typography>
                                    <Typography variant="caption">
                                      C: {Math.round(meal.plannedCarbs)}g
                                    </Typography>
                                    <Typography variant="caption">
                                      F: {Math.round(meal.plannedFat)}g
                                    </Typography>
                                  </Stack>
                                </Box>

                                {meal.completionStatus === 'COMPLETED' ? (
                                  <Chip
                                    icon={<CheckCircle />}
                                    label="Logged"
                                    color="success"
                                    size="small"
                                  />
                                ) : meal.completionStatus === 'SKIPPED' ? (
                                  <Chip label="Skipped" size="small" />
                                ) : (
                                  <Button
                                    size="small"
                                    variant="contained"
                                    startIcon={
                                      completingMeal === meal.id ? (
                                        <CircularProgress size={16} color="inherit" />
                                      ) : (
                                        <CheckCircle />
                                      )
                                    }
                                    onClick={() => handleCompleteMeal(meal)}
                                    disabled={completingMeal === meal.id}
                                  >
                                    Log
                                  </Button>
                                )}
                              </Stack>
                            </CardContent>
                          </Card>
                        ))}
                      </Stack>
                    </Box>
                  );
                })}
              </Stack>
            </DialogContent>

            <DialogActions>
              <Button onClick={() => setDetailDialogOpen(false)}>Close</Button>
            </DialogActions>
          </>
        )}
      </Dialog>
    </Box>
  );
};
