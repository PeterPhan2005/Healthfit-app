import React from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import {
  Drawer,
  List,
  ListItem,
  ListItemButton,
  ListItemIcon,
  ListItemText,
  Toolbar,
  Box,
  Typography,
} from '@mui/material';
import {
  Dashboard,
  Person,
  FitnessCenter,
  Restaurant,
  BarChart,
  Chat,
  CardMembership,
} from '@mui/icons-material';

const drawerWidth = 240;

const menuItems = [
  { text: 'Dashboard', path: '/dashboard', icon: <Dashboard /> },
  { text: 'Profile', path: '/profile', icon: <Person /> },
  { text: 'Workout', path: '/workout', icon: <FitnessCenter /> },
  { text: 'Meals', path: '/meals', icon: <Restaurant /> },
  { text: 'Statistics', path: '/statistics', icon: <BarChart /> },
  { text: 'AI Chat', path: '/chat', icon: <Chat /> },
  { text: 'Subscription', path: '/subscription', icon: <CardMembership /> },
];

export const Sidebar: React.FC = () => {
  const location = useLocation();

  return (
    <Drawer
      variant="permanent"
      sx={{
        width: drawerWidth,
        flexShrink: 0,
        [`& .MuiDrawer-paper`]: {
          width: drawerWidth,
          boxSizing: 'border-box',
        },
      }}
    >
      <Toolbar>
        <Box display="flex" alignItems="center" gap={1}>
          <FitnessCenter color="primary" />
          <Typography variant="h6" fontWeight="bold" color="primary">
            HealthFit
          </Typography>
        </Box>
      </Toolbar>
      <Box sx={{ overflow: 'auto' }}>
        <List>
          {menuItems.map((item) => (
            <ListItem key={item.text} disablePadding>
              <ListItemButton
                component={Link}
                to={item.path}
                selected={location.pathname === item.path}
              >
                <ListItemIcon>{item.icon}</ListItemIcon>
                <ListItemText primary={item.text} />
              </ListItemButton>
            </ListItem>
          ))}
        </List>
      </Box>
    </Drawer>
  );
};
