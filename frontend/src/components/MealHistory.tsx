import React, { useEffect, useState } from 'react';
import {
  Box,
  Card,
  CardContent,
  Typography,
  Stack,
  CircularProgress,
  Grid,
  Chip,
  Paper,
  FormControl,
  InputLabel,
  Select,
  MenuItem,
  Alert,
} from '@mui/material';
import {
  Restaurant,
  LocalFireDepartment,
} from '@mui/icons-material';
import { mealService } from '@/api/meal.service';

interface DietLog {
  logId: string;
  date: string;
  mealName: string;
  quantity: number;
  totalCalories: number;
  totalProtein: number;
  totalCarbs: number;
  totalFat: number;
  totalFiber: number;
  notes?: string;
  createdAt?: string;
}

interface MealHistoryProps {
  onRefresh?: () => void;
}

export const MealHistory: React.FC<MealHistoryProps> = ({ onRefresh }) => {
  const [loading, setLoading] = useState(false);
  const [logs, setLogs] = useState<DietLog[]>([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [historyFilter, setHistoryFilter] = useState<'today' | 'week' | 'month' | 'all'>('week');

  useEffect(() => {
    loadHistory();
  }, [page, historyFilter]);

  const loadHistory = async () => {
    try {
      setLoading(true);
      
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
      
      const res = await mealService.getMealHistory(
        page,
        10,
        startDate,
        endDate
      );

      if (res.success && res.data) {
        // Sort by createdAt descending (newest first)
        const sortedLogs = (res.data.content || []).sort((a: DietLog, b: DietLog) => {
          const dateA = new Date(a.createdAt || a.date).getTime();
          const dateB = new Date(b.createdAt || b.date).getTime();
          return dateB - dateA;
        });
        setLogs(sortedLogs);
        setTotalPages(res.data.totalPages || 0);
      }
    } catch (error) {
      console.error('Error loading history:', error);
    } finally {
      setLoading(false);
    }
  };

  const totalLogs = logs.length;

  return (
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
                setPage(0);
              }}
            >
              <MenuItem value="today">Today</MenuItem>
              <MenuItem value="week">Last 7 Days</MenuItem>
              <MenuItem value="month">Last 30 Days</MenuItem>
              <MenuItem value="all">All Time</MenuItem>
            </Select>
          </FormControl>
          <Typography variant="body2" color="text.secondary">
            {totalLogs} {totalLogs === 1 ? 'meal' : 'meals'} logged
          </Typography>
        </Stack>
      </Paper>

      {/* History List */}
      {loading ? (
        <Box display="flex" justifyContent="center" my={10}>
          <CircularProgress />
        </Box>
      ) : logs.length === 0 ? (
        <Alert severity="info">
          No meal history found for this time range.
        </Alert>
      ) : (
        <Grid container spacing={2}>
          {logs.map((log) => (
            <Grid item xs={12} key={log.logId}>
              <Card>
                <CardContent>
                  <Stack direction="row" justifyContent="space-between" alignItems="flex-start">
                    <Box flex={1}>
                      <Stack direction="row" spacing={1} alignItems="center" mb={1}>
                        <Restaurant color="action" fontSize="small" />
                        <Typography variant="h6" fontWeight="bold">
                          {log.mealName}
                        </Typography>
                      </Stack>
                      
                      <Stack direction="row" spacing={2} flexWrap="wrap" mb={1}>
                        <Chip
                          label={`Quantity: ${log.quantity}`}
                          size="small"
                          variant="outlined"
                        />
                        <Chip 
                          icon={<LocalFireDepartment />}
                          label={`${Math.round(log.totalCalories)} kcal`} 
                          size="small" 
                          color="warning"
                        />
                        <Chip
                          label={`P: ${Math.round(log.totalProtein)}g`}
                          size="small"
                          variant="outlined"
                        />
                        <Chip
                          label={`C: ${Math.round(log.totalCarbs)}g`}
                          size="small"
                          variant="outlined"
                        />
                        <Chip
                          label={`F: ${Math.round(log.totalFat)}g`}
                          size="small"
                          variant="outlined"
                        />
                      </Stack>

                      {log.notes && (
                        <Typography variant="body2" color="text.secondary" mt={0.5} fontStyle="italic">
                          Note: "{log.notes}"
                        </Typography>
                      )}
                    </Box>

                    <Box textAlign="right" ml={2}>
                      <Typography variant="caption" color="text.secondary" display="block">
                        {new Date(log.createdAt || log.date).toLocaleDateString('en-US', {
                          weekday: 'short',
                          month: 'short',
                          day: 'numeric',
                          year: 'numeric'
                        })}
                      </Typography>
                      <Typography variant="caption" color="text.secondary">
                        {log.createdAt ? new Date(log.createdAt).toLocaleTimeString('en-US', {
                          hour: '2-digit',
                          minute: '2-digit'
                        }) : ''}
                      </Typography>
                    </Box>
                  </Stack>
                </CardContent>
              </Card>
            </Grid>
          ))}
        </Grid>
      )}
    </Box>
  );
};
