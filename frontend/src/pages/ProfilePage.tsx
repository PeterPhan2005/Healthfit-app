import React, { useEffect, useState } from 'react';
import {
  Box,
  Toolbar,
  Typography,
  Card,
  CardContent,
  Grid,
  TextField,
  Button,
  CircularProgress,
  FormControl,
  InputLabel,
  Select,
  MenuItem,

  Chip,
  Stack,
} from '@mui/material';
import { Save } from '@mui/icons-material';
import { Sidebar } from '@/components/Sidebar';
import { Navbar } from '@/components/Navbar';
import { userService } from '@/api/user.service';
import { toast } from 'react-toastify';

const ProfilePage: React.FC = () => {
  const [loading, setLoading] = useState(true);
  const [profile, setProfile] = useState<any>(null);
  const [editedProfile, setEditedProfile] = useState<any>({});

  useEffect(() => {
    loadProfile();
  }, []);

  const loadProfile = async () => {
    try {
      setLoading(true);
      const response = await userService.getProfile();
      if (response.success) {
        setProfile(response.data);
        setEditedProfile(response.data);
      }
    } catch (error: any) {
      toast.error('Failed to load profile');
    } finally {
      setLoading(false);
    }
  };



  const handleSave = async () => {
    try {
      const response = await userService.updateProfile({
        fullName: editedProfile.fullName,
        gender: editedProfile.gender,
        dateOfBirth: editedProfile.dateOfBirth,
        heightCm: editedProfile.heightCm,
        weightKg: editedProfile.weightKg,
        goal: editedProfile.goal,
        activityLevel: editedProfile.activityLevel,
        injuries: editedProfile.injuries || [],
        trainingLocation: editedProfile.trainingLocation,
      });

      if (response.success) {
        setProfile(response.data);
        setEditedProfile(response.data);
        toast.success('Profile updated successfully!');
      }
    } catch (error: any) {
      toast.error(error.response?.data?.message || 'Failed to update profile');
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
        
        <Typography variant="h4" fontWeight="bold" mb={3}>
          My Profile
        </Typography>

        <Grid container spacing={3}>
          <Grid item xs={12} md={8}>
            <Card>
              <CardContent>
                <Typography variant="h6" fontWeight="bold" mb={3}>
                  Personal Information
                </Typography>
                
                <Grid container spacing={2}>
                  <Grid item xs={12} sm={6}>
                    <TextField
                      fullWidth
                      label="Full Name"
                      value={editedProfile.fullName || ''}
                      onChange={(e) => setEditedProfile({ ...editedProfile, fullName: e.target.value })}
                    />
                  </Grid>
                  
                  <Grid item xs={12} sm={6}>
                    <FormControl fullWidth>
                      <InputLabel>Gender</InputLabel>
                      <Select
                        value={editedProfile.gender || ''}
                        onChange={(e) => setEditedProfile({ ...editedProfile, gender: e.target.value })}
                        label="Gender"
                      >
                        <MenuItem value="MALE">Male</MenuItem>
                        <MenuItem value="FEMALE">Female</MenuItem>
                      </Select>
                    </FormControl>
                  </Grid>

                  <Grid item xs={12} sm={6}>
                    <TextField
                      fullWidth
                      label="Date of Birth"
                      type="date"
                      value={editedProfile.dateOfBirth || ''}
                      onChange={(e) => setEditedProfile({ ...editedProfile, dateOfBirth: e.target.value })}
                      InputLabelProps={{ shrink: true }}
                    />
                  </Grid>

                  <Grid item xs={12} sm={6}>
                    <TextField
                      fullWidth
                      label="Height (cm)"
                      type="number"
                      value={editedProfile.heightCm || ''}
                      onChange={(e) => setEditedProfile({ ...editedProfile, heightCm: parseFloat(e.target.value) })}
                      inputProps={{ min: 100, max: 250, step: 0.1 }}
                    />
                  </Grid>

                  <Grid item xs={12} sm={6}>
                    <TextField
                      fullWidth
                      label="Weight (kg)"
                      type="number"
                      value={editedProfile.weightKg || ''}
                      onChange={(e) => setEditedProfile({ ...editedProfile, weightKg: parseFloat(e.target.value) })}
                      inputProps={{ min: 30, max: 300, step: 0.1 }}
                    />
                  </Grid>

                  <Grid item xs={12} sm={6}>
                    <FormControl fullWidth>
                      <InputLabel>Goal</InputLabel>
                      <Select
                        value={editedProfile.goal || ''}
                        onChange={(e) => setEditedProfile({ ...editedProfile, goal: e.target.value })}
                        label="Goal"
                      >
                        <MenuItem value="LOSE_WEIGHT">Lose Weight</MenuItem>
                        <MenuItem value="BUILD_MUSCLE">Build Muscle</MenuItem>
                        <MenuItem value="MAINTAIN">Maintain</MenuItem>
                      </Select>
                    </FormControl>
                  </Grid>

                  <Grid item xs={12} sm={6}>
                    <FormControl fullWidth>
                      <InputLabel>Activity Level</InputLabel>
                      <Select
                        value={editedProfile.activityLevel || ''}
                        onChange={(e) => setEditedProfile({ ...editedProfile, activityLevel: e.target.value })}
                        label="Activity Level"
                      >
                        <MenuItem value="SEDENTARY">Sedentary</MenuItem>
                        <MenuItem value="LIGHTLY_ACTIVE">Lightly Active</MenuItem>
                        <MenuItem value="MODERATELY_ACTIVE">Moderately Active</MenuItem>
                        <MenuItem value="VERY_ACTIVE">Very Active</MenuItem>
                        <MenuItem value="EXTRA_ACTIVE">Extra Active</MenuItem>
                      </Select>
                    </FormControl>
                  </Grid>

                  <Grid item xs={12} sm={6}>
                    <FormControl fullWidth>
                      <InputLabel>Training Location</InputLabel>
                      <Select
                        value={editedProfile.trainingLocation || ''}
                        onChange={(e) => setEditedProfile({ ...editedProfile, trainingLocation: e.target.value })}
                        label="Training Location"
                      >
                        <MenuItem value="GYM">Gym (Full Equipment)</MenuItem>
                        <MenuItem value="HOME_BASIC">Home (Dumbbell/Resistance Band)</MenuItem>
                        <MenuItem value="HOME_NO_EQUIPMENT">Home (Bodyweight Only)</MenuItem>
                      </Select>
                    </FormControl>
                  </Grid>

                  {/* Injuries Section */}
                  <Grid item xs={12}>
                    <Typography variant="subtitle1" fontWeight="bold" mb={1}>
                      Injuries or Limitations
                    </Typography>
                    <Stack direction="row" spacing={1} flexWrap="wrap" gap={1}>
                      {['KNEE', 'LOWER_BACK', 'UPPER_BACK', 'NECK', 'SHOULDER', 'ELBOW', 'WRIST', 'HIP', 'ANKLE', 'NONE'].map((injury) => {
                        const isSelected = (editedProfile.injuries || []).includes(injury);
                        return (
                          <Chip
                            key={injury}
                            label={injury.replace(/_/g, ' ')}
                            onClick={() => {
                              const currentInjuries = editedProfile.injuries || [];
                              if (injury === 'NONE') {
                                setEditedProfile({ ...editedProfile, injuries: isSelected ? [] : ['NONE'] });
                              } else {
                                const filtered = currentInjuries.filter((i: string) => i !== 'NONE');
                                if (isSelected) {
                                  setEditedProfile({ ...editedProfile, injuries: filtered.filter((i: string) => i !== injury) });
                                } else {
                                  setEditedProfile({ ...editedProfile, injuries: [...filtered, injury] });
                                }
                              }
                            }}
                            color={isSelected ? 'warning' : 'default'}
                            variant={isSelected ? 'filled' : 'outlined'}
                            sx={{ cursor: 'pointer' }}
                          />
                        );
                      })}
                    </Stack>
                  </Grid>
                </Grid>

                {/* Save Button */}
                <Box mt={3} display="flex" justifyContent="flex-end">
                  <Button variant="contained" startIcon={<Save />} onClick={handleSave} size="large">
                    Save Changes
                  </Button>
                </Box>
              </CardContent>
            </Card>


          </Grid>

          <Grid item xs={12} md={4}>
            <Card>
              <CardContent>
                <Typography variant="h6" fontWeight="bold" mb={2}>
                  Current Stats
                </Typography>
                
                <Stack spacing={2}>
                  <Box>
                    <Typography variant="body2" color="text.secondary">BMI</Typography>
                    <Typography variant="h4" fontWeight="bold">{profile.bmi || '--'}</Typography>
                    <Chip label={profile.message || 'N/A'} size="small" color="primary" sx={{ mt: 1 }} />
                  </Box>

                  <Box>
                    <Typography variant="body2" color="text.secondary">Daily TDEE</Typography>
                    <Typography variant="h4" fontWeight="bold">{profile.tdee || '--'} kcal</Typography>
                  </Box>
                </Stack>
              </CardContent>
            </Card>


          </Grid>
        </Grid>


      </Box>
    </Box>
  );
};

export default ProfilePage;
