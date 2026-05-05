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
  ToggleButtonGroup,
  ToggleButton,
  IconButton,
  Paper,
  LinearProgress,
} from '@mui/material';
import { 
  Add, 
  FitnessCenter, 
  CheckCircle, 
  PlayArrow, 
  NavigateNext, 
  NavigateBefore,
  CalendarViewDay,
  CalendarViewWeek,
  Info,
  LocalFireDepartment,
  TrendingUp,
} from '@mui/icons-material';
import { Sidebar } from '@/components/Sidebar';
import { Navbar } from '@/components/Navbar';
import { workoutService } from '@/api/workout.service';
import { toast } from 'react-toastify';

const WorkoutPage: React.FC = () => {
  const [loading, setLoading] = useState(true);
  const [activePlan, setActivePlan] = useState<any>(null);
  const [todaySession, setTodaySession] = useState<any>(null);
  const [generating, setGenerating] = useState(false);
  const [logDialogOpen, setLogDialogOpen] = useState(false);
  const [selectedExercise, setSelectedExercise] = useState<any>(null);
  const [logData, setLogData] = useState({ sets: '', reps: '', weightUsed: '' });

  useEffect(() => {
    loadWorkoutData();
  }, []);

  const loadWorkoutData = async () => {
    try {
      setLoading(true);
      const [planRes, sessionRes] = await Promise.all([
        workoutService.getActivePlan().catch((e) => {
          console.log('No active plan:', e);
          return null;
        }),
        workoutService.getSessionByDate(new Date().toISOString().split('T')[0]).catch((e) => {
          console.log('No session today:', e);
          return null;
        }),
      ]);

      console.log('Plan response:', planRes);
      console.log('Session response:', sessionRes);

      let plan = null;
      if (planRes?.success && planRes.data) {
        plan = planRes.data;
        setActivePlan(plan);
      } else {
        setActivePlan(null);
      }
      
      if (sessionRes?.success && sessionRes.data) {
        setTodaySession(sessionRes.data);
      } else {
        // No session today - show first session from plan if available
        if (plan?.weeks?.[0]?.sessions?.[0]) {
          console.log('No session today, showing first session from plan');
          setTodaySession(plan.weeks[0].sessions[0]);
        } else {
          setTodaySession(null);
        }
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
      console.log('Generate plan response:', response);
      
      if (response.success) {
        // Set the generated plan immediately from response
        if (response.data) {
          setActivePlan(response.data);
          console.log('Plan set from response:', response.data);
          
          // Set first session as today's session immediately
          if (response.data.weeks?.[0]?.sessions?.[0]) {
            setTodaySession(response.data.weeks[0].sessions[0]);
            console.log('First session set:', response.data.weeks[0].sessions[0]);
          }
        }
        
        toast.success('Workout plan generated successfully!');
        
        // Reload all data to sync with backend
        setTimeout(() => {
          loadWorkoutData();
        }, 500);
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
    setLogData({ sets: '', reps: '', weightUsed: '0' });
    setLogDialogOpen(true);
  };

  const handleLogExercise = async () => {
    if (!selectedExercise || !logData.sets || !logData.reps) {
      toast.error('Please fill in sets and reps');
      return;
    }

    try {
      const response = await workoutService.createLog({
        sessionExerciseId: selectedExercise.id,
        setsCompleted: parseInt(logData.sets),
        repsCompleted: parseInt(logData.reps),
        weightUsed: parseFloat(logData.weightUsed) || 0,
        notes: '',
      });

      if (response.success) {
        toast.success('Exercise logged successfully!');
        setLogDialogOpen(false);
        loadWorkoutData();
      }
    } catch (error: any) {
      toast.error('Failed to log exercise');
    }
  };

  const handleCompleteAsPlanned = async (exerciseId: number) => {
    try {
      const response = await workoutService.completeAsPlanned(exerciseId);
      if (response.success) {
        toast.success('Exercise completed!');
        loadWorkoutData();
      }
    } catch (error: any) {
      toast.error('Failed to complete exercise');
    }
  };

  if (loading) {
    return (
      <Box sx={{ display: 'flex' }}>
        <Navbar />
        <Sidebar />
        <Box component="main" sx={{ flexGrow: 1, p: 3 }}>
          <Toolbar />
          <Box display="flex" justifyContent="center" alignItems="center" minHeight="80vh">
            <CircularProgress />
          </Box>
        </Box>
      </Box>
    );
  }

  return (
    <Box sx={{ display: 'flex' }}>
      <Navbar />
      <Sidebar />
      <Box component="main" sx={{ flexGrow: 1, p: 3 }}>
        <Toolbar />
        
        <Box display="flex" justifyContent="space-between" alignItems="center" mb={3}>
          <Typography variant="h4" fontWeight="bold">
            Workout Plans
          </Typography>
          <Button
            variant="contained"
            startIcon={generating ? <CircularProgress size={20} color="inherit" /> : <Add />}
            onClick={handleGeneratePlan}
            disabled={generating}
          >
            {generating ? 'Generating...' : 'Generate New Plan'}
          </Button>
        </Box>

        {!activePlan ? (
          <Alert severity="info" sx={{ mb: 3 }}>
            No active workout plan. Click "Generate New Plan" to create one based on your profile!
          </Alert>
        ) : (
          <Grid container spacing={3}>
            <Grid item xs={12} md={4}>
              <Card>
                <CardContent>
                  <Typography variant="h6" fontWeight="bold" mb={2}>
                    <FitnessCenter sx={{ mr: 1, verticalAlign: 'middle' }} />
                    Active Plan
                  </Typography>
                  
                  <Stack spacing={2}>
                    <Box>
                      <Typography variant="body2" color="text.secondary">Duration</Typography>
                      <Typography variant="body1" fontWeight="bold">
                        {activePlan.weeksDuration || '--'} weeks
                      </Typography>
                    </Box>

                    <Box>
                      <Typography variant="body2" color="text.secondary">Sessions per Week</Typography>
                      <Typography variant="body1" fontWeight="bold">
                        {activePlan.weeks?.[0]?.sessions?.length || '--'} sessions
                      </Typography>
                    </Box>

                    <Box>
                      <Typography variant="body2" color="text.secondary">Goal</Typography>
                      <Chip label={activePlan.goal?.replace(/_/g, ' ') || 'Not Set'} color="primary" size="small" />
                    </Box>

                    <Box>
                      <Typography variant="body2" color="text.secondary">Status</Typography>
                      <Chip label={activePlan.isActive ? 'Active' : 'Inactive'} color="success" size="small" />
                    </Box>
                  </Stack>
                </CardContent>
              </Card>
            </Grid>

            <Grid item xs={12} md={8}>
              <Card>
                <CardContent>
                  <Typography variant="h6" fontWeight="bold" mb={2}>
                    Today's Workout Session
                  </Typography>

                  {!todaySession ? (
                    <Alert severity="info">
                      No workout scheduled for today. Check back tomorrow or view your weekly schedule!
                    </Alert>
                  ) : (
                    <>
                      <Box mb={3}>
                        <Typography variant="body2" color="text.secondary">
                          Week {todaySession.weekNumber} • {todaySession.dayOfWeek} • Session #{todaySession.sessionOrder}
                        </Typography>
                        <Typography variant="body2" color="text.secondary" mt={1}>
                          Duration: ~{todaySession.estimatedDurationMinutes} min • Calories: ~{todaySession.totalCaloriesBurned} kcal
                        </Typography>
                      </Box>

                      <Divider sx={{ my: 2 }} />

                      <List>
                        {todaySession.exercises?.map((exercise: any, index: number) => (
                          <React.Fragment key={exercise.id}>
                            <ListItem
                              secondaryAction={
                                <Box>
                                  <Button
                                    size="small"
                                    startIcon={<PlayArrow />}
                                    onClick={() => handleOpenLogDialog(exercise)}
                                    sx={{ mr: 1 }}
                                  >
                                    Log
                                  </Button>
                                  <Button
                                    size="small"
                                    variant="outlined"
                                    startIcon={<CheckCircle />}
                                    onClick={() => handleCompleteAsPlanned(exercise.id)}
                                  >
                                    Complete
                                  </Button>
                                </Box>
                              }
                            >
                              <ListItemText
                                primary={
                                  <Typography variant="body1" fontWeight="bold">
                                    {exercise.exerciseName}
                                  </Typography>
                                }
                                secondary={
                                  <Box>
                                    <Typography variant="body2" color="text.secondary">
                                      {exercise.sets || exercise.durationMinutes ? (
                                        exercise.sets ? (
                                          `${exercise.sets} sets × ${exercise.reps} reps`
                                        ) : (
                                          `${exercise.durationMinutes} minutes${exercise.distanceKm ? ` • ${exercise.distanceKm} km` : ''}`
                                        )
                                      ) : 'N/A'}
                                      {exercise.restSeconds && ` • Rest: ${exercise.restSeconds}s`}
                                      {exercise.weightKg && ` • ${exercise.weightKg} kg`}
                                    </Typography>
                                    {exercise.exerciseType && (
                                      <Chip label={exercise.exerciseType} size="small" sx={{ mt: 0.5, mr: 0.5 }} />
                                    )}
                                    {exercise.primaryMuscleGroup && (
                                      <Chip label={exercise.primaryMuscleGroup} size="small" sx={{ mt: 0.5 }} color="primary" />
                                    )}
                                  </Box>
                                }
                              />
                            </ListItem>
                            {index < todaySession.exercises.length - 1 && <Divider />}
                          </React.Fragment>
                        ))}
                      </List>
                    </>
                  )}
                </CardContent>
              </Card>
            </Grid>
          </Grid>
        )}

        {/* Log Exercise Dialog */}
        <Dialog open={logDialogOpen} onClose={() => setLogDialogOpen(false)}>
          <DialogTitle>Log Exercise</DialogTitle>
          <DialogContent>
            <Typography variant="body1" fontWeight="bold" mb={2}>
              {selectedExercise?.exerciseName}
            </Typography>
            <TextField
              autoFocus
              margin="dense"
              label="Sets Completed"
              type="number"
              fullWidth
              value={logData.sets}
              onChange={(e) => setLogData({ ...logData, sets: e.target.value })}
              inputProps={{ min: 1 }}
            />
            <TextField
              margin="dense"
              label="Reps Completed"
              type="number"
              fullWidth
              value={logData.reps}
              onChange={(e) => setLogData({ ...logData, reps: e.target.value })}
              inputProps={{ min: 1 }}
            />
            <TextField
              margin="dense"
              label="Weight Used (kg)"
              type="number"
              fullWidth
              value={logData.weightUsed}
              onChange={(e) => setLogData({ ...logData, weightUsed: e.target.value })}
              inputProps={{ min: 0, step: 0.5 }}
              helperText="Enter 0 for bodyweight exercises"
            />
          </DialogContent>
          <DialogActions>
            <Button onClick={() => setLogDialogOpen(false)}>Cancel</Button>
            <Button onClick={handleLogExercise} variant="contained">Save Log</Button>
          </DialogActions>
        </Dialog>
      </Box>
    </Box>
  );
};

export default WorkoutPage;
