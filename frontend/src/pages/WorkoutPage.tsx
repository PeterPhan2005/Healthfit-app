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
  Chip,
  Alert,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  List,
  ListItem,
  ListItemText,
  Divider,
  TextField,
  Stack,
  IconButton,
  Paper,
  LinearProgress,
  Tabs,
  Tab,
  Pagination,
  Select,
  MenuItem,
  FormControl,
  InputLabel,
  Switch,
} from '@mui/material';
import { 
  Add, 
  FitnessCenter, 
  CheckCircle, 
  PlayArrow, 
  NavigateNext, 
  NavigateBefore,
  Info,
  LocalFireDepartment,
  TrendingUp,
  Notifications,
  NotificationsActive,
} from '@mui/icons-material';
import { Sidebar } from '@/components/Sidebar';
import { Navbar } from '@/components/Navbar';
import { workoutService } from '@/api/workout.service';
import { notificationService } from '@/api/notification.service';
import { toast } from 'react-toastify';

interface WorkoutStats {
  currentStreak: number;
  totalWorkouts: number;
  totalVolume: number;
  totalCalories: number;
  weeklyAverage: number;
}

const WorkoutPage: React.FC = () => {
  // Tab state
  const [activeTab, setActiveTab] = useState<'plan' | 'history'>('plan');
  
  // View state - only day view
  const [currentDayIndex, setCurrentDayIndex] = useState(0);
  
  // History state
  const [historyFilter, setHistoryFilter] = useState<'today' | 'week' | 'month' | 'all'>('week');
  const [historyPage, setHistoryPage] = useState(0);
  const [historyData, setHistoryData] = useState<any>(null);
  const [loadingHistory, setLoadingHistory] = useState(false);
  
  // Data state
  const [loading, setLoading] = useState(true);
  const [activePlan, setActivePlan] = useState<any>(null);
  const [allSessions, setAllSessions] = useState<any[]>([]);
  const [workoutLogs, setWorkoutLogs] = useState<any[]>([]);
  const [stats, setStats] = useState<WorkoutStats>({
    currentStreak: 0,
    totalWorkouts: 0,
    totalVolume: 0,
    totalCalories: 0,
    weeklyAverage: 0,
  });
  
  // Dialog state
  const [generating, setGenerating] = useState(false);
  const [logDialogOpen, setLogDialogOpen] = useState(false);
  const [detailDialogOpen, setDetailDialogOpen] = useState(false);
  const [selectedExercise, setSelectedExercise] = useState<any>(null);
  const [exerciseDetail, setExerciseDetail] = useState<any>(null);
  
  // Notification state
  const [notificationDialogOpen, setNotificationDialogOpen] = useState(false);
  const [reminderTime, setReminderTime] = useState({ hour: 18, minute: 0 });
  const [reminderEnabled, setReminderEnabled] = useState(true);
  const [hasReminder, setHasReminder] = useState(false);
  const [logData, setLogData] = useState({ 
    sets: '', 
    reps: '', 
    weightUsed: '', 
    durationMinutes: '',
    distanceKm: '',
  });

  useEffect(() => {
    loadWorkoutData();
    loadReminderSettings();
  }, []);

  useEffect(() => {
    if (activeTab === 'history') {
      loadHistory();
    }
  }, [activeTab, historyFilter, historyPage]);

  const loadWorkoutData = async () => {
    try {
      setLoading(true);
      
      // Load active plan
      const planRes = await workoutService.getActivePlan().catch(() => null);
      
      if (planRes?.success && planRes.data) {
        const plan = planRes.data;
        setActivePlan(plan);
        
        // Extract all sessions from all weeks
        const sessions: any[] = [];
        plan.weeks?.forEach((week: any) => {
          week.sessions?.forEach((session: any) => {
            sessions.push(session);
          });
        });
        
        // Get plan created date (when plan was generated)
        const planCreatedDate = new Date(plan.createdAt);
        planCreatedDate.setHours(0, 0, 0, 0);
        
        // Filter sessions: show only from created date onwards
        const pendingSessions = sessions.filter(s => {
          const sessionDate = new Date(s.sessionDate);
          sessionDate.setHours(0, 0, 0, 0);
          return sessionDate >= planCreatedDate;
        });
        
        setAllSessions(pendingSessions);
        
        // Find today's session or nearest available session
        const today = new Date();
        today.setHours(0, 0, 0, 0);
        
        let startIndex = pendingSessions.findIndex(s => {
          const sessionDate = new Date(s.sessionDate);
          sessionDate.setHours(0, 0, 0, 0);
          return sessionDate.getTime() === today.getTime();
        });
        
        // If no session for today, find next available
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
      
      // Load lifetime stats from backend
      const statsRes = await workoutService.getLifetimeStats().catch((err) => {
        console.error('Error loading stats:', err);
        return null;
      });
      
      if (statsRes?.success && statsRes.data) {
        console.log('Lifetime stats loaded:', statsRes.data);
        setStats({
          currentStreak: statsRes.data.currentStreak || 0,
          totalWorkouts: statsRes.data.totalWorkouts || 0,
          totalVolume: statsRes.data.totalVolume || 0,
          totalCalories: statsRes.data.totalCalories || 0,
          weeklyAverage: statsRes.data.weeklyAverage || 0,
        });
      } else {
        console.log('No stats available');
      }
      
    } catch (error) {
      console.error('Error loading workout data:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleGeneratePlan = async () => {
    try {
      setGenerating(true);
      const response = await workoutService.generatePlan();
      
      if (response.success) {
        toast.success('Workout plan generated successfully!');
        await loadWorkoutData();
      } else {
        toast.error(response.message || 'Failed to generate workout plan');
      }
    } catch (error: any) {
      console.error('Generate plan error:', error);
      toast.error(error.response?.data?.message || 'Failed to generate workout plan');
    } finally {
      setGenerating(false);
    }
  };

  const handleOpenLogDialog = (exercise: any) => {
    setSelectedExercise(exercise);
    
    // Pre-fill with suggested values from plan
    setLogData({ 
      sets: exercise.sets?.toString() || '', 
      reps: exercise.reps?.toString() || '', 
      weightUsed: exercise.weightKg?.toString() || '0',
      durationMinutes: exercise.durationMinutes?.toString() || '',
      distanceKm: exercise.distanceKm?.toString() || '',
    });
    
    setLogDialogOpen(true);
  };

  const handleLogExercise = async () => {
    if (!selectedExercise) return;
    
    // Validate required fields based on exercise type
    const isCardio = selectedExercise.exerciseType === 'CARDIO';
    
    if (!isCardio && (!logData.sets || !logData.reps)) {
      toast.error('Please fill in sets and reps');
      return;
    }
    
    if (isCardio && !logData.durationMinutes) {
      toast.error('Please fill in duration');
      return;
    }

    try {
      const requestData: any = {
        sessionExerciseId: selectedExercise.id,
      };
      
      // Add non-null fields only - match backend DTO field names
      if (logData.sets) requestData.sets = parseInt(logData.sets);
      if (logData.reps) requestData.reps = parseInt(logData.reps);
      if (logData.weightUsed) requestData.weightKg = parseFloat(logData.weightUsed);
      if (logData.durationMinutes) requestData.durationMinutes = parseInt(logData.durationMinutes);
      if (logData.distanceKm) requestData.distanceKm = parseFloat(logData.distanceKm);
      
      const response = await workoutService.createLog(requestData);
      
      if (response.success) {
        toast.success('Exercise logged successfully!');
        setLogDialogOpen(false);
        await loadWorkoutData();
      } else {
        toast.error(response.message || 'Failed to log exercise');
      }
    } catch (error: any) {
      console.error('Log exercise error:', error);
      toast.error(error.response?.data?.message || 'Failed to log exercise');
    }
  };

  const handleCompleteAsPlanned = async (sessionExerciseId: number) => {
    try {
      const response = await workoutService.completeAsPlanned(sessionExerciseId);
      
      if (response.success) {
        toast.success('Exercise completed as planned!');
        await loadWorkoutData();
      } else {
        toast.error(response.message || 'Failed to complete exercise');
      }
    } catch (error: any) {
      console.error('Complete exercise error:', error);
      toast.error(error.response?.data?.message || 'Failed to complete exercise');
    }
  };

  const handleViewExerciseDetail = async (exerciseId: number) => {
    try {
      console.log('Fetching exercise detail for ID:', exerciseId);
      const response = await workoutService.getExerciseDetail(exerciseId);
      console.log('Exercise detail response:', response);
      
      // Backend returns direct object (ExerciseDetailDTO), not wrapped in ApiResponse
      if (response && response.id) {
        console.log('Setting exercise detail:', response);
        setExerciseDetail(response);
        setDetailDialogOpen(true);
      } else {
        console.error('Invalid response structure:', response);
        toast.error('Failed to load exercise details');
      }
    } catch (error: any) {
      console.error('Get exercise detail error:', error);
      console.error('Error response:', error.response);
      toast.error(error.response?.data?.message || 'Failed to load exercise details');
    }
  };

  const loadHistory = async () => {
    try {
      setLoadingHistory(true);
      
      // Calculate date range based on filter
      const today = new Date();
      let startDate: string | undefined;
      let endDate = today.toISOString().split('T')[0];
      
      switch (historyFilter) {
        case 'today':
          startDate = endDate;
          break;
        case 'week':
          const weekAgo = new Date(today);
          weekAgo.setDate(weekAgo.getDate() - 7);
          startDate = weekAgo.toISOString().split('T')[0];
          break;
        case 'month':
          const monthAgo = new Date(today);
          monthAgo.setMonth(monthAgo.getMonth() - 1);
          startDate = monthAgo.toISOString().split('T')[0];
          break;
        case 'all':
          startDate = undefined;
          endDate = undefined as any;
          break;
      }
      
      const response = await workoutService.getWorkoutLogsWithPagination(
        startDate,
        endDate,
        historyPage,
        10
      );
      
      if (response.success && response.data) {
        setHistoryData(response.data);
      }
    } catch (error) {
      console.error('Error loading history:', error);
      toast.error('Failed to load workout history');
    } finally {
      setLoadingHistory(false);
    }
  };

  // Simple day-only navigation through linear session array
  const getCurrentSessions = () => {
    return allSessions[currentDayIndex] ? [allSessions[currentDayIndex]] : [];
  };

  const isCurrentSessionToday = () => {
    if (!allSessions[currentDayIndex]) return false;
    
    const today = new Date();
    today.setHours(0, 0, 0, 0);
    
    const sessionDate = new Date(allSessions[currentDayIndex].sessionDate);
    sessionDate.setHours(0, 0, 0, 0);
    
    return sessionDate.getTime() === today.getTime();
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

  const loadReminderSettings = async () => {
    try {
      const response = await notificationService.getReminder();
      if (response.success && response.data) {
        setReminderTime({ 
          hour: response.data.reminderHour, 
          minute: response.data.reminderMinute 
        });
        setReminderEnabled(response.data.isEnabled);
        setHasReminder(true);
      } else {
        // No reminder found, set default values
        setReminderTime({ hour: 18, minute: 0 });
        setReminderEnabled(false);
        setHasReminder(false);
      }
    } catch (error: any) {
      console.error('Error loading reminder settings:', error);
      // On error, set default values
      setReminderTime({ hour: 18, minute: 0 });
      setReminderEnabled(false);
      setHasReminder(false);
    }
  };

  const handleOpenNotificationSettings = async () => {
    await loadReminderSettings();
    setNotificationDialogOpen(true);
  };

  const handleSaveNotification = async () => {
    try {
      const response = await notificationService.setReminder(reminderTime.hour, reminderTime.minute);
      if (response.success) {
        toast.success('Workout reminder set successfully!');
        setHasReminder(true);
        await loadReminderSettings();
        setNotificationDialogOpen(false);
      } else {
        toast.error(response.message || 'Failed to set reminder');
      }
    } catch (error: any) {
      console.error('Error saving reminder:', error);
      toast.error(error.response?.data?.message || 'Failed to save reminder');
    }
  };

  const handleToggleReminder = async () => {
    try {
      const response = await notificationService.toggleReminder();
      if (response.success) {
        const newStatus = response.data.isEnabled;
        setReminderEnabled(newStatus);
        toast.success(newStatus ? 'Workout reminder enabled' : 'Workout reminder disabled');
      } else {
        toast.error(response.message || 'Failed to toggle reminder');
      }
    } catch (error: any) {
      console.error('Error toggling reminder:', error);
      toast.error(error.response?.data?.message || 'Failed to toggle reminder');
    }
  };

  const currentSessions = getCurrentSessions();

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
              Workout
            </Typography>
            <Stack direction="row" spacing={2}>
              <IconButton 
                onClick={handleOpenNotificationSettings}
                title="Workout Reminders"
                color={reminderEnabled ? 'primary' : 'default'}
              >
                {reminderEnabled ? <NotificationsActive /> : <Notifications />}
              </IconButton>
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
              <Tab label="Workout Plan" value="plan" />
              <Tab label="Workout History" value="history" />
            </Tabs>
          </Paper>

          {activeTab === 'plan' && (
            loading ? (
              <Box display="flex" justifyContent="center" my={10}>
                <CircularProgress />
              </Box>
            ) : !activePlan ? (
              <Alert severity="info" sx={{ maxWidth: 600, mx: 'auto' }}>
                No active workout plan. Click "Generate New Plan" to get started!
              </Alert>
            ) : (
              <Grid container spacing={3}>
              {/* Main Content */}
              <Grid item xs={12} md={8}>
                {/* Day Navigation */}
                <Paper sx={{ p: 2, mb: 2 }}>
                  <Stack direction="row" justifyContent="center" alignItems="center" spacing={2}>
                    <IconButton onClick={handlePrevious} disabled={!canGoPrevious()} size="large">
                      <NavigateBefore />
                    </IconButton>
                    <Box sx={{ minWidth: 350, textAlign: 'center' }}>
                      {currentSessions[0] && (
                        <>
                          <Typography variant="h5" fontWeight="bold">
                            {currentSessions[0].dayOfWeek}
                          </Typography>
                          <Typography variant="body1" color="text.secondary">
                            {new Date(currentSessions[0].sessionDate).toLocaleDateString('en-US', {
                              weekday: 'long',
                              month: 'long',
                              day: 'numeric',
                              year: 'numeric'
                            })}
                          </Typography>
                        </>
                      )}
                    </Box>
                    <IconButton onClick={handleNext} disabled={!canGoNext()} size="large">
                      <NavigateNext />
                    </IconButton>
                  </Stack>
                </Paper>

                {/* Sessions Display */}
                {currentSessions.length === 0 ? (
                  <Alert severity="info">
                    No workouts available for this day.
                  </Alert>
                ) : (
                  currentSessions.map((session) => (
                    <Card key={session.id} sx={{ mb: 2 }}>
                      <CardContent>
                        <Box mb={2}>
                          <Typography variant="h6" fontWeight="bold">
                            {session.dayOfWeek}
                          </Typography>
                          <Typography variant="body2" color="text.secondary" mb={1}>
                            {new Date(session.sessionDate).toLocaleDateString('en-US', { 
                              weekday: 'long', 
                              year: 'numeric', 
                              month: 'long', 
                              day: 'numeric' 
                            })}
                          </Typography>
                          <Stack direction="row" spacing={2} mt={1}>
                            <Chip 
                              icon={<FitnessCenter />}
                              label={`~${session.estimatedDurationMinutes} min`} 
                              size="small" 
                            />
                            <Chip 
                              icon={<LocalFireDepartment />}
                              label={`~${session.totalCaloriesBurned} kcal`} 
                              size="small" 
                              color="warning"
                            />
                          </Stack>
                        </Box>

                        <Divider sx={{ my: 2 }} />

                        <List>
                          {session.exercises?.map((exercise: any, index: number) => {
                            const isCompleted = exercise.completionStatus === 'COMPLETED';
                            return (
                            <React.Fragment key={exercise.id}>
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
                                      {exercise.exerciseName}
                                    </Typography>
                                    <IconButton 
                                      size="small" 
                                      onClick={() => handleViewExerciseDetail(exercise.exerciseId)}
                                    >
                                      <Info fontSize="small" />
                                    </IconButton>
                                  </Stack>
                                  
                                  <Typography variant="body2" color="text.secondary">
                                    {exercise.sets ? (
                                      `${exercise.sets} sets × ${exercise.reps} reps`
                                    ) : (
                                      `${exercise.durationMinutes} min${exercise.distanceKm ? ` • ${exercise.distanceKm} km` : ''}`
                                    )}
                                    {exercise.restSeconds && ` • Rest: ${exercise.restSeconds}s`}
                                    {exercise.weightKg && ` • ${exercise.weightKg} kg`}
                                  </Typography>
                                  
                                  <Stack direction="row" spacing={0.5} mt={1} flexWrap="wrap">
                                    {exercise.exerciseType && (
                                      <Chip label={exercise.exerciseType} size="small" />
                                    )}
                                    {exercise.primaryMuscleGroup && (
                                      <Chip label={exercise.primaryMuscleGroup} size="small" color="primary" />
                                    )}
                                  </Stack>
                                </Box>

                                <Stack direction="row" spacing={1}>
                                  <Button
                                    size="small"
                                    startIcon={<PlayArrow />}
                                    onClick={() => handleOpenLogDialog(exercise)}
                                    variant="outlined"
                                    disabled={isCompleted || !isCurrentSessionToday()}
                                  >
                                    Log
                                  </Button>
                                  <Button
                                    size="small"
                                    variant="contained"
                                    startIcon={<CheckCircle />}
                                    onClick={() => handleCompleteAsPlanned(exercise.id)}
                                    disabled={isCompleted || !isCurrentSessionToday()}
                                  >
                                    {isCompleted ? 'Completed' : 'As Planned'}
                                  </Button>
                                </Stack>
                              </ListItem>
                              {index < session.exercises.length - 1 && (
                                <Divider />
                              )}
                            </React.Fragment>
                          )})}
                        </List>
                      </CardContent>
                    </Card>
                  ))
                )}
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
                            Total Workouts
                          </Typography>
                          <Typography variant="h6" fontWeight="bold">
                            {stats.totalWorkouts}
                          </Typography>
                        </Stack>
                        <LinearProgress 
                          variant="determinate" 
                          value={Math.min((stats.totalWorkouts / 100) * 100, 100)} 
                          sx={{ height: 6, borderRadius: 1 }}
                        />
                      </Box>

                      <Box>
                        <Stack direction="row" justifyContent="space-between" mb={0.5}>
                          <Typography variant="body2" color="text.secondary">
                            Total Volume
                          </Typography>
                          <Typography variant="h6" fontWeight="bold">
                            {stats.totalVolume} kg
                          </Typography>
                        </Stack>
                        <Typography variant="caption" color="text.secondary">
                          kg lifted (sets × reps × weight)
                        </Typography>
                      </Box>

                      <Box>
                        <Stack direction="row" justifyContent="space-between" mb={0.5}>
                          <Typography variant="body2" color="text.secondary">
                            Total Calories
                          </Typography>
                          <Typography variant="h6" fontWeight="bold" color="warning.main">
                            {stats.totalCalories}
                          </Typography>
                        </Stack>
                        <Typography variant="caption" color="text.secondary">
                          kcal burned
                        </Typography>
                      </Box>

                      <Divider />

                      <Box>
                        <Stack direction="row" justifyContent="space-between" alignItems="center">
                          <Typography variant="body2" color="text.secondary">
                            Weekly Average
                          </Typography>
                          <Chip 
                            icon={<TrendingUp />}
                            label={`${stats.weeklyAverage} workouts/week`} 
                            size="small" 
                            color="success"
                          />
                        </Stack>
                        <Typography variant="caption" color="text.secondary" mt={0.5}>
                          Last 12 weeks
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
                              {activePlan.goal && (
                                <Stack direction="row" justifyContent="space-between">
                                  <Typography variant="body2">Goal</Typography>
                                  <Chip 
                                    label={activePlan.goal.replace(/_/g, ' ')} 
                                    size="small" 
                                    color="primary"
                                  />
                                </Stack>
                              )}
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
            <Box>
              {/* Filter Controls */}
              <Paper sx={{ p: 2, mb: 3 }}>
                <Stack direction="row" spacing={2} alignItems="center">
                  <FormControl size="small" sx={{ minWidth: 150 }}>
                    <InputLabel>Time Range</InputLabel>
                    <Select
                      value={historyFilter}
                      label="Time Range"
                      onChange={(e) => {
                        setHistoryFilter(e.target.value as any);
                        setHistoryPage(0);
                      }}
                    >
                      <MenuItem value="today">Today</MenuItem>
                      <MenuItem value="week">Last 7 Days</MenuItem>
                      <MenuItem value="month">Last 30 Days</MenuItem>
                      <MenuItem value="all">All Time</MenuItem>
                    </Select>
                  </FormControl>
                  <Typography variant="body2" color="text.secondary">
                    {historyData && `${historyData.totalElements} workouts logged`}
                  </Typography>
                </Stack>
              </Paper>

              {/* History List */}
              {loadingHistory ? (
                <Box display="flex" justifyContent="center" my={10}>
                  <CircularProgress />
                </Box>
              ) : !historyData || historyData.content.length === 0 ? (
                <Alert severity="info">
                  No workout history found for this time range.
                </Alert>
              ) : (
                <Grid container spacing={2}>
                  {historyData.content.map((log: any) => (
                    <Grid item xs={12} key={log.id}>
                      <Card>
                        <CardContent>
                          <Stack direction="row" justifyContent="space-between" alignItems="flex-start">
                            <Box flex={1}>
                              <Stack direction="row" spacing={1} alignItems="center" mb={1}>
                                <Typography variant="h6" fontWeight="bold">
                                  {log.exerciseName}
                                </Typography>
                                <IconButton 
                                  size="small" 
                                  onClick={() => handleViewExerciseDetail(log.exerciseId)}
                                  title="View exercise details"
                                >
                                  <Info fontSize="small" />
                                </IconButton>
                                <Chip label={log.exerciseType} size="small" />
                                <Chip 
                                  label={log.logType === 'AS_PLANNED' ? '✓ As Planned' : '✎ Manual Log'} 
                                  size="small" 
                                  color={log.logType === 'AS_PLANNED' ? 'success' : 'info'}
                                  variant="outlined"
                                />
                              </Stack>
                              
                              <Stack direction="row" spacing={2} flexWrap="wrap" mb={1}>
                                {/* Strength/Sets-based exercises */}
                                {log.sets != null && (
                                  <Chip
                                    icon={<FitnessCenter />}
                                    label={`${log.sets} sets × ${log.reps} reps${log.weightKg ? ` × ${log.weightKg} kg` : ''}`}
                                    size="small"
                                    variant="outlined"
                                  />
                                )}
                                
                                {/* Cardio/Duration-based exercises */}
                                {log.durationMinutes != null && (
                                  <Chip
                                    icon={<PlayArrow />}
                                    label={`${log.durationMinutes} min${log.distanceKm ? ` • ${log.distanceKm} km` : ''}`}
                                    size="small"
                                    variant="outlined"
                                  />
                                )}
                                
                                {/* Calories */}
                                {log.caloriesBurned && (
                                  <Chip 
                                    icon={<LocalFireDepartment />}
                                    label={`${log.caloriesBurned} kcal`} 
                                    size="small" 
                                    color="warning"
                                  />
                                )}
                              </Stack>

                              {log.notes && !log.notes.includes('Completed as planned') && (
                                <Typography variant="body2" color="text.secondary" mt={0.5} fontStyle="italic">
                                  Note: "{log.notes}"
                                </Typography>
                              )}
                            </Box>

                            <Box textAlign="right" ml={2}>
                              <Typography variant="caption" color="text.secondary" display="block">
                                {new Date(log.loggedAt).toLocaleDateString('en-US', {
                                  weekday: 'short',
                                  month: 'short',
                                  day: 'numeric',
                                  year: 'numeric'
                                })}
                              </Typography>
                              <Typography variant="caption" color="text.secondary">
                                {new Date(log.loggedAt).toLocaleTimeString('en-US', {
                                  hour: '2-digit',
                                  minute: '2-digit'
                                })}
                              </Typography>
                            </Box>
                          </Stack>
                        </CardContent>
                      </Card>
                    </Grid>
                  ))}

                  {/* Pagination */}
                  {historyData.totalPages > 1 && (
                    <Grid item xs={12}>
                      <Box display="flex" justifyContent="center" mt={2}>
                        <Pagination 
                          count={historyData.totalPages} 
                          page={historyPage + 1}
                          onChange={(_, page) => setHistoryPage(page - 1)}
                          color="primary"
                        />
                      </Box>
                    </Grid>
                  )}
                </Grid>
              )}
            </Box>
          )}
        </Box>

        {/* Log Exercise Dialog */}
        <Dialog open={logDialogOpen} onClose={() => setLogDialogOpen(false)} maxWidth="sm" fullWidth>
          <DialogTitle>Log Exercise: {selectedExercise?.exerciseName}</DialogTitle>
          <DialogContent>
            <Stack spacing={2} mt={2}>
              {selectedExercise?.sets != null && (
                <>
                  <TextField
                    label="Sets Completed"
                    type="number"
                    fullWidth
                    value={logData.sets}
                    onChange={(e) => setLogData({ ...logData, sets: e.target.value })}
                    helperText={`Suggested: ${selectedExercise?.sets} sets`}
                  />
                  <TextField
                    label="Reps Completed"
                    type="number"
                    fullWidth
                    value={logData.reps}
                    onChange={(e) => setLogData({ ...logData, reps: e.target.value })}
                    helperText={`Suggested: ${selectedExercise?.reps} reps`}
                  />
                  <TextField
                    label="Weight Used (kg)"
                    type="number"
                    fullWidth
                    value={logData.weightUsed}
                    onChange={(e) => setLogData({ ...logData, weightUsed: e.target.value })}
                    helperText={selectedExercise?.weightKg ? `Suggested: ${selectedExercise?.weightKg} kg` : 'Bodyweight exercise'}
                  />
                </>
              )}
              
              {selectedExercise?.durationMinutes != null && (
                <>
                  <TextField
                    label="Duration (minutes)"
                    type="number"
                    fullWidth
                    value={logData.durationMinutes}
                    onChange={(e) => setLogData({ ...logData, durationMinutes: e.target.value })}
                    helperText={`Suggested: ${selectedExercise?.durationMinutes} minutes`}
                  />
                  {selectedExercise?.distanceKm != null && (
                    <TextField
                      label="Distance (km)"
                      type="number"
                      fullWidth
                      value={logData.distanceKm}
                      onChange={(e) => setLogData({ ...logData, distanceKm: e.target.value })}
                      helperText={`Suggested: ${selectedExercise?.distanceKm} km`}
                    />
                  )}
                </>
              )}
            </Stack>
          </DialogContent>
          <DialogActions>
            <Button onClick={() => setLogDialogOpen(false)}>Cancel</Button>
            <Button onClick={handleLogExercise} variant="contained">
              Save Log
            </Button>
          </DialogActions>
        </Dialog>

        {/* Exercise Detail Dialog */}
        <Dialog open={detailDialogOpen} onClose={() => setDetailDialogOpen(false)} maxWidth="md" fullWidth>
          <DialogTitle>Exercise Details</DialogTitle>
          <DialogContent>
            {exerciseDetail ? (
              <Stack spacing={2} mt={2}>
                <Typography variant="h6">{exerciseDetail.name}</Typography>
                
                {exerciseDetail.description && (
                  <Box>
                    <Typography variant="subtitle2" color="text.secondary">Description</Typography>
                    <Typography variant="body2">{exerciseDetail.description}</Typography>
                  </Box>
                )}
                
                <Grid container spacing={2}>
                  <Grid item xs={6}>
                    <Typography variant="subtitle2" color="text.secondary">Type</Typography>
                    <Chip label={exerciseDetail.exerciseType || 'N/A'} size="small" />
                  </Grid>
                  <Grid item xs={6}>
                    <Typography variant="subtitle2" color="text.secondary">Primary Muscle</Typography>
                    <Chip label={exerciseDetail.primaryMuscleGroup || 'N/A'} size="small" color="primary" />
                  </Grid>
                  <Grid item xs={6}>
                    <Typography variant="subtitle2" color="text.secondary">Equipment</Typography>
                    <Typography variant="body2">{exerciseDetail.requiredEquipment || 'Bodyweight'}</Typography>
                  </Grid>
                  <Grid item xs={6}>
                    <Typography variant="subtitle2" color="text.secondary">Difficulty</Typography>
                    <Typography variant="body2">{exerciseDetail.difficultyLevel || 'N/A'}</Typography>
                  </Grid>
                </Grid>

                {/* YouTube Tutorial Link */}
                <Box>
                  <Button
                    variant="outlined"
                    size="small"
                    startIcon={<span style={{ fontSize: '1.2em' }}>🎥</span>}
                    onClick={() => {
                      const searchQuery = exerciseDetail.name.toLowerCase().replace(/\s+/g, '+');
                      window.open(`https://www.youtube.com/results?search_query=${searchQuery}+proper+form`, '_blank');
                    }}
                    sx={{ textTransform: 'none' }}
                  >
                    Watch tutorial
                  </Button>
                </Box>

                {exerciseDetail.instructions && exerciseDetail.instructions.length > 0 && (
                  <Box>
                    <Typography variant="subtitle2" color="text.secondary" mb={1}>Instructions</Typography>
                    <List dense>
                      {exerciseDetail.instructions.map((instruction: string, index: number) => (
                        <ListItem key={index}>
                          <ListItemText 
                            primary={`${index + 1}. ${instruction}`}
                          />
                        </ListItem>
                      ))}
                    </List>
                  </Box>
                )}

                {exerciseDetail.videoUrl && (
                  <Box>
                    <Typography variant="subtitle2" color="text.secondary" mb={1}>Video Tutorial</Typography>
                    <video controls style={{ width: '100%', maxHeight: 400 }}>
                      <source src={exerciseDetail.videoUrl} type="video/mp4" />
                      Your browser does not support the video tag.
                    </video>
                  </Box>
                )}
              </Stack>
            ) : (
              <Box display="flex" justifyContent="center" py={4}>
                <CircularProgress />
              </Box>
            )}
          </DialogContent>
          <DialogActions>
            <Button onClick={() => setDetailDialogOpen(false)}>Close</Button>
          </DialogActions>
        </Dialog>

        {/* Notification Settings Dialog */}
        {notificationDialogOpen && (
          <Dialog open={notificationDialogOpen} onClose={() => setNotificationDialogOpen(false)} maxWidth="sm" fullWidth>
            <DialogTitle>
              <Stack direction="row" alignItems="center" justifyContent="space-between">
                <Stack direction="row" alignItems="center" spacing={1}>
                  <NotificationsActive color="primary" />
                  <Typography variant="h6">Workout Reminders</Typography>
                </Stack>
                {hasReminder && (
                  <Stack direction="row" alignItems="center" spacing={1}>
                    <Typography variant="body2" color="text.secondary">
                      {reminderEnabled ? 'Enabled' : 'Disabled'}
                    </Typography>
                    <Switch
                      checked={reminderEnabled}
                      onChange={handleToggleReminder}
                      color="primary"
                      size="medium"
                    />
                  </Stack>
                )}
              </Stack>
            </DialogTitle>
            <DialogContent>
            <Stack spacing={3} mt={2}>
              <Alert severity="info">
                Set your preferred time to receive daily workout reminders
              </Alert>

              <Box>
                <Typography variant="subtitle2" color="text.secondary" mb={2}>
                  Reminder Time
                </Typography>
                <Stack direction="row" spacing={2}>
                  <FormControl fullWidth>
                    <InputLabel>Hour</InputLabel>
                    <Select
                      value={reminderTime.hour}
                      label="Hour"
                      onChange={(e) => setReminderTime({ ...reminderTime, hour: Number(e.target.value) })}
                    >
                      {Array.from({ length: 24 }, (_, i) => (
                        <MenuItem key={i} value={i}>
                          {i.toString().padStart(2, '0')}
                        </MenuItem>
                      ))}
                    </Select>
                  </FormControl>
                  <FormControl fullWidth>
                    <InputLabel>Minute</InputLabel>
                    <Select
                      value={reminderTime.minute}
                      label="Minute"
                      onChange={(e) => setReminderTime({ ...reminderTime, minute: Number(e.target.value) })}
                    >
                      {Array.from({ length: 60 }, (_, i) => (
                        <MenuItem key={i} value={i}>
                          {i.toString().padStart(2, '0')}
                        </MenuItem>
                      ))}
                    </Select>
                  </FormControl>
                </Stack>
                <Typography variant="caption" color="text.secondary" mt={1} display="block">
                  You'll receive a reminder at {reminderTime.hour.toString().padStart(2, '0')}:{reminderTime.minute.toString().padStart(2, '0')} daily
                </Typography>
              </Box>
            </Stack>
          </DialogContent>
          <DialogActions>
            <Button onClick={() => setNotificationDialogOpen(false)}>Cancel</Button>
            <Button 
              onClick={handleSaveNotification} 
              variant="contained"
            >
              Save Reminder
            </Button>
          </DialogActions>
        </Dialog>
        )}
      </Box>
    </Box>
  );
};

export default WorkoutPage;
