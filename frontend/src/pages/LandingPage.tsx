import React from 'react';
import {
  Box,
  Container,
  Typography,
  Button,
  Grid,
  Card,
  CardContent,
  AppBar,
  Toolbar,
  Chip,
  Stack,
} from '@mui/material';
import {
  FitnessCenter,
  Restaurant,
  Chat,
  BarChart,
  CheckCircle,
  Star,
} from '@mui/icons-material';
import { useNavigate } from 'react-router-dom';

const LandingPage: React.FC = () => {
  const navigate = useNavigate();

  const features = [
    {
      icon: <FitnessCenter sx={{ fontSize: 60, color: 'primary.main' }} />,
      title: 'Smart Workout Plans',
      description:
        'Personalized 4-week progressive training programs tailored to your fitness level, goals, and available equipment.',
    },
    {
      icon: <Restaurant sx={{ fontSize: 60, color: 'primary.main' }} />,
      title: 'Meal Planning',
      description:
        'Vietnamese meal plans adjusted to your TDEE and workout schedule. 70+ traditional meals to choose from.',
    },
    {
      icon: <Chat sx={{ fontSize: 60, color: 'primary.main' }} />,
      title: 'AI Fitness Coach',
      description:
        'Get instant answers about nutrition, training, and progress from our AI-powered virtual coach.',
    },
    {
      icon: <BarChart sx={{ fontSize: 60, color: 'primary.main' }} />,
      title: 'Progress Tracking',
      description:
        'Track your weight, BMI, TDEE, calories burned, and nutrition intake with beautiful charts.',
    },
  ];

  const testimonials = [
    {
      name: 'Minh Nguyen',
      rating: 5,
      comment:
        'HealthFit giúp tôi giảm được 8kg trong 2 tháng. Kế hoạch tập và ăn rất khoa học!',
    },
    {
      name: 'Lan Pham',
      rating: 5,
      comment:
        'AI coach trả lời mọi thắc mắc ngay lập tức. Rất tiện lợi và hữu ích!',
    },
    {
      name: 'Tuan Le',
      rating: 5,
      comment:
        'Chương trình tập được thiết kế phù hợp với mục tiêu tăng cơ của tôi. Tuyệt vời!',
    },
  ];

  return (
    <Box>
      {/* Header */}
      <AppBar position="static" color="transparent" elevation={0}>
        <Toolbar>
          <Box display="flex" alignItems="center" gap={1} flexGrow={1}>
            <FitnessCenter color="primary" sx={{ fontSize: 32 }} />
            <Typography variant="h5" fontWeight="bold" color="primary">
              HealthFit
            </Typography>
          </Box>
          <Button
            variant="outlined"
            onClick={() => navigate('/login')}
            sx={{ mr: 2 }}
          >
            Sign In
          </Button>
          <Button variant="contained" onClick={() => navigate('/register')}>
            Get Started
          </Button>
        </Toolbar>
      </AppBar>

      {/* Hero Section */}
      <Box
        sx={{
          background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
          color: 'white',
          py: 12,
          textAlign: 'center',
        }}
      >
        <Container>
          <Typography variant="h2" fontWeight="bold" gutterBottom>
            Your AI-Powered Fitness Journey
          </Typography>
          <Typography variant="h5" sx={{ mb: 4, opacity: 0.9 }}>
            Track workouts, plan meals, get AI coaching - all in one place
          </Typography>
          <Stack direction="row" spacing={2} justifyContent="center">
            <Button
              variant="contained"
              size="large"
              sx={{
                bgcolor: 'white',
                color: 'primary.main',
                '&:hover': { bgcolor: 'grey.100' },
                px: 4,
                py: 1.5,
              }}
              onClick={() => navigate('/register')}
            >
              Get Started Free
            </Button>
            <Button
              variant="outlined"
              size="large"
              sx={{
                color: 'white',
                borderColor: 'white',
                '&:hover': { borderColor: 'white', bgcolor: 'rgba(255,255,255,0.1)' },
                px: 4,
                py: 1.5,
              }}
            >
              Learn More
            </Button>
          </Stack>
        </Container>
      </Box>

      {/* Features Section */}
      <Container sx={{ py: 8 }}>
        <Typography
          variant="h3"
          fontWeight="bold"
          textAlign="center"
          gutterBottom
        >
          Everything You Need
        </Typography>
        <Typography
          variant="h6"
          textAlign="center"
          color="text.secondary"
          sx={{ mb: 6 }}
        >
          All-in-one platform for your fitness goals
        </Typography>

        <Grid container spacing={4}>
          {features.map((feature, index) => (
            <Grid item xs={12} md={6} key={index}>
              <Card elevation={2} sx={{ height: '100%', textAlign: 'center', p: 2 }}>
                <CardContent>
                  <Box mb={2}>{feature.icon}</Box>
                  <Typography variant="h5" fontWeight="bold" gutterBottom>
                    {feature.title}
                  </Typography>
                  <Typography variant="body1" color="text.secondary">
                    {feature.description}
                  </Typography>
                </CardContent>
              </Card>
            </Grid>
          ))}
        </Grid>
      </Container>

      {/* Pricing Section */}
      <Box sx={{ bgcolor: 'grey.50', py: 8 }}>
        <Container>
          <Typography
            variant="h3"
            fontWeight="bold"
            textAlign="center"
            gutterBottom
          >
            Simple Pricing
          </Typography>
          <Typography
            variant="h6"
            textAlign="center"
            color="text.secondary"
            sx={{ mb: 6 }}
          >
            Choose the plan that fits your needs
          </Typography>

          <Grid container spacing={4} justifyContent="center">
            {/* FREE Plan */}
            <Grid item xs={12} md={5}>
              <Card elevation={3}>
                <CardContent sx={{ p: 4 }}>
                  <Typography variant="h4" fontWeight="bold" gutterBottom>
                    Free
                  </Typography>
                  <Typography variant="h3" fontWeight="bold" color="primary">
                    0 VND
                  </Typography>
                  <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
                    /month
                  </Typography>

                  <Stack spacing={2} sx={{ mb: 4 }}>
                    <Box display="flex" alignItems="center" gap={1}>
                      <CheckCircle color="success" />
                      <Typography>Unlimited workout plans</Typography>
                    </Box>
                    <Box display="flex" alignItems="center" gap={1}>
                      <CheckCircle color="success" />
                      <Typography>Unlimited meal plans</Typography>
                    </Box>
                    <Box display="flex" alignItems="center" gap={1}>
                      <CheckCircle color="success" />
                      <Typography>25 AI chat messages/day</Typography>
                    </Box>
                    <Box display="flex" alignItems="center" gap={1}>
                      <CheckCircle color="success" />
                      <Typography>Progress tracking</Typography>
                    </Box>
                  </Stack>

                  <Button
                    fullWidth
                    variant="outlined"
                    size="large"
                    onClick={() => navigate('/register')}
                  >
                    Get Started
                  </Button>
                </CardContent>
              </Card>
            </Grid>

            {/* PRO Plan */}
            <Grid item xs={12} md={5}>
              <Card
                elevation={6}
                sx={{
                  border: 3,
                  borderColor: 'primary.main',
                  position: 'relative',
                }}
              >
                <Chip
                  label="RECOMMENDED"
                  color="warning"
                  sx={{
                    position: 'absolute',
                    top: -16,
                    left: '50%',
                    transform: 'translateX(-50%)',
                  }}
                />
                <CardContent sx={{ p: 4 }}>
                  <Typography variant="h4" fontWeight="bold" gutterBottom>
                    PRO
                  </Typography>
                  <Typography variant="h3" fontWeight="bold" color="primary">
                    99,000 VND
                  </Typography>
                  <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
                    /month
                  </Typography>

                  <Stack spacing={2} sx={{ mb: 4 }}>
                    <Box display="flex" alignItems="center" gap={1}>
                      <CheckCircle color="success" />
                      <Typography fontWeight="bold">
                        Everything in Free
                      </Typography>
                    </Box>
                    <Box display="flex" alignItems="center" gap={1}>
                      <CheckCircle color="success" />
                      <Typography fontWeight="bold">
                        Unlimited AI chat
                      </Typography>
                    </Box>
                    <Box display="flex" alignItems="center" gap={1}>
                      <CheckCircle color="success" />
                      <Typography>Priority support</Typography>
                    </Box>
                    <Box display="flex" alignItems="center" gap={1}>
                      <CheckCircle color="success" />
                      <Typography>Future premium features</Typography>
                    </Box>
                  </Stack>

                  <Button
                    fullWidth
                    variant="contained"
                    size="large"
                    onClick={() => navigate('/register')}
                  >
                    Upgrade to PRO
                  </Button>
                </CardContent>
              </Card>
            </Grid>
          </Grid>
        </Container>
      </Box>

      {/* Testimonials Section */}
      <Container sx={{ py: 8 }}>
        <Typography
          variant="h3"
          fontWeight="bold"
          textAlign="center"
          gutterBottom
        >
          What Our Users Say
        </Typography>
        <Typography
          variant="h6"
          textAlign="center"
          color="text.secondary"
          sx={{ mb: 6 }}
        >
          Join thousands of satisfied users
        </Typography>

        <Grid container spacing={4}>
          {testimonials.map((testimonial, index) => (
            <Grid item xs={12} md={4} key={index}>
              <Card elevation={2} sx={{ height: '100%' }}>
                <CardContent>
                  <Box display="flex" gap={0.5} mb={2}>
                    {[...Array(testimonial.rating)].map((_, i) => (
                      <Star key={i} sx={{ color: 'warning.main' }} />
                    ))}
                  </Box>
                  <Typography variant="body1" sx={{ mb: 2 }}>
                    "{testimonial.comment}"
                  </Typography>
                  <Typography variant="subtitle2" fontWeight="bold">
                    - {testimonial.name}
                  </Typography>
                </CardContent>
              </Card>
            </Grid>
          ))}
        </Grid>
      </Container>

      {/* CTA Section */}
      <Box
        sx={{
          background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
          color: 'white',
          py: 8,
          textAlign: 'center',
        }}
      >
        <Container>
          <Typography variant="h3" fontWeight="bold" gutterBottom>
            Ready to Transform Your Fitness?
          </Typography>
          <Typography variant="h6" sx={{ mb: 4, opacity: 0.9 }}>
            Start your journey today - it's free!
          </Typography>
          <Button
            variant="contained"
            size="large"
            sx={{
              bgcolor: 'white',
              color: 'primary.main',
              '&:hover': { bgcolor: 'grey.100' },
              px: 6,
              py: 2,
            }}
            onClick={() => navigate('/register')}
          >
            Get Started Now
          </Button>
        </Container>
      </Box>

      {/* Footer */}
      <Box sx={{ bgcolor: 'grey.900', color: 'white', py: 4 }}>
        <Container>
          <Grid container spacing={4}>
            <Grid item xs={12} md={4}>
              <Box display="flex" alignItems="center" gap={1} mb={2}>
                <FitnessCenter />
                <Typography variant="h6" fontWeight="bold">
                  HealthFit
                </Typography>
              </Box>
              <Typography variant="body2" sx={{ opacity: 0.7 }}>
                Your AI-powered fitness companion for a healthier lifestyle.
              </Typography>
            </Grid>
            <Grid item xs={12} md={4}>
              <Typography variant="h6" fontWeight="bold" gutterBottom>
                Quick Links
              </Typography>
              <Typography variant="body2" sx={{ opacity: 0.7 }}>
                Features
              </Typography>
              <Typography variant="body2" sx={{ opacity: 0.7 }}>
                Pricing
              </Typography>
              <Typography variant="body2" sx={{ opacity: 0.7 }}>
                About Us
              </Typography>
            </Grid>
            <Grid item xs={12} md={4}>
              <Typography variant="h6" fontWeight="bold" gutterBottom>
                Contact
              </Typography>
              <Typography variant="body2" sx={{ opacity: 0.7 }}>
                Email: support@healthfit.vn
              </Typography>
              <Typography variant="body2" sx={{ opacity: 0.7 }}>
                Phone: (+84) 123-456-789
              </Typography>
            </Grid>
          </Grid>
          <Box textAlign="center" mt={4} pt={4} borderTop={1} borderColor="grey.700">
            <Typography variant="body2" sx={{ opacity: 0.5 }}>
              © 2025 HealthFit. All rights reserved.
            </Typography>
          </Box>
        </Container>
      </Box>
    </Box>
  );
};

export default LandingPage;
