import React, { useState, useEffect } from 'react';
import {
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  Button,
  TextField,
  Autocomplete,
  Stack,
  Typography,
  CircularProgress,
  Box,
} from '@mui/material';
import { mealService } from '@/api/meal.service';
import { toast } from 'react-toastify';

interface Ingredient {
  mealId: string;
  name: string;
  description?: string;
  calories: number;
  protein: number;
  carbs: number;
  fat: number;
  fiber: number;
  unit: string;
  isIngredient: boolean;
  category: string;
}

interface ManualMealLogDialogProps {
  open: boolean;
  onClose: () => void;
  onSuccess: () => void;
}

export const ManualMealLogDialog: React.FC<ManualMealLogDialogProps> = ({
  open,
  onClose,
  onSuccess,
}) => {
  const [allIngredients, setAllIngredients] = useState<Ingredient[]>([]);
  const [loading, setLoading] = useState(false);
  const [submitting, setSubmitting] = useState(false);

  // 4 ingredient selections
  const [proteinSource, setProteinSource] = useState<Ingredient | null>(null);
  const [proteinQty, setProteinQty] = useState<string>('100');
  
  const [carbSource, setCarbSource] = useState<Ingredient | null>(null);
  const [carbQty, setCarbQty] = useState<string>('100');
  
  const [fatSource, setFatSource] = useState<Ingredient | null>(null);
  const [fatQty, setFatQty] = useState<string>('100');
  
  const [fiberSource, setFiberSource] = useState<Ingredient | null>(null);
  const [fiberQty, setFiberQty] = useState<string>('100');

  useEffect(() => {
    if (open) {
      loadIngredients();
    }
  }, [open]);

  const loadIngredients = async () => {
    try {
      setLoading(true);
      const res = await mealService.getAllIngredients();
      if (res.success && res.data) {
        setAllIngredients(res.data);
      }
    } catch (error) {
      console.error('Error loading ingredients:', error);
      toast.error('Failed to load ingredients');
    } finally {
      setLoading(false);
    }
  };

  const calculateNutrition = (ingredient: Ingredient | null, qtyStr: string) => {
    if (!ingredient || !qtyStr) return { calories: 0, protein: 0, carbs: 0, fat: 0, fiber: 0 };
    
    const qty = parseFloat(qtyStr);
    if (isNaN(qty)) return { calories: 0, protein: 0, carbs: 0, fat: 0, fiber: 0 };
    
    // DB values are per 100g, so multiply by (qty / 100)
    const multiplier = qty / 100;
    
    return {
      calories: ingredient.calories * multiplier,
      protein: ingredient.protein * multiplier,
      carbs: ingredient.carbs * multiplier,
      fat: ingredient.fat * multiplier,
      fiber: ingredient.fiber * multiplier,
    };
  };

  const getTotalNutrition = () => {
    const protein = calculateNutrition(proteinSource, proteinQty);
    const carb = calculateNutrition(carbSource, carbQty);
    const fat = calculateNutrition(fatSource, fatQty);
    const fiber = calculateNutrition(fiberSource, fiberQty);

    return {
      calories: protein.calories + carb.calories + fat.calories + fiber.calories,
      protein: protein.protein + carb.protein + fat.protein + fiber.protein,
      carbs: protein.carbs + carb.carbs + fat.carbs + fiber.carbs,
      fat: protein.fat + carb.fat + fat.fat + fiber.fat,
      fiber: protein.fiber + carb.fiber + fat.fiber + fiber.fiber,
    };
  };

  const handleSubmit = async () => {
    // Validate at least one ingredient is selected
    if (!proteinSource && !carbSource && !fatSource && !fiberSource) {
      toast.error('Please select at least one ingredient');
      return;
    }

    try {
      setSubmitting(true);
      
      // Log each selected ingredient
      const logPromises = [];
      
      if (proteinSource && parseFloat(proteinQty) > 0) {
        logPromises.push(
          mealService.logMeal({
            mealId: proteinSource.mealId,
            quantity: parseFloat(proteinQty), // Send grams directly (backend expects grams for ingredients)
          })
        );
      }
      
      if (carbSource && parseFloat(carbQty) > 0) {
        logPromises.push(
          mealService.logMeal({
            mealId: carbSource.mealId,
            quantity: parseFloat(carbQty),
          })
        );
      }
      
      if (fatSource && parseFloat(fatQty) > 0) {
        logPromises.push(
          mealService.logMeal({
            mealId: fatSource.mealId,
            quantity: parseFloat(fatQty),
          })
        );
      }
      
      if (fiberSource && parseFloat(fiberQty) > 0) {
        logPromises.push(
          mealService.logMeal({
            mealId: fiberSource.mealId,
            quantity: parseFloat(fiberQty),
          })
        );
      }

      await Promise.all(logPromises);
      
      const total = getTotalNutrition();
      toast.success(`✅ Meal logged successfully! Total: ${Math.round(total.calories)} kcal`);
      handleClose();
      onSuccess();
    } catch (error: any) {
      console.error('Error logging meal:', error);
      toast.error(error.response?.data?.message || 'Error logging meal');
    } finally {
      setSubmitting(false);
    }
  };

  const handleClose = () => {
    setProteinSource(null);
    setProteinQty('100');
    setCarbSource(null);
    setCarbQty('100');
    setFatSource(null);
    setFatQty('100');
    setFiberSource(null);
    setFiberQty('100');
    onClose();
  };

  const renderIngredientSelect = (
    label: string,
    value: Ingredient | null,
    onChange: (value: Ingredient | null) => void,
    qtyValue: string,
    onQtyChange: (value: string) => void,
    category?: string
  ) => {
    const filteredIngredients = category
      ? allIngredients.filter(ing => ing.category === category)
      : allIngredients;

    const nutrition = calculateNutrition(value, qtyValue);

    return (
      <Stack spacing={1}>
        <Typography variant="subtitle2" fontWeight="bold">
          {label}
        </Typography>
        <Autocomplete
          options={filteredIngredients}
          getOptionLabel={(option) => option.name}
          value={value}
          onChange={(_, newValue) => onChange(newValue)}
          renderInput={(params) => (
            <TextField {...params} label={`Select ${label}`} size="small" />
          )}
          renderOption={(props, option) => (
            <li {...props}>
              <Stack spacing={0.5} width="100%">
                <Typography variant="body2">{option.name}</Typography>
                <Typography variant="caption" color="text.secondary">
                  Per 100g: {Math.round(option.calories)}kcal • P:{Math.round(option.protein)}g • C:{Math.round(option.carbs)}g • F:{Math.round(option.fat)}g
                </Typography>
              </Stack>
            </li>
          )}
        />
        {value && (
          <Stack direction="row" spacing={2} alignItems="center">
            <TextField
              label="Quantity (grams)"
              type="number"
              value={qtyValue}
              onChange={(e) => onQtyChange(e.target.value)}
              inputProps={{ min: 1, step: 1 }}
              size="small"
              sx={{ width: 150 }}
            />
            <Typography variant="caption" color="text.secondary">
              = {Math.round(nutrition.calories)}kcal • P:{Math.round(nutrition.protein)}g • C:{Math.round(nutrition.carbs)}g • F:{Math.round(nutrition.fat)}g
            </Typography>
          </Stack>
        )}
      </Stack>
    );
  };

  const totalNutrition = getTotalNutrition();

  return (
    <Dialog open={open} onClose={handleClose} maxWidth="md" fullWidth>
      <DialogTitle>Log Meal Manually</DialogTitle>
      <DialogContent>
        <Stack spacing={3} sx={{ mt: 1 }}>
          {loading ? (
            <Box display="flex" justifyContent="center" py={4}>
              <CircularProgress />
            </Box>
          ) : (
            <>
              {renderIngredientSelect(
                '🥩 Protein Source',
                proteinSource,
                setProteinSource,
                proteinQty,
                setProteinQty
              )}

              {renderIngredientSelect(
                '🍚 Carb Source',
                carbSource,
                setCarbSource,
                carbQty,
                setCarbQty
              )}

              {renderIngredientSelect(
                '🥑 Fat Source',
                fatSource,
                setFatSource,
                fatQty,
                setFatQty
              )}

              {renderIngredientSelect(
                '🥬 Fiber Source',
                fiberSource,
                setFiberSource,
                fiberQty,
                setFiberQty
              )}

              {/* Total Nutrition */}
              <Box sx={{ bgcolor: 'primary.light', p: 2, borderRadius: 1, mt: 2 }}>
                <Typography variant="subtitle1" fontWeight="bold" gutterBottom>
                  Total Nutritional Info
                </Typography>
                <Stack direction="row" spacing={3} flexWrap="wrap">
                  <Typography variant="body1">
                    <strong>Calories:</strong> {Math.round(totalNutrition.calories)} kcal
                  </Typography>
                  <Typography variant="body1">
                    <strong>Protein:</strong> {Math.round(totalNutrition.protein)}g
                  </Typography>
                  <Typography variant="body1">
                    <strong>Carbs:</strong> {Math.round(totalNutrition.carbs)}g
                  </Typography>
                  <Typography variant="body1">
                    <strong>Fat:</strong> {Math.round(totalNutrition.fat)}g
                  </Typography>
                  <Typography variant="body1">
                    <strong>Fiber:</strong> {Math.round(totalNutrition.fiber)}g
                  </Typography>
                </Stack>
              </Box>
            </>
          )}
        </Stack>
      </DialogContent>
      <DialogActions>
        <Button onClick={handleClose}>Cancel</Button>
        <Button
          variant="contained"
          onClick={handleSubmit}
          disabled={submitting || loading}
          startIcon={submitting ? <CircularProgress size={16} /> : null}
        >
          {submitting ? 'Logging...' : 'Log Meal'}
        </Button>
      </DialogActions>
    </Dialog>
  );
};
