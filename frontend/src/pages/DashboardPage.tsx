import React, { useEffect, useState } from 'react';
import {
  Box,
  Grid,
  Card,
  CardContent,
  Typography,
  Button,
  CircularProgress,
  Alert,
  Toolbar,
} from '@mui/material';
import {
  FitnessCenter,
  Restaurant,
  TrendingUp,
  LocalFireDepartment,
} from '@mui/icons-material';
import { Sidebar } from '@/components/Sidebar';
import { Navbar } from '@/components/Navbar';
import { userService } from '@/api/user.service';
import { workoutService } from '@/api/workout.service';
import { mealService } from '@/api/meal.service';
import { subscriptionService } from '@/api/subscription.service';
import { useNavigate } from 'react-router-dom';
import { toast } from 'react-toastify';

const DashboardPage: React.FC = () => {
  const navigate = useNavigate();
  const [loading, setLoading] = useState(true);
  const [profile, setProfile] = useState<any>(null);
  const [activePlan, setActivePlan] = useState<any>(null);
  const [todayMeals, setTodayMeals] = useState<any>(null);
  const [subscription, setSubscription] = useState<any>(null);

  useEffect(() => {
    loadDashboardData();
  }, []);

  const loadDashboardData = async () => {
    try {
      setLoading(true);
      
      const [profileRes, planRes, mealsRes, subRes] = await Promise.all([
        userService.getProfile().catch(() => null),
        workoutService.getActivePlan().catch(() => null),
        mealService.getTodayPlan().catch(() => null),
        subscriptionService.getStatus().catch(() => null),
      ]);

      if (profileRes?.success) setProfile(profileRes.data);
      if (planRes?.success) setActivePlan(planRes.data);
      if (mealsRes?.success) setTodayMeals(mealsRes.data);
      if (subRes?.success) setSubscription(subRes.data);
    } catch (error: any) {
      console.error('Error loading dashboard:', error);
      toast.error('Failed to load dashboard data');
    } finally {
      setLoading(false);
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
        
        <Typography variant="h4" fontWeight="bold" gutterBottom>
          Welcome back! 👋
        </Typography>
        
        {!profile && (
          <Alert severity="warning" sx={{ mb: 3 }}>
            Please complete your profile to get personalized plans.
            <Button size="small" onClick={() => navigate('/profile-setup')} sx={{ ml: 2 }}>
              Complete Profile
            </Button>
          </Alert>
        )}

        {subscription?.isPremium && (
          <Alert severity="success" sx={{ mb: 3 }}>
            🎉 You're a PRO member!
          </Alert>
        )}

        <Grid container spacing={3}>
          <Grid item xs={12} md={3}>
            <Card><CardContent>
              <Box display="flex" alignItems="center" gap={2}>
                <TrendingUp color="primary" sx={{ fontSize: 40 }} />
                <Box>
                  <Typography variant="body2" color="text.secondary">Weight</Typography>
                  <Typography variant="h5" fontWeight="bold">{profile?.weightKg || '--'} kg</Typography>
                </Box>
              </Box>
            </CardContent></Card>
          </Grid>

          <Grid item xs={12} md={3}>
            <Card><CardContent>
              <Box display="flex" alignItems="center" gap={2}>
                <LocalFireDepartment color="error" sx={{ fontSize: 40 }} />
                <Box>
                  <Typography variant="body2" color="text.secondary">TDEE</Typography>
                  <Typography variant="h5" fontWeight="bold">{profile?.tdee || '--'} kcal</Typography>
                </Box>
              </Box>
            </CardContent></Card>
          </Grid>

          <Grid item xs={12} md={3}>
            <Card><CardContent>
              <Box display="flex" alignItems="center" gap={2}>
                <Typography variant="h4">📊</Typography>
                <Box>
                  <Typography variant="body2" color="text.secondary">BMI</Typography>
                  <Typography variant="h5" fontWeight="bold">{profile?.bmi || '--'}</Typography>
                </Box>
              </Box>
            </CardContent></Card>
          </Grid>

          <Grid item xs={12} md={3}>
            <Card><CardContent>
              <Box display="flex" alignItems="center" gap={2}>
                <Typography variant="h4">🎯</Typography>
                <Box>
                  <Typography variant="body2" color="text.secondary">Goal</Typography>
                  <Typography variant="body1" fontWeight="bold">{profile?.goal?.replace(/_/g, ' ') || 'Not Set'}</Typography>
                </Box>
              </Box>
            </CardContent></Card>
          </Grid>

          <Grid item xs={12} md={6}>
            <Card><CardContent>
              <Box display="flex" justifyContent="space-between" alignItems="center" mb={2}>
                <Typography variant="h6" fontWeight="bold">
                  <FitnessCenter sx={{ mr: 1, verticalAlign: 'middle' }} />
                  Workout Plan
                </Typography>
                <Button size="small" onClick={() => navigate('/workout')}>View</Button>
              </Box>
              {activePlan ? (
                <Box>
                  <Typography variant="body1" gutterBottom><strong>{activePlan.planName || 'Workout Plan'}</strong></Typography>
                  <Button variant="contained" fullWidth sx={{ mt: 2 }} onClick={() => navigate('/workout')}>Start Workout</Button>
                </Box>
              ) : (
                <Box>
                  <Typography variant="body2" color="text.secondary">No active plan</Typography>
                  <Button variant="outlined" fullWidth sx={{ mt: 1 }} onClick={() => navigate('/workout')}>Generate Plan</Button>
                </Box>
              )}
            </CardContent></Card>
          </Grid>

          <Grid item xs={12} md={6}>
            <Card><CardContent>
              <Box display="flex" justifyContent="space-between" alignItems="center" mb={2}>
                <Typography variant="h6" fontWeight="bold">
                  <Restaurant sx={{ mr: 1, verticalAlign: 'middle' }} />
                  Meal Plan
                </Typography>
                <Button size="small" onClick={() => navigate('/meals')}>View</Button>
              </Box>
              {todayMeals ? (
                <Box>
                  <Typography variant="body2" color="text.secondary">Target: {todayMeals.targetCalories || 0} kcal</Typography>
                  <Button variant="contained" fullWidth sx={{ mt: 2 }} onClick={() => navigate('/meals')}>View Meals</Button>
                </Box>
              ) : (
                <Box>
                  <Typography variant="body2" color="text.secondary">No meal plan</Typography>
                  <Button variant="outlined" fullWidth sx={{ mt: 1 }} onClick={() => navigate('/meals')}>Generate Plan</Button>
                </Box>
              )}
            </CardContent></Card>
          </Grid>

          <Grid item xs={12}>
            <Card><CardContent>
              <Typography variant="h6" fontWeight="bold" gutterBottom>Quick Actions</Typography>
              <Grid container spacing={2}>
                <Grid item xs={12} sm={6} md={3}><Button fullWidth variant="outlined" onClick={() => navigate('/workout')}>Log Workout</Button></Grid>
                <Grid item xs={12} sm={6} md={3}><Button fullWidth variant="outlined" onClick={() => navigate('/meals')}>Log Meal</Button></Grid>
                <Grid item xs={12} sm={6} md={3}><Button fullWidth variant="outlined" onClick={() => navigate('/statistics')}>View Progress</Button></Grid>
                <Grid item xs={12} sm={6} md={3}><Button fullWidth variant="outlined" onClick={() => navigate('/chat')}>Ask AI</Button></Grid>
              </Grid>
            </CardContent></Card>
          </Grid>
        </Grid>
      </Box>
    </Box>
  );
};

export default DashboardPage;
