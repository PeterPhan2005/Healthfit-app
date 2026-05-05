import React, { useEffect, useState } from 'react';
import {
  Box,
  Toolbar,
  Typography,
  Card,
  CardContent,
  Grid,
  Stack,
  CircularProgress,
  FormControl,
  InputLabel,
  Select,
  MenuItem,
} from '@mui/material';
import {
  TrendingUp,
  FitnessCenter,
  Restaurant,
  EmojiEvents,
} from '@mui/icons-material';
import {
  LineChart,
  Line,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  Legend,
  ResponsiveContainer,
  Label,
} from 'recharts';
import { Sidebar } from '@/components/Sidebar';
import { Navbar } from '@/components/Navbar';
import { workoutService } from '@/api/workout.service';
import { mealService } from '@/api/meal.service';
import { userService } from '@/api/user.service';
import { toast } from 'react-toastify';

const StatisticsPage: React.FC = () => {
  const [loading, setLoading] = useState(true);
  const [timeRange, setTimeRange] = useState<7 | 30 | 90>(7);
  
  // Overview stats
  const [workoutStats, setWorkoutStats] = useState<any>(null);
  const [mealStats, setMealStats] = useState<any>(null);
  const [userProfile, setUserProfile] = useState<any>(null);
  
  // Chart data - Body metrics from profile history
  const [bodyMetricsData, setBodyMetricsData] = useState<any[]>([]);
  
  // Calorie tracking data
  const [calorieTrackingData, setCalorieTrackingData] = useState<any[]>([]);
  const [calorieTimeRange, setCalorieTimeRange] = useState<7 | 30>(7);

  useEffect(() => {
    loadAllStats();
  }, [timeRange]);

  useEffect(() => {
    loadCalorieTrackingData();
  }, [calorieTimeRange]);

  const getDateRange = () => {
    const today = new Date();
    const from = new Date();
    from.setDate(today.getDate() - timeRange);
    
    return {
      from: from.toISOString().split('T')[0],
      to: today.toISOString().split('T')[0],
    };
  };

  const loadCalorieTrackingData = async () => {
    try {
      const today = new Date();
      const from = new Date();
      from.setDate(today.getDate() - (calorieTimeRange - 1));
      
      const startDate = from.toISOString().split('T')[0];
      const endDate = today.toISOString().split('T')[0];

      // Fetch meal logs and workout logs in parallel
      const [mealLogsRes, workoutLogsRes] = await Promise.all([
        mealService.getMealHistory(0, 1000, startDate, endDate),
        workoutService.getWorkoutLogsWithPagination(startDate, endDate, 0, 1000),
      ]);

      // Aggregate data by date
      const dailyData: Record<string, { date: string; caloriesIn: number; caloriesOut: number }> = {};

      // Process meal logs (Calories In)
      if (mealLogsRes.success && mealLogsRes.data?.content) {
        mealLogsRes.data.content.forEach((log: any) => {
          // Meal logs have 'date' field in format "YYYY-MM-DD"
          const date = log.date;
          if (!dailyData[date]) {
            dailyData[date] = { date, caloriesIn: 0, caloriesOut: 0 };
          }
          dailyData[date].caloriesIn += log.totalCalories || 0;
        });
      }

      // Process workout logs (Calories Out)
      if (workoutLogsRes.success && workoutLogsRes.data?.content) {
        workoutLogsRes.data.content.forEach((log: any) => {
          // Workout logs have 'loggedAt' timestamp, need to extract date
          const loggedAt = log.loggedAt; // "2025-12-08T21:45:55.748408"
          const date = loggedAt.split('T')[0]; // Extract "2025-12-08"
          if (!dailyData[date]) {
            dailyData[date] = { date, caloriesIn: 0, caloriesOut: 0 };
          }
          dailyData[date].caloriesOut += log.caloriesBurned || 0;
        });
      }

      // Generate all dates in range and fill missing dates with 0
      const allDates: string[] = [];
      const currentDate = new Date(from);
      while (currentDate <= today) {
        const dateStr = currentDate.toISOString().split('T')[0];
        allDates.push(dateStr);
        if (!dailyData[dateStr]) {
          dailyData[dateStr] = { date: dateStr, caloriesIn: 0, caloriesOut: 0 };
        }
        currentDate.setDate(currentDate.getDate() + 1);
      }

      // Calculate net calories and format data
      const chartData = allDates.map(date => {
        const data = dailyData[date];
        return {
          date: new Date(date).toLocaleDateString('en-US', { month: 'short', day: 'numeric' }),
          dateKey: date,
          caloriesIn: Math.round(data.caloriesIn),
          caloriesOut: Math.round(data.caloriesOut),
          netCalories: Math.round(data.caloriesIn - data.caloriesOut),
        };
      });

      setCalorieTrackingData(chartData);
    } catch (error) {
      console.error('Error loading calorie tracking data:', error);
      toast.error('Failed to load calorie tracking data');
    }
  };

  const loadAllStats = async () => {
    try {
      setLoading(true);
      const { from, to } = getDateRange();

      // Load all data in parallel
      const [
        workoutLifetime,
        mealLifetime,
        profile,
        profileHistory,
      ] = await Promise.all([
        workoutService.getLifetimeStats(),
        mealService.getLifetimeStats(),
        userService.getProfile(),
        userService.getProfileRange(from, to),
      ]);

      // Set overview stats
      if (workoutLifetime.success) setWorkoutStats(workoutLifetime.data);
      if (mealLifetime.success) setMealStats(mealLifetime.data);
      if (profile.success) setUserProfile(profile.data);

      // Process body metrics data (TDEE, Weight, BMI) - Normalize to 3 separate rows
      if (profileHistory.success && profileHistory.data) {
        const sortedData = [...profileHistory.data].sort(
          (a: any, b: any) => new Date(a.date).getTime() - new Date(b.date).getTime()
        );

        const metricsData = sortedData.map((entry: any, index: number) => ({
          date: new Date(entry.date).toLocaleDateString('en-US', { month: 'short', day: 'numeric' }),
          dateKey: entry.date,
          // Normalize each metric to its own row (0-1 range within each row)
          weightRow: 2, // Row 2 (top)
          weightValue: entry.weight || 0,
          tdeeRow: 1, // Row 1 (middle)  
          tdeeValue: entry.tdee || 0,
          bmiRow: 0, // Row 0 (bottom)
          bmiValue: entry.bmi ? parseFloat(entry.bmi.toFixed(2)) : 0,
        }));

        setBodyMetricsData(metricsData);
      } else {
        setBodyMetricsData([]);
      }

    } catch (error) {
      console.error('Error loading statistics:', error);
      toast.error('Failed to load statistics');
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <Box sx={{ display: 'flex', minHeight: '100vh', bgcolor: 'background.default' }}>
        <Sidebar />
        <Box component="main" sx={{ flexGrow: 1, width: '100%' }}>
          <Navbar />
          <Toolbar />
          <Box display="flex" justifyContent="center" alignItems="center" minHeight="80vh">
            <CircularProgress size={60} />
          </Box>
        </Box>
      </Box>
    );
  }

  const weightGoalProgress = userProfile?.targetWeightKg && userProfile?.startingWeightKg
    ? ((userProfile.startingWeightKg - userProfile.currentWeightKg) / 
       (userProfile.startingWeightKg - userProfile.targetWeightKg)) * 100
    : 0;

  return (
    <Box sx={{ display: 'flex', minHeight: '100vh', bgcolor: 'background.default' }}>
      <Sidebar />
      <Box component="main" sx={{ flexGrow: 1, width: '100%' }}>
        <Navbar />
        <Toolbar />

        <Box sx={{ p: 3 }}>
          {/* Header */}
          <Stack direction="row" justifyContent="space-between" alignItems="center" mb={3}>
            <Typography variant="h4" fontWeight="bold">
              Statistics & Progress
            </Typography>
            <FormControl size="small" sx={{ minWidth: 150 }}>
              <InputLabel>Time Range</InputLabel>
              <Select
                value={timeRange}
                label="Time Range"
                onChange={(e) => setTimeRange(e.target.value as any)}
              >
                <MenuItem value={7}>Last 7 Days</MenuItem>
                <MenuItem value={30}>Last 30 Days</MenuItem>
                <MenuItem value={90}>Last 90 Days</MenuItem>
              </Select>
            </FormControl>
          </Stack>

          <Grid container spacing={3}>
            {/* Body Metrics Chart */}
            <Grid item xs={12}>
              <Card>
                <CardContent>
                  <Typography variant="h6" fontWeight="bold" mb={2}>
                    Body Metrics Progress (Last {timeRange} Days)
                  </Typography>
                  {bodyMetricsData.length > 0 ? (
                    <ResponsiveContainer width="100%" height={450}>
                      <LineChart data={bodyMetricsData}>
                        <CartesianGrid strokeDasharray="3 3" stroke="#e0e0e0" />
                        <XAxis dataKey="date" />
                        
                        {/* Y-axis with 3 rows */}
                        <YAxis 
                          orientation="left"
                          domain={[-0.5, 2.5]}
                          ticks={[0, 1, 2]}
                          tickFormatter={(value) => {
                            if (value === 2) return 'Weight (kg)';
                            if (value === 1) return 'TDEE (kcal)';
                            if (value === 0) return 'BMI';
                            return '';
                          }}
                          width={100}
                        />
                        
                        <Tooltip 
                          content={({ active, payload }) => {
                            if (active && payload && payload.length) {
                              const data = payload[0].payload;
                              return (
                                <Box sx={{ bgcolor: 'white', p: 1.5, border: '1px solid #ccc', borderRadius: 1 }}>
                                  <Typography variant="body2" fontWeight="bold">{data.date}</Typography>
                                  <Typography variant="body2" color="#3B82F6">Weight: {data.weightValue} kg</Typography>
                                  <Typography variant="body2" color="#10B981">TDEE: {data.tdeeValue} kcal</Typography>
                                  <Typography variant="body2" color="#F59E0B">BMI: {data.bmiValue}</Typography>
                                </Box>
                              );
                            }
                            return null;
                          }}
                        />
                        
                        {/* Weight line - Row 2 */}
                        <Line 
                          type="stepAfter"
                          dataKey="weightRow" 
                          stroke="#3B82F6" 
                          strokeWidth={2} 
                          name="Weight" 
                          dot={{ r: 5, fill: '#3B82F6' }}
                          label={({ x, y, index }) => {
                            const data = bodyMetricsData[index];
                            return (
                              <text x={x} y={y - 10} fill="#3B82F6" fontSize={11} textAnchor="middle" fontWeight="bold">
                                {data.weightValue}
                              </text>
                            );
                          }}
                        />
                        
                        {/* TDEE line - Row 1 */}
                        <Line 
                          type="stepAfter"
                          dataKey="tdeeRow" 
                          stroke="#10B981" 
                          strokeWidth={2} 
                          name="TDEE" 
                          dot={{ r: 5, fill: '#10B981' }}
                          label={({ x, y, index }) => {
                            const data = bodyMetricsData[index];
                            return (
                              <text x={x} y={y - 10} fill="#10B981" fontSize={11} textAnchor="middle" fontWeight="bold">
                                {data.tdeeValue}
                              </text>
                            );
                          }}
                        />
                        
                        {/* BMI line - Row 0 */}
                        <Line 
                          type="stepAfter"
                          dataKey="bmiRow" 
                          stroke="#F59E0B" 
                          strokeWidth={2} 
                          name="BMI" 
                          dot={{ r: 5, fill: '#F59E0B' }}
                          label={({ x, y, index }) => {
                            const data = bodyMetricsData[index];
                            return (
                              <text x={x} y={y - 10} fill="#F59E0B" fontSize={11} textAnchor="middle" fontWeight="bold">
                                {data.bmiValue}
                              </text>
                            );
                          }}
                        />
                      </LineChart>
                    </ResponsiveContainer>
                  ) : (
                    <Typography variant="body2" color="text.secondary" textAlign="center" py={10}>
                      No body metrics data available for the selected time range
                    </Typography>
                  )}
                  
                  {/* Goal Progress Bar */}
                  {userProfile?.targetWeightKg && (
                    <Box mt={3}>
                      <Stack direction="row" justifyContent="space-between" mb={1}>
                        <Typography variant="body2" fontWeight="medium">
                          Weight Goal Progress: {userProfile.currentWeightKg} kg → {userProfile.targetWeightKg} kg
                        </Typography>
                        <Typography variant="body2" fontWeight="bold" color="primary.main">
                          {Math.round(weightGoalProgress)}%
                        </Typography>
                      </Stack>
                      <Box sx={{ width: '100%', height: 10, bgcolor: 'grey.300', borderRadius: 1 }}>
                        <Box 
                          sx={{ 
                            width: `${Math.min(Math.abs(weightGoalProgress), 100)}%`, 
                            height: '100%', 
                            bgcolor: 'primary.main',
                            borderRadius: 1,
                            transition: 'width 0.3s'
                          }} 
                        />
                      </Box>
                    </Box>
                  )}
                </CardContent>
              </Card>
            </Grid>

            {/* Calorie Tracking Chart */}
            <Grid item xs={12}>
              <Card>
                <CardContent>
                  <Stack direction="row" justifyContent="space-between" alignItems="center" mb={2}>
                    <Typography variant="h6" fontWeight="bold">
                      Calorie Tracking
                    </Typography>
                    <FormControl size="small" sx={{ minWidth: 120 }}>
                      <InputLabel>Range</InputLabel>
                      <Select
                        value={calorieTimeRange}
                        label="Range"
                        onChange={(e) => setCalorieTimeRange(e.target.value as any)}
                      >
                        <MenuItem value={7}>7 Days</MenuItem>
                        <MenuItem value={30}>30 Days</MenuItem>
                      </Select>
                    </FormControl>
                  </Stack>

                  {calorieTrackingData.length > 0 ? (
                    <>
                      <ResponsiveContainer width="100%" height={400}>
                        <LineChart data={calorieTrackingData}>
                          <CartesianGrid strokeDasharray="3 3" stroke="#e0e0e0" />
                          <XAxis dataKey="date" />
                          <YAxis>
                            <Label value="Calories (kcal)" angle={-90} position="insideLeft" />
                          </YAxis>
                          <Tooltip 
                            content={({ active, payload }) => {
                              if (active && payload && payload.length) {
                                const data = payload[0].payload;
                                return (
                                  <Box sx={{ bgcolor: 'white', p: 1.5, border: '1px solid #ccc', borderRadius: 1 }}>
                                    <Typography variant="body2" fontWeight="bold" mb={0.5}>{data.date}</Typography>
                                    <Typography variant="body2" color="#4caf50">Calories In: {data.caloriesIn} kcal</Typography>
                                    <Typography variant="body2" color="#f44336">Calories Out: {data.caloriesOut} kcal</Typography>
                                    <Typography variant="body2" color="#2196f3" fontWeight="bold">
                                      Net: {data.netCalories > 0 ? '+' : ''}{data.netCalories} kcal
                                    </Typography>
                                  </Box>
                                );
                              }
                              return null;
                            }}
                          />
                          <Legend />
                          
                          {/* Calories In - Green */}
                          <Line 
                            type="monotone" 
                            dataKey="caloriesIn" 
                            stroke="#4caf50" 
                            strokeWidth={2}
                            name="Calories In"
                            dot={{ r: 4, fill: '#4caf50' }}
                          />
                          
                          {/* Calories Out - Red */}
                          <Line 
                            type="monotone" 
                            dataKey="caloriesOut" 
                            stroke="#f44336" 
                            strokeWidth={2}
                            name="Calories Out"
                            dot={{ r: 4, fill: '#f44336' }}
                          />
                          
                          {/* Net Calories - Blue (Dashed) */}
                          <Line 
                            type="monotone" 
                            dataKey="netCalories" 
                            stroke="#2196f3" 
                            strokeWidth={2}
                            strokeDasharray="5 5"
                            name="Net Calories"
                            dot={{ r: 4, fill: '#2196f3' }}
                          />
                        </LineChart>
                      </ResponsiveContainer>

                      {/* Summary Stats */}
                      <Grid container spacing={2} mt={2}>
                        <Grid item xs={12} sm={4}>
                          <Box sx={{ p: 2, bgcolor: '#e8f5e9', borderRadius: 1 }}>
                            <Typography variant="body2" color="text.secondary">Avg Daily Calories In</Typography>
                            <Typography variant="h6" fontWeight="bold" color="#4caf50">
                              {Math.round(calorieTrackingData.reduce((sum, d) => sum + d.caloriesIn, 0) / calorieTrackingData.length)} kcal
                            </Typography>
                          </Box>
                        </Grid>
                        <Grid item xs={12} sm={4}>
                          <Box sx={{ p: 2, bgcolor: '#ffebee', borderRadius: 1 }}>
                            <Typography variant="body2" color="text.secondary">Avg Daily Calories Out</Typography>
                            <Typography variant="h6" fontWeight="bold" color="#f44336">
                              {Math.round(calorieTrackingData.reduce((sum, d) => sum + d.caloriesOut, 0) / calorieTrackingData.length)} kcal
                            </Typography>
                          </Box>
                        </Grid>
                        <Grid item xs={12} sm={4}>
                          <Box sx={{ p: 2, bgcolor: '#e3f2fd', borderRadius: 1 }}>
                            <Typography variant="body2" color="text.secondary">Avg Net Calories</Typography>
                            <Typography variant="h6" fontWeight="bold" color="#2196f3">
                              {Math.round(calorieTrackingData.reduce((sum, d) => sum + d.netCalories, 0) / calorieTrackingData.length)} kcal
                            </Typography>
                          </Box>
                        </Grid>
                      </Grid>
                    </>
                  ) : (
                    <Typography variant="body2" color="text.secondary" textAlign="center" py={10}>
                      No calorie tracking data available for the selected time range
                    </Typography>
                  )}
                </CardContent>
              </Card>
            </Grid>
          </Grid>
        </Box>
      </Box>
    </Box>
  );
};

export default StatisticsPage;
