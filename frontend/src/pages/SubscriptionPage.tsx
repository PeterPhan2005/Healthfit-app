import React, { useEffect, useState } from 'react';
import {
  Box,
  Toolbar,
  Typography,
  Card,
  CardContent,
  Button,
  Grid,
  Stack,
  Chip,
  CircularProgress,
} from '@mui/material';
import CheckCircleIcon from '@mui/icons-material/CheckCircle';
import { Sidebar } from '@/components/Sidebar';
import { Navbar } from '@/components/Navbar';
import { subscriptionService } from '@/api/subscription.service';
import { toast } from 'react-toastify';
import { useSearchParams } from 'react-router-dom';

interface SubscriptionStatus {
  plan: string;
  expiryDate: string;
  isPremium: boolean;
}

const SubscriptionPage: React.FC = () => {
  const [searchParams, setSearchParams] = useSearchParams();
  const [loading, setLoading] = useState(true);
  const [creating, setCreating] = useState(false);
  const [status, setStatus] = useState<SubscriptionStatus>({
    plan: 'FREE',
    expiryDate: 'N/A',
    isPremium: false,
  });

  useEffect(() => {
    loadSubscriptionStatus();
    
    // Check for payment callback status
    const paymentStatus = searchParams.get('status');
    if (paymentStatus === 'success') {
      toast.success('Payment successful! Your PRO subscription is now active.');
      // Remove query params
      setSearchParams({});
    } else if (paymentStatus === 'failed') {
      toast.error('Payment failed. Please try again.');
      setSearchParams({});
    }
  }, [searchParams, setSearchParams]);

  const loadSubscriptionStatus = async () => {
    try {
      setLoading(true);
      const response = await subscriptionService.getStatus();
      if (response.success && response.data) {
        setStatus(response.data);
      }
    } catch (error: any) {
      console.error('Error loading subscription status:', error);
      toast.error('Failed to load subscription status');
    } finally {
      setLoading(false);
    }
  };

  const handleUpgradeToPro = async () => {
    try {
      setCreating(true);
      const response = await subscriptionService.createPayment();
      
      if (response.success && response.data?.paymentUrl) {
        // Redirect to VNPay
        window.location.href = response.data.paymentUrl;
      } else {
        toast.error('Failed to create payment URL');
      }
    } catch (error: any) {
      console.error('Error creating payment:', error);
      toast.error(error.response?.data?.message || 'Failed to create payment');
    } finally {
      setCreating(false);
    }
  };

  if (loading) {
    return (
      <Box sx={{ display: 'flex' }}>
        <Navbar />
        <Sidebar />
        <Box component="main" sx={{ flexGrow: 1, p: 3, display: 'flex', justifyContent: 'center', alignItems: 'center', minHeight: '100vh' }}>
          <CircularProgress />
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
        
        {/* Header */}
        <Box mb={4}>
          <Typography variant="h4" fontWeight="bold" gutterBottom>
            Subscription Plans
          </Typography>
          <Typography variant="body1" color="text.secondary">
            Choose the plan that's right for you
          </Typography>
        </Box>

        {/* Current Plan Status */}
        {status.isPremium && (
          <Card sx={{ mb: 4, bgcolor: 'primary.main', color: 'white' }}>
            <CardContent>
              <Stack direction="row" justifyContent="space-between" alignItems="center">
                <Box>
                  <Typography variant="h6" fontWeight="bold">
                    Current Plan: {status.plan}
                  </Typography>
                  <Typography variant="body2">
                    Expires: {status.expiryDate !== 'N/A' ? new Date(status.expiryDate).toLocaleDateString('vi-VN') : 'N/A'}
                  </Typography>
                </Box>
                <Chip label="ACTIVE" color="success" sx={{ bgcolor: 'white', color: 'success.main' }} />
              </Stack>
            </CardContent>
          </Card>
        )}

        {/* Pricing Cards */}
        <Grid container spacing={3} justifyContent="center">
          {/* Free Plan */}
          <Grid item xs={12} md={5}>
            <Card 
              sx={{ 
                height: '100%',
                border: status.plan === 'FREE' ? '2px solid' : 'none',
                borderColor: 'primary.main',
              }}
            >
              <CardContent sx={{ p: 4 }}>
                <Typography variant="h4" fontWeight="bold" gutterBottom>
                  Free
                </Typography>
                <Typography variant="h3" fontWeight="bold" color="primary" gutterBottom>
                  0 VND
                </Typography>
                <Typography variant="body2" color="text.secondary" mb={3}>
                  /month
                </Typography>

                <Stack spacing={2}>
                  <Stack direction="row" spacing={1} alignItems="center">
                    <CheckCircleIcon color="success" />
                    <Typography variant="body1">Unlimited workout plans</Typography>
                  </Stack>
                  <Stack direction="row" spacing={1} alignItems="center">
                    <CheckCircleIcon color="success" />
                    <Typography variant="body1">Unlimited meal plans</Typography>
                  </Stack>
                  <Stack direction="row" spacing={1} alignItems="center">
                    <CheckCircleIcon color="success" />
                    <Typography variant="body1">25 AI chat messages/day</Typography>
                  </Stack>
                  <Stack direction="row" spacing={1} alignItems="center">
                    <CheckCircleIcon color="success" />
                    <Typography variant="body1">Progress tracking</Typography>
                  </Stack>
                </Stack>
              </CardContent>
            </Card>
          </Grid>

          {/* PRO Plan */}
          <Grid item xs={12} md={5}>
            <Card 
              sx={{ 
                height: '100%',
                border: '3px solid',
                borderColor: 'primary.main',
                position: 'relative',
              }}
            >
              {/* Recommended Badge */}
              <Box
                sx={{
                  position: 'absolute',
                  top: -12,
                  right: 20,
                  bgcolor: 'warning.main',
                  color: 'white',
                  px: 2,
                  py: 0.5,
                  borderRadius: 1,
                  fontWeight: 'bold',
                  fontSize: '0.875rem',
                }}
              >
                RECOMMENDED
              </Box>

              <CardContent sx={{ p: 4 }}>
                <Typography variant="h4" fontWeight="bold" gutterBottom>
                  PRO
                </Typography>
                <Typography variant="h3" fontWeight="bold" color="primary" gutterBottom>
                  99,000 VND
                </Typography>
                <Typography variant="body2" color="text.secondary" mb={3}>
                  /month
                </Typography>

                <Stack spacing={2} mb={4}>
                  <Stack direction="row" spacing={1} alignItems="center">
                    <CheckCircleIcon color="success" />
                    <Typography variant="body1">Everything in Free</Typography>
                  </Stack>
                  <Stack direction="row" spacing={1} alignItems="center">
                    <CheckCircleIcon color="success" />
                    <Typography variant="body1" fontWeight="bold">Unlimited AI chat</Typography>
                  </Stack>
                  <Stack direction="row" spacing={1} alignItems="center">
                    <CheckCircleIcon color="success" />
                    <Typography variant="body1">Priority support</Typography>
                  </Stack>
                  <Stack direction="row" spacing={1} alignItems="center">
                    <CheckCircleIcon color="success" />
                    <Typography variant="body1">Future premium features</Typography>
                  </Stack>
                </Stack>

                <Button
                  variant="contained"
                  fullWidth
                  size="large"
                  onClick={handleUpgradeToPro}
                  disabled={status.isPremium || creating}
                  startIcon={creating ? <CircularProgress size={20} color="inherit" /> : null}
                >
                  {creating ? 'Processing...' : status.isPremium ? 'Current Plan' : 'UPGRADE TO PRO'}
                </Button>
              </CardContent>
            </Card>
          </Grid>
        </Grid>
      </Box>
    </Box>
  );
};

export default SubscriptionPage;
