import React, { useEffect, useState } from 'react';
import {
  Box,
  Toolbar,
  Typography,
  Card,
  CardContent,
  Button,
  CircularProgress,
  Grid,
  Stack,
  Divider,
  Tabs,
  Tab,
  Paper,
  LinearProgress,
  Chip,
} from '@mui/material';
import {
  Restaurant,
  Add,
  LocalFireDepartment,
  CalendarMonth,
  TrendingUp,
} from '@mui/icons-material';
import { Sidebar } from '@/components/Sidebar';
import { Navbar } from '@/components/Navbar';
import { MealPlanDayView } from '@/components/MealPlanDayView';
import { ManualMealLogDialog } from '@/components/ManualMealLogDialog';
import { MealHistory } from '@/components/MealHistory';
import { mealService } from '@/api/meal.service';
import { MealPlan4Week, MealSession } from '@/types/meal.types';
import { toast } from 'react-toastify';

interface MealStats {
  totalDaysLogged: number;
  totalMealsLogged: number;
  totalCalories: number;
  avgDailyCalories: number;
  currentStreak: number;
}

const MealPlan4WeekPage: React.FC = () => {
  const [loading, setLoading] = useState(true);
  const [generating, setGenerating] = useState(false);
  const [activePlan, setActivePlan] = useState<MealPlan4Week | null>(null);
  const [allSessions, setAllSessions] = useState<MealSession[]>([]);
  const [currentDayIndex, setCurrentDayIndex] = useState(0);
  const [logDialogOpen, setLogDialogOpen] = useState(false);
  const [activeTab, setActiveTab] = useState<'plan' | 'history'>('plan');
  const [stats, setStats] = useState<MealStats>({
    totalDaysLogged: 0,
    totalMealsLogged: 0,
    totalCalories: 0,
    avgDailyCalories: 0,
    currentStreak: 0,
  });

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    try {
      setLoading(true);

      // Load active 4-week plan
      const planRes = await mealService.getActivePlanDetailed();
      if (planRes.success && planRes.data) {
        const plan = planRes.data;
        setActivePlan(plan);
        
        // Extract all sessions
        const sessions: MealSession[] = plan.sessions || [];
        
        // Get plan start date
        const planStartDate = new Date(plan.startDate);
        planStartDate.setHours(0, 0, 0, 0);
        
        // Filter sessions from start date onwards
        const pendingSessions = sessions.filter(s => {
          const sessionDate = new Date(s.sessionDate);
          sessionDate.setHours(0, 0, 0, 0);
          return sessionDate >= planStartDate;
        });
        
        setAllSessions(pendingSessions);
        
        // Find today's session or nearest available
        const today = new Date();
        today.setHours(0, 0, 0, 0);
        
        let startIndex = pendingSessions.findIndex(s => {
          const sessionDate = new Date(s.sessionDate);
          sessionDate.setHours(0, 0, 0, 0);
          return sessionDate.getTime() === today.getTime();
        });
        
        if (startIndex === -1) {
          startIndex = pendingSessions.findIndex(s => {
            const sessionDate = new Date(s.sessionDate);
            sessionDate.setHours(0, 0, 0, 0);
            return sessionDate >= today;
          });
        }
        
        setCurrentDayIndex(startIndex >= 0 ? startIndex : 0);
      } else {
        setActivePlan(null);
        setAllSessions([]);
      }

      // Load lifetime stats
      const statsRes = await mealService.getLifetimeStats();
      if (statsRes.success && statsRes.data) {
        setStats({
          totalDaysLogged: statsRes.data.totalDaysLogged || 0,
          totalMealsLogged: statsRes.data.totalMealsLogged || 0,
          totalCalories: statsRes.data.totalCalories || 0,
          avgDailyCalories: statsRes.data.avgDailyCalories || 0,
          currentStreak: statsRes.data.currentStreak || 0,
        });
      }
    } catch (error) {
      console.error('Error loading meal data:', error);
      toast.error('Failed to load meal data');
    } finally {
      setLoading(false);
    }
  };

  const handleGeneratePlan = async () => {
    try {
      setGenerating(true);
      toast.info('Generating 4-week meal plan... This may take a moment.');

      const res = await mealService.generate4WeekPlan();
      
      if (res.success) {
        toast.success('✅ 4-week meal plan generated successfully!');
        await loadData();
      } else {
        toast.error(res.message || 'Failed to generate meal plan');
      }
    } catch (error: any) {
      console.error('Error generating plan:', error);
      toast.error(error.response?.data?.message || 'Error generating meal plan');
    } finally {
      setGenerating(false);
    }
  };

  const handlePrevious = () => {
    if (currentDayIndex > 0) {
      setCurrentDayIndex(currentDayIndex - 1);
    }
  };

  const handleNext = () => {
    if (currentDayIndex < allSessions.length - 1) {
      setCurrentDayIndex(currentDayIndex + 1);
    }
  };

  const canGoPrevious = () => {
    return currentDayIndex > 0;
  };

  const canGoNext = () => {
    return currentDayIndex < allSessions.length - 1;
  };

  const isCurrentSessionToday = () => {
    if (!allSessions[currentDayIndex]) return false;
    
    const today = new Date();
    today.setHours(0, 0, 0, 0);
    
    const sessionDate = new Date(allSessions[currentDayIndex].sessionDate);
    sessionDate.setHours(0, 0, 0, 0);
    
    return sessionDate.getTime() === today.getTime();
  };

  const handleCompleteMeal = async (sessionMealId: string) => {
    try {
      const response = await mealService.completeSessionMeal(sessionMealId);
      if (response.success) {
        toast.success('Meal completed and logged!');
        await loadData();
      } else {
        toast.error(response.message || 'Failed to complete meal');
      }
    } catch (error: any) {
      console.error('Error completing meal:', error);
      toast.error(error.response?.data?.message || 'Failed to complete meal');
    }
  };

  return (
    <Box sx={{ display: 'flex', minHeight: '100vh', bgcolor: 'background.default' }}>
      <Sidebar />
      <Box component="main" sx={{ flexGrow: 1, width: '100%' }}>
        <Navbar />
        <Toolbar />

        <Box sx={{ p: 3 }}>
          {/* Header */}
          <Box display="flex" justifyContent="space-between" alignItems="center" mb={3}>
            <Typography variant="h4" fontWeight="bold">
              Meal Plan (4 Weeks)
            </Typography>
            <Stack direction="row" spacing={2}>
              <Button
                variant="outlined"
                startIcon={<Restaurant />}
                onClick={() => setLogDialogOpen(true)}
              >
                Log Meal
              </Button>
              <Button
                variant="contained"
                startIcon={generating ? <CircularProgress size={20} color="inherit" /> : <Add />}
                onClick={handleGeneratePlan}
                disabled={generating}
              >
                {generating ? 'Generating...' : 'Generate New Plan'}
              </Button>
            </Stack>
          </Box>

          {/* Tabs */}
          <Paper sx={{ mb: 3 }}>
            <Tabs value={activeTab} onChange={(_, newTab) => setActiveTab(newTab)}>
              <Tab label="Meal Plan" value="plan" />
              <Tab label="Meal History" value="history" />
            </Tabs>
          </Paper>

          {activeTab === 'plan' && (
            loading ? (
              <Box display="flex" justifyContent="center" my={10}>
                <CircularProgress />
              </Box>
            ) : (
              <Grid container spacing={3}>
                {/* Main Content */}
                <Grid item xs={12} md={8}>
                  <MealPlanDayView
                    sessions={allSessions}
                    currentDayIndex={currentDayIndex}
                    onPrevious={handlePrevious}
                    onNext={handleNext}
                    canGoPrevious={canGoPrevious()}
                    canGoNext={canGoNext()}
                    onCompleteMeal={handleCompleteMeal}
                    isToday={isCurrentSessionToday()}
                  />
                </Grid>

                {/* Stats Sidebar */}
                <Grid item xs={12} md={4}>
                  <Card>
                    <CardContent>
                      <Typography variant="h6" fontWeight="bold" mb={2}>
                        Lifetime Stats
                      </Typography>

                      <Stack spacing={3}>
                        <Box>
                          <Stack direction="row" justifyContent="space-between" alignItems="center" mb={1}>
                            <Typography variant="body2" color="text.secondary">
                              Current Streak
                            </Typography>
                            <Typography variant="h5" fontWeight="bold" color="primary">
                              {stats.currentStreak}
                            </Typography>
                          </Stack>
                          <Typography variant="caption" color="text.secondary">
                            days in a row
                          </Typography>
                        </Box>

                        <Divider />

                        <Box>
                          <Stack direction="row" justifyContent="space-between" mb={0.5}>
                            <Typography variant="body2" color="text.secondary">
                              Days Logged
                            </Typography>
                            <Typography variant="h6" fontWeight="bold">
                              {stats.totalDaysLogged}
                            </Typography>
                          </Stack>
                          <LinearProgress 
                            variant="determinate" 
                            value={Math.min((stats.totalDaysLogged / 100) * 100, 100)} 
                            sx={{ height: 6, borderRadius: 1 }}
                          />
                        </Box>

                        <Box>
                          <Stack direction="row" justifyContent="space-between" mb={0.5}>
                            <Typography variant="body2" color="text.secondary">
                              Meals Logged
                            </Typography>
                            <Typography variant="h6" fontWeight="bold">
                              {stats.totalMealsLogged}
                            </Typography>
                          </Stack>
                          <Typography variant="caption" color="text.secondary">
                            total meals tracked
                          </Typography>
                        </Box>

                        <Box>
                          <Stack direction="row" justifyContent="space-between" mb={0.5}>
                            <Typography variant="body2" color="text.secondary">
                              Total Calories
                            </Typography>
                            <Typography variant="h6" fontWeight="bold" color="warning.main">
                              {Math.round(stats.totalCalories).toLocaleString()}
                            </Typography>
                          </Stack>
                          <Typography variant="caption" color="text.secondary">
                            kcal consumed
                          </Typography>
                        </Box>

                        <Divider />

                        <Box>
                          <Stack direction="row" justifyContent="space-between" alignItems="center">
                            <Typography variant="body2" color="text.secondary">
                              Daily Average
                            </Typography>
                            <Chip 
                              icon={<TrendingUp />}
                              label={`${Math.round(stats.avgDailyCalories)} kcal/day`} 
                              size="small" 
                              color="success"
                            />
                          </Stack>
                          <Typography variant="caption" color="text.secondary" mt={0.5}>
                            Average daily intake
                          </Typography>
                        </Box>

                        {activePlan && (
                          <>
                            <Divider />
                            <Box>
                              <Typography variant="body2" color="text.secondary" mb={1}>
                                Current Plan
                              </Typography>
                              <Stack spacing={1}>
                                <Stack direction="row" justifyContent="space-between">
                                  <Typography variant="body2">Duration</Typography>
                                  <Typography variant="body2" fontWeight="bold">
                                    {activePlan.weeksDuration} weeks
                                  </Typography>
                                </Stack>
                                <Stack direction="row" justifyContent="space-between">
                                  <Typography variant="body2">Status</Typography>
                                  <Chip 
                                    label={activePlan.isActive ? 'Active' : 'Inactive'} 
                                    size="small" 
                                    color={activePlan.isActive ? 'success' : 'default'}
                                  />
                                </Stack>
                              </Stack>
                            </Box>
                          </>
                        )}
                      </Stack>
                    </CardContent>
                  </Card>
                </Grid>
              </Grid>
            )
          )}

          {/* History Tab */}
          {activeTab === 'history' && (
            <MealHistory onRefresh={loadData} />
          )}
        </Box>
      </Box>

      {/* Manual Meal Log Dialog */}
      <ManualMealLogDialog
        open={logDialogOpen}
        onClose={() => setLogDialogOpen(false)}
        onSuccess={() => {
          loadData(); // Refresh stats after logging
        }}
      />
    </Box>
  );
};

export default MealPlan4WeekPage;
