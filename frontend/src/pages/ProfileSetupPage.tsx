import React, { useState } from 'react';
import {
  Box,
  Container,
  Typography,
  TextField,
  Button,
  Paper,
  Stepper,
  Step,
  StepLabel,
  FormControl,
  FormLabel,
  RadioGroup,
  FormControlLabel,
  Radio,
  Select,
  MenuItem,
  InputLabel,
  Grid,
  Card,
  CardContent,
  Stack,
  FormGroup,
  Checkbox,
} from '@mui/material';
import { toast } from 'react-toastify';
import { useNavigate } from 'react-router-dom';
import { userService } from '../api/user.service';

interface ProfileData {
  fullName: string;
  gender: string;
  dateOfBirth: string;
  height: number;
  weight: number;
  injuries: string;
  goal: string;
  activityLevel: string;
  trainingLocation: string;
}

const ProfileSetupPage: React.FC = () => {
  const navigate = useNavigate();
  const [activeStep, setActiveStep] = useState(0);
  const [profileData, setProfileData] = useState<ProfileData>({
    fullName: '',
    gender: '',
    dateOfBirth: '',
    height: 0,
    weight: 0,
    injuries: '',
    goal: '',
    activityLevel: '',
    trainingLocation: '',
  });

  const [calculatedStats, setCalculatedStats] = useState({
    bmi: 0,
    tdee: 0,
  });

  const [errors, setErrors] = useState({
    height: false,
    weight: false,
  });

  const steps = ['About You', 'Physical Info', 'Goals & Activity'];

  // Fetch existing profile on mount to pre-fill fullName
  React.useEffect(() => {
    const fetchProfile = async () => {
      try {
        const response = await userService.getProfile();
        if (response.success && response.data) {
          setProfileData(prev => ({
            ...prev,
            fullName: response.data.fullName || '',
          }));
        }
      } catch (error) {
        // Profile might not exist yet, ignore error
        console.log('Profile not found, user will fill in details');
      }
    };
    fetchProfile();
  }, []);

  const handleNext = () => {
    if (activeStep === 2) {
      handleSubmit();
    } else {
      setActiveStep((prev) => prev + 1);
    }
  };

  const handleBack = () => {
    setActiveStep((prev) => prev - 1);
  };

  // Calculate stats whenever we're on step 2 and have activity level
  React.useEffect(() => {
    if (activeStep === 2 && profileData.height && profileData.weight && profileData.activityLevel) {
      // Calculate BMI
      const heightInMeters = profileData.height / 100;
      const bmi = profileData.weight / (heightInMeters * heightInMeters);

      // Calculate TDEE (simplified formula)
      let bmr = 10 * profileData.weight + 6.25 * profileData.height - 5 * 30; // assuming age 30
      if (profileData.gender === 'MALE') {
        bmr += 5;
      } else {
        bmr -= 161;
      }

      // Activity multiplier
      const activityMultipliers: { [key: string]: number } = {
        SEDENTARY: 1.2,
        LIGHTLY_ACTIVE: 1.375,
        MODERATELY_ACTIVE: 1.55,
        VERY_ACTIVE: 1.725,
        EXTREMELY_ACTIVE: 1.9,
      };

      const tdee = bmr * (activityMultipliers[profileData.activityLevel] || 1.2);

      setCalculatedStats({ bmi: parseFloat(bmi.toFixed(1)), tdee: Math.round(tdee) });
    }
  }, [activeStep, profileData.height, profileData.weight, profileData.gender, profileData.activityLevel]);

  const handleSubmit = async () => {
    try {
      // Convert injuries string to array for backend
      const injuriesArray = profileData.injuries ? profileData.injuries.split(',').map(i => i.trim()).filter(i => i) : [];
      
      await userService.updateProfile({
        fullName: profileData.fullName,
        gender: profileData.gender as 'MALE' | 'FEMALE' | 'OTHER',
        dateOfBirth: profileData.dateOfBirth,
        heightCm: profileData.height,
        weightKg: profileData.weight,
        goal: profileData.goal as 'LOSE_WEIGHT' | 'BUILD_MUSCLE' | 'MAINTAIN',
        activityLevel: profileData.activityLevel as
          | 'SEDENTARY'
          | 'LIGHTLY_ACTIVE'
          | 'MODERATELY_ACTIVE'
          | 'VERY_ACTIVE'
          | 'EXTREMELY_ACTIVE',
        injuries: injuriesArray,
        trainingLocation: profileData.trainingLocation as 'GYM' | 'HOME_BASIC' | 'HOME_NO_EQUIPMENT',
      });

      toast.success('Profile setup completed!');
      navigate('/dashboard');
    } catch (error: any) {
      toast.error(error.response?.data?.message || 'Failed to setup profile');
    }
  };

  const renderStepContent = () => {
    switch (activeStep) {
      case 0:
        return (
          <Box>
            <Typography variant="h5" fontWeight="bold" gutterBottom>
              Tell us about yourself
            </Typography>
            <Typography variant="body2" color="text.secondary" sx={{ mb: 4 }}>
              Let's start with some basic information
            </Typography>

            <Stack spacing={3}>
              <TextField
                fullWidth
                label="Full Name"
                value={profileData.fullName}
                onChange={(e) =>
                  setProfileData({ ...profileData, fullName: e.target.value })
                }
                required
              />

              <FormControl component="fieldset">
                <FormLabel component="legend">Gender</FormLabel>
                <RadioGroup
                  row
                  value={profileData.gender}
                  onChange={(e) =>
                    setProfileData({ ...profileData, gender: e.target.value })
                  }
                >
                  <FormControlLabel
                    value="MALE"
                    control={<Radio />}
                    label="Male"
                  />
                  <FormControlLabel
                    value="FEMALE"
                    control={<Radio />}
                    label="Female"
                  />
                </RadioGroup>
              </FormControl>

              <TextField
                fullWidth
                label="Date of Birth"
                type="date"
                value={profileData.dateOfBirth}
                onChange={(e) =>
                  setProfileData({ ...profileData, dateOfBirth: e.target.value })
                }
                InputLabelProps={{ shrink: true }}
                required
              />
            </Stack>
          </Box>
        );

      case 1:
        return (
          <Box>
            <Typography variant="h5" fontWeight="bold" gutterBottom>
              Physical Information
            </Typography>
            <Typography variant="body2" color="text.secondary" sx={{ mb: 4 }}>
              Help us understand your current fitness level
            </Typography>

            <Stack spacing={3}>
              <TextField
                fullWidth
                label="Height (cm)"
                type="number"
                value={profileData.height || ''}
                onChange={(e) => {
                  const value = parseFloat(e.target.value);
                  setProfileData({ ...profileData, height: value });
                  setErrors({ ...errors, height: value < 100 || value > 250 });
                }}
                required
                error={errors.height}
                inputProps={{ min: 100, max: 250, step: 0.1 }}
                helperText={errors.height ? "Height must be between 100-250 cm" : "Enter your height (100-250 cm)"}
              />

              <TextField
                fullWidth
                label="Weight (kg)"
                type="number"
                value={profileData.weight || ''}
                onChange={(e) => {
                  const value = parseFloat(e.target.value);
                  setProfileData({ ...profileData, weight: value });
                  setErrors({ ...errors, weight: value < 30 || value > 300 });
                }}
                required
                error={errors.weight}
                inputProps={{ min: 30, max: 300, step: 0.1 }}
                helperText={errors.weight ? "Weight must be between 30-300 kg" : "Enter your weight (30-300 kg)"}
              />

              <FormControl component="fieldset">
                <FormLabel component="legend">Any injuries or limitations? (Optional)</FormLabel>
                <FormGroup>
                  {['KNEE', 'LOWER_BACK', 'SHOULDER', 'ANKLE', 'WRIST', 'NONE'].map((injury) => (
                    <FormControlLabel
                      key={injury}
                      control={
                        <Checkbox
                          checked={profileData.injuries.includes(injury)}
                          onChange={(e) => {
                            if (injury === 'NONE') {
                              // If "None" is checked, clear all other injuries
                              setProfileData({ ...profileData, injuries: e.target.checked ? 'NONE' : '' });
                            } else {
                              // Remove "None" if selecting any injury
                              let currentInjuries = profileData.injuries.replace('NONE', '').trim();
                              if (e.target.checked) {
                                currentInjuries = currentInjuries ? `${currentInjuries},${injury}` : injury;
                              } else {
                                currentInjuries = currentInjuries.split(',').filter(i => i !== injury).join(',');
                              }
                              setProfileData({ ...profileData, injuries: currentInjuries });
                            }
                          }}
                        />
                      }
                      label={injury.replace(/_/g, ' ').toLowerCase().replace(/\b\w/g, l => l.toUpperCase())}
                    />
                  ))}
                </FormGroup>
              </FormControl>
            </Stack>
          </Box>
        );

      case 2:
        return (
          <Box>
            <Typography variant="h5" fontWeight="bold" gutterBottom>
              Goals & Activity Level
            </Typography>
            <Typography variant="body2" color="text.secondary" sx={{ mb: 4 }}>
              Let's tailor your fitness plan
            </Typography>

            <Stack spacing={3}>
              <FormControl fullWidth>
                <InputLabel>What's your goal?</InputLabel>
                <Select
                  value={profileData.goal}
                  onChange={(e) =>
                    setProfileData({ ...profileData, goal: e.target.value })
                  }
                  label="What's your goal?"
                  required
                >
                  <MenuItem value="LOSE_WEIGHT">Lose Weight</MenuItem>
                  <MenuItem value="BUILD_MUSCLE">Build Muscle</MenuItem>
                  <MenuItem value="MAINTAIN">Maintain Fitness</MenuItem>
                </Select>
              </FormControl>

              <FormControl fullWidth>
                <InputLabel>Activity Level</InputLabel>
                <Select
                  value={profileData.activityLevel}
                  onChange={(e) =>
                    setProfileData({ ...profileData, activityLevel: e.target.value })
                  }
                  label="Activity Level"
                  required
                >
                  <MenuItem value="SEDENTARY">
                    Sedentary (little/no exercise)
                  </MenuItem>
                  <MenuItem value="LIGHTLY_ACTIVE">
                    Lightly Active (1-3 days/week)
                  </MenuItem>
                  <MenuItem value="MODERATELY_ACTIVE">
                    Moderately Active (3-5 days/week)
                  </MenuItem>
                  <MenuItem value="VERY_ACTIVE">
                    Very Active (6-7 days/week)
                  </MenuItem>
                  <MenuItem value="EXTREMELY_ACTIVE">
                    Extremely Active (athlete)
                  </MenuItem>
                </Select>
              </FormControl>

              <FormControl fullWidth>
                <InputLabel>Training Location</InputLabel>
                <Select
                  value={profileData.trainingLocation}
                  onChange={(e) =>
                    setProfileData({
                      ...profileData,
                      trainingLocation: e.target.value,
                    })
                  }
                  label="Training Location"
                  required
                >
                  <MenuItem value="GYM">Gym (Full Equipment)</MenuItem>
                  <MenuItem value="HOME_BASIC">Home (Dumbbell/Resistance Band)</MenuItem>
                  <MenuItem value="HOME_NO_EQUIPMENT">Home (Bodyweight Only)</MenuItem>
                </Select>
              </FormControl>

              {/* Stats Display */}
              {profileData.height >= 100 && profileData.height <= 250 && profileData.weight >= 30 && profileData.weight <= 300 && calculatedStats.bmi > 0 && (
                <Grid container spacing={2} sx={{ mt: 2 }}>
                  <Grid item xs={6}>
                    <Card variant="outlined">
                      <CardContent>
                        <Typography color="text.secondary" gutterBottom>
                          Your BMI
                        </Typography>
                        <Typography variant="h4" fontWeight="bold">
                          {calculatedStats.bmi}
                        </Typography>
                        <Typography variant="caption" color="text.secondary">
                          {calculatedStats.bmi < 18.5
                            ? 'Underweight'
                            : calculatedStats.bmi < 25
                            ? 'Normal'
                            : calculatedStats.bmi < 30
                            ? 'Overweight'
                            : 'Obese'}
                        </Typography>
                      </CardContent>
                    </Card>
                  </Grid>
                  <Grid item xs={6}>
                    <Card variant="outlined">
                      <CardContent>
                        <Typography color="text.secondary" gutterBottom>
                          Your TDEE
                        </Typography>
                        <Typography variant="h4" fontWeight="bold">
                          {calculatedStats.tdee}
                        </Typography>
                        <Typography variant="caption" color="text.secondary">
                          calories/day
                        </Typography>
                      </CardContent>
                    </Card>
                  </Grid>
                </Grid>
              )}
            </Stack>
          </Box>
        );

      default:
        return null;
    }
  };

  const isStepValid = () => {
    switch (activeStep) {
      case 0:
        return (
          profileData.fullName.trim() !== '' &&
          profileData.gender !== '' &&
          profileData.dateOfBirth !== ''
        );
      case 1:
        return (
          profileData.height >= 100 &&
          profileData.height <= 250 &&
          profileData.weight >= 30 &&
          profileData.weight <= 300
        );
      case 2:
        return (
          profileData.goal !== '' &&
          profileData.activityLevel !== '' &&
          profileData.trainingLocation !== ''
        );
      default:
        return false;
    }
  };

  return (
    <Box
      sx={{
        minHeight: '100vh',
        background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
        py: 8,
      }}
    >
      <Container maxWidth="md">
        <Paper elevation={3} sx={{ p: 4 }}>
          <Stepper activeStep={activeStep} sx={{ mb: 4 }}>
            {steps.map((label) => (
              <Step key={label}>
                <StepLabel>{label}</StepLabel>
              </Step>
            ))}
          </Stepper>

          {renderStepContent()}

          <Box sx={{ display: 'flex', justifyContent: 'space-between', mt: 4 }}>
            <Button disabled={activeStep === 0} onClick={handleBack}>
              Back
            </Button>
            <Button
              variant="contained"
              onClick={handleNext}
              disabled={!isStepValid()}
            >
              {activeStep === steps.length - 1 ? 'Complete Setup' : 'Next'}
            </Button>
          </Box>
        </Paper>
      </Container>
    </Box>
  );
};

export default ProfileSetupPage;
